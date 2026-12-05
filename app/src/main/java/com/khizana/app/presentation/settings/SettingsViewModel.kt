package com.khizana.app.presentation.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khizana.app.BuildConfig
import com.khizana.app.core.database.PreferencesDataStore
import com.khizana.app.data.backup.KhizanaBackupManager
import com.khizana.app.data.updater.ApkInstallProgress
import com.khizana.app.data.updater.GitHubReleaseUpdater
import com.khizana.app.data.updater.ReleaseCheckResult
import com.khizana.app.data.updater.ReleaseUpdateInfo
import com.khizana.app.domain.model.UserProfile
import com.khizana.app.domain.repository.AuthRepository
import com.khizana.app.domain.repository.AuthSessionState
import com.khizana.app.domain.repository.SizingRepository
import com.khizana.app.domain.repository.WardrobeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val profile: UserProfile = UserProfile(),
    val isGuest: Boolean = false,
    val garmentsCount: Int = 0,
    val outfitsCount: Int = 0,
    val laundryNotificationsEnabled: Boolean = true,
    val autoUpdateCheckEnabled: Boolean = true,
    val currentVersionName: String = BuildConfig.VERSION_NAME,
    val currentVersionCode: Int = BuildConfig.VERSION_CODE,
    val isCheckingUpdate: Boolean = false,
    val availableUpdate: ReleaseUpdateInfo? = null,
    val updateStatusMessageAr: String? = null,
    val downloadProgressPct: Int? = null,
    val isBackupBusy: Boolean = false,
    val feedbackAr: String? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val sizingRepository: SizingRepository,
    private val wardrobeRepository: WardrobeRepository,
    private val preferencesDataStore: PreferencesDataStore,
    private val backupManager: KhizanaBackupManager,
    private val releaseUpdater: GitHubReleaseUpdater,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        observeUserAndPreferences()
    }

    private fun observeUserAndPreferences() {
        viewModelScope.launch {
            combine(
                preferencesDataStore.laundryNotificationsEnabled,
                preferencesDataStore.autoUpdateCheckEnabled,
                preferencesDataStore.availableUpdateJson,
            ) { laundryNotifs, autoUpdate, cachedUpdateJson ->
                Triple(laundryNotifs, autoUpdate, releaseUpdater.decodeCachedUpdate(cachedUpdateJson))
            }.collect { (laundryNotifs, autoUpdate, cachedUpdate) ->
                _uiState.update {
                    it.copy(
                        laundryNotificationsEnabled = laundryNotifs,
                        autoUpdateCheckEnabled = autoUpdate,
                        availableUpdate = cachedUpdate ?: it.availableUpdate,
                    )
                }
            }
        }

        viewModelScope.launch {
            authRepository.sessionState
                .flatMapLatest { session ->
                    if (session !is AuthSessionState.Authenticated) {
                        flowOf(null)
                    } else {
                        combine(
                            sizingRepository.observeUserProfile(session.user.uid, session.user.isGuest),
                            wardrobeRepository.observeWardrobe(session.user.uid, session.user.isGuest),
                            wardrobeRepository.observeOutfits(session.user.uid, session.user.isGuest),
                        ) { profile, garments, outfits ->
                            AccountDataSnapshot(
                                isGuest = session.user.isGuest,
                                profile = profile ?: UserProfile(uid = session.user.uid),
                                garmentsCount = garments.size,
                                outfitsCount = outfits.size,
                            )
                        }
                    }
                }
                .collect { snap ->
                    if (snap == null) return@collect
                    _uiState.update {
                        it.copy(
                            isGuest = snap.isGuest,
                            profile = snap.profile,
                            garmentsCount = snap.garmentsCount,
                            outfitsCount = snap.outfitsCount,
                        )
                    }
                }
        }
    }

    fun onToggleLaundryNotifications(enabled: Boolean) {
        viewModelScope.launch {
            preferencesDataStore.setLaundryNotificationsEnabled(enabled)
        }
    }

    fun onToggleAutoUpdateCheck(enabled: Boolean) {
        viewModelScope.launch {
            preferencesDataStore.setAutoUpdateCheckEnabled(enabled)
        }
    }

    fun onExportBackup(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBackupBusy = true, feedbackAr = null) }
            val session = authRepository.sessionState.first { it !is AuthSessionState.Loading }
            if (session !is AuthSessionState.Authenticated) {
                _uiState.update { it.copy(isBackupBusy = false) }
                return@launch
            }
            backupManager.exportBackupToUri(uri, session.user.uid, session.user.isGuest).fold(
                onSuccess = { stats ->
                    _uiState.update {
                        it.copy(
                            isBackupBusy = false,
                            feedbackAr = "تم تصدير النسخة الاحتياطية بنجاح (${stats.garmentsCount} قطعة و ${stats.outfitsCount} إطلالة)",
                        )
                    }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            isBackupBusy = false,
                            feedbackAr = "تعذر تصدير النسخة الاحتياطية، حاول اختيار مجلد آخر",
                        )
                    }
                },
            )
        }
    }

    fun onImportBackup(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBackupBusy = true, feedbackAr = null) }
            val session = authRepository.sessionState.first { it !is AuthSessionState.Loading }
            if (session !is AuthSessionState.Authenticated) {
                _uiState.update { it.copy(isBackupBusy = false) }
                return@launch
            }
            backupManager.importBackupFromUri(uri, session.user.uid, session.user.isGuest).fold(
                onSuccess = { stats ->
                    _uiState.update {
                        it.copy(
                            isBackupBusy = false,
                            feedbackAr = "تمت استعادة خزانتك بنجاح (${stats.garmentsCount} قطعة و ${stats.outfitsCount} إطلالة)",
                        )
                    }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            isBackupBusy = false,
                            feedbackAr = "تعذر قراءة الملف — تأكد من اختيار ملف نسخة احتياطية صالح",
                        )
                    }
                },
            )
        }
    }

    fun onCheckForUpdates() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isCheckingUpdate = true,
                    updateStatusMessageAr = null,
                    feedbackAr = null,
                )
            }
            when (val result = releaseUpdater.checkLatestRelease()) {
                is ReleaseCheckResult.UpdateAvailable -> {
                    _uiState.update {
                        it.copy(
                            isCheckingUpdate = false,
                            availableUpdate = result.info,
                            updateStatusMessageAr = "يتوفر إصدار جديد (${result.info.versionName}) جاهز للتحميل!",
                        )
                    }
                }
                is ReleaseCheckResult.UpToDate -> {
                    _uiState.update {
                        it.copy(
                            isCheckingUpdate = false,
                            availableUpdate = null,
                            updateStatusMessageAr = "تطبيق خزانة محدّث إلى أحدث إصدار (${result.currentVersion})",
                        )
                    }
                }
                is ReleaseCheckResult.NoReleasesYet -> {
                    _uiState.update {
                        it.copy(
                            isCheckingUpdate = false,
                            availableUpdate = null,
                            updateStatusMessageAr = "أنت تستخدم الإصدار الحالي (${result.currentVersion}) ولا توجد إصدارات أحدث منشورة بعد",
                        )
                    }
                }
                is ReleaseCheckResult.Failed -> {
                    _uiState.update {
                        it.copy(
                            isCheckingUpdate = false,
                            updateStatusMessageAr = result.messageAr,
                        )
                    }
                }
            }
        }
    }

    fun onDownloadAndInstallUpdate() {
        val info = _uiState.value.availableUpdate ?: return
        viewModelScope.launch {
            releaseUpdater.downloadAndInstallApk(info).collect { progress ->
                when (progress) {
                    is ApkInstallProgress.Downloading -> {
                        _uiState.update { it.copy(downloadProgressPct = progress.percent) }
                    }
                    ApkInstallProgress.ReadyToInstall -> {
                        _uiState.update {
                            it.copy(
                                downloadProgressPct = null,
                                feedbackAr = "تم تنزيل التحديث وفتح شاشة التثبيت",
                            )
                        }
                    }
                    ApkInstallProgress.NeedsInstallPermission -> {
                        _uiState.update {
                            it.copy(
                                downloadProgressPct = null,
                                feedbackAr = "فعّل خيار السماح بتثبيت التطبيقات ثم اضغط زر التحديث مجدداً",
                            )
                        }
                    }
                    is ApkInstallProgress.Failed -> {
                        _uiState.update {
                            it.copy(
                                downloadProgressPct = null,
                                feedbackAr = progress.messageAr,
                            )
                        }
                    }
                }
            }
        }
    }

    fun onDismissFeedback() {
        _uiState.update { it.copy(feedbackAr = null) }
    }

    private data class AccountDataSnapshot(
        val isGuest: Boolean,
        val profile: UserProfile,
        val garmentsCount: Int,
        val outfitsCount: Int,
    )
}
