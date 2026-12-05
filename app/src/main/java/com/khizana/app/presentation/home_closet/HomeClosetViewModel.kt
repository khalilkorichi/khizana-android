package com.khizana.app.presentation.home_closet

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khizana.app.core.database.PreferencesDataStore
import com.khizana.app.data.updater.GitHubReleaseUpdater
import com.khizana.app.data.worker.LaundryAutomationWorker
import com.khizana.app.domain.model.BodyMeasurements
import com.khizana.app.domain.model.Garment
import com.khizana.app.domain.model.GarmentCategory
import com.khizana.app.domain.model.OccasionTag
import com.khizana.app.domain.model.Outfit
import com.khizana.app.domain.model.UserProfile
import com.khizana.app.domain.model.WashStatus
import com.khizana.app.domain.repository.AuthRepository
import com.khizana.app.domain.repository.AuthSessionState
import com.khizana.app.domain.repository.SizingRepository
import com.khizana.app.domain.repository.WardrobeRepository
import com.khizana.app.domain.usecase.GarmentCareEngine
import com.khizana.app.domain.usecase.LaundryBatchSuggestion
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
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

/**
 * Exactly two primary bottom navigation tabs inside the split-screen Home sheet.
 */
enum class HomeBottomTab(val labelAr: String) {
    CLOSET("الخزانة"),
    SIZES("المقاسات"),
}

sealed interface ClosetSubTab {
    data object Outfits : ClosetSubTab
    data class Category(val category: GarmentCategory) : ClosetSubTab
}

