package com.khizana.app.domain.usecase

import com.khizana.app.domain.model.Garment
import com.khizana.app.domain.model.WashStatus
import javax.inject.Inject
import kotlin.math.roundToInt

enum class ColorSortGroup(val labelAr: String) {
    LIGHTS("فاتحة وبيضاء"),
    DARKS("داكنة وسوداء"),
    COLORS("ملونة"),
}

data class LaundryBatchSuggestion(
    val key: String,
    val titleAr: String,
    val washTempCelsius: Int,
    val allowBleach: Boolean,
    val dryCleanOnly: Boolean,
    val colorGroup: ColorSortGroup,
    val garments: List<Garment>,
) {
    val isReadyForWashNotification: Boolean get() = garments.size >= 3
}

/**
 * Pure domain engine calculating garment wear increments, automatic [WashStatus.NEEDS_WASH]
 * transitions, condition/lifespan degradation (`0..100%`), damage note impact, and compatible
 * smart laundry batches for notifications.
 */
class GarmentCareEngine @Inject constructor() {

    fun recordWear(garment: Garment): Garment {
        val current = garment.lifecycleState
        val newWearsSinceWash = current.wearsSinceLastWash + 1
        val newTotalWears = current.totalWearsCount + 1
        val limit = garment.careProfile.maxWearsBeforeWash.coerceAtLeast(1)

        val nextStatus = if (newWearsSinceWash >= limit) {
            WashStatus.NEEDS_WASH
        } else {
            WashStatus.CLEAN
        }

        val score = calculateConditionScore(
            totalWears = newTotalWears,
            totalWashes = current.totalWashCount,
            estimatedMaxLifespanWears = garment.careProfile.estimatedMaxLifespanWears,
            damageNotesCount = current.damageNotes.size,
        )

        return garment.copy(
            lifecycleState = current.copy(
                washStatus = nextStatus,
                wearsSinceLastWash = newWearsSinceWash,
                totalWearsCount = newTotalWears,
                conditionScore = score,
            ),
        )
    }

    fun markInLaundry(garment: Garment): Garment = garment.copy(
        lifecycleState = garment.lifecycleState.copy(washStatus = WashStatus.IN_LAUNDRY),
    )

    fun markWashedClean(garment: Garment): Garment {
        val current = garment.lifecycleState
        val newTotalWashes = current.totalWashCount + 1
        val score = calculateConditionScore(
            totalWears = current.totalWearsCount,
            totalWashes = newTotalWashes,
            estimatedMaxLifespanWears = garment.careProfile.estimatedMaxLifespanWears,
            damageNotesCount = current.damageNotes.size,
        )
        return garment.copy(
            lifecycleState = current.copy(
                washStatus = WashStatus.CLEAN,
                wearsSinceLastWash = 0,
                totalWashCount = newTotalWashes,
                conditionScore = score,
            ),
        )
    }

    fun addDamageNote(garment: Garment, note: String): Garment {
        val cleanNote = note.trim()
        if (cleanNote.isEmpty()) return garment
        val current = garment.lifecycleState
        val updatedNotes = (current.damageNotes + cleanNote).distinct()
        val score = calculateConditionScore(
            totalWears = current.totalWearsCount,
            totalWashes = current.totalWashCount,
            estimatedMaxLifespanWears = garment.careProfile.estimatedMaxLifespanWears,
            damageNotesCount = updatedNotes.size,
        )
        return garment.copy(
            lifecycleState = current.copy(
                damageNotes = updatedNotes,
                conditionScore = score,
            ),
        )
    }

    fun removeDamageNote(garment: Garment, note: String): Garment {
        val current = garment.lifecycleState
        val updatedNotes = current.damageNotes.filterNot { it == note }
        val score = calculateConditionScore(
            totalWears = current.totalWearsCount,
            totalWashes = current.totalWashCount,
            estimatedMaxLifespanWears = garment.careProfile.estimatedMaxLifespanWears,
            damageNotesCount = updatedNotes.size,
        )
        return garment.copy(
            lifecycleState = current.copy(
                damageNotes = updatedNotes,
                conditionScore = score,
            ),
        )
    }

    fun calculateConditionScore(
        totalWears: Int,
        totalWashes: Int,
        estimatedMaxLifespanWears: Int,
        damageNotesCount: Int,
    ): Int {
        val maxLifespan = estimatedMaxLifespanWears.coerceAtLeast(20).toFloat()
        val wearDepreciation = (totalWears / maxLifespan) * 65f
        val washDepreciation = totalWashes * 0.45f
        val damagePenalty = damageNotesCount * 9f
        return (100f - wearDepreciation - washDepreciation - damagePenalty)
            .roundToInt()
            .coerceIn(5, 100)
    }

    fun groupSmartLaundryBatches(garments: List<Garment>): List<LaundryBatchSuggestion> {
        val pending = garments.filter { it.lifecycleState.washStatus == WashStatus.NEEDS_WASH }
        if (pending.isEmpty()) return emptyList()

        return pending.groupBy { garment ->
            val care = garment.careProfile
            val colorGroup = sortColorGroup(garment.colorFamily)
            val temp = if (care.dryCleanOnly) 0 else care.washTempCelsius
            "${care.dryCleanOnly}_${temp}_${care.allowBleach}_${colorGroup.name}"
        }.map { (key, list) ->
            val sample = list.first()
            val care = sample.careProfile
            val colorGroup = sortColorGroup(sample.colorFamily)
            val title = if (care.dryCleanOnly) {
                "تنظيف جاف (${list.size} قطع)"
            } else {
                val bleachSuffix = if (care.allowBleach) "مع إمكانية التبييض" else "بدون مبيض"
                "غسلة ${colorGroup.labelAr} • \u2066${care.washTempCelsius}°C\u2069 ($bleachSuffix)"
            }
            LaundryBatchSuggestion(
                key = key,
                titleAr = title,
                washTempCelsius = care.washTempCelsius,
                allowBleach = care.allowBleach,
                dryCleanOnly = care.dryCleanOnly,
                colorGroup = colorGroup,
                garments = list,
            )
        }.sortedByDescending { it.garments.size }
    }

    private fun sortColorGroup(colorFamily: String): ColorSortGroup = when (colorFamily.uppercase()) {
        "WHITE", "IVORY", "BEIGE", "CREAM", "YELLOW" -> ColorSortGroup.LIGHTS
        "BLACK", "NAVY", "CHARCOAL", "BROWN" -> ColorSortGroup.DARKS
        else -> ColorSortGroup.COLORS
    }
}
