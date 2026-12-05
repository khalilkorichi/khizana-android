package com.khizana.app.presentation.travel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khizana.app.data.weather.WeatherApiService
import com.khizana.app.domain.model.Garment
import com.khizana.app.domain.model.Gender
import com.khizana.app.domain.repository.AuthRepository
import com.khizana.app.domain.repository.AuthSessionState
import com.khizana.app.domain.repository.SizingRepository
import com.khizana.app.domain.repository.WardrobeRepository
import com.khizana.app.domain.usecase.GenerateTravelBagUseCase
import com.khizana.app.domain.usecase.TravelBagPlan
import com.khizana.app.domain.usecase.TripPurpose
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

data class TravelBagUiState(
    val gender: Gender = Gender.MALE,
    val garments: List<Garment> = emptyList(),
    val destination: String = "دبي",
    val tripDays: Int = 4,
    val purpose: TripPurpose = TripPurpose.LEISURE,
    val isGenerating: Boolean = false,
    val plan: TravelBagPlan? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TravelBagViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val sizingRepository: SizingRepository,
    private val wardrobeRepository: WardrobeRepository,
    private val weatherApiService: WeatherApiService,
    private val generateTravelBagUseCase: GenerateTravelBagUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TravelBagUiState())
    val uiState: StateFlow<TravelBagUiState> = _uiState.asStateFlow()

    private var initialPlanBuilt = false

    init {
        observeCloset()
    }

    private fun observeCloset() {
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
                            (profile?.gender ?: Gender.MALE) to garments
                        }
                    }
                }
                .collect { pair ->
                    if (pair == null) return@collect
                    val (gender, garments) = pair
                    _uiState.update { it.copy(gender = gender, garments = garments) }
                    if (!initialPlanBuilt && garments.isNotEmpty()) {
                        initialPlanBuilt = true
                        onGeneratePlan()
                    }
                }
        }
    }

    fun onDestinationChange(city: String) {
        _uiState.update { it.copy(destination = city) }
    }

    fun onSelectDays(days: Int) {
        _uiState.update { it.copy(tripDays = days.coerceIn(1, 21)) }
    }

    fun onSelectPurpose(purpose: TripPurpose) {
        _uiState.update { it.copy(purpose = purpose) }
    }

    fun onGeneratePlan(overrideCity: String? = null) {
        val state = _uiState.value
        val dest = (overrideCity ?: state.destination).trim().ifBlank { "دبي" }
        viewModelScope.launch {
            _uiState.update { it.copy(destination = dest, isGenerating = true) }
            val weather = weatherApiService.fetchWeatherForCity(dest, forecastDays = state.tripDays.coerceAtMost(14))
            val plan = generateTravelBagUseCase.generate(
                allGarments = state.garments,
                destinationAr = weather.cityNameAr,
                days = state.tripDays,
                purpose = state.purpose,
                weather = weather,
                gender = state.gender,
            )
            _uiState.update { it.copy(isGenerating = false, plan = plan) }
        }
    }

    fun onTogglePacked(itemId: String) {
        _uiState.update { current ->
            val plan = current.plan ?: return@update current
            val updatedItems = plan.items.map { item ->
                if (item.id == itemId) item.copy(isPacked = !item.isPacked) else item
            }
            current.copy(plan = plan.copy(items = updatedItems))
        }
    }
}
