package com.khizana.app.presentation.size_matcher

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khizana.app.data.ai.SizeChartScannerService
import com.khizana.app.domain.model.BodyMeasurements
import com.khizana.app.domain.model.FitPreference
import com.khizana.app.domain.model.Gender
import com.khizana.app.domain.repository.AuthRepository
import com.khizana.app.domain.repository.AuthSessionState
import com.khizana.app.domain.repository.SizingRepository
import com.khizana.app.domain.usecase.CompareGarmentSizeUseCase
import com.khizana.app.domain.usecase.GarmentInputMeasurements
import com.khizana.app.domain.usecase.GarmentSizeMatchReport
import com.khizana.app.domain.usecase.MatcherGarmentType
import com.khizana.app.domain.usecase.MeasurementUnit
import com.khizana.app.domain.usecase.SizeChartComparisonReport
import com.khizana.app.domain.usecase.SizeChartRow
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.roundToInt

enum class SizeMatcherMode(val labelAr: String) {
    MANUAL("إدخال الأرقام"),
    CAMERA_CHART("مسح الجدول بالكاميرا"),
}

data class QuickSizeMatcherUiState(
    val gender: Gender = Gender.MALE,
    val body: BodyMeasurements = BodyMeasurements(),
    val mode: SizeMatcherMode = SizeMatcherMode.MANUAL,
    val garmentType: MatcherGarmentType = MatcherGarmentType.TOPS,
    val unit: MeasurementUnit = MeasurementUnit.CM,
    val fitPreference: FitPreference = FitPreference.REGULAR,
    val chestInput: String = "",
    val shoulderInput: String = "",
    val sleeveInput: String = "",
    val topLengthInput: String = "",
    val waistInput: String = "",
    val hipsInput: String = "",
    val inseamInput: String = "",
    val outseamInput: String = "",
    val footLengthInput: String = "",
    val shoeEuInput: String = "",
    val manualReport: GarmentSizeMatchReport? = null,
    val isScanningChart: Boolean = false,
    val chartReport: SizeChartComparisonReport? = null,
    val scannerNoticeAr: String? = null,
) {
    val visibleGarmentTypes: List<MatcherGarmentType>
        get() = if (gender == Gender.FEMALE) {
            MatcherGarmentType.entries
        } else {
            MatcherGarmentType.entries.filterNot { it == MatcherGarmentType.DRESSES }
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class QuickSizeMatcherViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val sizingRepository: SizingRepository,
    private val compareUseCase: CompareGarmentSizeUseCase,
    private val scannerService: SizeChartScannerService,
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuickSizeMatcherUiState())
    val uiState: StateFlow<QuickSizeMatcherUiState> = _uiState.asStateFlow()

    private var lastScannedRows: List<SizeChartRow> = emptyList()

    init {
        observeUserMeasurements()
    }

    private fun observeUserMeasurements() {
        viewModelScope.launch {
            authRepository.sessionState
                .flatMapLatest { session ->
                    if (session !is AuthSessionState.Authenticated) {
                        flowOf(null)
                    } else {
                        combine(
                            sizingRepository.observeUserProfile(session.user.uid, session.user.isGuest),
                            sizingRepository.observeBodyMeasurements(session.user.uid, session.user.isGuest),
                        ) { profile, measurements ->
                            profile to (measurements ?: BodyMeasurements())
                        }
                    }
                }
                .collect { pair ->
                    if (pair == null) return@collect
                    val (profile, measurements) = pair
                    _uiState.update { current ->
                        val nextGender = profile?.gender ?: current.gender
                        val nextType = if (nextGender == Gender.MALE && current.garmentType == MatcherGarmentType.DRESSES) {
                            MatcherGarmentType.TOPS
                        } else {
                            current.garmentType
                        }
                        val prefilledChest = current.chestInput.ifBlank {
                            (measurements.chestCm + 9f).roundToInt().toString()
                        }
                        val prefilledLength = current.topLengthInput.ifBlank {
                            (measurements.torsoLengthCm + 2f).roundToInt().toString()
                        }
                        val next = current.copy(
                            gender = nextGender,
                            body = measurements,
                            garmentType = nextType,
                            fitPreference = profile?.preferredFit ?: current.fitPreference,
                            chestInput = prefilledChest,
                            topLengthInput = prefilledLength,
                        )
                        recomputeManualReport(next)
                    }
                }
        }
    }

    fun onSelectMode(mode: SizeMatcherMode) {
        _uiState.update { it.copy(mode = mode, scannerNoticeAr = null) }
    }

    fun onSelectGarmentType(type: MatcherGarmentType) {
        _uiState.update { current ->
            val next = current.copy(
                garmentType = type,
                waistInput = if (type == MatcherGarmentType.BOTTOMS && current.waistInput.isBlank()) {
                    (current.body.waistCm + 3f).roundToInt().toString()
                } else {
                    current.waistInput
                },
                outseamInput = if (type == MatcherGarmentType.BOTTOMS && current.outseamInput.isBlank()) {
                    current.body.outseamCm.roundToInt().toString()
                } else {
                    current.outseamInput
                },
                shoeEuInput = if (type == MatcherGarmentType.SHOES && current.shoeEuInput.isBlank()) {
                    current.body.shoeSizeEu.roundToInt().toString()
                } else {
                    current.shoeEuInput
                },
            )
            recomputeManualReport(next)
        }
    }

    fun onSelectUnit(unit: MeasurementUnit) {
        _uiState.update { current ->
            recomputeManualReport(current.copy(unit = unit))
        }
    }

    fun onSelectFitPreference(fit: FitPreference) {
        _uiState.update { current ->
            val updated = recomputeManualReport(current.copy(fitPreference = fit))
            val existingChart = updated.chartReport
            if (existingChart != null && lastScannedRows.isNotEmpty()) {
                updated.copy(
                    chartReport = compareUseCase.compareChart(
                        body = updated.body,
                        garmentType = updated.garmentType,
                        rows = lastScannedRows,
                        fitPreference = fit,
                        convertedFromInches = existingChart.convertedFromInches,
                        noticeAr = existingChart.noticeAr,
                    ),
                )
            } else {
                updated
            }
        }
    }

    fun onUpdateField(fieldKey: String, value: String) {
        val clean = value.filter { it.isDigit() || it == '.' }.take(5)
        _uiState.update { current ->
            val updated = when (fieldKey) {
                "chest" -> current.copy(chestInput = clean)
                "shoulder" -> current.copy(shoulderInput = clean)
                "sleeve" -> current.copy(sleeveInput = clean)
                "topLength" -> current.copy(topLengthInput = clean)
                "waist" -> current.copy(waistInput = clean)
                "hips" -> current.copy(hipsInput = clean)
                "inseam" -> current.copy(inseamInput = clean)
                "outseam" -> current.copy(outseamInput = clean)
                "footLength" -> current.copy(footLengthInput = clean)
                "shoeEu" -> current.copy(shoeEuInput = clean)
                else -> current
            }
            recomputeManualReport(updated)
        }
    }

    fun onStepField(fieldKey: String, delta: Float) {
        val state = _uiState.value
        val currentRaw = when (fieldKey) {
            "chest" -> state.chestInput.toFloatOrNull() ?: (state.body.chestCm + 8f)
            "shoulder" -> state.shoulderInput.toFloatOrNull() ?: (state.body.shoulderWidthCm + 2f)
            "sleeve" -> state.sleeveInput.toFloatOrNull() ?: state.body.sleeveLengthCm
            "topLength" -> state.topLengthInput.toFloatOrNull() ?: state.body.torsoLengthCm
            "waist" -> state.waistInput.toFloatOrNull() ?: (state.body.waistCm + 3f)
            "hips" -> state.hipsInput.toFloatOrNull() ?: (state.body.hipsCm + 6f)
            "inseam" -> state.inseamInput.toFloatOrNull() ?: state.body.inseamCm
            "outseam" -> state.outseamInput.toFloatOrNull() ?: state.body.outseamCm
            "footLength" -> state.footLengthInput.toFloatOrNull() ?: (state.body.footLengthCm + 0.8f)
            "shoeEu" -> state.shoeEuInput.toFloatOrNull() ?: state.body.shoeSizeEu
            else -> 0f
        }
        val nextVal = (currentRaw + delta).coerceIn(10f, 180f)
        val formatted = if (nextVal % 1f == 0f) nextVal.roundToInt().toString() else String.format("%.1f", nextVal)
        onUpdateField(fieldKey, formatted)
    }

    fun onClearInputs() {
        _uiState.update { current ->
            recomputeManualReport(
                current.copy(
                    chestInput = "",
                    shoulderInput = "",
                    sleeveInput = "",
                    topLengthInput = "",
                    waistInput = "",
                    hipsInput = "",
                    inseamInput = "",
                    outseamInput = "",
                    footLengthInput = "",
                    shoeEuInput = "",
                ),
            )
        }
    }

    fun onScanChartImage(bitmap: Bitmap) {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isScanningChart = true, scannerNoticeAr = null) }
            val parsed = scannerService.scanSizeChart(bitmap, state.garmentType)
            if (parsed.rows.isEmpty()) {
                _uiState.update {
                    it.copy(
                        isScanningChart = false,
                        scannerNoticeAr = parsed.noticeAr,
                    )
                }
            } else {
                lastScannedRows = parsed.rows
                val report = compareUseCase.compareChart(
                    body = state.body,
                    garmentType = state.garmentType,
                    rows = parsed.rows,
                    fitPreference = state.fitPreference,
                    convertedFromInches = parsed.convertedFromInches,
                    noticeAr = parsed.noticeAr,
                )
                _uiState.update {
                    it.copy(
                        isScanningChart = false,
                        chartReport = report,
                        scannerNoticeAr = parsed.noticeAr,
                    )
                }
            }
        }
    }

    fun onLoadSampleStoreChart() {
        val state = _uiState.value
        val sampleRows = when (state.garmentType) {
            MatcherGarmentType.BOTTOMS -> listOf(
                SizeChartRow("S (28)", GarmentInputMeasurements(waistCm = 74f, hipsCm = 92f, outseamCm = 97f)),
                SizeChartRow("M (30)", GarmentInputMeasurements(waistCm = 80f, hipsCm = 98f, outseamCm = 99f)),
                SizeChartRow("L (32)", GarmentInputMeasurements(waistCm = 86f, hipsCm = 104f, outseamCm = 101f)),
                SizeChartRow("XL (34)", GarmentInputMeasurements(waistCm = 92f, hipsCm = 110f, outseamCm = 103f)),
            )
            MatcherGarmentType.SHOES -> listOf(
                SizeChartRow("EU 40", GarmentInputMeasurements(footLengthCm = 25.3f)),
                SizeChartRow("EU 41", GarmentInputMeasurements(footLengthCm = 26.2f)),
                SizeChartRow("EU 42", GarmentInputMeasurements(footLengthCm = 26.8f)),
                SizeChartRow("EU 43", GarmentInputMeasurements(footLengthCm = 27.5f)),
            )
            else -> listOf(
                SizeChartRow("S", GarmentInputMeasurements(chestCm = 96f, shoulderCm = 43f, topLengthCm = 67f)),
                SizeChartRow("M", GarmentInputMeasurements(chestCm = 103f, shoulderCm = 46f, topLengthCm = 70f)),
                SizeChartRow("L", GarmentInputMeasurements(chestCm = 110f, shoulderCm = 48.5f, topLengthCm = 73f)),
                SizeChartRow("XL", GarmentInputMeasurements(chestCm = 118f, shoulderCm = 51f, topLengthCm = 76f)),
            )
        }
        lastScannedRows = sampleRows
        val report = compareUseCase.compareChart(
            body = state.body,
            garmentType = state.garmentType,
            rows = sampleRows,
            fitPreference = state.fitPreference,
            convertedFromInches = false,
            noticeAr = "جدول مقاسات متجر نموذجي للمقارنة الفورية بقياساتك",
        )
        _uiState.update { it.copy(chartReport = report, scannerNoticeAr = report.noticeAr) }
    }

    private fun recomputeManualReport(state: QuickSizeMatcherUiState): QuickSizeMatcherUiState {
        fun parseConverted(raw: String): Float? = raw.toFloatOrNull()?.takeIf { it > 0f }?.let {
            compareUseCase.toCm(it, state.unit)
        }
        val input = GarmentInputMeasurements(
            chestCm = parseConverted(state.chestInput),
            shoulderCm = parseConverted(state.shoulderInput),
            sleeveCm = parseConverted(state.sleeveInput),
            topLengthCm = parseConverted(state.topLengthInput),
            waistCm = parseConverted(state.waistInput),
            hipsCm = parseConverted(state.hipsInput),
            inseamCm = parseConverted(state.inseamInput),
            outseamCm = parseConverted(state.outseamInput),
            footLengthCm = parseConverted(state.footLengthInput),
            shoeEu = state.shoeEuInput.toFloatOrNull()?.takeIf { it > 20f },
        )
        val report = compareUseCase.compare(
            body = state.body,
            garmentType = state.garmentType,
            input = input,
            fitPreference = state.fitPreference,
        )
        return state.copy(manualReport = report)
    }
}
