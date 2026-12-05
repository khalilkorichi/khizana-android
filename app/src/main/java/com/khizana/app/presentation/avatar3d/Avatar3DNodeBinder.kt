package com.khizana.app.presentation.avatar3d

import android.graphics.Color as AndroidColor
import com.google.android.filament.MaterialInstance
import com.khizana.app.domain.model.AvatarConfig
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
 * Anatomically harmonious 3D scale factors derived from height, weight, body build,
 * and facial proportion tweaks.
 */
data class AvatarBodyScale(
    val scaleX: Float,
    val scaleY: Float,
    val scaleZ: Float,
) {
    fun toFloat3(): Float3 = Float3(scaleX, scaleY, scaleZ)
}

/**
 * Summary of discovered modular nodes, PBR materials, and morph targets on a loaded GLB character.
 */
data class AvatarNodeInspection(
    val nodeNames: List<String>,
    val materialNames: List<String>,
    val morphTargetNames: List<String>,
    val isModularRig: Boolean,
)

/**
 * Binds user measurements, modular clothing/hair/beard/glasses visibility, dynamic PBR
 * material tinting, and glTF BlendShape / MorphTarget weights to a loaded Filament [ModelNode].
 *
 * Safe on both:
 * 1. Unified-mesh base characters with baked PBR textures (`Material_0`, 0 morph targets —
 *    baked textures are preserved untouched while live proportions respond smoothly).
 * 2. Full modular rigged characters exposing named nodes (`Hair_*`, `Hijab_*`, `Beard_*`,
 *    `Glasses_*`, `Cloth_*`), named PBR materials (`Mat_Skin`, `Mat_Hair`, `Mat_Eyes`,
 *    `Mat_Eyebrows`, `Mat_Lips`, `Mat_Beard`, `Mat_Top`, etc.), and anatomical morph targets.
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
        "mat_eyebrows",
        "mat_eyes",
        "mat_iris",
        "mat_lips",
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
        faceWidthWeight: Float = 0.5f,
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
            BodyBuild.SLIM -> Triple(0.94f, 1.015f, 0.94f)
            BodyBuild.ATHLETIC -> Triple(1.035f, 1.00f, 0.985f)
            BodyBuild.REGULAR -> Triple(1.00f, 1.00f, 1.00f)
            BodyBuild.CURVY -> Triple(1.06f, 0.99f, 1.06f)
            BodyBuild.BROAD -> Triple(1.09f, 1.00f, 1.04f)
        }

        // Subtle width nuance when user adjusts face width slider (safe non-distorting ±3%)
        val widthNuance = 1f + ((faceWidthWeight.coerceIn(0f, 1f) - 0.5f) * 0.06f)

        return AvatarBodyScale(
            scaleX = (weightWidthFactor * buildX * widthNuance).coerceIn(0.86f, 1.18f),
            scaleY = (heightFactor * buildY).coerceIn(0.90f, 1.10f),
            scaleZ = (weightWidthFactor * buildZ).coerceIn(0.88f, 1.16f),
        )
    }

    fun bind(
        modelNode: ModelNode,
        state: Avatar3DState,
    ): AvatarNodeInspection {
        val renderableNodes = modelNode.renderableNodes
        val discoveredNodeNames = renderableNodes.mapNotNull { it.name }.filter { it.isNotBlank() }
        val discoveredMorphNames = mutableListOf<String>()

        val hasModularNodes = discoveredNodeNames.any { name ->
            ModularNodePrefixes.any { prefix -> name.startsWith(prefix, ignoreCase = true) }
        }

        // 1. Toggle modular child layers when the GLB exposes named sub-meshes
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

        // 2. Apply anatomical BlendShapes / MorphTarget weights when exposed by the GLB rig
        val desiredMorphWeights = buildMorphWeightMap(state.avatarConfig)
        val renderableManager = modelNode.engine.renderableManager
        renderableNodes.forEach { child ->
            val targetNames = runCatching { child.morphTargetNames }.getOrDefault(emptyList())
            if (targetNames.isNotEmpty()) {
                discoveredMorphNames.addAll(targetNames)
                val weights = FloatArray(targetNames.size) { index ->
                    val nameKey = targetNames[index].lowercase()
                    desiredMorphWeights[nameKey] ?: 0f
                }
                runCatching {
                    val instance = renderableManager.getInstance(child.entity)
                    if (instance != 0) {
                        renderableManager.setMorphWeights(instance, weights, 0)
                    }
                }
            }
        }

        // 3. Apply dynamic PBR tinting strictly to named modular materials (never wash baked Material_0)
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
                val matteRoughness = when (normalizedName) {
                    "mat_skin" -> 0.68f
                    "mat_eyes", "mat_iris" -> 0.14f
                    "mat_lips" -> 0.48f
                    "mat_glasses" -> 0.20f
                    "mat_shoes" -> 0.62f
                    else -> 0.78f
                }
                val metallic = when (normalizedName) {
                    "mat_glasses" -> 0.35f
                    "mat_eyes", "mat_iris" -> 0.05f
                    else -> 0.04f
                }
                runCatching {
                    material.setRoughnessFactor(matteRoughness)
                    material.setMetallicFactor(metallic)
                }
            }
        }

        // 4. Studio shadow & contact shadow configuration
        runCatching {
            modelNode.isShadowCaster = true
            modelNode.isShadowReceiver = true
            modelNode.setScreenSpaceContactShadows(true)
        }

        return AvatarNodeInspection(
            nodeNames = discoveredNodeNames,
            materialNames = discoveredMaterialNames,
            morphTargetNames = discoveredMorphNames.distinct(),
            isModularRig = hasModularNodes ||
                discoveredMorphNames.isNotEmpty() ||
                discoveredMaterialNames.any { it.lowercase() in NamedMaterialSlots },
        )
    }

    private fun buildMorphWeightMap(cfg: AvatarConfig): Map<String, Float> {
        val m = cfg.morphWeights
        val map = linkedMapOf<String, Float>()

        // Discrete preset morph targets (1.0f for active shape preset)
        listOf(
            cfg.faceShapeId,
            cfg.jawShapeId,
            cfg.chinShapeId,
            cfg.eyeShapeId,
            cfg.eyebrowShapeId,
            cfg.noseShapeId,
            cfg.mouthShapeId,
            cfg.earShapeId,
        ).forEach { id ->
            if (id.isNotBlank()) {
                map[id.lowercase()] = 1.0f
            }
        }

        // Continuous anatomical fine-tuning sliders (mapped to positive/negative bipolar morph pairs)
        fun registerBipolar(base: String, value: Float) {
            val delta = ((value.coerceIn(0f, 1f) - 0.5f) * 2f)
            map["${base}_wide"] = delta.coerceAtLeast(0f)
            map["${base}_narrow"] = (-delta).coerceAtLeast(0f)
            map["${base}_up"] = delta.coerceAtLeast(0f)
            map["${base}_down"] = (-delta).coerceAtLeast(0f)
            map["${base}_large"] = delta.coerceAtLeast(0f)
            map["${base}_small"] = (-delta).coerceAtLeast(0f)
            map[base] = value.coerceIn(0f, 1f)
        }

        registerBipolar("face_width", m.faceWidth)
        registerBipolar("jaw_sharpness", m.jawSharpness)
        registerBipolar("chin_length", m.chinLength)
        registerBipolar("eye_size", m.eyeSize)
        registerBipolar("eye_spacing", m.eyeSpacing)
        registerBipolar("eyebrow_height", m.eyebrowHeight)
        registerBipolar("eyebrow_thickness", m.eyebrowThickness)
        registerBipolar("nose_size", m.noseSize)
        registerBipolar("nose_length", m.noseLength)
        registerBipolar("mouth_width", m.mouthWidth)
        registerBipolar("lip_fullness", m.lipFullness)
        registerBipolar("ear_size", m.earSize)

        return map
    }

    private fun buildActiveModularNodeTargets(state: Avatar3DState): Set<String> {
        val targets = linkedSetOf<String>()
        targets.addAll(state.activeLayerNodes)

        val cfg = state.avatarConfig
        if (cfg.hairStyleId.isNotBlank() && cfg.hairStyleId != "none" && cfg.hairStyleId != "hair_bald") {
            targets.add(cfg.hairStyleId)
            if (cfg.hairStyleId.contains("hijab", ignoreCase = true)) {
                targets.add("Hijab_${cfg.hairStyleId}")
                targets.add("Hijab_Classic")
            } else {
                targets.add("Hair_${cfg.hairStyleId}")
            }
        }
        if (cfg.facialHairId.isNotBlank() && cfg.facialHairId != "none") {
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
        val cfg = state.avatarConfig
        val bindings = linkedMapOf<String, String>()
        bindings["mat_skin"] = cfg.skinToneHex
        bindings["mat_hair"] = cfg.hairColorHex
        bindings["mat_hijab"] = cfg.hairColorHex
        bindings["mat_beard"] = cfg.facialHairColorHex
        bindings["mat_eyebrows"] = cfg.eyebrowColorHex
        bindings["mat_eyes"] = cfg.eyeColorHex
        bindings["mat_iris"] = cfg.eyeColorHex
        bindings["mat_lips"] = cfg.lipColorHex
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
