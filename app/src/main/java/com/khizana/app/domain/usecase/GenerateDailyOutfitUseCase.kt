package com.khizana.app.domain.usecase

import com.khizana.app.data.weather.WeatherSnapshot
import com.khizana.app.domain.model.Garment
import com.khizana.app.domain.model.GarmentCategory
import com.khizana.app.domain.model.Gender
import com.khizana.app.domain.model.OccasionTag
import com.khizana.app.domain.model.SeasonTag
import com.khizana.app.domain.model.WashStatus
import javax.inject.Inject
import kotlin.math.roundToInt

data class DailyOutfitRecommendation(
    val id: String,
    val titleAr: String,
    val harmonyBadgeAr: String,
    val reasonAr: String,
    val weatherAdviceAr: String,
    val harmonyScore: Int,
    val garments: List<Garment>,
)

data class DailyStylistResult(
    val recommendations: List<DailyOutfitRecommendation>,
    val excludedCount: Int,
    val eligibleCount: Int,
)

/**
 * Generates up to 3 weather-aware, occasion-specific, color-harmonized daily outfit
 * recommendations strictly from clean, wearable garments (`CLEAN` and `conditionScore >= 30`).
 */
class GenerateDailyOutfitUseCase @Inject constructor() {

    fun generate(
        allGarments: List<Garment>,
        weather: WeatherSnapshot,
        occasion: OccasionTag,
        gender: Gender,
    ): DailyStylistResult {
        val eligible = allGarments.filter { garment ->
            garment.lifecycleState.washStatus == WashStatus.CLEAN &&
                garment.lifecycleState.conditionScore >= 30
        }
        val excludedCount = (allGarments.size - eligible.size).coerceAtLeast(0)
        if (eligible.isEmpty()) {
            return DailyStylistResult(emptyList(), excludedCount, 0)
        }

        val targetSeason = when {
            weather.currentTempC < 16f -> SeasonTag.WINTER
            weather.currentTempC >= 28f -> SeasonTag.SUMMER
            weather.currentTempC in 16f..21f -> SeasonTag.AUTUMN
            else -> SeasonTag.SPRING
        }

        val byCat = eligible.groupBy { it.category }
        val tops = rankPool(byCat[GarmentCategory.TOPS].orEmpty(), occasion, targetSeason, weather)
        val bottoms = rankPool(byCat[GarmentCategory.BOTTOMS].orEmpty(), occasion, targetSeason, weather)
        val dresses = if (gender == Gender.FEMALE) {
            rankPool(byCat[GarmentCategory.DRESSES].orEmpty(), occasion, targetSeason, weather)
        } else {
            emptyList()
        }
        val outerwear = rankPool(byCat[GarmentCategory.OUTERWEAR].orEmpty(), occasion, targetSeason, weather)
        val shoes = rankPool(byCat[GarmentCategory.SHOES].orEmpty(), occasion, targetSeason, weather)
        val accessories = rankPool(byCat[GarmentCategory.ACCESSORIES].orEmpty(), occasion, targetSeason, weather)

        val needsOuterwear = weather.isCold || weather.isRainLikely
        val optionalOuterwear = !weather.isHot && weather.currentTempC <= 22f

        val candidates = mutableListOf<ScoredCandidate>()

        // 1. Dress-based outfits for Female wardrobe
        dresses.take(3).forEachIndexed { idx, dress ->
            val items = mutableListOf(dress)
            val chosenOuter = outerwear.getOrNull(idx % outerwear.size.coerceAtLeast(1))
            if (chosenOuter != null && (needsOuterwear || (optionalOuterwear && idx == 0))) {
                items += chosenOuter
            }
            shoes.getOrNull(idx % shoes.size.coerceAtLeast(1))?.let { items += it }
            accessories.getOrNull(idx % accessories.size.coerceAtLeast(1))?.let { items += it }
            candidates += evaluateCandidate(items, occasion, weather, idx)
        }

        // 2. Top + Bottom combinations
        tops.take(4).forEachIndexed { tIdx, top ->
            bottoms.take(3).forEachIndexed { bIdx, bottom ->
                val items = mutableListOf(top, bottom)
                val outerPool = outerwear
                if (outerPool.isNotEmpty() && (needsOuterwear || (optionalOuterwear && (tIdx + bIdx) % 2 == 0))) {
                    items += outerPool[(tIdx + bIdx) % outerPool.size]
                }
                if (shoes.isNotEmpty()) {
                    items += shoes[(tIdx + bIdx) % shoes.size]
                }
                if (accessories.isNotEmpty() && (tIdx + bIdx) % 2 == 0) {
                    items += accessories[tIdx % accessories.size]
                }
                candidates += evaluateCandidate(items, occasion, weather, tIdx * 3 + bIdx)
            }
        }

        // Fallback if user has only tops or only bottoms
        if (candidates.isEmpty()) {
            val singleItems = buildList {
                tops.firstOrNull()?.let { add(it) }
                bottoms.firstOrNull()?.let { add(it) }
                outerwear.firstOrNull()?.let { add(it) }
                shoes.firstOrNull()?.let { add(it) }
            }
            if (singleItems.isNotEmpty()) {
                candidates += evaluateCandidate(singleItems, occasion, weather, 0)
            }
        }

        // Select top 3 distinct recommendations maximizing diversity
        val sorted = candidates.sortedByDescending { it.score }
        val picked = mutableListOf<ScoredCandidate>()
        for (cand in sorted) {
            if (picked.size >= 3) break
            val sig = cand.garments.map { it.id }.toSet()
            val alreadySame = picked.any { it.garments.map { g -> g.id }.toSet() == sig }
            if (!alreadySame) {
                picked += cand
            }
        }

        val titles = listOf(
            "الخيار الأمثل لليوم",
            "إطلالة متوازنة وأنيقة",
            "خيار بديل عصري",
        )

        val finalRecs = picked.mapIndexed { idx, cand ->
            DailyOutfitRecommendation(
                id = "rec_${occasion.name}_${idx}",
                titleAr = titles.getOrElse(idx) { "تنسيق مقترح ${idx + 1}" },
                harmonyBadgeAr = cand.harmonyLabelAr,
                reasonAr = cand.reasonAr,
                weatherAdviceAr = buildWeatherTip(weather, cand.garments.any { it.category == GarmentCategory.OUTERWEAR }),
                harmonyScore = cand.score.roundToInt().coerceIn(68, 99),
                garments = cand.garments,
            )
        }

        return DailyStylistResult(
            recommendations = finalRecs,
            excludedCount = excludedCount,
            eligibleCount = eligible.size,
        )
    }

