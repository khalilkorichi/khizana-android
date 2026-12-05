package com.wardrobefit.app.domain.usecase

import kotlin.math.abs

enum class FitPreference(val chestEaseCm: Float, val waistEaseCm: Float) {
    SLIM(chestEaseCm = 4f, waistEaseCm = 2f),
    REGULAR(chestEaseCm = 8f, waistEaseCm = 4f),
    OVERSIZED(chestEaseCm = 14f, waistEaseCm = 8f)
}

enum class FitVerdict {
    PERFECT_FIT,
    SLIGHTLY_LOOSE,
    TOO_TIGHT,
    TOO_LARGE
}

data class RegionFitDetail(
    val regionNameAr: String,
    val userBodyCm: Float,
    val garmentCm: Float,
    val verdict: FitVerdict,
    val noteAr: String
)

class CompareGarmentSizeUseCase {

    fun compareUpperGarment(
        userChestCm: Float,
        userShoulderCm: Float,
        garmentChestCm: Float?,
        garmentShoulderCm: Float?,
        preference: FitPreference = FitPreference.REGULAR
    ): List<RegionFitDetail> {
        val results = mutableListOf<RegionFitDetail>()

        garmentChestCm?.let { gChest ->
            val idealGarmentChest = userChestCm + preference.chestEaseCm
            val diff = gChest - idealGarmentChest
            val verdict = when {
                diff < -3f -> FitVerdict.TOO_TIGHT
                diff in -3f..4f -> FitVerdict.PERFECT_FIT
                diff in 4.1f..9f -> FitVerdict.SLIGHTLY_LOOSE
                else -> FitVerdict.TOO_LARGE
            }
            val note = when (verdict) {
                FitVerdict.PERFECT_FIT -> "مقاس الصدر مثالي ومريح حسب تفضيلك"
                FitVerdict.SLIGHTLY_LOOSE -> "واسع قليلاً بمقدار ${abs(diff).toInt()} سم"
                FitVerdict.TOO_TIGHT -> "ضيق عند الصدر! يُنصح بمقاس أكبر"
                FitVerdict.TOO_LARGE -> "كبير جداً عند الصدر"
            }
            results.add(RegionFitDetail("الصدر", userChestCm, gChest, verdict, note))
        }

        garmentShoulderCm?.let { gShoulder ->
            val diff = gShoulder - userShoulderCm
            val verdict = when {
                diff < -1.5f -> FitVerdict.TOO_TIGHT
                diff in -1.5f..2.5f -> FitVerdict.PERFECT_FIT
                else -> FitVerdict.SLIGHTLY_LOOSE
            }
            val note = when (verdict) {
                FitVerdict.PERFECT_FIT -> "عرض الأكتاف متطابق تماماً"
                FitVerdict.TOO_TIGHT -> "الأكتاف أضيق من قياسك بـ ${abs(diff).toInt()} سم"
                else -> "الأكتاف منسدلة قليلاً (+${diff.toInt()} سم)"
            }
            results.add(RegionFitDetail("الأكتاف", userShoulderCm, gShoulder, verdict, note))
        }

        return results
    }
}
