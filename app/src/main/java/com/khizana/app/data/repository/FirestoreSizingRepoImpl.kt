package com.khizana.app.data.repository

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.khizana.app.core.database.PreferencesDataStore
import com.khizana.app.core.di.IoDispatcher
import com.khizana.app.domain.model.AvatarConfig
import com.khizana.app.domain.model.BodyBuild
import com.khizana.app.domain.model.BodyMeasurements
import com.khizana.app.domain.model.FitPreference
import com.khizana.app.domain.model.Gender
import com.khizana.app.domain.model.UserProfile
import com.khizana.app.domain.repository.SizingRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Offline-first Cloud Firestore & local DataStore implementation matching
 * `docs/02-FIRESTORE-AND-STORAGE-SCHEMA.md` under `users/{uid}` and
 * `users/{uid}/measurements/body_profile`.
 */
@Singleton
class FirestoreSizingRepoImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val preferencesDataStore: PreferencesDataStore,
    private val json: Json,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : SizingRepository {

    override fun observeUserProfile(uid: String, isGuest: Boolean): Flow<UserProfile?> {
        if (isGuest) {
            return preferencesDataStore.guestProfileJson.map { raw ->
                raw?.let { runCatching { json.decodeFromString<UserProfile>(it) }.getOrNull() }
            }
        }
        return callbackFlow {
            val registration = firestore
                .collection(COLLECTION_USERS)
                .document(uid)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(null)
                        return@addSnapshotListener
                    }
                    trySend(snapshot?.takeIf { it.exists() }?.toUserProfile(uid))
                }
            awaitClose { registration.remove() }
        }
    }

    override fun observeBodyMeasurements(uid: String, isGuest: Boolean): Flow<BodyMeasurements?> {
        if (isGuest) {
            return preferencesDataStore.guestMeasurementsJson.map { raw ->
                raw?.let { runCatching { json.decodeFromString<BodyMeasurements>(it) }.getOrNull() }
            }
        }
        return callbackFlow {
            val registration = firestore
                .collection(COLLECTION_USERS)
                .document(uid)
                .collection(COLLECTION_MEASUREMENTS)
                .document(DOC_BODY_PROFILE)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(null)
                        return@addSnapshotListener
                    }
                    trySend(snapshot?.takeIf { it.exists() }?.toBodyMeasurements())
                }
            awaitClose { registration.remove() }
        }
    }

    override suspend fun saveOnboardingProfile(
        profile: UserProfile,
        measurements: BodyMeasurements,
        isGuest: Boolean,
    ): Result<Unit> = withContext(ioDispatcher) {
        runCatching {
            val now = System.currentTimeMillis()
            val finalizedProfile = profile.copy(
                onboardingCompleted = true,
                updatedAt = now,
            )
            val finalizedMeasurements = measurements.copy(
                lastCalibratedAt = now,
            )

            if (isGuest) {
                preferencesDataStore.saveGuestData(
                    profileJson = json.encodeToString(finalizedProfile),
                    measurementsJson = json.encodeToString(finalizedMeasurements),
                )
                return@runCatching
            }

            val userRef = firestore.collection(COLLECTION_USERS).document(finalizedProfile.uid)
            val measurementsRef = userRef
                .collection(COLLECTION_MEASUREMENTS)
                .document(DOC_BODY_PROFILE)

            val batch = firestore.batch()
            batch.set(userRef, finalizedProfile.toFirestoreMap(), SetOptions.merge())
            batch.set(measurementsRef, finalizedMeasurements.toFirestoreMap(), SetOptions.merge())

            // Offline-first: wait briefly for server ack; if offline, local 100MB cache already committed
            // and will sync automatically when connectivity returns.
            withTimeoutOrNull(SERVER_ACK_TIMEOUT_MS) {
                batch.commit().await()
            }
            Unit
        }
    }

    private fun UserProfile.toFirestoreMap(): Map<String, Any?> = mapOf(
        "uid" to uid,
        "displayName" to displayName,
        "email" to email,
        "photoUrl" to photoUrl,
        "gender" to gender.name,
        "heightCm" to heightCm.toDouble(),
        "weightKg" to weightKg.toDouble(),
        "preferredFit" to preferredFit.name,
        "onboardingCompleted" to onboardingCompleted,
        "avatarConfig" to mapOf(
            "skinToneHex" to avatarConfig.skinToneHex,
            "hairStyleId" to avatarConfig.hairStyleId,
            "hairColorHex" to avatarConfig.hairColorHex,
            "facialHairId" to avatarConfig.facialHairId,
            "glassesId" to avatarConfig.glassesId,
            "bodyBuild" to avatarConfig.bodyBuild.name,
            "customAvatarOverlayUrl" to avatarConfig.customAvatarOverlayUrl,
        ),
        "updatedAt" to updatedAt,
    )

    private fun BodyMeasurements.toFirestoreMap(): Map<String, Any?> = mapOf(
        "standardTopSize" to standardTopSize,
        "standardBottomSize" to standardBottomSize,
        "shoeSizeEu" to shoeSizeEu.toDouble(),
        "measurementsCm" to mapOf(
            "neckCm" to neckCm.toDouble(),
            "shoulderWidthCm" to shoulderWidthCm.toDouble(),
            "chestCm" to chestCm.toDouble(),
            "waistCm" to waistCm.toDouble(),
            "hipsCm" to hipsCm.toDouble(),
            "sleeveLengthCm" to sleeveLengthCm.toDouble(),
            "torsoLengthCm" to torsoLengthCm.toDouble(),
            "inseamCm" to inseamCm.toDouble(),
            "outseamCm" to outseamCm.toDouble(),
            "thighCm" to thighCm.toDouble(),
            "footLengthCm" to footLengthCm.toDouble(),
        ),
        "lastCalibratedAt" to lastCalibratedAt,
    )

    @Suppress("UNCHECKED_CAST")
    private fun DocumentSnapshot.toUserProfile(fallbackUid: String): UserProfile {
        val avatarMap = get("avatarConfig") as? Map<String, Any?> ?: emptyMap()
        val gender = runCatching { Gender.valueOf(getString("gender") ?: "MALE") }.getOrDefault(Gender.MALE)
        val fit = runCatching { FitPreference.valueOf(getString("preferredFit") ?: "REGULAR") }
            .getOrDefault(FitPreference.REGULAR)
        val bodyBuild = runCatching { BodyBuild.valueOf(avatarMap["bodyBuild"] as? String ?: "REGULAR") }
            .getOrDefault(BodyBuild.REGULAR)

        return UserProfile(
            uid = getString("uid") ?: fallbackUid,
            displayName = getString("displayName").orEmpty(),
            email = getString("email").orEmpty(),
            photoUrl = getString("photoUrl"),
            gender = gender,
            heightCm = (getDouble("heightCm") ?: 165.0).toFloat(),
            weightKg = (getDouble("weightKg") ?: 62.0).toFloat(),
            preferredFit = fit,
            avatarConfig = AvatarConfig(
                skinToneHex = avatarMap["skinToneHex"] as? String ?: "#E0AC69",
                hairStyleId = avatarMap["hairStyleId"] as? String ?: "hair_short_01",
                hairColorHex = avatarMap["hairColorHex"] as? String ?: "#1C1C1C",
                facialHairId = avatarMap["facialHairId"] as? String ?: "none",
                glassesId = avatarMap["glassesId"] as? String ?: "none",
                bodyBuild = bodyBuild,
                customAvatarOverlayUrl = avatarMap["customAvatarOverlayUrl"] as? String,
            ),
            onboardingCompleted = getBoolean("onboardingCompleted") ?: false,
            updatedAt = getLong("updatedAt") ?: 0L,
        )
    }

    @Suppress("UNCHECKED_CAST")
    private fun DocumentSnapshot.toBodyMeasurements(): BodyMeasurements {
        val cmMap = get("measurementsCm") as? Map<String, Any?> ?: emptyMap()
        fun num(key: String, default: Float): Float =
            (cmMap[key] as? Number)?.toFloat() ?: default

        return BodyMeasurements(
            standardTopSize = getString("standardTopSize") ?: "M",
            standardBottomSize = getString("standardBottomSize") ?: "30",
            shoeSizeEu = (getDouble("shoeSizeEu") ?: 41.0).toFloat(),
            neckCm = num("neckCm", 38f),
            shoulderWidthCm = num("shoulderWidthCm", 44.5f),
            chestCm = num("chestCm", 94f),
            waistCm = num("waistCm", 78f),
            hipsCm = num("hipsCm", 92f),
            sleeveLengthCm = num("sleeveLengthCm", 61f),
            torsoLengthCm = num("torsoLengthCm", 68f),
            inseamCm = num("inseamCm", 76f),
            outseamCm = num("outseamCm", 98f),
            thighCm = num("thighCm", 54f),
            footLengthCm = num("footLengthCm", 26f),
            lastCalibratedAt = getLong("lastCalibratedAt") ?: 0L,
        )
    }

    companion object {
        private const val COLLECTION_USERS = "users"
        private const val COLLECTION_MEASUREMENTS = "measurements"
        private const val DOC_BODY_PROFILE = "body_profile"
        private const val SERVER_ACK_TIMEOUT_MS = 4_000L
    }
}
