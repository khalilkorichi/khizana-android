package com.khizana.app.data.backup

import android.content.Context
import android.net.Uri
import com.khizana.app.BuildConfig
import com.khizana.app.core.di.IoDispatcher
import com.khizana.app.domain.model.BodyMeasurements
import com.khizana.app.domain.model.Garment
import com.khizana.app.domain.model.Outfit
import com.khizana.app.domain.model.UserProfile
import com.khizana.app.domain.repository.SizingRepository
import com.khizana.app.domain.repository.WardrobeRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class KhizanaBackupBundle(
    val schemaVersion: Int = 1,
    val appVersion: String = BuildConfig.VERSION_NAME,
    val exportedAtEpochMs: Long = System.currentTimeMillis(),
    val profile: UserProfile,
    val measurements: BodyMeasurements,
    val garments: List<Garment>,
    val outfits: List<Outfit>,
)

data class BackupOperationStats(
    val garmentsCount: Int,
    val outfitsCount: Int,
)

/**
 * Full portable JSON backup exporter & restorer using Android Storage Access Framework (SAF),
 * compatible with local device storage and Google Drive.
 */
@Singleton
class KhizanaBackupManager @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val sizingRepository: SizingRepository,
    private val wardrobeRepository: WardrobeRepository,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    suspend fun exportBackupToUri(
        uri: Uri,
        uid: String,
        isGuest: Boolean,
    ): Result<BackupOperationStats> = withContext(ioDispatcher) {
        runCatching {
            val profile = sizingRepository.observeUserProfile(uid, isGuest).first() ?: UserProfile(uid = uid)
            val measurements = sizingRepository.observeBodyMeasurements(uid, isGuest).first() ?: BodyMeasurements()
            val garments = wardrobeRepository.observeWardrobe(uid, isGuest).first()
            val outfits = wardrobeRepository.observeOutfits(uid, isGuest).first()

            val bundle = KhizanaBackupBundle(
                profile = profile,
                measurements = measurements,
                garments = garments,
                outfits = outfits,
            )

            val serialized = json.encodeToString(bundle)
            val stream = appContext.contentResolver.openOutputStream(uri, "wt")
                ?: error("تعذر فتح ملف التصدير للكتابة")
            stream.use { out ->
                out.write(serialized.toByteArray(Charsets.UTF_8))
                out.flush()
            }

            BackupOperationStats(
                garmentsCount = garments.size,
                outfitsCount = outfits.size,
            )
        }
    }

    suspend fun importBackupFromUri(
        uri: Uri,
        uid: String,
        isGuest: Boolean,
    ): Result<BackupOperationStats> = withContext(ioDispatcher) {
        runCatching {
            val raw = appContext.contentResolver.openInputStream(uri)
                ?.bufferedReader(Charsets.UTF_8)
                ?.use { it.readText() }
                ?.trim()
                ?: error("تعذر قراءة الملف المختار")

            if (raw.isEmpty()) error("الملف المختار فارغ")

            val bundle = json.decodeFromString<KhizanaBackupBundle>(raw)
            if (bundle.schemaVersion < 1) {
                error("صيغة النسخة الاحتياطية غير مدعومة")
            }

            // Re-bind restored profile to active account UID while preserving measurements, gender & avatar
            val restoredProfile = bundle.profile.copy(uid = uid)
            sizingRepository.saveOnboardingProfile(
                profile = restoredProfile,
                measurements = bundle.measurements,
                isGuest = isGuest,
            ).getOrThrow()

            if (bundle.garments.isNotEmpty()) {
                wardrobeRepository.updateGarmentsBatch(uid, bundle.garments, isGuest).getOrThrow()
            }
            bundle.outfits.forEach { outfit ->
                wardrobeRepository.saveOutfit(uid, outfit, isGuest)
            }

            BackupOperationStats(
                garmentsCount = bundle.garments.size,
                outfitsCount = bundle.outfits.size,
            )
        }
    }
}
