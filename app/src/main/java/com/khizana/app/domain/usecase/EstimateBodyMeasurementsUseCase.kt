package com.khizana.app.domain.usecase

import com.khizana.app.domain.model.AvatarConfig
import com.khizana.app.domain.model.BodyBuild
import com.khizana.app.domain.model.BodyMeasurements
import com.khizana.app.domain.model.FitPreference
import com.khizana.app.domain.model.Gender
import javax.inject.Inject
import kotlin.math.roundToInt

data class EstimatedProfileBaseline(
    val measurements: BodyMeasurements,
    val recommendedBodyBuild: BodyBuild,
    val initialAvatarConfig: AvatarConfig,
)

/**
 * Estimates initial body measurements in centimeters (cm) and standard clothing sizes
 * from gender, height (cm), weight (kg), and preferred fit.
 */
class EstimateBodyMeasurementsUseCase @Inject constructor() {

    operator fun invoke(
        gender: Gender,
        heightCm: Float,
        weightKg: Float,
        preferredFit: FitPreference = FitPreference.REGULAR,
        timestampMillis: Long = System.currentTimeMillis(),
    ): EstimatedProfileBaseline {
        val safeHeight = heightCm.coerceIn(135f, 220f)
        val safeWeight = weightKg.coerceIn(35f, 180f)
        val heightMeters = safeHeight / 100f
        val bmi = safeWeight / (heightMeters * heightMeters)

        val measurements = when (gender) {
            Gender.MALE -> estimateMale(safeHeight, safeWeight, bmi, preferredFit, timestampMillis)
            Gender.FEMALE -> estimateFemale(safeHeight, safeWeight, bmi, preferredFit, timestampMillis)
        }

        val bodyBuild = estimateBodyBuild(gender, bmi)
        val defaultHair = if (gender == Gender.MALE) "hair_short_01" else "hair_long_wavy_01"
        val defaultBeard = if (gender == Gender.MALE) "beard_trimmed_01" else "none"

        return EstimatedProfileBaseline(
            measurements = measurements,
            recommendedBodyBuild = bodyBuild,
            initialAvatarConfig = AvatarConfig(
                skinToneHex = "#E0AC69",
                hairStyleId = defaultHair,
                hairColorHex = "#1C1C1C",
                facialHairId = defaultBeard,
                glassesId = "none",
                bodyBuild = bodyBuild,
            ),
        )
    }

    private fun estimateMale(
        heightCm: Float,
        weightKg: Float,
        bmi: Float,
        preferredFit: FitPreference,
        timestamp: Long,
    ): BodyMeasurements {
        val chest = roundHalf((63.5f + 0.54f * weightKg - 0.018f * (heightCm - 170f)).coerceIn(78f, 145f))
        val waist = roundHalf((42.0f + 0.60f * weightKg - 0.04f * (heightCm - 170f)).coerceIn(64f, 140f))
        val hips = roundHalf((64.5f + 0.45f * weightKg).coerceIn(80f, 142f))
        val shoulders = roundHalf((0.252f * heightCm + 0.055f * (weightKg - 62f) + 2.8f).coerceIn(38f, 58f))
        val neck = roundHalf((30.5f + 0.12f * weightKg).coerceIn(33f, 50f))
        val sleeve = roundHalf((0.365f * heightCm + 0.8f).coerceIn(52f, 74f))
        val torso = roundHalf((0.412f * heightCm).coerceIn(58f, 82f))
        val inseam = roundHalf((0.460f * heightCm).coerceIn(64f, 94f))
        val outseam = roundHalf((0.594f * heightCm).coerceIn(84f, 118f))
        val thigh = roundHalf((37.5f + 0.27f * weightKg).coerceIn(44f, 76f))
        val footLength = roundHalf((0.155f * heightCm + 0.4f).coerceIn(22.5f, 32f))
        val shoeEu = ((footLength * 1.5f + 2f).roundToInt().toFloat()).coerceIn(37f, 48f)

        val effectiveChest = chest + when (preferredFit) {
            FitPreference.SLIM -> -2f
            FitPreference.REGULAR -> 0f
            FitPreference.OVERSIZED -> 4f
        }
        val topSize = when {
            effectiveChest < 88f -> "XS"
            effectiveChest < 94f -> "S"
            effectiveChest < 101f -> "M"
            effectiveChest < 108f -> "L"
            effectiveChest < 116f -> "XL"
            else -> "XXL"
        }
        val waistInches = (waist / 2.54f).roundToInt().coerceIn(26, 46)

        return BodyMeasurements(
            standardTopSize = topSize,
            standardBottomSize = waistInches.toString(),
            shoeSizeEu = shoeEu,
            neckCm = neck,
            shoulderWidthCm = shoulders,
            chestCm = chest,
            waistCm = waist,
            hipsCm = hips,
            sleeveLengthCm = sleeve,
            torsoLengthCm = torso,
            inseamCm = inseam,
            outseamCm = outseam,
            thighCm = thigh,
            footLengthCm = footLength,
            lastCalibratedAt = timestamp,
        )
    }

