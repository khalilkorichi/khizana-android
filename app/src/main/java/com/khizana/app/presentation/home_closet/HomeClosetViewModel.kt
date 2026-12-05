package com.khizana.app.presentation.home_closet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khizana.app.domain.model.BodyMeasurements
import com.khizana.app.domain.model.Garment
import com.khizana.app.domain.model.GarmentCategory
import com.khizana.app.domain.model.Gender
import com.khizana.app.domain.model.OccasionTag
import com.khizana.app.domain.model.Outfit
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
    val selectedBottomTab: HomeBottomTab = HomeBottomTab.CLOSET,
    val selectedClosetSubTab: ClosetSubTab = ClosetSubTab.Category(GarmentCategory.TOPS),
    val equippedByCategory: Map<GarmentCategory, String> = emptyMap(),
    val undoStack: List<Map<GarmentCategory, String>> = emptyList(),
    val redoStack: List<Map<GarmentCategory, String>> = emptyList(),
    val bannerMessageAr: String? = null,
    val isSavingAction: Boolean = false,
) {
    val canUndo: Boolean get() = undoStack.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()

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
    private val authRepository: AuthRepository,
    private val sizingRepository: SizingRepository,
    private val wardrobeRepository: WardrobeRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeClosetUiState())
    val uiState: StateFlow<HomeClosetUiState> = _uiState.asStateFlow()

    private var seededUid: String? = null
    private var defaultOutfitApplied = false

    init {
        observeSessionData()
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

    fun onQuickAddGarment(
        name: String,
        category: GarmentCategory,
        brand: String,
        sizeLabel: String,
        colorHex: String,
    ) {
        val state = _uiState.value
        val cleanName = name.trim().ifBlank { category.labelFor(state.profile.gender) }
        val defaultSize = sizeLabel.trim().ifBlank {
            when (category) {
                GarmentCategory.BOTTOMS -> state.measurements.standardBottomSize
                GarmentCategory.SHOES -> "EU ${state.measurements.shoeSizeEu.toInt()}"
                GarmentCategory.ACCESSORIES -> "One Size"
                else -> state.measurements.standardTopSize
            }
        }
        val subCat = when (category) {
            GarmentCategory.TOPS -> if (state.profile.gender == Gender.FEMALE) "BLOUSE" else "BUTTON_SHIRT"
            GarmentCategory.BOTTOMS -> "JEANS"
            GarmentCategory.OUTERWEAR -> if (state.profile.gender == Gender.FEMALE) "ABAYA" else "PUFFER"
            GarmentCategory.DRESSES -> "MIDI_DRESS"
            GarmentCategory.SHOES -> "SNEAKERS"
            GarmentCategory.ACCESSORIES -> if (state.profile.gender == Gender.FEMALE) "HANDBAG" else "CAP"
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSavingAction = true) }
            val session = authRepository.sessionState.first { it !is AuthSessionState.Loading }
            if (session !is AuthSessionState.Authenticated) {
                _uiState.update { it.copy(isSavingAction = false) }
                return@launch
            }
            val garment = Garment(
                name = cleanName,
                genderCategory = state.profile.gender.name,
                category = category,
                subCategory = subCat,
                brand = brand.trim(),
                sizeLabel = defaultSize,
                primaryColorHex = colorHex,
                imageSource = "MANUAL_QUICK_ADD",
            )
            wardrobeRepository.saveGarment(session.user.uid, garment, session.user.isGuest).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isSavingAction = false,
                            selectedBottomTab = HomeBottomTab.CLOSET,
                            selectedClosetSubTab = ClosetSubTab.Category(category),
                            bannerMessageAr = "تمت إضافة «$cleanName» إلى خزانتك",
                        )
                    }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            isSavingAction = false,
                            bannerMessageAr = "تعذر إضافة القطعة، حاول مرة أخرى",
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
