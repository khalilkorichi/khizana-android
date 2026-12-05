package com.khizana.app.domain.model

import kotlinx.serialization.Serializable

/**
 * Exact body measurements in centimeters (cm), matching
 * Firestore document `users/{uid}/measurements/body_profile`.
 */
@Serializable
data class BodyMeasurements(
    val standardTopSize: String = "M",
    val standardBottomSize: String = "30",
    val shoeSizeEu: Float = 41f,
    val neckCm: Float = 38f,
    val shoulderWidthCm: Float = 44.5f,
    val chestCm: Float = 94f,
    val waistCm: Float = 78f,
    val hipsCm: Float = 92f,
    val sleeveLengthCm: Float = 61f,
    val torsoLengthCm: Float = 68f,
    val inseamCm: Float = 76f,
    val outseamCm: Float = 98f,
    val thighCm: Float = 54f,
    val footLengthCm: Float = 26f,
    val lastCalibratedAt: Long = 0L,
)
