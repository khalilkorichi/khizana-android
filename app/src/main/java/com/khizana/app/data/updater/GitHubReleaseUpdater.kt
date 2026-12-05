package com.khizana.app.data.updater

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.core.content.FileProvider
import com.khizana.app.BuildConfig
import com.khizana.app.core.database.PreferencesDataStore
import com.khizana.app.core.di.IoDispatcher
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class ReleaseUpdateInfo(
    val tagName: String,
    val versionName: String,
    val semanticCode: Int,
    val publishedAt: String,
    val changelog: String,
    val apkDownloadUrl: String?,
    val releasePageUrl: String,
)

sealed interface ReleaseCheckResult {
    data class UpdateAvailable(val info: ReleaseUpdateInfo) : ReleaseCheckResult
    data class UpToDate(val currentVersion: String) : ReleaseCheckResult
    data class NoReleasesYet(val currentVersion: String) : ReleaseCheckResult
    data class Failed(val messageAr: String) : ReleaseCheckResult
}

sealed interface ApkInstallProgress {
    data class Downloading(val percent: Int) : ApkInstallProgress
    data object ReadyToInstall : ApkInstallProgress
    data object NeedsInstallPermission : ApkInstallProgress
    data class Failed(val messageAr: String) : ApkInstallProgress
}

/**
 * In-app release updater backed by GitHub Releases REST API,
 * semantic version comparator (`v1.2.0` -> `10200`), [DownloadManager],
 * and scoped [FileProvider] APK installation (Android 8 – 16+).
 */