    private fun rankPool(
        pool: List<Garment>,
        occasion: OccasionTag,
        season: SeasonTag,
        weather: WeatherSnapshot,
    ): List<Garment> = pool.sortedByDescending { g ->
        var score = 50f
        if (occasion in g.occasionTags) score += 22f
        if (season in g.seasonTags || SeasonTag.ALL_YEAR in g.seasonTags) score += 16f
        if (weather.isHot && g.colorFamily.uppercase() in LightColors) score += 10f
        if (weather.isHot && g.careProfile.fabricComposition.contains("قطن") || g.careProfile.fabricComposition.contains("كتان")) {
            score += 6f
        }
        if (weather.isCold && g.category == GarmentCategory.OUTERWEAR) score += 14f
        score += (g.lifecycleState.conditionScore / 10f)
        score
    }

    private fun evaluateCandidate(
        items: List<Garment>,
        occasion: OccasionTag,
        weather: WeatherSnapshot,
        seed: Int,
    ): ScoredCandidate {
        val families = items.map { it.colorFamily.uppercase() }
        val neutrals = families.count { it in NeutralColors }
        val accents = families.filterNot { it in NeutralColors }.distinct()

        val (harmonyScore, harmonyLabel, harmonyReason) = when {
            accents.isEmpty() && families.distinct().size >= 2 -> Triple(
                94f,
                "تناغم محايد فاخر",
                "مزج هادئ بين الدرجات المحايدة يمنحك مظهراً متزناً ومناسباً لمناسبة «${occasion.labelAr}».",
            )
            accents.size == 1 && neutrals >= 1 -> Triple(
                96f,
                "محايد + لون بارز",
                "قاعدة ألوان محايدة تبرز جمال القطعة الملونة بأناقة واضحة بدون ازدحام بصري.",
            )
            families.distinct().size == 1 -> Triple(
                89f,
                "تدرج أحادي عصري",
                "إطلالة أحادية اللون تمنح انسيابية وطولاً بصرياً أنيقاً.",
            )
            accents.size == 2 && areComplementary(accents[0], accents[1]) -> Triple(
                92f,
                "تباين لوني متكامل",
                "تناسق مدروس بين لونين متكاملين يعطي حيوية واضحة لإطلالتك.",
            )
            else -> Triple(
                82f,
                "تنسيق متجدد",
                "توليفة عملية ومريحة من قطع خزانتك النظيفة الجاهزة للارتداء.",
            )
        }

        val occasionHits = items.count { occasion in it.occasionTags }
        val occasionBonus = (occasionHits.toFloat() / items.size.coerceAtLeast(1)) * 6f
        val weatherPenalty = if (weather.isCold && items.none { it.category == GarmentCategory.OUTERWEAR }) -10f else 0f
        val total = (harmonyScore + occasionBonus + weatherPenalty - seed * 0.4f).coerceIn(65f, 99f)

        return ScoredCandidate(
            garments = items,
            score = total,
            harmonyLabelAr = harmonyLabel,
            reasonAr = harmonyReason,
        )
    }

