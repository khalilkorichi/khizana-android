package com.khizana.app.data.repository

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.khizana.app.core.database.PreferencesDataStore
import com.khizana.app.core.di.IoDispatcher
import com.khizana.app.domain.model.AvatarConfig
import com.khizana.app.domain.model.AvatarMorphWeights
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
import kotlinx.coroutines.flow.first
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

            withTimeoutOrNull(SERVER_ACK_TIMEOUT_MS) {
                batch.commit().await()
            }
            Unit
        }
    }

    override suspend fun updateAvatarConfig(
        uid: String,
        avatarConfig: AvatarConfig,
        isGuest: Boolean,
    ): Result<Unit> = withContext(ioDispatcher) {
        runCatching {
            val now = System.currentTimeMillis()

            if (isGuest) {
                val rawProfile = preferencesDataStore.guestProfileJson.first()
                val existingProfile = rawProfile?.let {
                    runCatching { json.decodeFromString<UserProfile>(it) }.getOrNull()
                } ?: UserProfile(uid = uid, onboardingCompleted = true)
                val updatedProfile = existingProfile.copy(
                    avatarConfig = avatarConfig,
                    updatedAt = now,
                )
                val existingMeasurementsRaw = preferencesDataStore.guestMeasurementsJson.first()
                    ?: json.encodeToString(BodyMeasurements())
                preferencesDataStore.saveGuestData(
                    profileJson = json.encodeToString(updatedProfile),
                    measurementsJson = existingMeasurementsRaw,
                )
                return@runCatching
            }

            val userRef = firestore.collection(COLLECTION_USERS).document(uid)
            val payload = mapOf(
                "avatarConfig" to avatarConfig.toFirestoreMap(),
                "updatedAt" to now,
            )
            withTimeoutOrNull(SERVER_ACK_TIMEOUT_MS) {
                userRef.set(payload, SetOptions.merge()).await()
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
        "avatarConfig" to avatarConfig.toFirestoreMap(),
        "updatedAt" to updatedAt,
    )

    private fun AvatarConfig.toFirestoreMap(): Map<String, Any?> = mapOf(
        "skinToneHex" to skinToneHex,
        "hairStyleId" to hairStyleId,
        "hairColorHex" to hairColorHex,
        "facialHairId" to facialHairId,
        "facialHairColorHex" to facialHairColorHex,
        "faceShapeId" to faceShapeId,
        "jawShapeId" to jawShapeId,
        "chinShapeId" to chinShapeId,
        "eyeShapeId" to eyeShapeId,
        "eyeColorHex" to eyeColorHex,
        "eyebrowShapeId" to eyebrowShapeId,
        "eyebrowColorHex" to eyebrowColorHex,
        "noseShapeId" to noseShapeId,
        "mouthShapeId" to mouthShapeId,
        "lipColorHex" to lipColorHex,
        "earShapeId" to earShapeId,
        "glassesId" to glassesId,
        "bodyBuild" to bodyBuild.name,
        "morphWeights" to mapOf(
            "faceWidth" to morphWeights.faceWidth.toDouble(),
            "jawSharpness" to morphWeights.jawSharpness.toDouble(),
            "chinLength" to morphWeights.chinLength.toDouble(),
            "eyeSize" to morphWeights.eyeSize.toDouble(),
            "eyeSpacing" to morphWeights.eyeSpacing.toDouble(),
            "eyebrowHeight" to morphWeights.eyebrowHeight.toDouble(),
            "eyebrowThickness" to morphWeights.eyebrowThickness.toDouble(),
            "noseSize" to morphWeights.noseSize.toDouble(),
            "noseLength" to morphWeights.noseLength.toDouble(),
            "mouthWidth" to morphWeights.mouthWidth.toDouble(),
            "lipFullness" to morphWeights.lipFullness.toDouble(),
            "earSize" to morphWeights.earSize.toDouble(),
        ),
        "customAvatarOverlayUrl" to customAvatarOverlayUrl,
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
        val morphMap = avatarMap["morphWeights"] as? Map<String, Any?> ?: emptyMap()
        val gender = runCatching { Gender.valueOf(getString("gender") ?: "MALE") }.getOrDefault(Gender.MALE)
        val fit = runCatching { FitPreference.valueOf(getString("preferredFit") ?: "REGULAR") }
            .getOrDefault(FitPreference.REGULAR)
        val bodyBuild = runCatching { BodyBuild.valueOf(avatarMap["bodyBuild"] as? String ?: "REGULAR") }
            .getOrDefault(BodyBuild.REGULAR)

        fun morphNum(key: String): Float =
            ((morphMap[key] as? Number)?.toFloat() ?: 0.5f).coerceIn(0f, 1f)

        val defaultHair = if (gender == Gender.MALE) "hair_short_01" else "hair_long_wavy_01"
        val hairColor = avatarMap["hairColorHex"] as? String ?: "#1C1C1C"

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
                hairStyleId = avatarMap["hairStyleId"] as? String ?: defaultHair,
                hairColorHex = hairColor,
                facialHairId = avatarMap["facialHairId"] as? String ?: "none",
                facialHairColorHex = avatarMap["facialHairColorHex"] as? String ?: hairColor,
                faceShapeId = avatarMap["faceShapeId"] as? String ?: "face_oval",
                jawShapeId = avatarMap["jawShapeId"] as? String ?: "jaw_balanced",
                chinShapeId = avatarMap["chinShapeId"] as? String ?: "chin_balanced",
                eyeShapeId = avatarMap["eyeShapeId"] as? String ?: "eye_almond",
                eyeColorHex = avatarMap["eyeColorHex"] as? String ?: "#4B3621",
                eyebrowShapeId = avatarMap["eyebrowShapeId"] as? String ?: "brow_natural",
                eyebrowColorHex = avatarMap["eyebrowColorHex"] as? String ?: hairColor,
                noseShapeId = avatarMap["noseShapeId"] as? String ?: "nose_straight",
                mouthShapeId = avatarMap["mouthShapeId"] as? String ?: "mouth_medium",
                lipColorHex = avatarMap["lipColorHex"] as? String ?: "#C98276",
                earShapeId = avatarMap["earShapeId"] as? String ?: "ear_medium",
                glassesId = avatarMap["glassesId"] as? String ?: "none",
                bodyBuild = bodyBuild,
                morphWeights = AvatarMorphWeights(
                    faceWidth = morphNum("faceWidth"),
                    jawSharpness = morphNum("jawSharpness"),
                    chinLength = morphNum("chinLength"),
                    eyeSize = morphNum("eyeSize"),
                    eyeSpacing = morphNum("eyeSpacing"),
                    eyebrowHeight = morphNum("eyebrowHeight"),
                    eyebrowThickness = morphNum("eyebrowThickness"),
                    noseSize = morphNum("noseSize"),
                    noseLength = morphNum("noseLength"),
                    mouthWidth = morphNum("mouthWidth"),
                    lipFullness = morphNum("lipFullness"),
                    earSize = morphNum("earSize"),
                ),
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