@Singleton
class GitHubReleaseUpdater @Inject constructor(
    @ApplicationContext private val appContext: Context,
    okHttpClient: OkHttpClient,
    private val preferencesDataStore: PreferencesDataStore,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private val updaterClient: OkHttpClient = okHttpClient.newBuilder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .callTimeout(12, TimeUnit.SECONDS)
        .build()

    fun parseSemanticVersionCode(versionTag: String): Int {
        val cleaned = versionTag.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore("-")
            .substringBefore("+")
        val parts = cleaned.split(".").mapNotNull { it.toIntOrNull() }
        val major = parts.getOrElse(0) { 0 }
        val minor = parts.getOrElse(1) { 0 }
        val patch = parts.getOrElse(2) { 0 }
        return major * 10000 + minor * 100 + patch
    }

    suspend fun checkLatestRelease(): ReleaseCheckResult = withContext(ioDispatcher) {
        val owner = BuildConfig.GITHUB_OWNER.trim()
        val repo = BuildConfig.GITHUB_REPO.trim()
        val currentVersion = BuildConfig.VERSION_NAME
        val currentCode = parseSemanticVersionCode(currentVersion)

        val url = "https://api.github.com/repos/$owner/$repo/releases/latest"
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "Khizana-Android/$currentVersion")
            .get()
            .build()

        runCatching {
            updaterClient.newCall(request).execute().use { response ->
                if (response.code == 404) {
                    preferencesDataStore.saveAvailableUpdate(null, null)
                    return@withContext ReleaseCheckResult.NoReleasesYet(currentVersion)
                }
                if (!response.isSuccessful) {
                    return@withContext ReleaseCheckResult.Failed("تعذر التحقق من التحديثات حالياً، حاول مرة أخرى لاحقاً.")
                }

                val root = JSONObject(response.body.string())
                val tagName = root.optString("tag_name").trim()
                val versionName = tagName.removePrefix("v").removePrefix("V").ifBlank { tagName }
                val latestCode = parseSemanticVersionCode(tagName)
                val publishedRaw = root.optString("published_at").take(10)
                val body = root.optString("body").trim()
                    .ifBlank { "تحسينات في الأداء والاستقرار وإضافات جديدة لتجربة أسرع." }
                val htmlUrl = root.optString("html_url").trim()

                var apkUrl: String? = null
                val assets = root.optJSONArray("assets")
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val asset = assets.optJSONObject(i) ?: continue
                        val name = asset.optString("name").lowercase()
                        if (name.endsWith(".apk")) {
                            apkUrl = asset.optString("browser_download_url").takeIf(String::isNotBlank)
                            break
                        }
                    }
                }

                val info = ReleaseUpdateInfo(
                    tagName = tagName,
                    versionName = versionName,
                    semanticCode = latestCode,
                    publishedAt = publishedRaw,
                    changelog = body,
                    apkDownloadUrl = apkUrl,
                    releasePageUrl = htmlUrl,
                )

                if (latestCode > currentCode) {
                    preferencesDataStore.saveAvailableUpdate(tagName, json.encodeToString(info))
                    ReleaseCheckResult.UpdateAvailable(info)
                } else {
                    preferencesDataStore.saveAvailableUpdate(null, null)
                    ReleaseCheckResult.UpToDate(currentVersion)
                }
            }
        }.getOrElse {
            ReleaseCheckResult.Failed("تعذر الاتصال بخادم التحديثات — تأكد من اتصال الإنترنت ثم حاول مجدداً.")
        }
    }

    fun decodeCachedUpdate(rawJson: String?): ReleaseUpdateInfo? {
        if (rawJson.isNullOrBlank()) return null
        val parsed = runCatching { json.decodeFromString<ReleaseUpdateInfo>(rawJson) }.getOrNull() ?: return null
        val currentCode = parseSemanticVersionCode(BuildConfig.VERSION_NAME)
        return parsed.takeIf { it.semanticCode > currentCode }
    }

    fun canRequestPackageInstalls(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            appContext.packageManager.canRequestPackageInstalls()
        } else {
            true
        }

    fun openInstallPermissionSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${appContext.packageName}"),
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { appContext.startActivity(intent) }
        }
    }

    fun openReleasePageInBrowser(url: String) {
        if (url.isBlank()) return
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { appContext.startActivity(intent) }
    }

    fun downloadAndInstallApk(info: ReleaseUpdateInfo): Flow<ApkInstallProgress> = flow {
        val apkUrl = info.apkDownloadUrl
        if (apkUrl.isNullOrBlank()) {
            openReleasePageInBrowser(info.releasePageUrl)
            emit(ApkInstallProgress.Failed("لا يتوفر ملف تثبيت مباشر، تم فتح صفحة الإصدار في المتصفح."))
            return@flow
        }

        if (!canRequestPackageInstalls()) {
            openInstallPermissionSettings()
            emit(ApkInstallProgress.NeedsInstallPermission)
            return@flow
        }

        val downloadDir = appContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
        if (downloadDir == null) {
            emit(ApkInstallProgress.Failed("تعذر الوصول إلى مجلد التنزيلات على الجهاز."))
            return@flow
        }

        val fileName = "khizana-v${info.versionName.replace("[^0-9A-Za-z._-]".toRegex(), "_")}.apk"
        val targetFile = File(downloadDir, fileName)
        if (targetFile.exists()) targetFile.delete()

        val downloadManager = appContext.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val request = DownloadManager.Request(Uri.parse(apkUrl))
            .setTitle("تحديث تطبيق خزانة ${info.versionName}")
            .setDescription("جاري تحميل الإصدار الجديد...")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE)
            .setDestinationInExternalFilesDir(appContext, Environment.DIRECTORY_DOWNLOADS, fileName)
            .setMimeType("application/vnd.android.package-archive")

        val downloadId = runCatching { downloadManager.enqueue(request) }.getOrNull()
        if (downloadId == null) {
            emit(ApkInstallProgress.Failed("تعذر بدء تنزيل التحديث."))
            return@flow
        }

        emit(ApkInstallProgress.Downloading(2))

        var finished = false
        while (!finished) {
            delay(450)
            val query = DownloadManager.Query().setFilterById(downloadId)
            downloadManager.query(query).use { cursor ->
                if (!cursor.moveToFirst()) {
                    finished = true
                    emit(ApkInstallProgress.Failed("تم إلغاء التنزيل."))
                    return@flow
                }
                val statusIdx = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
                val bytesIdx = cursor.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                val totalIdx = cursor.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                val status = if (statusIdx >= 0) cursor.getInt(statusIdx) else DownloadManager.STATUS_FAILED
                val downloaded = if (bytesIdx >= 0) cursor.getLong(bytesIdx) else 0L
                val total = if (totalIdx >= 0) cursor.getLong(totalIdx) else -1L

                when (status) {
                    DownloadManager.STATUS_SUCCESSFUL -> {
                        finished = true
                        emit(ApkInstallProgress.Downloading(100))
                        launchApkInstaller(targetFile)
                        emit(ApkInstallProgress.ReadyToInstall)
                    }
                    DownloadManager.STATUS_FAILED -> {
                        finished = true
                        emit(ApkInstallProgress.Failed("فشل تحميل ملف التحديث، تحقق من اتصال الشبكة."))
                    }
                    else -> {
                        val pct = if (total > 0) ((downloaded * 100L) / total).toInt().coerceIn(2, 99) else 15
                        emit(ApkInstallProgress.Downloading(pct))
                    }
                }
            }
        }
    }.flowOn(ioDispatcher)

    private fun launchApkInstaller(apkFile: File) {
        val contentUri = FileProvider.getUriForFile(
            appContext,
            "${BuildConfig.APPLICATION_ID}.fileprovider",
            apkFile,
        )
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(contentUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        appContext.startActivity(installIntent)
    }
}
