package com.khizana.app.domain.usecase

import com.khizana.app.data.weather.WeatherSnapshot
import com.khizana.app.domain.model.Garment
import com.khizana.app.domain.model.GarmentCategory
import com.khizana.app.domain.model.Gender
import com.khizana.app.domain.model.OccasionTag
import com.khizana.app.domain.model.WashStatus
import javax.inject.Inject
import kotlin.math.ceil

enum class TripPurpose(val labelAr: String) {
    LEISURE("سياحة واستكشاف"),
    BUSINESS("رحلة عمل"),
    BEACH("شاطئ واستجمام"),
    COLD_WEATHER("طقس بارد / شتوي"),
}

enum class PackingSection(val labelAr: String) {
    CORE_CLOTHING("ملابس أساسية (خزانة كبسولية)"),
    FOOTWEAR("الأحذية"),
    ACCESSORIES_AND_CARE("إكسسوارات ومستلزمات عناية"),
}

data class TravelChecklistItem(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val section: PackingSection,
    val garment: Garment? = null,
    val isMissingFromCloset: Boolean = false,
    val isPacked: Boolean = false,
)

data class TravelBagPlan(
    val destinationAr: String,
    val days: Int,
    val tripTypeLabelAr: String,
    val purpose: TripPurpose,
    val weather: WeatherSnapshot,
    val items: List<TravelChecklistItem>,
    val mixAndMatchOutfitsCount: Int,
    val summaryNoteAr: String,
) {
    val packedCount: Int get() = items.count { it.isPacked }
    val progressFraction: Float
        get() = if (items.isEmpty()) 0f else packedCount.toFloat() / items.size.toFloat()
}

/**
 * Smart Capsule Travel Bag planner supporting short trips (1–3 days)
 * and long trips (4–21 days), adapting garment counts to destination weather forecast.
 */
class GenerateTravelBagUseCase @Inject constructor() {