data class HomeClosetUiState(
    val isLoading: Boolean = true,
    val isGuest: Boolean = false,
    val profile: UserProfile = UserProfile(),
    val measurements: BodyMeasurements = BodyMeasurements(),
    val garments: List<Garment> = emptyList(),
    val outfits: List<Outfit> = emptyList(),
    val laundryBatches: List<LaundryBatchSuggestion> = emptyList(),
    val selectedBottomTab: HomeBottomTab = HomeBottomTab.CLOSET,
    val selectedClosetSubTab: ClosetSubTab = ClosetSubTab.Category(GarmentCategory.TOPS),
    val equippedByCategory: Map<GarmentCategory, String> = emptyMap(),
    val undoStack: List<Map<GarmentCategory, String>> = emptyList(),
    val redoStack: List<Map<GarmentCategory, String>> = emptyList(),
    val bannerMessageAr: String? = null,
    val isSavingAction: Boolean = false,
    val hasAppUpdateAvailable: Boolean = false,
) {
    val canUndo: Boolean get() = undoStack.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()
    val needsWashCount: Int get() = garments.count { it.lifecycleState.washStatus == WashStatus.NEEDS_WASH }
    val inLaundryCount: Int get() = garments.count { it.lifecycleState.washStatus == WashStatus.IN_LAUNDRY }

    val equippedGarments: List<Garment>
        get() {
            val byId = garments.associateBy { it.id }
            return equippedByCategory.values.mapNotNull { byId[it] }
        }

    val activeMaterialColorOverrides: Map<String, String>
        get() = equippedGarments.associate { it.category.materialSlotName to it.primaryColorHex }

    val activeLayerNodes: Set<String>
        get() = equippedGarments.mapNotNull { it.avatarOverlayAssetId.takeIf(String::isNotBlank) }.toSet()

    val genderClosetTabs: List<ClosetSubTab>
        get() = buildList {
            add(ClosetSubTab.Outfits)
            GarmentCategory.closetTabsFor(profile.gender).forEach { add(ClosetSubTab.Category(it)) }
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeClosetViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val authRepository: AuthRepository,
    private val sizingRepository: SizingRepository,
    private val wardrobeRepository: WardrobeRepository,
    private val careEngine: GarmentCareEngine,
    private val preferencesDataStore: PreferencesDataStore,
    private val releaseUpdater: GitHubReleaseUpdater,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeClosetUiState())
    val uiState: StateFlow<HomeClosetUiState> = _uiState.asStateFlow()

    private var seededUid: String? = null
    private var defaultOutfitApplied = false

    init {
        observeSessionData()
        observeAppUpdateBadge()
    }

    private fun observeAppUpdateBadge() {
        viewModelScope.launch {
            preferencesDataStore.availableUpdateJson.collect { raw ->
                val hasUpdate = releaseUpdater.decodeCachedUpdate(raw) != null
                _uiState.update { it.copy(hasAppUpdateAvailable = hasUpdate) }
            }
        }
    }

    private fun observeSessionData() {
        viewModelScope.launch {
            authRepository.sessionState
                .flatMapLatest { session ->
                    if (session !is AuthSessionState.Authenticated) {
                        flowOf(null)
                    } else {
                        combine(
                            sizingRepository.observeUserProfile(session.user.uid, session.user.isGuest),
                            sizingRepository.observeBodyMeasurements(session.user.uid, session.user.isGuest),
                            wardrobeRepository.observeWardrobe(session.user.uid, session.user.isGuest),
                            wardrobeRepository.observeOutfits(session.user.uid, session.user.isGuest),
                        ) { profile, measurements, garments, outfits ->
                            SessionSnapshot(
                                uid = session.user.uid,
                                isGuest = session.user.isGuest,
                                profile = profile,
                                measurements = measurements ?: BodyMeasurements(),
                                garments = garments,
                                outfits = outfits,
                            )
                        }
                    }
                }
                .collect { snap ->
                    if (snap == null || snap.profile == null) return@collect

                    // Auto-seed starter wardrobe once per account if user's closet is brand new
                    if (snap.garments.isEmpty() && seededUid != snap.uid) {
                        seededUid = snap.uid
                        launch {
                            wardrobeRepository.ensureStarterWardrobeIfEmpty(
                                uid = snap.uid,
                                gender = snap.profile.gender,
                                topSize = snap.measurements.standardTopSize,
                                bottomSize = snap.measurements.standardBottomSize,
                                shoeEu = snap.measurements.shoeSizeEu.toInt(),
                                isGuest = snap.isGuest,
                            )
                        }
                    }

                    _uiState.update { current ->
                        // Ensure current sub-tab is valid for user's gender (e.g. hide DRESSES for MALE)
                        val validCategories = GarmentCategory.closetTabsFor(snap.profile.gender)
                        val resolvedSubTab = when (val tab = current.selectedClosetSubTab) {
                            ClosetSubTab.Outfits -> tab
                            is ClosetSubTab.Category -> if (tab.category in validCategories) {
                                tab
                            } else {
                                ClosetSubTab.Category(GarmentCategory.TOPS)
                            }
                        }

                        // Auto-equip initial starter outfit once when garments arrive
                        val nextEquipped = if (!defaultOutfitApplied && snap.garments.isNotEmpty() && current.equippedByCategory.isEmpty()) {
                            defaultOutfitApplied = true
                            val initialIds = snap.outfits.firstOrNull()?.garmentIds.orEmpty()
                            val byId = snap.garments.associateBy { it.id }
                            initialIds.mapNotNull { byId[it] }.associate { it.category to it.id }
                        } else {
                            // Prune deleted garment IDs cleanly
                            val existingIds = snap.garments.map { it.id }.toSet()
                            current.equippedByCategory.filterValues { it in existingIds }
                        }

                        current.copy(
                            isLoading = false,
                            isGuest = snap.isGuest,
                            profile = snap.profile,
                            measurements = snap.measurements,
                            garments = snap.garments,
                            outfits = snap.outfits,
                            laundryBatches = careEngine.groupSmartLaundryBatches(snap.garments),
                            selectedClosetSubTab = resolvedSubTab,
                            equippedByCategory = nextEquipped,
                        )
                    }
                }
        }
    }

    fun onSelectBottomTab(tab: HomeBottomTab) {
        _uiState.update { it.copy(selectedBottomTab = tab) }
    }

    fun onSelectClosetSubTab(subTab: ClosetSubTab) {
        _uiState.update { it.copy(selectedClosetSubTab = subTab) }
    }

    fun onToggleEquipGarment(garment: Garment) {
        commitOutfitChange { current ->
            val next = current.toMutableMap()
            if (next[garment.category] == garment.id) {
                next.remove(garment.category)
            } else {
                // Equipping a dress clears separate top/bottom; equipping top/bottom clears dress
                if (garment.category == GarmentCategory.DRESSES) {
                    next.remove(GarmentCategory.TOPS)
                    next.remove(GarmentCategory.BOTTOMS)
                } else if (garment.category == GarmentCategory.TOPS || garment.category == GarmentCategory.BOTTOMS) {
                    next.remove(GarmentCategory.DRESSES)
                }
                next[garment.category] = garment.id
            }
            next
        }
    }

    fun onApplyOutfit(outfit: Outfit) {
        val byId = _uiState.value.garments.associateBy { it.id }
        val resolved = outfit.garmentIds.mapNotNull { byId[it] }.associate { it.category to it.id }
        if (resolved.isEmpty()) return
        commitOutfitChange { resolved }
        _uiState.update { it.copy(bannerMessageAr = "تم ارتداء «${outfit.name}»") }
    }

    fun onUndoOutfit() {
        _uiState.update { state ->
            val previous = state.undoStack.lastOrNull() ?: return@update state
            state.copy(
                equippedByCategory = previous,
                undoStack = state.undoStack.dropLast(1),
                redoStack = (state.redoStack + listOf(state.equippedByCategory)).takeLast(MAX_HISTORY),
            )
        }
    }

    fun onRedoOutfit() {
        _uiState.update { state ->
            val next = state.redoStack.lastOrNull() ?: return@update state
            state.copy(
                equippedByCategory = next,
                redoStack = state.redoStack.dropLast(1),
                undoStack = (state.undoStack + listOf(state.equippedByCategory)).takeLast(MAX_HISTORY),
            )
        }
    }

    fun onSaveCurrentOutfit(name: String, occasion: OccasionTag) {
        val state = _uiState.value
        val equippedIds = state.equippedByCategory.values.toList()
        if (equippedIds.isEmpty()) {
            _uiState.update { it.copy(bannerMessageAr = "اختر قطعة واحدة على الأقل قبل حفظ الإطلالة") }
            return
        }
        val cleanName = name.trim().ifBlank { "إطلالة ${occasion.labelAr}" }
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingAction = true) }
            val session = authRepository.sessionState.first { it !is AuthSessionState.Loading }
            if (session !is AuthSessionState.Authenticated) {
                _uiState.update { it.copy(isSavingAction = false) }
                return@launch
            }
            val outfit = Outfit(
                name = cleanName,
                garmentIds = equippedIds,
                occasion = occasion,
            )
            wardrobeRepository.saveOutfit(session.user.uid, outfit, session.user.isGuest).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isSavingAction = false,
                            selectedClosetSubTab = ClosetSubTab.Outfits,
                            bannerMessageAr = "تم حفظ الإطلالة «$cleanName» في خزانتك",
                        )
                    }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            isSavingAction = false,
                            bannerMessageAr = "تعذر حفظ الإطلالة، حاول مرة أخرى",
                        )
                    }
                },
            )
        }
    }

    fun onDeleteOutfit(outfitId: String) {
        viewModelScope.launch {
            val session = authRepository.sessionState.first { it !is AuthSessionState.Loading }
            if (session is AuthSessionState.Authenticated) {
                wardrobeRepository.deleteOutfit(session.user.uid, outfitId, session.user.isGuest)
            }
        }
    }

    fun onWearEquippedOutfitToday() {
        val equipped = _uiState.value.equippedGarments
        if (equipped.isEmpty()) {
            _uiState.update { it.copy(bannerMessageAr = "اختر قطعة واحدة على الأقل لتسجيل لبسة اليوم") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingAction = true) }
            val session = authRepository.sessionState.first { it !is AuthSessionState.Loading }
            if (session !is AuthSessionState.Authenticated) {
                _uiState.update { it.copy(isSavingAction = false) }
                return@launch
            }
            val updatedGarments = equipped.map { careEngine.recordWear(it) }
            val needsWashNow = updatedGarments.count { it.lifecycleState.washStatus == WashStatus.NEEDS_WASH }
            wardrobeRepository.updateGarmentsBatch(session.user.uid, updatedGarments, session.user.isGuest).fold(
                onSuccess = {
                    runCatching { LaundryAutomationWorker.triggerImmediateCheck(appContext) }
                    val message = if (needsWashNow > 0) {
                        "تم تسجيل لبسة اليوم (${updatedGarments.size} قطع) • $needsWashNow منها تحتاج غسيل الآن"
                    } else {
                        "تم تسجيل لبسة اليوم لـ ${updatedGarments.size} قطع وتحديث حالتها"
                    }
                    _uiState.update {
                        it.copy(
                            isSavingAction = false,
                            bannerMessageAr = message,
                        )
                    }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            isSavingAction = false,
                            bannerMessageAr = "تعذر تسجيل لبسة اليوم، حاول مرة أخرى",
                        )
                    }
                },
            )
        }
    }

    fun onMarkLaundryBatchWashed(batch: LaundryBatchSuggestion) {
        if (batch.garments.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingAction = true) }
            val session = authRepository.sessionState.first { it !is AuthSessionState.Loading }
            if (session !is AuthSessionState.Authenticated) {
                _uiState.update { it.copy(isSavingAction = false) }
                return@launch
            }
            val cleaned = batch.garments.map { careEngine.markWashedClean(it) }
            wardrobeRepository.updateGarmentsBatch(session.user.uid, cleaned, session.user.isGuest).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isSavingAction = false,
                            bannerMessageAr = "تم تحديث ${cleaned.size} قطع إلى نظيفة وجاهزة للارتداء",
                        )
                    }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            isSavingAction = false,
                            bannerMessageAr = "تعذر تحديث حالة الغسيل، حاول مرة أخرى",
                        )
                    }
                },
            )
        }
    }

    fun onDismissBanner() {
        _uiState.update { it.copy(bannerMessageAr = null) }
    }

    private fun commitOutfitChange(transform: (Map<GarmentCategory, String>) -> Map<GarmentCategory, String>) {
        _uiState.update { state ->
            val updated = transform(state.equippedByCategory)
            if (updated == state.equippedByCategory) return@update state
            state.copy(
                equippedByCategory = updated,
                undoStack = (state.undoStack + listOf(state.equippedByCategory)).takeLast(MAX_HISTORY),
                redoStack = emptyList(),
                bannerMessageAr = null,
            )
        }
    }

    private data class SessionSnapshot(
        val uid: String,
        val isGuest: Boolean,
        val profile: UserProfile?,
        val measurements: BodyMeasurements,
        val garments: List<Garment>,
        val outfits: List<Outfit>,
    )

    companion object {
        private const val MAX_HISTORY = 30
    }
}
