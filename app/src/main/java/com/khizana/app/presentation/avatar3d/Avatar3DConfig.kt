package com.khizana.app.presentation.avatar3d

import com.khizana.app.domain.model.AvatarConfig
import com.khizana.app.domain.model.Gender

/**
 * Dual camera framing modes matching the studio 360° turnaround specification.
 */
enum class AvatarCameraMode(val labelAr: String) {
    FULL_BODY("الجسم الكامل"),
    HEAD_CLOSE_UP("تقريب الرأس"),
}

/**
 * Quick-snap turnaround angles in degrees around the vertical Y axis.
 */
enum class AvatarOrbitAngle(val degrees: Float, val labelAr: String) {
    FRONT(0f, "أمام"),
    RIGHT(90f, "يمين"),
    BACK(180f, "خلف"),
    LEFT(270f, "يسار"),
}

/**
 * Modular 3D garment overlay descriptor ready for Phase 3/4 wardrobe try-on.
 */
data class AvatarGarmentLayer(
    val slot: String,
    val glbAssetPath: String,
    val tintHex: String? = null,
)

/**
 * Metadata for bundled stylized base character GLB assets.
 *
 * Measured directly from GLB vertex bounds:
 * - man-base-character.glb:   Y in [0.0001, 1.7999] -> height 1.80 m
 * - woman-base-character.glb: Y in [0.0001, 1.6800] -> height 1.68 m
 */
data class AvatarBaseAssetSpec(
    val assetPath: String,
    val naturalHeightMeters: Float,
    val baseYawOffsetDegrees: Float = 0f,
) {
    companion object {
        fun forGender(gender: Gender): AvatarBaseAssetSpec = when (gender) {
            Gender.MALE -> AvatarBaseAssetSpec(
                assetPath = "models/man-base-character.glb",
                naturalHeightMeters = 1.80f,
                baseYawOffsetDegrees = 0f,
            )
            Gender.FEMALE -> AvatarBaseAssetSpec(
                assetPath = "models/woman-base-character.glb",
                naturalHeightMeters = 1.68f,
                baseYawOffsetDegrees = 0f,
            )
        }
    }
}

/**
 * Immutable UI state consumed by [Avatar3DStage] and [Avatar3DNodeBinder].
 */
data class Avatar3DState(
    val gender: Gender = Gender.MALE,
    val heightCm: Float = 172f,
    val weightKg: Float = 70f,
    val avatarConfig: AvatarConfig = AvatarConfig(),
    val activeLayerNodes: Set<String> = emptySet(),
    val materialColorOverrides: Map<String, String> = emptyMap(),
    val overlayGarments: List<AvatarGarmentLayer> = emptyList(),
)

/**
 * Deterministic camera framing calculated from the character's effective height
 * for a fixed vertical FOV of [STUDIO_VERTICAL_FOV_DEGREES].
 */
data class AvatarCameraFraming(
    val cameraY: Float,
    val cameraZ: Float,
    val targetY: Float,
) {
    companion object {
        /** 38 mm studio portrait lens (~35° vertical FOV on 24 mm Filament sensor) for clean non-distorted faces. */
        const val STUDIO_FOCAL_LENGTH_MM: Double = 38.0
        const val CAMERA_NEAR_METERS: Float = 0.08f
        const val CAMERA_FAR_METERS: Float = 25.0f

        fun calculate(
            effectiveHeightMeters: Float,
            mode: AvatarCameraMode,
        ): AvatarCameraFraming {
            val h = effectiveHeightMeters.coerceIn(1.30f, 2.20f)
            return when (mode) {
                AvatarCameraMode.FULL_BODY -> AvatarCameraFraming(
                    cameraY = h * 0.485f,
                    cameraZ = h * 2.04f,
                    targetY = h * 0.445f,
                )
                AvatarCameraMode.HEAD_CLOSE_UP -> AvatarCameraFraming(
                    cameraY = h * 0.875f,
                    cameraZ = h * 0.54f,
                    targetY = h * 0.862f,
                )
            }
        }
    }
}
