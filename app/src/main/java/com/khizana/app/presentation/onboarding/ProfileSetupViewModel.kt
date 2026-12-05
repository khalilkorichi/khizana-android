package com.khizana.app.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khizana.app.domain.model.AvatarConfig
import com.khizana.app.domain.model.BodyBuild
import com.khizana.app.domain.model.BodyMeasurements
import com.khizana.app.domain.model.FitPreference
import com.khizana.app.domain.model.Gender
import com.khizana.app.domain.model.UserProfile
import com.khizana.app.domain.repository.AuthRepository
import com.khizana.app.domain.repository.AuthSessionState
import com.khizana.app.domain.repository.SizingRepository
import com.khizana.app.domain.usecase.EstimateBodyMeasurementsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileSetupUiState(
    val currentStep: Int = 0,
    val displayName: String = "",
    val gender: Gender = Gender.MALE,
    val preferredFit: FitPreference = FitPreference.REGULAR,
    val heightCmText: String = "165",
    val weightKgText: String = "62",
    val shoulderCmText: String = "44.5",
    val chestCmText: String = "94.0",
    val waistCmText: String = "78.0",
    val hipsCmText: String = "92.0",
    val sleeveCmText: String = "61.0",
    val inseamCmText: String = "76.0",
    val footCmText: String = "26.0",
    val estimatedMeasurements: BodyMeasurements = BodyMeasurements(),
    val avatarConfig: AvatarConfig = AvatarConfig(),
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val completedSuccessfully: Boolean = false,
)

