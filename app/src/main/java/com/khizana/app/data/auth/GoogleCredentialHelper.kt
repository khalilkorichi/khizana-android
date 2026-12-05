package com.khizana.app.data.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.khizana.app.BuildConfig
import java.security.MessageDigest
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Wraps Android Credential Manager to retrieve a Google ID Token for Firebase Auth.
 */
@Singleton
class GoogleCredentialHelper @Inject constructor() {

    suspend fun requestGoogleIdToken(activityContext: Context): Result<String> {
        val webClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID
        if (webClientId.isBlank()) {
            return Result.failure(
                IllegalStateException("خدمة تسجيل الدخول بحساب جوجل غير متاحة حالياً، يمكنك المتابعة بدون حساب الآن."),
            )
        }

        val credentialManager = CredentialManager.create(activityContext)
        val rawNonce = UUID.randomUUID().toString()
        val hashedNonce = sha256Hex(rawNonce)

        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(webClientId)
            .setAutoSelectEnabled(false)
            .setNonce(hashedNonce)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        return try {
            val result = credentialManager.getCredential(
                request = request,
                context = activityContext,
            )
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                Result.success(googleIdTokenCredential.idToken)
            } else {
                Result.failure(IllegalStateException("نوع بيانات الاعتماد المستلم غير مدعوم"))
            }
        } catch (_: GetCredentialCancellationException) {
            Result.failure(IllegalStateException("تم إلغاء تسجيل الدخول بحساب جوجل"))
        } catch (_: NoCredentialException) {
            Result.failure(
                IllegalStateException(
                    "لم يتم العثور على حساب جوجل مفعّل على هذا الجهاز. أضف حساب جوجل في إعدادات الجهاز أو اختر المتابعة بدون حساب الآن.",
                ),
            )
        } catch (e: GetCredentialException) {
            Result.failure(
                IllegalStateException(e.errorMessage?.toString() ?: "تعذر تسجيل الدخول عبر جوجل"),
            )
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException(e.localizedMessage ?: "حدث خطأ غير متوقع أثناء المصادقة"),
            )
        }
    }

    private fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }
}
