package com.khizana.app.domain.usecase

import com.khizana.app.domain.model.BodyMeasurements
import com.khizana.app.domain.model.FitPreference
import javax.inject.Inject
import kotlin.math.abs
import kotlin.math.roundToInt

enum class MatcherGarmentType(val labelAr: String) {
    TOPS("علوي / قميص"),
    BOTTOMS("سروال / تنورة"),
    OUTERWEAR("جاكيت / معطف"),
    DRESSES("فستان"),
    SHOES("حذاء"),
}

enum class MeasurementUnit(val labelAr: String, val symbol: String) {
    CM("سم", "cm"),
    INCH("بوصة", "in"),
}

enum class FitVerdict(val labelAr: String) {
    PERFECT_MATCH("تطابق مثالي"),
    SLIGHTLY_LOOSE("واسع قليلاً"),
    TOO_LOOSE("واسع جداً"),
    SLIGHTLY_TIGHT("ضيق قليلاً"),
    TOO_TIGHT("ضيق وغير مريح"),
}

data class GarmentInputMeasurements(
    val chestCm: Float? = null,
    val shoulderCm: Float? = null,
    val sleeveCm: Float? = null,
    val topLengthCm: Float? = null,
    val waistCm: Float? = null,
    val hipsCm: Float? = null,
    val inseamCm: Float? = null,
    val outseamCm: Float? = null,
    val footLengthCm: Float? = null,
    val shoeEu: Float? = null,
) {
    fun hasAnyMeasurement(): Boolean = listOf(
        chestCm,
        shoulderCm,
        sleeveCm,
        topLengthCm,
        waistCm,
        hipsCm,
        inseamCm,
        outseamCm,
        footLengthCm,
        shoeEu,
    ).any { it != null && it > 0f }
}

data class RegionFitResult(
    val key: String,
    val regionLabelAr: String,
    val bodyCm: Float,
    val garmentCm: Float,
    val idealMinCm: Float,
    val idealMaxCm: Float,
    val deltaCm: Float,
    val verdict: FitVerdict,
    val adviceAr: String,
)

data class GarmentSizeMatchReport(
    val overallVerdict: FitVerdict,
    val fitScore: Int,
    val headlineAr: String,
    val summaryAr: String,
    val regions: List<RegionFitResult>,
)

data class SizeChartRow(
    val sizeLabel: String,
    val input: GarmentInputMeasurements,
)

data class EvaluatedSizeRow(
    val sizeLabel: String,
    val report: GarmentSizeMatchReport,
    val isBestMatch: Boolean = false,
)

data class SizeChartComparisonReport(
    val rows: List<EvaluatedSizeRow>,
    val bestRow: EvaluatedSizeRow?,
    val convertedFromInches: Boolean,
    val noticeAr: String,
)

/**
 * Pure domain sizing comparison engine factoring in body measurements (`cm`),
 * garment type ease allowance, and user's [FitPreference] (`SLIM / REGULAR / OVERSIZED`).
 */
class CompareGarmentSizeUseCase @Inject constructor() {

    fun toCm(value: Float, unit: MeasurementUnit): Float = when (unit) {
        MeasurementUnit.CM -> value
        MeasurementUnit.INCH -> (value * 2.54f * 10f).roundToInt() / 10f
    }