@HiltViewModel
class ProfileSetupViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val sizingRepository: SizingRepository,
    private val estimateBodyMeasurements: EstimateBodyMeasurementsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileSetupUiState())
    val uiState: StateFlow<ProfileSetupUiState> = _uiState.asStateFlow()

    init {
        prefillFromSession()
    }

    private fun prefillFromSession() {
        viewModelScope.launch {
            val session = authRepository.sessionState.first { it !is AuthSessionState.Loading }
            if (session is AuthSessionState.Authenticated) {
                val existingProfile = sizingRepository
                    .observeUserProfile(session.user.uid, session.user.isGuest)
                    .first()
                val existingMeasurements = sizingRepository
                    .observeBodyMeasurements(session.user.uid, session.user.isGuest)
                    .first()

                if (existingProfile != null && existingMeasurements != null) {
                    _uiState.update {
                        it.copy(
                            displayName = existingProfile.displayName.ifBlank { session.user.displayName },
                            gender = existingProfile.gender,
                            preferredFit = existingProfile.preferredFit,
                            heightCmText = formatNumber(existingProfile.heightCm),
                            weightKgText = formatNumber(existingProfile.weightKg),
                            shoulderCmText = formatNumber(existingMeasurements.shoulderWidthCm),
                            chestCmText = formatNumber(existingMeasurements.chestCm),
                            waistCmText = formatNumber(existingMeasurements.waistCm),
                            hipsCmText = formatNumber(existingMeasurements.hipsCm),
                            sleeveCmText = formatNumber(existingMeasurements.sleeveLengthCm),
                            inseamCmText = formatNumber(existingMeasurements.inseamCm),
                            footCmText = formatNumber(existingMeasurements.footLengthCm),
                            estimatedMeasurements = existingMeasurements,
                            avatarConfig = existingProfile.avatarConfig,
                        )
                    }
                } else {
                    val baseline = estimateBodyMeasurements(
                        gender = Gender.MALE,
                        heightCm = 165f,
                        weightKg = 62f,
                        preferredFit = FitPreference.REGULAR,
                    )
                    _uiState.update {
                        it.copy(
                            displayName = session.user.displayName,
                            estimatedMeasurements = baseline.measurements,
                            avatarConfig = baseline.initialAvatarConfig,
                            shoulderCmText = formatNumber(baseline.measurements.shoulderWidthCm),
                            chestCmText = formatNumber(baseline.measurements.chestCm),
                            waistCmText = formatNumber(baseline.measurements.waistCm),
                            hipsCmText = formatNumber(baseline.measurements.hipsCm),
                            sleeveCmText = formatNumber(baseline.measurements.sleeveLengthCm),
                            inseamCmText = formatNumber(baseline.measurements.inseamCm),
                            footCmText = formatNumber(baseline.measurements.footLengthCm),
                        )
                    }
                }
            }
        }
    }

    fun onDisplayNameChange(value: String) {
        _uiState.update { it.copy(displayName = value, errorMessage = null) }
    }

    fun onGenderSelect(gender: Gender) {
        _uiState.update { current ->
            val h = current.heightCmText.toFloatOrNull() ?: 165f
            val w = current.weightKgText.toFloatOrNull() ?: 62f
            val baseline = estimateBodyMeasurements(gender, h, w, current.preferredFit)
            val updatedAvatar = current.avatarConfig.copy(
                hairStyleId = if (gender == Gender.MALE) "hair_short_01" else "hair_long_wavy_01",
                facialHairId = if (gender == Gender.MALE) "beard_trimmed_01" else "none",
                bodyBuild = baseline.recommendedBodyBuild,
            )
            current.copy(
                gender = gender,
                estimatedMeasurements = baseline.measurements,
                avatarConfig = updatedAvatar,
                shoulderCmText = formatNumber(baseline.measurements.shoulderWidthCm),
                chestCmText = formatNumber(baseline.measurements.chestCm),
                waistCmText = formatNumber(baseline.measurements.waistCm),
                hipsCmText = formatNumber(baseline.measurements.hipsCm),
                sleeveCmText = formatNumber(baseline.measurements.sleeveLengthCm),
                inseamCmText = formatNumber(baseline.measurements.inseamCm),
                footCmText = formatNumber(baseline.measurements.footLengthCm),
                errorMessage = null,
            )
        }
    }

    fun onFitSelect(fit: FitPreference) {
        _uiState.update { current ->
            val h = current.heightCmText.toFloatOrNull() ?: 165f
            val w = current.weightKgText.toFloatOrNull() ?: 62f
            val baseline = estimateBodyMeasurements(current.gender, h, w, fit)
            current.copy(
                preferredFit = fit,
                estimatedMeasurements = baseline.measurements,
                errorMessage = null,
            )
        }
    }

    fun onHeightChange(value: String) {
        val cleaned = sanitizeDecimalInput(value)
        _uiState.update { current ->
            val next = current.copy(heightCmText = cleaned, errorMessage = null)
            recalculateIfValid(next)
        }
    }

    fun onWeightChange(value: String) {
        val cleaned = sanitizeDecimalInput(value)
        _uiState.update { current ->
            val next = current.copy(weightKgText = cleaned, errorMessage = null)
            recalculateIfValid(next)
        }
    }

    fun onRecalculateEstimate() {
        _uiState.update { current -> recalculateIfValid(current, forceReset = true) }
    }

    fun onMeasurementFieldChange(field: MeasurementField, value: String) {
        val cleaned = sanitizeDecimalInput(value)
        _uiState.update { current ->
            when (field) {
                MeasurementField.SHOULDER -> current.copy(shoulderCmText = cleaned)
                MeasurementField.CHEST -> current.copy(chestCmText = cleaned)
                MeasurementField.WAIST -> current.copy(waistCmText = cleaned)
                MeasurementField.HIPS -> current.copy(hipsCmText = cleaned)
                MeasurementField.SLEEVE -> current.copy(sleeveCmText = cleaned)
                MeasurementField.INSEAM -> current.copy(inseamCmText = cleaned)
                MeasurementField.FOOT -> current.copy(footCmText = cleaned)
            }
        }
    }

    fun onSkinToneSelect(hex: String) {
        _uiState.update { it.copy(avatarConfig = it.avatarConfig.copy(skinToneHex = hex)) }
    }

    fun onHairStyleSelect(styleId: String) {
        _uiState.update { it.copy(avatarConfig = it.avatarConfig.copy(hairStyleId = styleId)) }
    }

    fun onHairColorSelect(hex: String) {
        _uiState.update { it.copy(avatarConfig = it.avatarConfig.copy(hairColorHex = hex)) }
    }

    fun onFacialHairSelect(facialHairId: String) {
        _uiState.update { it.copy(avatarConfig = it.avatarConfig.copy(facialHairId = facialHairId)) }
    }

    fun onGlassesSelect(glassesId: String) {
        _uiState.update { it.copy(avatarConfig = it.avatarConfig.copy(glassesId = glassesId)) }
    }

    fun onBodyBuildSelect(build: BodyBuild) {
        _uiState.update { it.copy(avatarConfig = it.avatarConfig.copy(bodyBuild = build)) }
    }

    fun onNextStep() {
        val state = _uiState.value
        if (state.currentStep == 0 && state.displayName.isBlank()) {
            _uiState.update { it.copy(errorMessage = "الرجاء إدخال اسمك للمتابعة") }
            return
        }
        if (state.currentStep == 1) {
            val h = state.heightCmText.toFloatOrNull()
            val w = state.weightKgText.toFloatOrNull()
            if (h == null || h !in 120f..230f || w == null || w !in 30f..200f) {
                _uiState.update { it.copy(errorMessage = "أدخل طولاً بين 120-230 سم ووزناً بين 30-200 كغ") }
                return
            }
        }
        if (state.currentStep < TOTAL_STEPS - 1) {
            _uiState.update { it.copy(currentStep = it.currentStep + 1, errorMessage = null) }
        }
    }

    fun onPreviousStep() {
        _uiState.update {
            if (it.currentStep > 0) it.copy(currentStep = it.currentStep - 1, errorMessage = null) else it
        }
    }

    fun onCompleteOnboarding() {
        val state = _uiState.value
        if (state.isSaving) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val session = authRepository.sessionState.first { it !is AuthSessionState.Loading }
            if (session !is AuthSessionState.Authenticated) {
                _uiState.update { it.copy(isSaving = false, errorMessage = "انتهت جلسة الدخول") }
                return@launch
            }

            val height = state.heightCmText.toFloatOrNull()?.coerceIn(120f, 230f) ?: 165f
            val weight = state.weightKgText.toFloatOrNull()?.coerceIn(30f, 200f) ?: 62f
            val base = state.estimatedMeasurements

            val finalMeasurements = base.copy(
                shoulderWidthCm = state.shoulderCmText.toFloatOrNull() ?: base.shoulderWidthCm,
                chestCm = state.chestCmText.toFloatOrNull() ?: base.chestCm,
                waistCm = state.waistCmText.toFloatOrNull() ?: base.waistCm,
                hipsCm = state.hipsCmText.toFloatOrNull() ?: base.hipsCm,
                sleeveLengthCm = state.sleeveCmText.toFloatOrNull() ?: base.sleeveLengthCm,
                inseamCm = state.inseamCmText.toFloatOrNull() ?: base.inseamCm,
                footLengthCm = state.footCmText.toFloatOrNull() ?: base.footLengthCm,
            )

            val profile = UserProfile(
                uid = session.user.uid,
                displayName = state.displayName.trim().ifBlank { session.user.displayName },
                email = session.user.email,
                photoUrl = session.user.photoUrl,
                gender = state.gender,
                heightCm = height,
                weightKg = weight,
                preferredFit = state.preferredFit,
                avatarConfig = state.avatarConfig,
                onboardingCompleted = true,
            )

            sizingRepository.saveOnboardingProfile(
                profile = profile,
                measurements = finalMeasurements,
                isGuest = session.user.isGuest,
            ).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSaving = false, completedSuccessfully = true) }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = err.localizedMessage ?: "تعذر حفظ الملف الشخصي",
                        )
                    }
                },
            )
        }
    }

    private fun recalculateIfValid(
        state: ProfileSetupUiState,
        forceReset: Boolean = false,
    ): ProfileSetupUiState {
        val h = state.heightCmText.toFloatOrNull() ?: return state
        val w = state.weightKgText.toFloatOrNull() ?: return state
        if (!forceReset && (h !in 130f..225f || w !in 35f..190f)) return state

        val baseline = estimateBodyMeasurements(state.gender, h, w, state.preferredFit)
        return state.copy(
            estimatedMeasurements = baseline.measurements,
            avatarConfig = state.avatarConfig.copy(bodyBuild = baseline.recommendedBodyBuild),
            shoulderCmText = formatNumber(baseline.measurements.shoulderWidthCm),
            chestCmText = formatNumber(baseline.measurements.chestCm),
            waistCmText = formatNumber(baseline.measurements.waistCm),
            hipsCmText = formatNumber(baseline.measurements.hipsCm),
            sleeveCmText = formatNumber(baseline.measurements.sleeveLengthCm),
            inseamCmText = formatNumber(baseline.measurements.inseamCm),
            footCmText = formatNumber(baseline.measurements.footLengthCm),
        )
    }

    private fun sanitizeDecimalInput(input: String): String {
        val filtered = input.filter { it.isDigit() || it == '.' }
        val dotIndex = filtered.indexOf('.')
        return if (dotIndex == -1) {
            filtered.take(5)
        } else {
            val integerPart = filtered.substring(0, dotIndex).take(3)
            val fractionPart = filtered.substring(dotIndex + 1).replace(".", "").take(1)
            "$integerPart.$fractionPart"
        }
    }

    private fun formatNumber(value: Float): String =
        if (value % 1f == 0f) value.toInt().toString() else "%.1f".format(java.util.Locale.US, value)

    companion object {
        const val TOTAL_STEPS = 3
    }
}

enum class MeasurementField {
    SHOULDER,
    CHEST,
    WAIST,
    HIPS,
    SLEEVE,
    INSEAM,
    FOOT,
}
