package com.khizana.app.presentation.wardrobe

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khizana.app.data.ai.CareLabelParser
import com.khizana.app.data.ai.ProductImageCandidate
import com.khizana.app.data.ai.ProductImageSearchService
import com.khizana.app.data.vision.GarmentImageProcessor
import com.khizana.app.domain.model.BodyMeasurements
import com.khizana.app.domain.model.CareProfile
import com.khizana.app.domain.model.Garment
import com.khizana.app.domain.model.GarmentCategory
import com.khizana.app.domain.model.Gender
import com.khizana.app.domain.model.OccasionTag
import com.khizana.app.domain.model.SeasonTag
import com.khizana.app.domain.repository.AuthRepository
import com.khizana.app.domain.repository.AuthSessionState
import com.khizana.app.domain.repository.SizingRepository
import com.khizana.app.domain.repository.WardrobeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class SmartAddGarmentUiState(
    val gender: Gender = Gender.MALE,
    val measurements: BodyMeasurements = BodyMeasurements(),
    val name: String = "",
    val brand: String = "",
    val category: GarmentCategory = GarmentCategory.TOPS,
    val subCategory: String = "BUTTON_SHIRT",
    val sizeLabel: String = "M",
    val primaryColorHex: String = "#3A4EFB",
    val colorFamily: String = "BLUE",
    val selectedSeasons: Set<SeasonTag> = setOf(SeasonTag.ALL_YEAR),
    val selectedOccasions: Set<OccasionTag> = setOf(OccasionTag.CASUAL),
    val careProfile: CareProfile = CareProfile(),
    val originalPhoto: Bitmap? = null,
    val segmentedPhoto: Bitmap? = null,
    val useSegmentedPhoto: Boolean = true,
    val productCandidates: List<ProductImageCandidate> = emptyList(),
    val selectedProductCandidateUrl: String? = null,
    val isProcessingPhoto: Boolean = false,
    val isParsingCareLabel: Boolean = false,
    val statusNoticeAr: String? = null,
    val isSaving: Boolean = false,
    val savedSuccessfully: Boolean = false,
)