    fun compare(
        body: BodyMeasurements,
        garmentType: MatcherGarmentType,
        input: GarmentInputMeasurements,
        fitPreference: FitPreference,
    ): GarmentSizeMatchReport {
        val regions = mutableListOf<RegionFitResult>()

        val extraLayerEase = if (garmentType == MatcherGarmentType.OUTERWEAR) 4.5f else 0f

        when (garmentType) {
            MatcherGarmentType.TOPS, MatcherGarmentType.OUTERWEAR, MatcherGarmentType.DRESSES -> {
                input.chestCm?.takeIf { it > 0f }?.let { garmentChest ->
                    val (minEase, maxEase) = when (fitPreference) {
                        FitPreference.SLIM -> (3.5f + extraLayerEase) to (7.5f + extraLayerEase)
                        FitPreference.REGULAR -> (7.0f + extraLayerEase) to (13.0f + extraLayerEase)
                        FitPreference.OVERSIZED -> (13.0f + extraLayerEase) to (22.0f + extraLayerEase)
                    }
                    regions += evaluateRegion(
                        key = "chest",
                        labelAr = "محيط الصدر",
                        bodyCm = body.chestCm,
                        garmentCm = garmentChest,
                        idealMin = body.chestCm + minEase,
                        idealMax = body.chestCm + maxEase,
                        tightThreshold = 2.0f,
                    )
                }

                input.shoulderCm?.takeIf { it > 0f }?.let { garmentShoulder ->
                    val (minEase, maxEase) = when (fitPreference) {
                        FitPreference.SLIM -> (0f + extraLayerEase * 0.4f) to (2.0f + extraLayerEase * 0.4f)
                        FitPreference.REGULAR -> (1.0f + extraLayerEase * 0.5f) to (3.5f + extraLayerEase * 0.5f)
                        FitPreference.OVERSIZED -> (3.5f + extraLayerEase * 0.5f) to (8.0f + extraLayerEase * 0.5f)
                    }
                    regions += evaluateRegion(
                        key = "shoulder",
                        labelAr = "عرض الأكتاف",
                        bodyCm = body.shoulderWidthCm,
                        garmentCm = garmentShoulder,
                        idealMin = body.shoulderWidthCm + minEase,
                        idealMax = body.shoulderWidthCm + maxEase,
                        tightThreshold = 1.5f,
                    )
                }

                input.sleeveCm?.takeIf { it > 0f }?.let { garmentSleeve ->
                    regions += evaluateRegion(
                        key = "sleeve",
                        labelAr = "طول الكم",
                        bodyCm = body.sleeveLengthCm,
                        garmentCm = garmentSleeve,
                        idealMin = body.sleeveLengthCm - 1.5f,
                        idealMax = body.sleeveLengthCm + 3.0f,
                        tightThreshold = 2.5f,
                    )
                }

                input.topLengthCm?.takeIf { it > 0f }?.let { garmentLen ->
                    val baseTarget = if (garmentType == MatcherGarmentType.DRESSES) {
                        body.torsoLengthCm + 28f
                    } else {
                        body.torsoLengthCm
                    }
                    val (minEase, maxEase) = when (fitPreference) {
                        FitPreference.SLIM -> -2.5f to 2.5f
                        FitPreference.REGULAR -> -1.5f to 4.5f
                        FitPreference.OVERSIZED -> 2.0f to 10.0f
                    }
                    regions += evaluateRegion(
                        key = "length",
                        labelAr = if (garmentType == MatcherGarmentType.DRESSES) "طول الفستان" else "طول القطعة",
                        bodyCm = baseTarget,
                        garmentCm = garmentLen,
                        idealMin = baseTarget + minEase,
                        idealMax = baseTarget + maxEase,
                        tightThreshold = 4.0f,
                    )
                }

                if (garmentType == MatcherGarmentType.DRESSES) {
                    input.waistCm?.takeIf { it > 0f }?.let { garmentWaist ->
                        val (minEase, maxEase) = when (fitPreference) {
                            FitPreference.SLIM -> 2.0f to 5.5f
                            FitPreference.REGULAR -> 4.5f to 10.0f
                            FitPreference.OVERSIZED -> 9.0f to 18.0f
                        }
                        regions += evaluateRegion(
                            key = "waist",
                            labelAr = "محيط الخصر",
                            bodyCm = body.waistCm,
                            garmentCm = garmentWaist,
                            idealMin = body.waistCm + minEase,
                            idealMax = body.waistCm + maxEase,
                            tightThreshold = 2.0f,
                        )
                    }
                    input.hipsCm?.takeIf { it > 0f }?.let { garmentHips ->
                        val (minEase, maxEase) = when (fitPreference) {
                            FitPreference.SLIM -> 3.0f to 7.0f
                            FitPreference.REGULAR -> 6.0f to 12.0f
                            FitPreference.OVERSIZED -> 10.0f to 20.0f
                        }
                        regions += evaluateRegion(
                            key = "hips",
                            labelAr = "محيط الأرداف",
                            bodyCm = body.hipsCm,
                            garmentCm = garmentHips,
                            idealMin = body.hipsCm + minEase,
                            idealMax = body.hipsCm + maxEase,
                            tightThreshold = 2.0f,
                        )
                    }
                }
            }

            MatcherGarmentType.BOTTOMS -> {
                input.waistCm?.takeIf { it > 0f }?.let { garmentWaist ->
                    val (minEase, maxEase) = when (fitPreference) {
                        FitPreference.SLIM -> 0.5f to 3.0f
                        FitPreference.REGULAR -> 2.0f to 5.0f
                        FitPreference.OVERSIZED -> 4.5f to 9.5f
                    }
                    regions += evaluateRegion(
                        key = "waist",
                        labelAr = "محيط الخصر",
                        bodyCm = body.waistCm,
                        garmentCm = garmentWaist,
                        idealMin = body.waistCm + minEase,
                        idealMax = body.waistCm + maxEase,
                        tightThreshold = 1.5f,
                    )
                }

                input.hipsCm?.takeIf { it > 0f }?.let { garmentHips ->
                    val (minEase, maxEase) = when (fitPreference) {
                        FitPreference.SLIM -> 2.5f to 6.0f
                        FitPreference.REGULAR -> 5.0f to 10.5f
                        FitPreference.OVERSIZED -> 9.0f to 17.0f
                    }
                    regions += evaluateRegion(
                        key = "hips",
                        labelAr = "محيط الأرداف",
                        bodyCm = body.hipsCm,
                        garmentCm = garmentHips,
                        idealMin = body.hipsCm + minEase,
                        idealMax = body.hipsCm + maxEase,
                        tightThreshold = 2.0f,
                    )
                }

                input.inseamCm?.takeIf { it > 0f }?.let { garmentInseam ->
                    regions += evaluateRegion(
                        key = "inseam",
                        labelAr = "طول الساق الداخلي",
                        bodyCm = body.inseamCm,
                        garmentCm = garmentInseam,
                        idealMin = body.inseamCm - 2.0f,
                        idealMax = body.inseamCm + 3.0f,
                        tightThreshold = 3.5f,
                    )
                }

                input.outseamCm?.takeIf { it > 0f }?.let { garmentOutseam ->
                    regions += evaluateRegion(
                        key = "outseam",
                        labelAr = "الطول الكلي للسروال",
                        bodyCm = body.outseamCm,
                        garmentCm = garmentOutseam,
                        idealMin = body.outseamCm - 2.5f,
                        idealMax = body.outseamCm + 3.5f,
                        tightThreshold = 4.0f,
                    )
                }
            }

            MatcherGarmentType.SHOES -> {
                val effectiveFootCm = input.footLengthCm?.takeIf { it > 0f }
                    ?: input.shoeEu?.takeIf { it > 20f }?.let { eu ->
                        ((eu - 2f) * 2f / 3f * 10f).roundToInt() / 10f
                    }
                effectiveFootCm?.let { insoleCm ->
                    regions += evaluateRegion(
                        key = "foot",
                        labelAr = "طول القدم الداخلي",
                        bodyCm = body.footLengthCm,
                        garmentCm = insoleCm,
                        idealMin = body.footLengthCm + 0.4f,
                        idealMax = body.footLengthCm + 1.4f,
                        tightThreshold = 0.5f,
                    )
                }
            }
        }

        if (regions.isEmpty()) {
            return GarmentSizeMatchReport(
                overallVerdict = FitVerdict.PERFECT_MATCH,
                fitScore = 0,
                headlineAr = "أدخل رقماً واحداً على الأقل للمقارنة",
                summaryAr = "أدخل قياسات القطعة المعروضة أمامك لنقارنها فوراً مع قياسات جسمك المحفوظة.",
                regions = emptyList(),
            )
        }

        val score = computeOverallScore(regions)
        val tightest = regions.firstOrNull { it.verdict == FitVerdict.TOO_TIGHT }
        val slightlyTight = regions.firstOrNull { it.verdict == FitVerdict.SLIGHTLY_TIGHT }
        val tooLoose = regions.firstOrNull { it.verdict == FitVerdict.TOO_LOOSE }
        val slightlyLoose = regions.firstOrNull { it.verdict == FitVerdict.SLIGHTLY_LOOSE }

        val overallVerdict = when {
            tightest != null -> FitVerdict.TOO_TIGHT
            slightlyTight != null && score < 82 -> FitVerdict.SLIGHTLY_TIGHT
            tooLoose != null -> FitVerdict.TOO_LOOSE
            slightlyLoose != null && score < 88 -> FitVerdict.SLIGHTLY_LOOSE
            else -> FitVerdict.PERFECT_MATCH
        }

        val headline = when (overallVerdict) {
            FitVerdict.PERFECT_MATCH -> "تطابق مثالي بنسبة $score%"
            FitVerdict.SLIGHTLY_LOOSE -> "واسع قليلاً ومريح ($score%)"
            FitVerdict.TOO_LOOSE -> "المقاس أكبر من اللازم ($score%)"
            FitVerdict.SLIGHTLY_TIGHT -> "ضيق قليلاً عند ${slightlyTight?.regionLabelAr ?: "الجسم"}"
            FitVerdict.TOO_TIGHT -> "ضيق عند ${tightest?.regionLabelAr ?: "الجسم"} — يُنصح بمقاس أكبر"
        }

        val summary = when (overallVerdict) {
            FitVerdict.PERFECT_MATCH ->
                "هذه القطعة تلائم قياساتك مع هامش راحة مثالي لقصة «${fitPreference.labelAr.substringBefore(" ")}»."
            FitVerdict.SLIGHTLY_LOOSE ->
                "المقاس مريح ويعطي اتساعاً إضافياً لطيفاً، مناسب إذا كنت تفضل الإطلالة الفضفاضة."
            FitVerdict.TOO_LOOSE ->
                "جرّب مقاساً أصغر بدرجة للحصول على توازن أفضل على جسمك."
            FitVerdict.SLIGHTLY_TIGHT ->
                "قد تشعر ببعض الضيق عند ${slightlyTight?.regionLabelAr}؛ تأكد من مرونة القماش أو اختر مقاساً أكبر."
            FitVerdict.TOO_TIGHT ->
                "المقاس أصغر من قياسك في ${tightest?.regionLabelAr} بفارق واضح؛ ننصحك بالانتقال للمقاس الأكبر مباشرة."
        }

        return GarmentSizeMatchReport(
            overallVerdict = overallVerdict,
            fitScore = score,
            headlineAr = headline,
            summaryAr = summary,
            regions = regions,
        )
    }

