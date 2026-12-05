package com.khizana.app.domain.usecase

import com.khizana.app.domain.model.FitPreference
import com.khizana.app.domain.model.Gender
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EstimateBodyMeasurementsUseCaseTest {

    private val useCase = EstimateBodyMeasurementsUseCase()

    @Test
    fun maleReferenceProfileProducesRealisticCmMeasurements() {
        val result = useCase(
            gender = Gender.MALE,
            heightCm = 165f,
            weightKg = 62f,
            preferredFit = FitPreference.REGULAR,
        )
        val m = result.measurements
        assertTrue(m.chestCm in 90f..100f)
        assertTrue(m.waistCm in 75f..84f)
        assertTrue(m.shoulderWidthCm in 42f..47f)
        assertTrue(m.footLengthCm in 25f..27f)
        assertEquals("M", m.standardTopSize)
    }

    @Test
    fun femaleReferenceProfileAdaptsSizesAndMeasurements() {
        val result = useCase(
            gender = Gender.FEMALE,
            heightCm = 164f,
            weightKg = 58f,
            preferredFit = FitPreference.REGULAR,
        )
        val m = result.measurements
        assertTrue(m.hipsCm > m.waistCm)
        assertTrue(m.shoulderWidthCm in 37f..43f)
        assertEquals("none", result.initialAvatarConfig.facialHairId)
    }
}