    private fun areComplementary(a: String, b: String): Boolean {
        val pair = setOf(a, b)
        return pair == setOf("BLUE", "BEIGE") ||
            pair == setOf("BLUE", "BROWN") ||
            pair == setOf("NAVY", "BEIGE") ||
            pair == setOf("GREEN", "BEIGE") ||
            pair == setOf("GREEN", "BROWN") ||
            pair == setOf("RED", "NAVY")
    }

    private fun buildWeatherTip(weather: WeatherSnapshot, hasOuterwear: Boolean): String = when {
        weather.isRainLikely ->
            "احتمال الأمطار ${weather.rainProbabilityPct}% — طبقة خارجية وحذاء مغلق خيار مثالي اليوم."
        weather.isCold && hasOuterwear ->
            "الأجواء باردة (\u2066${weather.currentTempC.roundToInt()}°C\u2069) — تم تضمين طبقة خارجية دافئة لحمايتك."
        weather.isCold ->
            "الأجواء باردة (\u2066${weather.currentTempC.roundToInt()}°C\u2069) — يُنصح بإضافة جاكيت دافئ قبل الخروج."
        weather.isHot ->
            "طقس دافئ إلى حار (\u2066${weather.currentTempC.roundToInt()}°C\u2069) — قطع خفيفة ومريحة للتهوية."
        else ->
            "أجواء معتدلة (\u2066${weather.currentTempC.roundToInt()}°C\u2069) — توازن مثالي للراحة طوال اليوم."
    }

    private data class ScoredCandidate(
        val garments: List<Garment>,
        val score: Float,
        val harmonyLabelAr: String,
        val reasonAr: String,
    )

    companion object {
        private val NeutralColors = setOf("WHITE", "BLACK", "GRAY", "GREY", "BEIGE", "NAVY", "IVORY", "CHARCOAL", "BROWN")
        private val LightColors = setOf("WHITE", "BEIGE", "IVORY", "CREAM", "YELLOW", "GRAY")
    }
}