    private fun estimateFemale(
        heightCm: Float,
        weightKg: Float,
        bmi: Float,
        preferredFit: FitPreference,
        timestamp: Long,
    ): BodyMeasurements {
        val chest = roundHalf((59.5f + 0.52f * weightKg).coerceIn(74f, 136f))
        val waist = roundHalf((38.5f + 0.54f * weightKg - 0.03f * (heightCm - 162f)).coerceIn(56f, 130f))
        val hips = roundHalf((66.0f + 0.52f * weightKg).coerceIn(82f, 146f))
        val shoulders = roundHalf((0.232f * heightCm + 0.045f * (weightKg - 58f) + 1.4f).coerceIn(34f, 50f))
        val neck = roundHalf((27.5f + 0.10f * weightKg).coerceIn(29f, 44f))
        val sleeve = roundHalf((0.352f * heightCm).coerceIn(48f, 68f))
        val torso = roundHalf((0.392f * heightCm).coerceIn(54f, 76f))
        val inseam = roundHalf((0.455f * heightCm).coerceIn(62f, 88f))
        val outseam = roundHalf((0.598f * heightCm).coerceIn(84f, 114f))
        val thigh = roundHalf((38.5f + 0.28f * weightKg).coerceIn(44f, 76f))
        val footLength = roundHalf((0.148f * heightCm + 0.3f).coerceIn(21.0f, 29.0f))
        val shoeEu = ((footLength * 1.5f + 1.5f).roundToInt().toFloat()).coerceIn(35f, 44f)

        val effectiveChest = chest + when (preferredFit) {
            FitPreference.SLIM -> -2f
            FitPreference.REGULAR -> 0f
            FitPreference.OVERSIZED -> 4f
        }
        val topSize = when {
            effectiveChest < 82f -> "XS"
            effectiveChest < 88f -> "S"
            effectiveChest < 94f -> "M"
            effectiveChest < 101f -> "L"
            effectiveChest < 109f -> "XL"
            else -> "XXL"
        }
        val euBottom = when {
            hips < 88f -> "34"
            hips < 93f -> "36"
            hips < 98f -> "38"
            hips < 104f -> "40"
            hips < 110f -> "42"
            hips < 116f -> "44"
            else -> "46"
        }

        return BodyMeasurements(
            standardTopSize = topSize,
            standardBottomSize = euBottom,
            shoeSizeEu = shoeEu,
            neckCm = neck,
            shoulderWidthCm = shoulders,
            chestCm = chest,
            waistCm = waist,
            hipsCm = hips,
            sleeveLengthCm = sleeve,
            torsoLengthCm = torso,
            inseamCm = inseam,
            outseamCm = outseam,
            thighCm = thigh,
            footLengthCm = footLength,
            lastCalibratedAt = timestamp,
        )
    }

    private fun estimateBodyBuild(gender: Gender, bmi: Float): BodyBuild = when {
        bmi < 19.5f -> BodyBuild.SLIM
        bmi < 23.5f -> BodyBuild.ATHLETIC
        bmi < 26.5f -> BodyBuild.REGULAR
        gender == Gender.FEMALE -> BodyBuild.CURVY
        else -> BodyBuild.BROAD
    }

    private fun roundHalf(value: Float): Float = (value * 2f).roundToInt() / 2f
}
