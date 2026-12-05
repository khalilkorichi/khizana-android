package com.khizana.app.presentation.avatar3d

import android.graphics.Color as AndroidColor
import com.google.android.filament.MaterialInstance
import com.khizana.app.domain.model.BodyBuild
import com.khizana.app.domain.model.Gender
import dev.romainguy.kotlin.math.Float3
import dev.romainguy.kotlin.math.Float4
import io.github.sceneview.material.setBaseColorFactor
import io.github.sceneview.material.setMetallicFactor
import io.github.sceneview.material.setRoughnessFactor
import io.github.sceneview.node.ModelNode
import kotlin.math.pow

/**
 * Anatomically harmonious 3D scale factors derived from height, weight, and body build.
 */
data class AvatarBodyScale(
    val scaleX: Float,
    val scaleY: Float,
    val scaleZ: Float,
) {
    fun toFloat3(): Float3 = Float3(scaleX, scaleY, scaleZ)
}

/**
 * Summary of discovered modular nodes and PBR materials on a loaded GLB character.
 */
data class AvatarNodeInspection(
    val nodeNames: List<String>,
    val materialNames: List<String>,
    val isModularRig: Boolean,
)

/**
 * Binds user measurements, modular clothing/hair/accessory visibility, and dynamic PBR
 * material overrides to a loaded Filament [ModelNode].
 *
 * Safe on both:
 * 1. Unified-mesh characters with baked PBR textures (e.g. single `Material_0` — textures
 *    are preserved untouched without flat color washing).
 * 2. Modular multi-node rigs exposing named layers (`Cloth_Top_*`, `Hair_*`, `Hijab_*`,
 *    `Beard_*`, `Acc_*`) and named materials (`Mat_Skin`, `Mat_Hair`, `Mat_Top`, etc.).
 */
object Avatar3DNodeBinder {

    private val ModularNodePrefixes = listOf(
        "Cloth_Top_",
        "Cloth_Outer_",
        "Cloth_Bottom_",
        "Cloth_Shoes_",
        "Hair_",
        "Hijab_",
        "Beard_",
        "Acc_",
        "Glasses_",
    )

    private val NamedMaterialSlots = setOf(
        "mat_skin",
        "mat_hair",
        "mat_hijab",
        "mat_beard",
        "mat_top",
        "mat_outerwear",
        "mat_bottoms",
        "mat_shoes",
        "mat_cap",
        "mat_glasses",
    )

    fun calculateBodyScale(
        gender: Gender,
        heightCm: Float,
        weightKg: Float,
        bodyBuild: BodyBuild,
    ): AvatarBodyScale {
        val safeHeight = heightCm.coerceIn(135f, 210f)
        val safeWeight = weightKg.coerceIn(38f, 150f)

        val referenceHeight = if (gender == Gender.MALE) 176f else 164f
        val heightFactor = (1f + ((safeHeight - referenceHeight) / referenceHeight) * 0.45f)
            .coerceIn(0.91f, 1.09f)

        val heightMeters = safeHeight / 100f
        val bmi = safeWeight / (heightMeters * heightMeters)
        val referenceBmi = if (gender == Gender.MALE) 23.0f else 21.5f
        val weightWidthFactor = (1f + (bmi - referenceBmi) * 0.0085f)
            .coerceIn(0.91f, 1.12f)

        val (buildX, buildY, buildZ) = when (bodyBuild) {
            BodyBuild.SLIM -> Triple(0.95f, 1.01f, 0.95f)
            BodyBuild.ATHLETIC -> Triple(1.03f, 1.00f, 0.98f)
            BodyBuild.REGULAR -> Triple(1.00f, 1.00f, 1.00f)
            BodyBuild.CURVY -> Triple(1.05f, 0.99f, 1.05f)
            BodyBuild.BROAD -> Triple(1.08f, 1.00f, 1.03f)
        }

        return AvatarBodyScale(
            scaleX = (weightWidthFactor * buildX).coerceIn(0.88f, 1.16f),
            scaleY = (heightFactor * buildY).coerceIn(0.90f, 1.10f),
            scaleZ = (weightWidthFactor * buildZ).coerceIn(0.88f, 1.15f),
        )
    }

