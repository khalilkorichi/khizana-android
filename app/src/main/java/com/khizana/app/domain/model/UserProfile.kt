package com.khizana.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class Gender(val labelAr: String, val subtitleAr: String) {
    MALE(labelAr = "رجال", subtitleAr = "قمصان، سراويل، جاكيتات، أحذية وإكسسوارات"),
    FEMALE(labelAr = "نساء", subtitleAr = "بلوزات، فساتين، عبايات، تنانير وحقائب"),
}

@Serializable
enum class FitPreference(
    val labelAr: String,
    val descriptionAr: String,
    val chestEaseCm: Float,
    val waistEaseCm: Float,
) {
    SLIM(
        labelAr = "ضيق (Slim)",
        descriptionAr = "محدد على الجسم",
        chestEaseCm = 4f,
        waistEaseCm = 2f,
    ),
    REGULAR(
        labelAr = "قياسي (Regular)",
        descriptionAr = "مريح ومتوازن",
        chestEaseCm = 8f,
        waistEaseCm = 4f,
    ),
    OVERSIZED(
        labelAr = "واسع (Oversized)",
        descriptionAr = "فضفاض وعصري",
        chestEaseCm = 14f,
        waistEaseCm = 8f,
    ),
}

@Serializable
enum class BodyBuild(val labelAr: String) {
    SLIM("نحيف"),
    ATHLETIC("رياضي"),
    REGULAR("متوسط"),
    CURVY("ممتلئ متناسق"),
    BROAD("عريض الأكتاف"),
}

/**
 * Fine-tuning anatomical morph target weights (`0.0f..1.0f`, neutral center = `0.5f`).
 * Mapped directly to glTF BlendShapes / MorphTargets when supported by the 3D character rig.
 */
@Serializable
data class AvatarMorphWeights(
    val faceWidth: Float = 0.5f,
    val jawSharpness: Float = 0.5f,
    val chinLength: Float = 0.5f,
    val eyeSize: Float = 0.5f,
    val eyeSpacing: Float = 0.5f,
    val eyebrowHeight: Float = 0.5f,
    val eyebrowThickness: Float = 0.5f,
    val noseSize: Float = 0.5f,
    val noseLength: Float = 0.5f,
    val mouthWidth: Float = 0.5f,
    val lipFullness: Float = 0.5f,
    val earSize: Float = 0.5f,
)

@Serializable
data class AvatarConfig(
    val skinToneHex: String = "#E0AC69",
    val hairStyleId: String = "hair_short_01",
    val hairColorHex: String = "#1C1C1C",
    val facialHairId: String = "none",
    val facialHairColorHex: String = "#1C1C1C",
    val faceShapeId: String = "face_oval",
    val jawShapeId: String = "jaw_balanced",
    val chinShapeId: String = "chin_balanced",
    val eyeShapeId: String = "eye_almond",
    val eyeColorHex: String = "#4B3621",
    val eyebrowShapeId: String = "brow_natural",
    val eyebrowColorHex: String = "#1C1C1C",
    val noseShapeId: String = "nose_straight",
    val mouthShapeId: String = "mouth_medium",
    val lipColorHex: String = "#C98276",
    val earShapeId: String = "ear_medium",
    val glassesId: String = "none",
    val bodyBuild: BodyBuild = BodyBuild.REGULAR,
    val morphWeights: AvatarMorphWeights = AvatarMorphWeights(),
    val customAvatarOverlayUrl: String? = null,
)

@Serializable
data class UserProfile(
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val gender: Gender = Gender.MALE,
    val heightCm: Float = 165f,
    val weightKg: Float = 62f,
    val preferredFit: FitPreference = FitPreference.REGULAR,
    val avatarConfig: AvatarConfig = AvatarConfig(),
    val onboardingCompleted: Boolean = false,
    val updatedAt: Long = 0L,
)