    fun compareChart(
        body: BodyMeasurements,
        garmentType: MatcherGarmentType,
        rows: List<SizeChartRow>,
        fitPreference: FitPreference,
        convertedFromInches: Boolean,
        noticeAr: String,
    ): SizeChartComparisonReport {
        val evaluated = rows.map { row ->
            EvaluatedSizeRow(
                sizeLabel = row.sizeLabel,
                report = compare(body, garmentType, row.input, fitPreference),
            )
        }
        val best = evaluated
            .filter { it.report.regions.isNotEmpty() }
            .maxWithOrNull(
                compareBy<EvaluatedSizeRow> { it.report.overallVerdict != FitVerdict.TOO_TIGHT }
                    .thenBy { it.report.fitScore },
            )
        val marked = evaluated.map { row ->
            row.copy(isBestMatch = best != null && row.sizeLabel == best.sizeLabel)
        }
        return SizeChartComparisonReport(
            rows = marked,
            bestRow = marked.firstOrNull { it.isBestMatch },
            convertedFromInches = convertedFromInches,
            noticeAr = noticeAr,
        )
    }

    private fun evaluateRegion(
        key: String,
        labelAr: String,
        bodyCm: Float,
        garmentCm: Float,
        idealMin: Float,
        idealMax: Float,
        tightThreshold: Float,
    ): RegionFitResult {
        val idealCenter = (idealMin + idealMax) / 2f
        val deltaFromIdeal = ((garmentCm - idealCenter) * 10f).roundToInt() / 10f

        val verdict = when {
            garmentCm in idealMin..idealMax -> FitVerdict.PERFECT_MATCH
            garmentCm < idealMin - tightThreshold -> FitVerdict.TOO_TIGHT
            garmentCm < idealMin -> FitVerdict.SLIGHTLY_TIGHT
            garmentCm <= idealMax + 5.5f -> FitVerdict.SLIGHTLY_LOOSE
            else -> FitVerdict.TOO_LOOSE
        }

        val advice = when (verdict) {
            FitVerdict.PERFECT_MATCH -> "مثالي ومريح تماماً"
            FitVerdict.SLIGHTLY_LOOSE -> "واسع قليلاً (+${((garmentCm - idealMax) * 10).roundToInt() / 10f} سم)"
            FitVerdict.TOO_LOOSE -> "واسع جداً (+${((garmentCm - idealMax) * 10).roundToInt() / 10f} سم)"
            FitVerdict.SLIGHTLY_TIGHT -> "ضيق قليلاً (-${((idealMin - garmentCm) * 10).roundToInt() / 10f} سم)"
            FitVerdict.TOO_TIGHT -> "ضيق غير مريح (-${((idealMin - garmentCm) * 10).roundToInt() / 10f} سم)"
        }

        return RegionFitResult(
            key = key,
            regionLabelAr = labelAr,
            bodyCm = bodyCm,
            garmentCm = garmentCm,
            idealMinCm = (idealMin * 10f).roundToInt() / 10f,
            idealMaxCm = (idealMax * 10f).roundToInt() / 10f,
            deltaCm = deltaFromIdeal,
            verdict = verdict,
            adviceAr = advice,
        )
    }

    private fun computeOverallScore(regions: List<RegionFitResult>): Int {
        val scores = regions.map { region ->
            when (region.verdict) {
                FitVerdict.PERFECT_MATCH -> {
                    val halfRange = ((region.idealMaxCm - region.idealMinCm) / 2f).coerceAtLeast(1f)
                    val closeness = (1f - (abs(region.deltaCm) / halfRange).coerceIn(0f, 1f))
                    (92f + closeness * 8f).roundToInt()
                }
                FitVerdict.SLIGHTLY_LOOSE -> 83
                FitVerdict.SLIGHTLY_TIGHT -> 74
                FitVerdict.TOO_LOOSE -> 60
                FitVerdict.TOO_TIGHT -> 42
            }
        }
        return scores.average().roundToInt().coerceIn(20, 100)
    }
}