@HiltViewModel
class SmartAddGarmentViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val sizingRepository: SizingRepository,
    private val wardrobeRepository: WardrobeRepository,
    private val imageProcessor: GarmentImageProcessor,
    private val productSearchService: ProductImageSearchService,
    private val careLabelParser: CareLabelParser,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SmartAddGarmentUiState())
    val uiState: StateFlow<SmartAddGarmentUiState> = _uiState.asStateFlow()

    init {
        loadUserDefaults()
    }

    private fun loadUserDefaults() {
        viewModelScope.launch {
            val session = authRepository.sessionState.first { it !is AuthSessionState.Loading }
            if (session is AuthSessionState.Authenticated) {
                val profile = sizingRepository
                    .observeUserProfile(session.user.uid, session.user.isGuest)
                    .first()
                val measurements = sizingRepository
                    .observeBodyMeasurements(session.user.uid, session.user.isGuest)
                    .first() ?: BodyMeasurements()
                val gender = profile?.gender ?: Gender.MALE
                _uiState.update {
                    it.copy(
                        gender = gender,
                        measurements = measurements,
                        sizeLabel = measurements.standardTopSize,
                        subCategory = if (gender == Gender.FEMALE) "BLOUSE" else "BUTTON_SHIRT",
                    )
                }
            }
        }
    }

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value) }
    fun onBrandChange(value: String) = _uiState.update { it.copy(brand = value) }
    fun onSizeChange(value: String) = _uiState.update { it.copy(sizeLabel = value) }

    fun onSelectCategory(category: GarmentCategory) {
        _uiState.update { state ->
            val defaultSize = when (category) {
                GarmentCategory.BOTTOMS -> state.measurements.standardBottomSize
                GarmentCategory.SHOES -> "EU ${state.measurements.shoeSizeEu.toInt()}"
                GarmentCategory.ACCESSORIES -> "One Size"
                else -> state.measurements.standardTopSize
            }
            val subCat = when (category) {
                GarmentCategory.TOPS -> if (state.gender == Gender.FEMALE) "BLOUSE" else "BUTTON_SHIRT"
                GarmentCategory.BOTTOMS -> "JEANS"
                GarmentCategory.OUTERWEAR -> if (state.gender == Gender.FEMALE) "ABAYA" else "PUFFER"
                GarmentCategory.DRESSES -> "MIDI_DRESS"
                GarmentCategory.SHOES -> "SNEAKERS"
                GarmentCategory.ACCESSORIES -> if (state.gender == Gender.FEMALE) "HANDBAG" else "CAP"
            }
            val (maxWears, lifespan) = careLabelParser.recommendWearLimits(
                category = category,
                subCategory = subCat,
                fabricAr = state.careProfile.fabricComposition,
            )
            state.copy(
                category = category,
                subCategory = subCat,
                sizeLabel = defaultSize,
                careProfile = state.careProfile.copy(
                    maxWearsBeforeWash = maxWears,
                    estimatedMaxLifespanWears = lifespan,
                ),
            )
        }
    }

    fun onSelectColor(hex: String, family: String) {
        _uiState.update { it.copy(primaryColorHex = hex, colorFamily = family) }
    }

    fun onToggleSeason(tag: SeasonTag) {
        _uiState.update { state ->
            val next = state.selectedSeasons.toMutableSet()
            if (tag in next && next.size > 1) next.remove(tag) else next.add(tag)
            state.copy(selectedSeasons = next)
        }
    }

    fun onToggleOccasion(tag: OccasionTag) {
        _uiState.update { state ->
            val next = state.selectedOccasions.toMutableSet()
            if (tag in next && next.size > 1) next.remove(tag) else next.add(tag)
            state.copy(selectedOccasions = next)
        }
    }

    fun onToggleUseSegmentedPhoto(useSegmented: Boolean) {
        _uiState.update {
            it.copy(
                useSegmentedPhoto = useSegmented,
                selectedProductCandidateUrl = null,
            )
        }
    }

    fun onSelectProductCandidate(imageUrl: String?) {
        _uiState.update { it.copy(selectedProductCandidateUrl = imageUrl) }
    }

    fun onGarmentPhotoCaptured(bitmap: Bitmap) {
        val currentGender = _uiState.value.gender
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    originalPhoto = bitmap,
                    isProcessingPhoto = true,
                    selectedProductCandidateUrl = null,
                    statusNoticeAr = null,
                )
            }

            // Run local subject segmentation and visual product matching concurrently
            val segmentJob = async { imageProcessor.removeBackgroundAndEnhance(bitmap) }
            val searchJob = async { productSearchService.analyzeAndSearchProducts(bitmap, currentGender) }

            val processed = segmentJob.await()
            val vision = searchJob.await()

            _uiState.update { state ->
                val resolvedCategory = vision.suggestedCategory?.takeIf {
                    it in GarmentCategory.closetTabsFor(state.gender)
                } ?: state.category
                val resolvedSub = vision.suggestedSubCategory ?: state.subCategory
                val resolvedFabric = vision.suggestedFabricAr ?: state.careProfile.fabricComposition
                val (maxWears, lifespan) = careLabelParser.recommendWearLimits(
                    resolvedCategory,
                    resolvedSub,
                    resolvedFabric,
                )

                val notice = when {
                    vision.productCandidates.isNotEmpty() ->
                        "تمت مطابقة صور منتج نظيفة وعزل خلفية صورتك تلقائياً"
                    processed.segmentedSuccess ->
                        "تم عزل القطعة وتنظيف الخلفية واستخلاص اللون تلقائياً"
                    else ->
                        "تم تجهيز صورة القطعة وتحسين الإضاءة واستخلاص اللون"
                }

                state.copy(
                    segmentedPhoto = processed.bitmap,
                    useSegmentedPhoto = true,
                    primaryColorHex = processed.dominantColorHex,
                    colorFamily = processed.colorFamily,
                    name = state.name.ifBlank { vision.suggestedNameAr.orEmpty() },
                    brand = state.brand.ifBlank { vision.suggestedBrand.orEmpty() },
                    category = resolvedCategory,
                    subCategory = resolvedSub,
                    selectedSeasons = vision.seasonTags.takeIf { it.isNotEmpty() }?.toSet() ?: state.selectedSeasons,
                    selectedOccasions = vision.occasionTags.takeIf { it.isNotEmpty() }?.toSet() ?: state.selectedOccasions,
                    careProfile = state.careProfile.copy(
                        fabricComposition = resolvedFabric,
                        maxWearsBeforeWash = maxWears,
                        estimatedMaxLifespanWears = lifespan,
                    ),
                    productCandidates = vision.productCandidates,
                    isProcessingPhoto = false,
                    statusNoticeAr = notice,
                )
            }
        }
    }

    fun onCareLabelPhotoCaptured(bitmap: Bitmap) {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isParsingCareLabel = true, statusNoticeAr = null) }
            val result = careLabelParser.parseCareLabel(
                bitmap = bitmap,
                category = state.category,
                subCategory = state.subCategory,
            )
            _uiState.update {
                it.copy(
                    careProfile = result.careProfile,
                    isParsingCareLabel = false,
                    statusNoticeAr = result.summaryMessageAr,
                )
            }
        }
    }

    fun onUpdateCareProfile(transform: (CareProfile) -> CareProfile) {
        _uiState.update { it.copy(careProfile = transform(it.careProfile)) }
    }

    fun onDismissNotice() {
        _uiState.update { it.copy(statusNoticeAr = null) }
    }

    fun onSaveGarment() {
        val state = _uiState.value
        if (state.isSaving) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, statusNoticeAr = null) }
            val session = authRepository.sessionState.first { it !is AuthSessionState.Loading }
            if (session !is AuthSessionState.Authenticated) {
                _uiState.update {
                    it.copy(isSaving = false, statusNoticeAr = "تعذر الحفظ، يرجى تسجيل الدخول مجدداً")
                }
                return@launch
            }

            val garmentId = "garment_${UUID.randomUUID().toString().take(8)}"
            val chosenImageUrl: String?
            val chosenSource: String

            if (!state.selectedProductCandidateUrl.isNullOrBlank()) {
                chosenImageUrl = state.selectedProductCandidateUrl
                chosenSource = "GOOGLE_PRODUCT_MATCH"
            } else {
                val bitmapToSave = if (state.useSegmentedPhoto) {
                    state.segmentedPhoto ?: state.originalPhoto
                } else {
                    state.originalPhoto
                }
                if (bitmapToSave != null) {
                    chosenImageUrl = imageProcessor.persistGarmentImage(
                        bitmap = bitmapToSave,
                        uid = session.user.uid,
                        garmentId = garmentId,
                        isGuest = session.user.isGuest,
                    )
                    chosenSource = "MLKIT_ENHANCED_CAPTURE"
                } else {
                    chosenImageUrl = null
                    chosenSource = "MANUAL_ENTRY"
                }
            }

            val cleanName = state.name.trim().ifBlank { state.category.labelFor(state.gender) }
            val garment = Garment(
                id = garmentId,
                name = cleanName,
                genderCategory = state.gender.name,
                category = state.category,
                subCategory = state.subCategory,
                brand = state.brand.trim(),
                sizeLabel = state.sizeLabel.trim().ifBlank { state.measurements.standardTopSize },
                primaryColorHex = state.primaryColorHex,
                colorFamily = state.colorFamily,
                seasonTags = state.selectedSeasons.toList(),
                occasionTags = state.selectedOccasions.toList(),
                imageUrl = chosenImageUrl,
                imageSource = chosenSource,
                careProfile = state.careProfile,
            )

            wardrobeRepository.saveGarment(session.user.uid, garment, session.user.isGuest).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSaving = false, savedSuccessfully = true) }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(isSaving = false, statusNoticeAr = "حدث خطأ أثناء حفظ القطعة، حاول مجدداً")
                    }
                },
            )
        }
    }
}
