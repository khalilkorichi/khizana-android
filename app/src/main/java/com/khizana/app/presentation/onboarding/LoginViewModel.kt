package com.khizana.app.presentation.onboarding

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khizana.app.data.auth.GoogleCredentialHelper
import com.khizana.app.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val isSigningInWithGoogle: Boolean = false,
    val isEnteringGuest: Boolean = false,
    val errorMessage: String? = null,
) {
    val isBusy: Boolean get() = isSigningInWithGoogle || isEnteringGuest
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val googleCredentialHelper: GoogleCredentialHelper,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onGoogleSignInClick(activityContext: Context) {
        if (_uiState.value.isBusy) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSigningInWithGoogle = true, errorMessage = null) }

            val tokenResult = googleCredentialHelper.requestGoogleIdToken(activityContext)
            tokenResult.fold(
                onSuccess = { idToken ->
                    val signInResult = authRepository.signInWithGoogleIdToken(idToken)
                    signInResult.onFailure { err ->
                        _uiState.update {
                            it.copy(
                                isSigningInWithGoogle = false,
                                errorMessage = err.localizedMessage ?: "تعذر إتمام تسجيل الدخول، يرجى المحاولة مجدداً",
                            )
                        }
                    }.onSuccess {
                        _uiState.update { it.copy(isSigningInWithGoogle = false) }
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSigningInWithGoogle = false,
                            errorMessage = err.localizedMessage ?: "تعذر إتمام تسجيل الدخول بجوجل",
                        )
                    }
                },
            )
        }
    }

    fun onContinueAsGuestClick() {
        if (_uiState.value.isBusy) return
        viewModelScope.launch {
            _uiState.update { it.copy(isEnteringGuest = true, errorMessage = null) }
            authRepository.continueAsLocalGuest()
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isEnteringGuest = false,
                            errorMessage = err.localizedMessage ?: "تعذر بدء الجلسة المحلية",
                        )
                    }
                }
                .onSuccess {
                    _uiState.update { it.copy(isEnteringGuest = false) }
                }
        }
    }

    fun onDismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
