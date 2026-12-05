package com.khizana.app.presentation.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khizana.app.core.database.PreferencesDataStore
import com.khizana.app.domain.model.BodyMeasurements
import com.khizana.app.domain.model.UserProfile
import com.khizana.app.domain.repository.AuthRepository
import com.khizana.app.domain.repository.AuthSessionState
import com.khizana.app.domain.repository.AuthenticatedUser
import com.khizana.app.domain.repository.SizingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface AppRootState {
    data object Loading : AppRootState
    data object Unauthenticated : AppRootState
    data class NeedsOnboarding(val user: AuthenticatedUser) : AppRootState
    data class Ready(
        val user: AuthenticatedUser,
        val profile: UserProfile,
        val measurements: BodyMeasurements,
    ) : AppRootState
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AppViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val sizingRepository: SizingRepository,
    private val preferencesDataStore: PreferencesDataStore,
) : ViewModel() {

    val darkThemeOverride: StateFlow<Boolean?> = preferencesDataStore.darkThemeOverride
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null,
        )

    val rootState: StateFlow<AppRootState> = authRepository.sessionState
        .flatMapLatest { session ->
            when (session) {
                AuthSessionState.Loading -> flowOf(AppRootState.Loading)
                AuthSessionState.Unauthenticated -> flowOf(AppRootState.Unauthenticated)
                is AuthSessionState.Authenticated -> combine(
                    sizingRepository.observeUserProfile(session.user.uid, session.user.isGuest),
                    sizingRepository.observeBodyMeasurements(session.user.uid, session.user.isGuest),
                ) { profile, measurements ->
                    if (profile != null && profile.onboardingCompleted) {
                        AppRootState.Ready(
                            user = session.user,
                            profile = profile,
                            measurements = measurements ?: BodyMeasurements(),
                        )
                    } else {
                        AppRootState.NeedsOnboarding(session.user)
                    }
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AppRootState.Loading,
        )

    fun toggleTheme(currentlyDark: Boolean) {
        viewModelScope.launch {
            preferencesDataStore.setDarkThemeOverride(!currentlyDark)
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
        }
    }
}
