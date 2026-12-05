package com.khizana.app.domain.repository

import com.khizana.app.domain.model.BodyMeasurements
import com.khizana.app.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface SizingRepository {
    fun observeUserProfile(uid: String, isGuest: Boolean): Flow<UserProfile?>
    fun observeBodyMeasurements(uid: String, isGuest: Boolean): Flow<BodyMeasurements?>
    suspend fun saveOnboardingProfile(
        profile: UserProfile,
        measurements: BodyMeasurements,
        isGuest: Boolean,
    ): Result<Unit>
}