    fun bind(
        modelNode: ModelNode,
        state: Avatar3DState,
    ): AvatarNodeInspection {
        val renderableNodes = modelNode.renderableNodes
        val discoveredNodeNames = renderableNodes.mapNotNull { it.name }.filter { it.isNotBlank() }

        val hasModularNodes = discoveredNodeNames.any { name ->
            ModularNodePrefixes.any { prefix -> name.startsWith(prefix, ignoreCase = true) }
        }

        // Toggle modular child layers when the GLB exposes named sub-meshes
        if (hasModularNodes) {
            val activeTargets = buildActiveModularNodeTargets(state)
            renderableNodes.forEach { child ->
                val nodeName = child.name ?: return@forEach
                val matchingPrefix = ModularNodePrefixes.firstOrNull { prefix ->
                    nodeName.startsWith(prefix, ignoreCase = true)
                }
                if (matchingPrefix != null) {
                    val shouldShow = activeTargets.any { target ->
                        nodeName.equals(target, ignoreCase = true)
                    }
                    child.isVisible = shouldShow
                }
            }
        }

        // Apply dynamic PBR tinting strictly to named modular materials (never wash baked Material_0)
        val allMaterials: List<MaterialInstance> = modelNode.materialInstances.flatten()
        val discoveredMaterialNames = allMaterials.mapNotNull { runCatching { it.name }.getOrNull() }
            .filter { it.isNotBlank() }
            .distinct()

        val colorBindings = buildMaterialColorBindings(state)

        allMaterials.forEach { material ->
            val matName = runCatching { material.name }.getOrNull()?.trim().orEmpty()
            val normalizedName = matName.lowercase()

            if (normalizedName in NamedMaterialSlots) {
                val targetHex = colorBindings[normalizedName]
                if (!targetHex.isNullOrBlank()) {
                    parseHexToLinearFloat4(targetHex)?.let { linearColor ->
                        runCatching { material.setBaseColorFactor(linearColor) }
                    }
                }
                // Enforce soft-matte studio PBR finish on modular fabrics & skin
                if (normalizedName == "mat_skin" || normalizedName.startsWith("mat_")) {
                    val matteRoughness = when (normalizedName) {
                        "mat_skin" -> 0.68f
                        "mat_glasses" -> 0.22f
                        "mat_shoes" -> 0.62f
                        else -> 0.78f
                    }
                    runCatching {
                        material.setRoughnessFactor(matteRoughness)
                        material.setMetallicFactor(if (normalizedName == "mat_glasses") 0.35f else 0.04f)
                    }
                }
            }
        }

        // Subtle shadow & contact shadow configuration
        runCatching {
            modelNode.isShadowCaster = true
            modelNode.isShadowReceiver = true
            modelNode.setScreenSpaceContactShadows(true)
        }

        return AvatarNodeInspection(
            nodeNames = discoveredNodeNames,
            materialNames = discoveredMaterialNames,
            isModularRig = hasModularNodes || discoveredMaterialNames.any { it.lowercase() in NamedMaterialSlots },
        )
    }

    private fun buildActiveModularNodeTargets(state: Avatar3DState): Set<String> {
        val targets = linkedSetOf<String>()
        targets.addAll(state.activeLayerNodes)

        val cfg = state.avatarConfig
        if (cfg.hairStyleId.isNotBlank() && cfg.hairStyleId != "none") {
            targets.add(cfg.hairStyleId)
            if (cfg.hairStyleId.contains("hijab", ignoreCase = true)) {
                targets.add("Hijab_Classic")
            } else {
                targets.add("Hair_${cfg.hairStyleId}")
            }
        }
        if (state.gender == Gender.MALE && cfg.facialHairId.isNotBlank() && cfg.facialHairId != "none") {
            targets.add(cfg.facialHairId)
            targets.add("Beard_${cfg.facialHairId}")
        }
        if (cfg.glassesId.isNotBlank() && cfg.glassesId != "none") {
            targets.add(cfg.glassesId)
            targets.add("Acc_${cfg.glassesId}")
            targets.add("Glasses_${cfg.glassesId}")
        }
        return targets
    }

    private fun buildMaterialColorBindings(state: Avatar3DState): Map<String, String> {
        val bindings = linkedMapOf<String, String>()
        bindings["mat_skin"] = state.avatarConfig.skinToneHex
        bindings["mat_hair"] = state.avatarConfig.hairColorHex
        bindings["mat_hijab"] = state.avatarConfig.hairColorHex
        bindings["mat_beard"] = state.avatarConfig.hairColorHex
        state.materialColorOverrides.forEach { (key, hex) ->
            bindings[key.lowercase()] = hex
        }
        return bindings
    }

    /**
     * Converts an sRGB hex string (`#RRGGBB`) to linear-space [Float4] required by Filament PBR.
     */
    fun parseHexToLinearFloat4(hex: String): Float4? {
        val colorInt = runCatching { AndroidColor.parseColor(hex.trim()) }.getOrNull() ?: return null
        val r = srgbToLinear(AndroidColor.red(colorInt) / 255f)
        val g = srgbToLinear(AndroidColor.green(colorInt) / 255f)
        val b = srgbToLinear(AndroidColor.blue(colorInt) / 255f)
        val a = AndroidColor.alpha(colorInt) / 255f
        return Float4(r, g, b, a)
    }

    private fun srgbToLinear(channel: Float): Float {
        return if (channel <= 0.04045f) {
            channel / 12.92f
        } else {
            ((channel + 0.055f) / 1.055f).toDouble().pow(2.4).toFloat()
        }
    }
}
