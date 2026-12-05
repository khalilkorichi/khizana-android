package com.khizana.app.presentation.stylist

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khizana.app.data.weather.WeatherApiService
import com.khizana.app.data.weather.WeatherSnapshot
import com.khizana.app.data.worker.LaundryAutomationWorker
import com.khizana.app.domain.model.Garment
import com.khizana.app.domain.model.OccasionTag
import com.khizana.app.domain.model.Outfit
import com.khizana.app.domain.model.UserProfile
import com.khizana.app.domain.model.WashStatus
import com.khizana.app.domain.repository.AuthRepository
import com.khizana.app.domain.repository.AuthSessionState
import com.khizana.app.domain.repository.SizingRepository
import com.khizana.app.domain.repository.WardrobeRepository
import com.khizana.app.domain.usecase.DailyOutfitRecommendation
import com.khizana.app.domain.usecase.GarmentCareEngine
import com.khizana.app.domain.usecase.GenerateDailyOutfitUseCase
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

data class DailyStylistUiState(
    val profile: UserProfile = UserProfile(),
    val garments: List<Garment> = emptyList(),
    val cityQuery: String = "الرياض",
    val selectedOccasion: OccasionTag = OccasionTag.CASUAL,
    val isLoadingWeather: Boolean = true,
    val weather: WeatherSnapshot? = null,
    val recommendations: List<DailyOutfitRecommendation> = emptyList(),
    val selectedOptionIndex: Int = 0,
    val excludedCount: Int = 0,
    val isApplyingAction: Boolean = false,
    val feedbackAr: String? = null,
) {
    val activeRecommendation: DailyOutfitRecommendation?
        get() = recommendations.getOrNull(selectedOptionIndex) ?: recommendations.firstOrNull()

    val activeLayerNodes: Set<String>
        get() = activeRecommendation?.garments
            ?.mapNotNull { it.avatarOverlayAssetId.takeIf(String::isNotBlank) }
            ?.toSet()
            .orEmpty()

    val activeMaterialColorOverrides: Map<String, String>
        get() = activeRecommendation?.garments
            ?.associate { it.category.materialSlotName to it.primaryColorHex }
            .orEmpty()
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DailyStylistViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val authRepository: AuthRepository,
    private val sizingRepository: SizingRepository,
    private val wardrobeRepository: WardrobeRepository,
    private val weatherApiService: WeatherApiService,
    private val generateDailyOutfitUseCase: GenerateDailyOutfitUseCase,
    private val careEngine: GarmentCareEngine,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DailyStylistUiState())
    val uiState: StateFlow<DailyStylistUiState> = _uiState.asStateFlow()

    init {
        observeClosetAndProfile()
        refreshWeather("الرياض")
    }

    private fun observeClosetAndProfile() {
        viewModelScope.launch {
            authRepository.sessionState
                .flatMapLatest { session ->
                    if (session !is AuthSessionState.Authenticated) {
                        flowOf(null)
                    } else {
                        combine(
                            sizingRepository.observeUserProfile(session.user.uid, session.user.isGuest),
                            wardrobeRepository.observeWardrobe(session.user.uid, session.user.isGuest),
                        ) { profile, garments ->
                            (profile ?: UserProfile()) to garments
                        }
                    }
                }
                .collect { pair ->
                    if (pair == null) return@collect
                    val (profile, garments) = pair
                    _uiState.update { current ->
                        recomputeRecommendations(current.copy(profile = profile, garments = garments))
                    }
                }
        }
    }

    fun onCityQueryChange(value: String) {
        _uiState.update { it.copy(cityQuery = value) }
    }

    fun refreshWeather(city: String = _uiState.value.cityQuery) {
        val targetCity = city.trim().ifBlank { "الرياض" }
        viewModelScope.launch {
            _uiState.update { it.copy(cityQuery = targetCity, isLoadingWeather = true, feedbackAr = null) }
            val snapshot = weatherApiService.fetchWeatherForCity(targetCity, forecastDays = 3)
            _uiState.update { current ->
                recomputeRecommendations(
                    current.copy(
                        isLoadingWeather = false,
                        weather = snapshot,
                        selectedOptionIndex = 0,
                    ),
                )
            }
        }
    }

    fun onSelectOccasion(occasion: OccasionTag) {
        _uiState.update { current ->
            recomputeRecommendations(
                current.copy(
                    selectedOccasion = occasion,
                    selectedOptionIndex = 0,
                    feedbackAr = null,
                ),
            )
        }
    }

    fun onSelectOption(index: Int) {
        _uiState.update { it.copy(selectedOptionIndex = index.coerceIn(0, (it.recommendations.size - 1).coerceAtLeast(0))) }
    }

    fun onWearSelectedOutfitToday() {
        val rec = _uiState.value.activeRecommendation ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isApplyingAction = true) }
            val session = authRepository.sessionState.first { it !is AuthSessionState.Loading }
            if (session !is AuthSessionState.Authenticated) {
                _uiState.update { it.copy(isApplyingAction = false) }
                return@launch
            }
            val updated = rec.garments.map { careEngine.recordWear(it) }
            val needsWashNow = updated.count { it.lifecycleState.washStatus == WashStatus.NEEDS_WASH }
            wardrobeRepository.updateGarmentsBatch(session.user.uid, updated, session.user.isGuest).fold(
                onSuccess = {
                    runCatching { LaundryAutomationWorker.triggerImmediateCheck(appContext) }
                    val msg = if (needsWashNow > 0) {
                        "تم اعتماد إطلالة اليوم (${updated.size} قطع) • $needsWashNow منها تحتاج غسيل لاحقاً"
                    } else {
                        "تم اعتماد «${rec.titleAr}» وتسجيل لبسة اليوم في خزانتك"
                    }
                    _uiState.update { it.copy(isApplyingAction = false, feedbackAr = msg) }
                },
                onFailure = {
                    _uiState.update { it.copy(isApplyingAction = false, feedbackAr = "تعذر تسجيل الإطلالة، حاول مجدداً") }
                },
            )
        }
    }

    fun onSaveSelectedOutfit() {
        val state = _uiState.value
        val rec = state.activeRecommendation ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isApplyingAction = true) }
            val session = authRepository.sessionState.first { it !is AuthSessionState.Loading }
            if (session !is AuthSessionState.Authenticated) {
                _uiState.update { it.copy(isApplyingAction = false) }
                return@launch
            }
            val outfitName = "تنسيق ${state.selectedOccasion.labelAr} (${state.weather?.cityNameAr ?: state.cityQuery})"
            val outfit = Outfit(
                name = outfitName,
                garmentIds = rec.garments.map { it.id },
                occasion = state.selectedOccasion,
            )
            wardrobeRepository.saveOutfit(session.user.uid, outfit, session.user.isGuest).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isApplyingAction = false,
                            feedbackAr = "تم حفظ «$outfitName» في تبويبة إطلالاتك",
                        )
                    }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            isApplyingAction = false,
                            feedbackAr = "تعذر حفظ الإطلالة، حاول مجدداً",
                        )
                    }
                },
            )
        }
    }

    fun onDismissFeedback() {
        _uiState.update { it.copy(feedbackAr = null) }
    }

    private fun recomputeRecommendations(state: DailyStylistUiState): DailyStylistUiState {
        val weather = state.weather ?: return state
        val result = generateDailyOutfitUseCase.generate(
            allGarments = state.garments,
            weather = weather,
            occasion = state.selectedOccasion,
            gender = state.profile.gender,
        )
        return state.copy(
            recommendations = result.recommendations,
            excludedCount = result.excludedCount,
            selectedOptionIndex = state.selectedOptionIndex.coerceIn(
                0,
                (result.recommendations.size - 1).coerceAtLeast(0),
            ),
        )
    }
}
