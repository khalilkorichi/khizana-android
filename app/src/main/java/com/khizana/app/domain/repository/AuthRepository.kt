package com.khizana.app.domain.repository

import kotlinx.coroutines.flow.Flow

data class AuthenticatedUser(
    val uid: String,
    val displayName: String,
    val email: String,
    val photoUrl: String?,
    val isGuest: Boolean,
)

sealed interface AuthSessionState {
    data object Loading : AuthSessionState
    data object Unauthenticated : AuthSessionState
    data class Authenticated(val user: AuthenticatedUser) : AuthSessionState
}

interface AuthRepository {
    val sessionState: Flow<AuthSessionState>
    suspend fun signInWithGoogleIdToken(idToken: String): Result<AuthenticatedUser>
    suspend fun continueAsLocalGuest(): Result<AuthenticatedUser>
    suspend fun signOut()
}
