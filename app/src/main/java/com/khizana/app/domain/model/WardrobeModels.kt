package com.khizana.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class GarmentCategory(
    val labelMaleAr: String,
    val labelFemaleAr: String,
    val materialSlotName: String,
) {
    TOPS("قمصان", "بلوزات", "mat_top"),
    BOTTOMS("سراويل", "سراويل وتنانير", "mat_bottoms"),
    OUTERWEAR("جاكيتات", "عبايات ومعاطف", "mat_outerwear"),
    DRESSES("فساتين", "فساتين", "mat_top"),
    SHOES("أحذية", "أحذية", "mat_shoes"),
    ACCESSORIES("إكسسوارات", "حقائب وإكسسوارات", "mat_cap");

    fun labelFor(gender: Gender): String =
        if (gender == Gender.MALE) labelMaleAr else labelFemaleAr

    companion object {
        fun closetTabsFor(gender: Gender): List<GarmentCategory> = when (gender) {
            Gender.MALE -> listOf(TOPS, BOTTOMS, OUTERWEAR, SHOES, ACCESSORIES)
            Gender.FEMALE -> listOf(TOPS, BOTTOMS, DRESSES, OUTERWEAR, SHOES, ACCESSORIES)
        }
    }
}

@Serializable
enum class WashStatus(val labelAr: String) {
    CLEAN("نظيف"),
    NEEDS_WASH("يحتاج غسيل"),
    IN_LAUNDRY("في الغسيل"),
}

@Serializable
enum class SeasonTag(val labelAr: String) {
    SPRING("ربيعي"),
    SUMMER("صيفي"),
    AUTUMN("خريفي"),
    WINTER("شتوي"),
    ALL_YEAR("طوال العام"),
}

@Serializable
enum class OccasionTag(val labelAr: String) {
    CASUAL("يومي"),
    WORK("عمل"),
    SMART_CASUAL("أنيق غير رسمي"),
    FORMAL("رسمي"),
    SPORT("رياضي"),
    EVENING("سهرة"),
}

@Serializable
data class GarmentDimensionsCm(
    val chestCm: Float? = null,
    val shoulderCm: Float? = null,
    val waistCm: Float? = null,
    val lengthCm: Float? = null,
)

@Serializable
data class CareProfile(
    val fabricComposition: String = "قطن 100%",
    val washTempCelsius: Int = 30,
    val washCycle: String = "GENTLE",
    val allowBleach: Boolean = false,
    val tumbleDry: Boolean = false,
    val ironTemp: String = "MEDIUM",
    val dryCleanOnly: Boolean = false,
    val maxWearsBeforeWash: Int = 2,
    val estimatedMaxLifespanWears: Int = 80,
)

@Serializable
data class GarmentLifecycleState(
    val washStatus: WashStatus = WashStatus.CLEAN,
    val wearsSinceLastWash: Int = 0,
    val totalWearsCount: Int = 0,
    val totalWashCount: Int = 0,
    val conditionScore: Int = 100,
    val damageNotes: List<String> = emptyList(),
)

/**
 * Matches `users/{uid}/wardrobe/{garmentId}` in `docs/02-FIRESTORE-AND-STORAGE-SCHEMA.md`.
 */
@Serializable
data class Garment(
    val id: String = "",
    val name: String = "",
    val genderCategory: String = "UNISEX",
    val category: GarmentCategory = GarmentCategory.TOPS,
    val subCategory: String = "TSHIRT",
    val brand: String = "",
    val sizeLabel: String = "M",
    val dimensionsCm: GarmentDimensionsCm = GarmentDimensionsCm(),
    val primaryColorHex: String = "#3A4EFB",
    val colorFamily: String = "BLUE",
    val seasonTags: List<SeasonTag> = listOf(SeasonTag.ALL_YEAR),
    val occasionTags: List<OccasionTag> = listOf(OccasionTag.CASUAL),
    val imageUrl: String? = null,
    val imageSource: String = "CATALOG_STARTER",
    val avatarOverlayAssetId: String = "",
    val careProfile: CareProfile = CareProfile(),
    val lifecycleState: GarmentLifecycleState = GarmentLifecycleState(),
    val createdAt: Long = 0L,
)

/**
 * Matches `users/{uid}/outfits/{outfitId}` in `docs/02-FIRESTORE-AND-STORAGE-SCHEMA.md`.
 */
@Serializable
data class Outfit(
    val id: String = "",
    val name: String = "",
    val garmentIds: List<String> = emptyList(),
    val occasion: OccasionTag = OccasionTag.CASUAL,
    val minTempCelsius: Int = 16,
    val maxTempCelsius: Int = 26,
    val previewSnapshotUrl: String? = null,
    val timesWorn: Int = 0,
    val lastWornAt: Long = 0L,
    val createdAt: Long = 0L,
)
