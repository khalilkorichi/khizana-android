package com.khizana.app.domain.repository

import com.khizana.app.domain.model.Garment
import com.khizana.app.domain.model.Gender
import com.khizana.app.domain.model.Outfit
import kotlinx.coroutines.flow.Flow

interface WardrobeRepository {
    fun observeWardrobe(uid: String, isGuest: Boolean): Flow<List<Garment>>
    fun observeOutfits(uid: String, isGuest: Boolean): Flow<List<Outfit>>

    suspend fun ensureStarterWardrobeIfEmpty(
        uid: String,
        gender: Gender,
        topSize: String,
        bottomSize: String,
        shoeEu: Int,
        isGuest: Boolean,
    )

    suspend fun saveGarment(uid: String, garment: Garment, isGuest: Boolean): Result<Unit>
    suspend fun updateGarmentsBatch(uid: String, garments: List<Garment>, isGuest: Boolean): Result<Unit>
    suspend fun deleteGarment(uid: String, garmentId: String, isGuest: Boolean): Result<Unit>

    suspend fun saveOutfit(uid: String, outfit: Outfit, isGuest: Boolean): Result<Unit>
    suspend fun deleteOutfit(uid: String, outfitId: String, isGuest: Boolean): Result<Unit>
}
