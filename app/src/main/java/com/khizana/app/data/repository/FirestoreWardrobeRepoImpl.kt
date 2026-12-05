package com.khizana.app.data.repository

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.khizana.app.core.database.PreferencesDataStore
import com.khizana.app.core.di.IoDispatcher
import com.khizana.app.domain.model.CareProfile
import com.khizana.app.domain.model.Garment
import com.khizana.app.domain.model.GarmentCategory
import com.khizana.app.domain.model.GarmentDimensionsCm
import com.khizana.app.domain.model.GarmentLifecycleState
import com.khizana.app.domain.model.Gender
import com.khizana.app.domain.model.OccasionTag
import com.khizana.app.domain.model.Outfit
import com.khizana.app.domain.model.SeasonTag
import com.khizana.app.domain.model.WashStatus
import com.khizana.app.domain.repository.WardrobeRepository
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
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Offline-first Cloud Firestore & Guest DataStore implementation for:
 * - `users/{uid}/wardrobe/{garmentId}`
 * - `users/{uid}/outfits/{outfitId}`
 */
@Singleton
class FirestoreWardrobeRepoImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val preferencesDataStore: PreferencesDataStore,
    private val json: Json,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : WardrobeRepository {

    override fun observeWardrobe(uid: String, isGuest: Boolean): Flow<List<Garment>> {
        if (isGuest) {
            return preferencesDataStore.guestWardrobeJson.map { raw ->
                raw?.let { runCatching { json.decodeFromString<List<Garment>>(it) }.getOrNull() }
                    ?: emptyList()
            }
        }
        return callbackFlow {
            val registration = firestore
                .collection(COLLECTION_USERS)
                .document(uid)
                .collection(COLLECTION_WARDROBE)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    val list = snapshot?.documents?.mapNotNull { it.toGarmentOrNull() } ?: emptyList()
                    trySend(list)
                }
            awaitClose { registration.remove() }
        }
    }

    override fun observeOutfits(uid: String, isGuest: Boolean): Flow<List<Outfit>> {
        if (isGuest) {
            return preferencesDataStore.guestOutfitsJson.map { raw ->
                raw?.let { runCatching { json.decodeFromString<List<Outfit>>(it) }.getOrNull() }
                    ?: emptyList()
            }
        }
        return callbackFlow {
            val registration = firestore
                .collection(COLLECTION_USERS)
                .document(uid)
                .collection(COLLECTION_OUTFITS)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    val list = snapshot?.documents?.mapNotNull { it.toOutfitOrNull() } ?: emptyList()
                    trySend(list)
                }
            awaitClose { registration.remove() }
        }
    }

    override suspend fun ensureStarterWardrobeIfEmpty(
        uid: String,
        gender: Gender,
        topSize: String,
        bottomSize: String,
        shoeEu: Int,
        isGuest: Boolean,
    ) = withContext(ioDispatcher) {
        val currentWardrobe = observeWardrobe(uid, isGuest).first()
        if (currentWardrobe.isNotEmpty()) return@withContext

        val starters = StarterWardrobeFactory.createStarterGarments(
            gender = gender,
            topSize = topSize,
            bottomSize = bottomSize,
            shoeEu = shoeEu,
        )
        val starterOutfit = StarterWardrobeFactory.createStarterOutfit(gender = gender)

        if (isGuest) {
            preferencesDataStore.saveGuestWardrobe(json.encodeToString(starters))
            preferencesDataStore.saveGuestOutfits(json.encodeToString(listOf(starterOutfit)))
            return@withContext
        }

        val userRef = firestore.collection(COLLECTION_USERS).document(uid)
        val batch = firestore.batch()
        starters.forEach { garment ->
            batch.set(
                userRef.collection(COLLECTION_WARDROBE).document(garment.id),
                garment.toFirestoreMap(),
                SetOptions.merge(),
            )
        }
        batch.set(
            userRef.collection(COLLECTION_OUTFITS).document(starterOutfit.id),
            starterOutfit.toFirestoreMap(),
            SetOptions.merge(),
        )
        withTimeoutOrNull(SERVER_ACK_TIMEOUT_MS) {
            batch.commit().await()
        }
        Unit
    }

    override suspend fun saveGarment(
        uid: String,
        garment: Garment,
        isGuest: Boolean,
    ): Result<Unit> = withContext(ioDispatcher) {
        runCatching {
            val finalized = garment.copy(
                id = garment.id.ifBlank { "garment_${UUID.randomUUID().toString().take(8)}" },
                createdAt = if (garment.createdAt == 0L) System.currentTimeMillis() else garment.createdAt,
            )

            if (isGuest) {
                val existing = observeWardrobe(uid, isGuest = true).first().toMutableList()
                val idx = existing.indexOfFirst { it.id == finalized.id }
                if (idx >= 0) existing[idx] = finalized else existing.add(0, finalized)
                preferencesDataStore.saveGuestWardrobe(json.encodeToString(existing))
                return@runCatching
            }

            withTimeoutOrNull(SERVER_ACK_TIMEOUT_MS) {
                firestore
                    .collection(COLLECTION_USERS)
                    .document(uid)
                    .collection(COLLECTION_WARDROBE)
                    .document(finalized.id)
                    .set(finalized.toFirestoreMap(), SetOptions.merge())
                    .await()
            }
            Unit
        }
    }

    override suspend fun updateGarmentsBatch(
        uid: String,
        garments: List<Garment>,
        isGuest: Boolean,
    ): Result<Unit> = withContext(ioDispatcher) {
        runCatching {
            if (garments.isEmpty()) return@runCatching
            if (isGuest) {
                val updatesById = garments.associateBy { it.id }
                val existing = observeWardrobe(uid, isGuest = true).first()
                val merged = existing.map { current -> updatesById[current.id] ?: current }
                preferencesDataStore.saveGuestWardrobe(json.encodeToString(merged))
                return@runCatching
            }

            val wardrobeRef = firestore
                .collection(COLLECTION_USERS)
                .document(uid)
                .collection(COLLECTION_WARDROBE)
            val batch = firestore.batch()
            garments.forEach { garment ->
                batch.set(wardrobeRef.document(garment.id), garment.toFirestoreMap(), SetOptions.merge())
            }
            withTimeoutOrNull(SERVER_ACK_TIMEOUT_MS) {
                batch.commit().await()
            }
            Unit
        }
    }

    override suspend fun deleteGarment(
        uid: String,
        garmentId: String,
        isGuest: Boolean,
    ): Result<Unit> = withContext(ioDispatcher) {
        runCatching {
            if (isGuest) {
                val updated = observeWardrobe(uid, isGuest = true).first().filterNot { it.id == garmentId }
                preferencesDataStore.saveGuestWardrobe(json.encodeToString(updated))
                return@runCatching
            }

            withTimeoutOrNull(SERVER_ACK_TIMEOUT_MS) {
                firestore
                    .collection(COLLECTION_USERS)
                    .document(uid)
                    .collection(COLLECTION_WARDROBE)
                    .document(garmentId)
                    .delete()
                    .await()
            }
            Unit
        }
    }

    override suspend fun saveOutfit(
        uid: String,
        outfit: Outfit,
        isGuest: Boolean,
    ): Result<Unit> = withContext(ioDispatcher) {
        runCatching {
            val now = System.currentTimeMillis()
            val finalized = outfit.copy(
                id = outfit.id.ifBlank { "outfit_${UUID.randomUUID().toString().take(8)}" },
                createdAt = if (outfit.createdAt == 0L) now else outfit.createdAt,
                lastWornAt = if (outfit.lastWornAt == 0L) now else outfit.lastWornAt,
            )

            if (isGuest) {
                val existing = observeOutfits(uid, isGuest = true).first().toMutableList()
                val idx = existing.indexOfFirst { it.id == finalized.id }
                if (idx >= 0) existing[idx] = finalized else existing.add(0, finalized)
                preferencesDataStore.saveGuestOutfits(json.encodeToString(existing))
                return@runCatching
            }

            withTimeoutOrNull(SERVER_ACK_TIMEOUT_MS) {
                firestore
                    .collection(COLLECTION_USERS)
                    .document(uid)
                    .collection(COLLECTION_OUTFITS)
                    .document(finalized.id)
                    .set(finalized.toFirestoreMap(), SetOptions.merge())
                    .await()
            }
            Unit
        }
    }

    override suspend fun deleteOutfit(
        uid: String,
        outfitId: String,
        isGuest: Boolean,
    ): Result<Unit> = withContext(ioDispatcher) {
        runCatching {
            if (isGuest) {
                val updated = observeOutfits(uid, isGuest = true).first().filterNot { it.id == outfitId }
                preferencesDataStore.saveGuestOutfits(json.encodeToString(updated))
                return@runCatching
            }

            withTimeoutOrNull(SERVER_ACK_TIMEOUT_MS) {
                firestore
                    .collection(COLLECTION_USERS)
                    .document(uid)
                    .collection(COLLECTION_OUTFITS)
                    .document(outfitId)
                    .delete()
                    .await()
            }
            Unit
        }
    }

    private fun Garment.toFirestoreMap(): Map<String, Any?> = mapOf(
        "id" to id,
        "name" to name,
        "genderCategory" to genderCategory,
        "category" to category.name,
        "subCategory" to subCategory,
        "brand" to brand,
        "sizeLabel" to sizeLabel,
        "garmentDimensionsCm" to mapOf(
            "chestCm" to dimensionsCm.chestCm?.toDouble(),
            "shoulderCm" to dimensionsCm.shoulderCm?.toDouble(),
            "waistCm" to dimensionsCm.waistCm?.toDouble(),
            "lengthCm" to dimensionsCm.lengthCm?.toDouble(),
        ),
        "primaryColorHex" to primaryColorHex,
        "colorFamily" to colorFamily,
        "seasonTags" to seasonTags.map { it.name },
        "occasionTags" to occasionTags.map { it.name },
        "imageUrl" to imageUrl,
        "imageSource" to imageSource,
        "avatarOverlayAssetId" to avatarOverlayAssetId,
        "careProfile" to mapOf(
            "fabricComposition" to careProfile.fabricComposition,
            "washTempCelsius" to careProfile.washTempCelsius,
            "washCycle" to careProfile.washCycle,
            "allowBleach" to careProfile.allowBleach,
            "tumbleDry" to careProfile.tumbleDry,
            "ironTemp" to careProfile.ironTemp,
            "dryCleanOnly" to careProfile.dryCleanOnly,
            "maxWearsBeforeWash" to careProfile.maxWearsBeforeWash,
            "estimatedMaxLifespanWears" to careProfile.estimatedMaxLifespanWears,
        ),
        "lifecycleState" to mapOf(
            "washStatus" to lifecycleState.washStatus.name,
            "wearsSinceLastWash" to lifecycleState.wearsSinceLastWash,
            "totalWearsCount" to lifecycleState.totalWearsCount,
            "totalWashCount" to lifecycleState.totalWashCount,
            "conditionScore" to lifecycleState.conditionScore,
            "damageNotes" to lifecycleState.damageNotes,
        ),
        "createdAt" to createdAt,
    )

    private fun Outfit.toFirestoreMap(): Map<String, Any?> = mapOf(
        "id" to id,
        "name" to name,
        "garmentIds" to garmentIds,
        "occasion" to occasion.name,
        "weatherRangeCelsius" to mapOf("min" to minTempCelsius, "max" to maxTempCelsius),
        "previewSnapshotUrl" to previewSnapshotUrl,
        "timesWorn" to timesWorn,
        "lastWornAt" to lastWornAt,
        "createdAt" to createdAt,
    )

    @Suppress("UNCHECKED_CAST")
    private fun DocumentSnapshot.toGarmentOrNull(): Garment? {
        if (!exists()) return null
        val dimMap = get("garmentDimensionsCm") as? Map<String, Any?> ?: emptyMap()
        val careMap = get("careProfile") as? Map<String, Any?> ?: emptyMap()
        val lifeMap = get("lifecycleState") as? Map<String, Any?> ?: emptyMap()

        val cat = runCatching { GarmentCategory.valueOf(getString("category") ?: "TOPS") }
            .getOrDefault(GarmentCategory.TOPS)
        val wash = runCatching { WashStatus.valueOf(lifeMap["washStatus"] as? String ?: "CLEAN") }
            .getOrDefault(WashStatus.CLEAN)

        val seasons = (get("seasonTags") as? List<String>).orEmpty().mapNotNull {
            runCatching { SeasonTag.valueOf(it) }.getOrNull()
        }.ifEmpty { listOf(SeasonTag.ALL_YEAR) }

        val occasions = (get("occasionTags") as? List<String>).orEmpty().mapNotNull {
            runCatching { OccasionTag.valueOf(it) }.getOrNull()
        }.ifEmpty { listOf(OccasionTag.CASUAL) }

        return Garment(
            id = getString("id") ?: id,
            name = getString("name").orEmpty(),
            genderCategory = getString("genderCategory") ?: "UNISEX",
            category = cat,
            subCategory = getString("subCategory") ?: "TSHIRT",
            brand = getString("brand").orEmpty(),
            sizeLabel = getString("sizeLabel") ?: "M",
            dimensionsCm = GarmentDimensionsCm(
                chestCm = (dimMap["chestCm"] as? Number)?.toFloat(),
                shoulderCm = (dimMap["shoulderCm"] as? Number)?.toFloat(),
                waistCm = (dimMap["waistCm"] as? Number)?.toFloat(),
                lengthCm = (dimMap["lengthCm"] as? Number)?.toFloat(),
            ),
            primaryColorHex = getString("primaryColorHex") ?: "#3A4EFB",
            colorFamily = getString("colorFamily") ?: "BLUE",
            seasonTags = seasons,
            occasionTags = occasions,
            imageUrl = getString("imageUrl"),
            imageSource = getString("imageSource") ?: "CATALOG_STARTER",
            avatarOverlayAssetId = getString("avatarOverlayAssetId").orEmpty(),
            careProfile = CareProfile(
                fabricComposition = careMap["fabricComposition"] as? String ?: "قطن 100%",
                washTempCelsius = (careMap["washTempCelsius"] as? Number)?.toInt() ?: 30,
                washCycle = careMap["washCycle"] as? String ?: "GENTLE",
                allowBleach = careMap["allowBleach"] as? Boolean ?: false,
                tumbleDry = careMap["tumbleDry"] as? Boolean ?: false,
                ironTemp = careMap["ironTemp"] as? String ?: "MEDIUM",
                dryCleanOnly = careMap["dryCleanOnly"] as? Boolean ?: false,
                maxWearsBeforeWash = (careMap["maxWearsBeforeWash"] as? Number)?.toInt() ?: 2,
                estimatedMaxLifespanWears = (careMap["estimatedMaxLifespanWears"] as? Number)?.toInt() ?: 80,
            ),
            lifecycleState = GarmentLifecycleState(
                washStatus = wash,
                wearsSinceLastWash = (lifeMap["wearsSinceLastWash"] as? Number)?.toInt() ?: 0,
                totalWearsCount = (lifeMap["totalWearsCount"] as? Number)?.toInt() ?: 0,
                totalWashCount = (lifeMap["totalWashCount"] as? Number)?.toInt() ?: 0,
                conditionScore = (lifeMap["conditionScore"] as? Number)?.toInt() ?: 100,
                damageNotes = (lifeMap["damageNotes"] as? List<String>).orEmpty(),
            ),
            createdAt = getLong("createdAt") ?: 0L,
        )
    }

    @Suppress("UNCHECKED_CAST")
    private fun DocumentSnapshot.toOutfitOrNull(): Outfit? {
        if (!exists()) return null
        val tempMap = get("weatherRangeCelsius") as? Map<String, Any?> ?: emptyMap()
        val occasion = runCatching { OccasionTag.valueOf(getString("occasion") ?: "CASUAL") }
            .getOrDefault(OccasionTag.CASUAL)

        return Outfit(
            id = getString("id") ?: id,
            name = getString("name").orEmpty(),
            garmentIds = (get("garmentIds") as? List<String>).orEmpty(),
            occasion = occasion,
            minTempCelsius = (tempMap["min"] as? Number)?.toInt() ?: 16,
            maxTempCelsius = (tempMap["max"] as? Number)?.toInt() ?: 26,
            previewSnapshotUrl = getString("previewSnapshotUrl"),
            timesWorn = (getLong("timesWorn") ?: 0L).toInt(),
            lastWornAt = getLong("lastWornAt") ?: 0L,
            createdAt = getLong("createdAt") ?: 0L,
        )
    }

    companion object {
        private const val COLLECTION_USERS = "users"
        private const val COLLECTION_WARDROBE = "wardrobe"
        private const val COLLECTION_OUTFITS = "outfits"
        private const val SERVER_ACK_TIMEOUT_MS = 4_000L
    }
}