    fun generate(
        allGarments: List<Garment>,
        destinationAr: String,
        days: Int,
        purpose: TripPurpose,
        weather: WeatherSnapshot,
        gender: Gender,
    ): TravelBagPlan {
        val clampedDays = days.coerceIn(1, 21)
        val isShortTrip = clampedDays <= 3
        val tripTypeLabel = if (isShortTrip) "تنقل سريع ($clampedDays أيام)" else "سفر طويل ($clampedDays يوماً)"

        val cleanPool = allGarments.filter {
            it.lifecycleState.washStatus == WashStatus.CLEAN && it.lifecycleState.conditionScore >= 30
        }
        val preferredOccasions = when (purpose) {
            TripPurpose.BUSINESS -> setOf(OccasionTag.WORK, OccasionTag.FORMAL, OccasionTag.SMART_CASUAL)
            TripPurpose.BEACH -> setOf(OccasionTag.CASUAL, OccasionTag.SPORT)
            TripPurpose.COLD_WEATHER -> setOf(OccasionTag.CASUAL, OccasionTag.SMART_CASUAL)
            TripPurpose.LEISURE -> setOf(OccasionTag.CASUAL, OccasionTag.SMART_CASUAL, OccasionTag.SPORT)
        }

        val minForecastTemp = weather.dailyForecast.minOfOrNull { it.minTempC } ?: weather.lowTempC
        val maxRainProb = weather.dailyForecast.maxOfOrNull { it.rainProbabilityPct } ?: weather.rainProbabilityPct
        val isColdDest = purpose == TripPurpose.COLD_WEATHER || minForecastTemp < 16f
        val isRainyDest = maxRainProb >= 45

        // Capsule formula: maximum outfit combinations at minimum luggage weight
        val targetTops = when {
            clampedDays <= 2 -> 2
            clampedDays <= 4 -> 3
            clampedDays <= 7 -> 5
            else -> 6
        }
        val targetBottoms = when {
            clampedDays <= 3 -> 2
            clampedDays <= 7 -> 3
            else -> 4
        }
        val targetOuterwear = if (isColdDest || isRainyDest) (if (clampedDays >= 7) 2 else 1) else if (clampedDays >= 5) 1 else 0
        val targetDresses = if (gender == Gender.FEMALE) (if (clampedDays >= 4) 2 else 1) else 0
        val targetShoes = if (clampedDays <= 3 && purpose != TripPurpose.BUSINESS) 1 else 2

        fun pickCategory(cat: GarmentCategory, limit: Int): List<Garment> {
            if (limit <= 0) return emptyList()
            return cleanPool
                .filter { it.category == cat }
                .sortedByDescending { g ->
                    var score = 50
                    if (g.occasionTags.any { it in preferredOccasions }) score += 25
                    if (g.colorFamily.uppercase() in NeutralCapsuleColors) score += 15 // Neutral mixes with everything!
                    score += g.lifecycleState.conditionScore / 5
                    score
                }
                .take(limit)
        }

        val pickedTops = pickCategory(GarmentCategory.TOPS, targetTops)
        val pickedBottoms = pickCategory(GarmentCategory.BOTTOMS, targetBottoms)
        val pickedOuterwear = pickCategory(GarmentCategory.OUTERWEAR, targetOuterwear)
        val pickedDresses = pickCategory(GarmentCategory.DRESSES, targetDresses)
        val pickedShoes = pickCategory(GarmentCategory.SHOES, targetShoes)
        val pickedAccessories = pickCategory(GarmentCategory.ACCESSORIES, 2)

        val checklist = mutableListOf<TravelChecklistItem>()

        // Section 1: Core Capsule Clothing
        (pickedTops + pickedBottoms + pickedDresses + pickedOuterwear).forEach { garment ->
            checklist += TravelChecklistItem(
                id = "garment_${garment.id}",
                titleAr = garment.name,
                subtitleAr = "${garment.category.labelFor(gender)} • مقاس ${garment.sizeLabel}",
                section = PackingSection.CORE_CLOTHING,
                garment = garment,
            )
        }

        // Fill smart suggestion rows if closet lacks needed cold/business pieces
        if (targetOuterwear > pickedOuterwear.size) {
            checklist += TravelChecklistItem(
                id = "suggest_outerwear",
                titleAr = if (isRainyDest) "جاكيت مقاوم للمطر / معطف" else "جاكيت دافئ للأجواء الباردة",
                subtitleAr = "قطعة موصى بها حسب طقس $destinationAr",
                section = PackingSection.CORE_CLOTHING,
                isMissingFromCloset = true,
            )
        }
        val underwearCount = clampedDays.coerceAtMost(8) + 1
        checklist += TravelChecklistItem(
            id = "essential_basics",
            titleAr = "ملابس داخلية وجوارب ($underwearCount أطقم)",
            subtitleAr = if (clampedDays > 8) "يكفي لأسبوع مع دورة غسيل سريعة" else "تكفي كامل مدة الرحلة مع قطعة احتياطية",
            section = PackingSection.CORE_CLOTHING,
        )
        checklist += TravelChecklistItem(
            id = "essential_sleepwear",
            titleAr = if (clampedDays >= 6) "طقمي نوم مريحين" else "طقم نوم مريح",
            subtitleAr = "حسب درجة حرارة الفندق والطقس",
            section = PackingSection.CORE_CLOTHING,
        )

        // Section 2: Footwear
        pickedShoes.forEach { shoe ->
            checklist += TravelChecklistItem(
                id = "shoe_${shoe.id}",
                titleAr = shoe.name,
                subtitleAr = "حذاء نظيف • مقاس ${shoe.sizeLabel}",
                section = PackingSection.FOOTWEAR,
                garment = shoe,
            )
        }
        if (pickedShoes.isEmpty()) {
            checklist += TravelChecklistItem(
                id = "suggest_shoe",
                titleAr = "حذاء مشي مريح",
                subtitleAr = "قطعة أساسية مفقودة من القطع النظيفة",
                section = PackingSection.FOOTWEAR,
                isMissingFromCloset = true,
            )
        }

        // Section 3: Accessories & Care Essentials
        pickedAccessories.forEach { acc ->
            checklist += TravelChecklistItem(
                id = "acc_${acc.id}",
                titleAr = acc.name,
                subtitleAr = "إكسسوار متناسق مع الحقيبة",
                section = PackingSection.ACCESSORIES_AND_CARE,
                garment = acc,
            )
        }
        if (isRainyDest) {
            checklist += TravelChecklistItem(
                id = "care_umbrella",
                titleAr = "مظلة مدمجة قابلة للطي",
                subtitleAr = "احتمال الأمطار في $destinationAr يصل إلى $maxRainProb%",
                section = PackingSection.ACCESSORIES_AND_CARE,
            )
        }
        if (purpose == TripPurpose.BEACH || weather.highTempC >= 27f) {
            checklist += TravelChecklistItem(
                id = "care_sun",
                titleAr = "نظارة شمسية وواقي شمس",
                subtitleAr = "أجواء مشمسة تصل إلى \u2066${weather.highTempC.toInt()}°C\u2069",
                section = PackingSection.ACCESSORIES_AND_CARE,
            )
        }
        checklist += TravelChecklistItem(
            id = "care_laundry_bag",
            titleAr = "كيس فصل الملابس المتسخة + مزيل بقع فوري",
            subtitleAr = "يحافظ على نظافة بقية الحقيبة",
            section = PackingSection.ACCESSORIES_AND_CARE,
        )
        if (clampedDays >= 5 || purpose == TripPurpose.BUSINESS) {
            checklist += TravelChecklistItem(
                id = "care_steamer",
                titleAr = "بخاخ فرد التجاعيد أو كاوية سفر صغيرة",
                subtitleAr = "للحفاظ على أناقة الملابس في السفر",
                section = PackingSection.ACCESSORIES_AND_CARE,
            )
        }

        val capsuleCombinations = (pickedTops.size.coerceAtLeast(1) * pickedBottoms.size.coerceAtLeast(1)) + pickedDresses.size
        val summaryNote = if (clampedDays > 7) {
            val washes = ceil(clampedDays / 7.0).toInt()
            "خزانة كبسولية ذكية تكفي $capsuleCombinations إطلالة متنوعة بوزن خفيف (تخطيط لغسلة واحدة كل أسبوع تقريباً — $washes دورات)."
        } else {
            "خزانة كبسولية قابلة للتبديل تمنحك $capsuleCombinations إطلالة مختلفة بأقل عدد قطع في الحقيبة."
        }

        return TravelBagPlan(
            destinationAr = destinationAr,
            days = clampedDays,
            tripTypeLabelAr = tripTypeLabel,
            purpose = purpose,
            weather = weather,
            items = checklist,
            mixAndMatchOutfitsCount = capsuleCombinations,
            summaryNoteAr = summaryNote,
        )
    }

    companion object {
        private val NeutralCapsuleColors = setOf("WHITE", "BLACK", "GRAY", "GREY", "BEIGE", "NAVY", "BROWN")
    }
}
