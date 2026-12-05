package com.khizana.app.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.khizana.app.core.database.PreferencesDataStore
import com.khizana.app.core.di.IoDispatcher
import com.khizana.app.domain.repository.AuthRepository
import com.khizana.app.domain.repository.AuthSessionState
import com.khizana.app.domain.repository.AuthenticatedUser
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseAuthRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val preferencesDataStore: PreferencesDataStore,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : AuthRepository {

    private val firebaseUserFlow: Flow<AuthenticatedUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            val user = auth.currentUser
            trySend(
                user?.let {
                    AuthenticatedUser(
                        uid = it.uid,
                        displayName = it.displayName.orEmpty().ifBlank { "مستخدم خزانة" },
                        email = it.email.orEmpty(),
                        photoUrl = it.photoUrl?.toString(),
                        isGuest = false,
                    )
                },
            )
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }

    override val sessionState: Flow<AuthSessionState> = combine(
        firebaseUserFlow,
        preferencesDataStore.isGuestMode,
    ) { firebaseUser, isGuest ->
        when {
            firebaseUser != null -> AuthSessionState.Authenticated(firebaseUser)
            isGuest -> AuthSessionState.Authenticated(
                AuthenticatedUser(
                    uid = LOCAL_GUEST_UID,
                    displayName = "خليل",
                    email = "وضع الضيف المحلي (بدون إنترنت)",
                    photoUrl = null,
                    isGuest = true,
                ),
            )
            else -> AuthSessionState.Unauthenticated
        }
    }

    override suspend fun signInWithGoogleIdToken(idToken: String): Result<AuthenticatedUser> =
        withContext(ioDispatcher) {
            runCatching {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                val authResult = firebaseAuth.signInWithCredential(credential).await()
                val user = authResult.user
                    ?: error("تعذر استرجاع بيانات المستخدم من Firebase Auth")

                preferencesDataStore.setGuestMode(false)

                AuthenticatedUser(
                    uid = user.uid,
                    displayName = user.displayName.orEmpty().ifBlank { "مستخدم خزانة" },
                    email = user.email.orEmpty(),
                    photoUrl = user.photoUrl?.toString(),
                    isGuest = false,
                )
            }
        }

    override suspend fun continueAsLocalGuest(): Result<AuthenticatedUser> =
        withContext(ioDispatcher) {
            runCatching {
                preferencesDataStore.setGuestMode(true)
                AuthenticatedUser(
                    uid = LOCAL_GUEST_UID,
                    displayName = "خليل",
                    email = "وضع الضيف المحلي (بدون إنترنت)",
                    photoUrl = null,
                    isGuest = true,
                )
            }
        }

    override suspend fun signOut() {
        withContext(ioDispatcher) {
            runCatching { firebaseAuth.signOut() }
            preferencesDataStore.clearGuestSession()
        }
    }

    companion object {
        const val LOCAL_GUEST_UID = "local_guest"
    }
}
