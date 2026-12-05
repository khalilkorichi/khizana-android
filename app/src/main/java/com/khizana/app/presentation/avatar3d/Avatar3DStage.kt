package com.khizana.app.presentation.avatar3d

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import com.google.android.filament.LightManager
import com.google.android.filament.Skybox
import com.google.android.filament.gltfio.FilamentInstance
import com.khizana.app.core.designsystem.KhizanaPalette
import com.khizana.app.core.designsystem.KhizanaTheme
import com.khizana.app.core.designsystem.components.DecorativeStarsLayer
import com.khizana.app.core.designsystem.components.NeoBrutalistIconButton
import dev.romainguy.kotlin.math.Float3
import dev.romainguy.kotlin.math.Float4
import dev.romainguy.kotlin.math.normalize
import io.github.sceneview.SceneView
import io.github.sceneview.SurfaceType
import io.github.sceneview.environment.Environment
import io.github.sceneview.environment.EnvironmentPresets
import io.github.sceneview.material.setBaseColorFactor
import io.github.sceneview.node.ModelNode
import io.github.sceneview.rememberCameraNode
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberEnvironment
import io.github.sceneview.rememberEnvironmentLoader
import io.github.sceneview.rememberMainLightNode
import io.github.sceneview.rememberMaterialLoader
import io.github.sceneview.rememberModelLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.nio.ByteBuffer
import kotlin.math.abs
import kotlin.math.roundToInt

private const val TAG = "Khizana3D"

/**
 * Interactive 3D Stylized Character Stage powered by Google Filament via SceneView 4.0.0.
 *
 * Features:
 * - Asynchronous GLB loading for Male (`man-base-character.glb`) and Female (`woman-base-character.glb`).
 * - Studio 3-point soft-matte PBR lighting (Key + Fill + Rim + Neutral Studio IBL) paired with a
 *   Midnight Slate studio cyclorama floor receiving real-time directional contact shadows.
 * - Smooth 360° touch orbit with inertial fling decay and double-tap front reset, using horizontal-only
 *   gesture capture so vertical screen scrolling never conflicts.
 * - Dual spring-animated camera framing ([AvatarCameraMode.FULL_BODY] <-> [AvatarCameraMode.HEAD_CLOSE_UP]).
 * - Modular node visibility & dynamic PBR material binding via [Avatar3DNodeBinder] plus synchronized
 *   external garment `.glb` overlay attachment.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun Avatar3DStage(
    state: Avatar3DState,
    modifier: Modifier = Modifier,
    cameraMode: AvatarCameraMode = AvatarCameraMode.FULL_BODY,
    onCameraModeChange: ((AvatarCameraMode) -> Unit)? = null,
    showCameraControls: Boolean = true,
    showAngleQuickBar: Boolean = false,
    interactive: Boolean = true,
    initialYawDegrees: Float = 0f,
    targetYawDegrees: Float? = null,
    yawTriggerKey: Any? = null,
    showDecorativeStars: Boolean = true,
    topStartOverlay: (@Composable BoxScope.() -> Unit)? = null,
    topEndOverlay: (@Composable BoxScope.() -> Unit)? = null,
    bottomStartOverlay: (@Composable BoxScope.() -> Unit)? = null,
    bottomEndOverlay: (@Composable BoxScope.() -> Unit)? = null,
) {
    val isPreview = LocalInspectionMode.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val spatialSpring = KhizanaTheme.motionScheme.defaultSpatialSpec<Float>()

    val assetSpec = remember(state.gender) { AvatarBaseAssetSpec.forGender(state.gender) }
    val bodyScale = remember(
        state.gender,
        state.heightCm,
        state.weightKg,
        state.avatarConfig.bodyBuild,
        state.avatarConfig.morphWeights.faceWidth,
    ) {
        Avatar3DNodeBinder.calculateBodyScale(
            gender = state.gender,
            heightCm = state.heightCm,
            weightKg = state.weightKg,
            bodyBuild = state.avatarConfig.bodyBuild,
            faceWidthWeight = state.avatarConfig.morphWeights.faceWidth,
        )
    }

    val animScaleX by animateFloatAsState(
        targetValue = bodyScale.scaleX,
        animationSpec = spatialSpring,
        label = "avatar_scale_x",
    )
    val animScaleY by animateFloatAsState(
        targetValue = bodyScale.scaleY,
        animationSpec = spatialSpring,
        label = "avatar_scale_y",
    )
    val animScaleZ by animateFloatAsState(
        targetValue = bodyScale.scaleZ,
        animationSpec = spatialSpring,
        label = "avatar_scale_z",
    )

    val targetFraming = remember(assetSpec.naturalHeightMeters, bodyScale.scaleY, cameraMode) {
        AvatarCameraFraming.calculate(
            effectiveHeightMeters = assetSpec.naturalHeightMeters * bodyScale.scaleY,
            mode = cameraMode,
        )
    }

    val animCamY by animateFloatAsState(
        targetValue = targetFraming.cameraY,
        animationSpec = spatialSpring,
        label = "avatar_cam_y",
    )
    val animCamZ by animateFloatAsState(
        targetValue = targetFraming.cameraZ,
        animationSpec = spatialSpring,
        label = "avatar_cam_z",
    )
    val animTargetY by animateFloatAsState(
        targetValue = targetFraming.targetY,
        animationSpec = spatialSpring,
        label = "avatar_target_y",
    )

    val yawDegrees = remember { Animatable(initialYawDegrees) }
    val activeOrbitAngle = remember(yawDegrees.value) {
        nearestOrbitAngle(yawDegrees.value)
    }

    fun animateToAngle(targetDegrees: Float) {
        scope.launch {
            val current = yawDegrees.value
            val normalizedCurrent = ((current % 360f) + 360f) % 360f
            var delta = targetDegrees - normalizedCurrent
            if (delta > 180f) delta -= 360f
            if (delta < -180f) delta += 360f
            yawDegrees.animateTo(
                targetValue = current + delta,
                animationSpec = spatialSpring,
            )
        }
    }

    LaunchedEffect(targetYawDegrees, yawTriggerKey) {
        if (targetYawDegrees != null) {
            val current = yawDegrees.value
            val normalizedCurrent = ((current % 360f) + 360f) % 360f
            var delta = targetYawDegrees - normalizedCurrent
            if (delta > 180f) delta -= 360f
            if (delta < -180f) delta += 360f
            yawDegrees.animateTo(
                targetValue = current + delta,
                animationSpec = spatialSpring,
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(KhizanaPalette.AvatarStageGradient),
    ) {
        // 1. Real-Time Google Filament 3D Renderer (Skipped safely in Compose @Preview)
        if (isPreview) {
            PreviewStudioPlaceholder(
                modifier = Modifier.align(Alignment.Center),
            )
        } else {
            val engine = rememberEngine()
            val modelLoader = rememberModelLoader(engine)
            val materialLoader = rememberMaterialLoader(engine)
            val environmentLoader = rememberEnvironmentLoader(engine)

            // Neutral Studio IBL + Midnight Slate (#252943) Skybox matching our studio palette
            val studioEnvironment = rememberEnvironment(environmentLoader, isOpaque = true) {
                val baseEnv = environmentLoader.createKTX1Environment(
                    iblAssetFile = EnvironmentPresets.NEUTRAL,
                    skyboxAssetFile = null,
                )
                baseEnv.indirectLight?.intensity = 34_000f
                val studioSkybox = Skybox.Builder()
                    .color(0.036f, 0.042f, 0.088f, 1.0f)
                    .build(engine)
                Environment(
                    indirectLight = baseEnv.indirectLight,
                    skybox = studioSkybox,
                    sphericalHarmonics = baseEnv.sphericalHarmonics,
                )
            }

            // Soft matte studio cyclorama floor material receiving real directional shadows
            val studioFloorMaterial = remember(materialLoader) {
                materialLoader.createColorInstance(
                    color = Color(0xFF161A2E),
                    metallic = 0.0f,
                    roughness = 0.96f,
                    reflectance = 0.06f,
                )
            }

            // Key Light: Soft warm-neutral front-right studio directional light casting ground shadow
            val keyLightNode = rememberMainLightNode(engine) {
                intensity = 62_000f
                color = Float4(1.0f, 0.985f, 0.96f, 1.0f)
                lightDirection = normalize(Float3(-0.34f, -0.58f, -0.74f))
                isShadowCaster = true
            }

            // Studio Portrait Camera (38 mm focal length for natural, distortion-free faces)
            val cameraNode = rememberCameraNode(engine) {
                focalLength = AvatarCameraFraming.STUDIO_FOCAL_LENGTH_MM
                near = AvatarCameraFraming.CAMERA_NEAR_METERS
                far = AvatarCameraFraming.CAMERA_FAR_METERS
                lookAt(
                    eye = Float3(0f, targetFraming.cameraY, targetFraming.cameraZ),
                    center = Float3(0f, targetFraming.targetY, 0f),
                    up = Float3(0f, 1f, 0f),
                )
            }

            // Cached loaded instances scoped to this modelLoader lifecycle
            val cachedBaseInstances = remember(modelLoader) {
                mutableStateMapOf<String, FilamentInstance>()
            }
            val cachedOverlayInstances = remember(modelLoader) {
                mutableStateMapOf<String, FilamentInstance>()
            }
            var isLoadingModel by remember { mutableStateOf(true) }

            LaunchedEffect(modelLoader, assetSpec.assetPath) {
                if (cachedBaseInstances.containsKey(assetSpec.assetPath)) {
                    isLoadingModel = false
                    return@LaunchedEffect
                }
                isLoadingModel = true
                val loaded = runCatching {
                    val directBuffer = withContext(Dispatchers.IO) {
                        context.assets.open(assetSpec.assetPath).use { input ->
                            val bytes = input.readBytes()
                            ByteBuffer.allocateDirect(bytes.size).apply {
                                put(bytes)
                                rewind()
                            }
                        }
                    }
                    modelLoader.createModelInstance(directBuffer)
                }.onFailure { err ->
                    Log.e(TAG, "Failed to load GLB ${assetSpec.assetPath}", err)
                }.getOrNull()

                if (loaded != null) {
                    cachedBaseInstances[assetSpec.assetPath] = loaded
                }
                isLoadingModel = false
            }

            LaunchedEffect(modelLoader, state.overlayGarments) {
                state.overlayGarments.forEach { layer ->
                    if (!cachedOverlayInstances.containsKey(layer.glbAssetPath)) {
                        runCatching {
                            val directBuffer = withContext(Dispatchers.IO) {
                                context.assets.open(layer.glbAssetPath).use { input ->
                                    val bytes = input.readBytes()
                                    ByteBuffer.allocateDirect(bytes.size).apply {
                                        put(bytes)
                                        rewind()
                                    }
                                }
                            }
                            modelLoader.createModelInstance(directBuffer)
                        }.onFailure { err ->
                            Log.e(TAG, "Failed to load garment overlay ${layer.glbAssetPath}", err)
                        }.getOrNull()?.let { overlayInstance ->
                            cachedOverlayInstances[layer.glbAssetPath] = overlayInstance
                        }
                    }
                }
            }

            val currentBaseInstance = cachedBaseInstances[assetSpec.assetPath]
            var activeModelNode by remember { mutableStateOf<ModelNode?>(null) }
            val activeOverlayNodes = remember { mutableStateMapOf<String, ModelNode>() }

            // Re-bind modular layers & PBR materials whenever customization state changes
            LaunchedEffect(activeModelNode, state) {
                activeModelNode?.let { node ->
                    Avatar3DNodeBinder.bind(node, state)
                }
            }

            val latestYawOffset by rememberUpdatedState(assetSpec.baseYawOffsetDegrees)
            val latestScaleX by rememberUpdatedState(animScaleX)
            val latestScaleY by rememberUpdatedState(animScaleY)
            val latestScaleZ by rememberUpdatedState(animScaleZ)
            val latestCamY by rememberUpdatedState(animCamY)
            val latestCamZ by rememberUpdatedState(animCamZ)
            val latestTargetY by rememberUpdatedState(animTargetY)

            SceneView(
                modifier = Modifier.fillMaxSize(),
                surfaceType = SurfaceType.TextureSurface,
                engine = engine,
                modelLoader = modelLoader,
                materialLoader = materialLoader,
                environmentLoader = environmentLoader,
                isOpaque = true,
                environment = studioEnvironment,
                mainLightNode = keyLightNode,
                cameraNode = cameraNode,
                cameraManipulator = null,
                onFrame = {
                    val currentRot = Float3(0f, yawDegrees.value + latestYawOffset, 0f)
                    val currentScale = Float3(latestScaleX, latestScaleY, latestScaleZ)
                    activeModelNode?.let { node ->
                        node.rotation = currentRot
                        node.scale = currentScale
                    }
                    activeOverlayNodes.values.forEach { overlayNode ->
                        overlayNode.rotation = currentRot
                        overlayNode.scale = currentScale
                    }
                    cameraNode.lookAt(
                        eye = Float3(0f, latestCamY, latestCamZ),
                        center = Float3(0f, latestTargetY, 0f),
                        up = Float3(0f, 1f, 0f),
                    )
                },
            ) {
                // Studio Fill Light (soft cool bounce from left)
                LightNode(
                    type = LightManager.Type.DIRECTIONAL,
                    intensity = 28_000f,
                    direction = normalize(Float3(0.65f, -0.25f, -0.71f)),
                    apply = {
                        color(0.88f, 0.93f, 1.0f)
                        castShadows(false)
                    },
                )

                // Studio Rim Light (back-top silhouette separation for crisp 360° depth)
                LightNode(
                    type = LightManager.Type.DIRECTIONAL,
                    intensity = 34_000f,
                    direction = normalize(Float3(0.14f, -0.36f, 0.92f)),
                    apply = {
                        color(0.90f, 0.95f, 1.0f)
                        castShadows(false)
                    },
                )

                // Real 3D Matte Studio Floor providing horizon line & ground contact shadow under shoes
                PlaneNode(
                    size = Float3(18f, 0f, 18f),
                    normal = Float3(0f, 1f, 0f),
                    materialInstance = studioFloorMaterial,
                    position = Float3(0f, -0.002f, 0f),
                    apply = {
                        isShadowCaster = false
                        isShadowReceiver = true
                        isTouchable = false
                    },
                )

                // Top-level Base Character ModelNode
                if (currentBaseInstance != null) {
                    key(assetSpec.assetPath, currentBaseInstance) {
                        ModelNode(
                            modelInstance = currentBaseInstance,
                            autoAnimate = false,
                            scaleToUnits = null,
                            centerOrigin = null,
                            position = Float3(0f, 0f, 0f),
                            rotation = Float3(0f, yawDegrees.value + assetSpec.baseYawOffsetDegrees, 0f),
                            scale = Float3(animScaleX, animScaleY, animScaleZ),
                            isEditable = false,
                            apply = {
                                activeModelNode = this
                                Avatar3DNodeBinder.bind(this, state)
                            },
                        )
                    }
                }

                // External modular garment GLB layers synchronized to the exact same transform
                state.overlayGarments.forEach { layer ->
                    val overlayInstance = cachedOverlayInstances[layer.glbAssetPath]
                    if (overlayInstance != null) {
                        key(layer.slot, layer.glbAssetPath, overlayInstance) {
                            ModelNode(
                                modelInstance = overlayInstance,
                                autoAnimate = false,
                                scaleToUnits = null,
                                centerOrigin = null,
                                position = Float3(0f, 0f, 0f),
                                rotation = Float3(0f, yawDegrees.value + assetSpec.baseYawOffsetDegrees, 0f),
                                scale = Float3(animScaleX, animScaleY, animScaleZ),
                                isEditable = false,
                                apply = {
                                    activeOverlayNodes[layer.slot] = this
                                    layer.tintHex?.let { hex ->
                                        Avatar3DNodeBinder.parseHexToLinearFloat4(hex)?.let { linear ->
                                            materialInstances.flatten().forEach { mat ->
                                                runCatching { mat.setBaseColorFactor(linear) }
                                            }
                                        }
                                    }
                                },
                            )
                        }
                    }
                }
            }

            // Subtle studio perimeter vignette so the 3D frame blends seamlessly into Midnight Slate
            StudioEdgeVignette(modifier = Modifier.matchParentSize())

            // Subtle Khizana decorative stars shown cleanly in full-body margins (hidden in portrait close-up)
            AnimatedVisibility(
                visible = showDecorativeStars && cameraMode == AvatarCameraMode.FULL_BODY,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.matchParentSize(),
            ) {
                DecorativeStarsLayer(modifier = Modifier.fillMaxSize())
            }

            // Sleek loading ring during initial async GLB decode
            AnimatedVisibility(
                visible = isLoadingModel && currentBaseInstance == null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.Center),
            ) {
                CircularProgressIndicator(
                    color = KhizanaPalette.AcidLime,
                    trackColor = KhizanaPalette.CoolMist.copy(alpha = 0.25f),
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(38.dp),
                )
            }
        }

        // 2. Transparent Touch Orbit Layer (Horizontal-only drag + inertial decay + double-tap reset)
        if (interactive) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onDoubleTap = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                animateToAngle(0f)
                            },
                        )
                    }
                    .pointerInput(Unit) {
                        val velocityTracker = VelocityTracker()
                        val decaySpec = exponentialDecay<Float>(frictionMultiplier = 2.4f)
                        detectHorizontalDragGestures(
                            onDragStart = {
                                velocityTracker.resetTracking()
                                scope.launch { yawDegrees.stop() }
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                velocityTracker.addPosition(change.uptimeMillis, change.position)
                                val deltaDegrees = dragAmount * 0.42f
                                scope.launch {
                                    yawDegrees.snapTo(yawDegrees.value + deltaDegrees)
                                }
                            },
                            onDragEnd = {
                                val velocityPxPerSec = velocityTracker.calculateVelocity().x
                                val velocityDegPerSec = (velocityPxPerSec * 0.36f).coerceIn(-720f, 720f)
                                if (abs(velocityDegPerSec) > 35f) {
                                    scope.launch {
                                        yawDegrees.animateDecay(
                                            initialVelocity = velocityDegPerSec,
                                            animationSpec = decaySpec,
                                        )
                                    }
                                }
                            },
                        )
                    },
            )
        }

        // 3. Optional Caller Top-Start Slot (e.g. Measurement/Gender tag)
        if (topStartOverlay != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp),
                content = topStartOverlay,
            )
        }

        // 4. Camera Dual-Mode Toggle Button OR Caller Top-End Slot
        if (topEndOverlay != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
                content = topEndOverlay,
            )
        } else if (showCameraControls && onCameraModeChange != null) {
            val isCloseUp = cameraMode == AvatarCameraMode.HEAD_CLOSE_UP
            NeoBrutalistIconButton(
                icon = if (isCloseUp) Icons.Rounded.AccessibilityNew else Icons.Rounded.Face,
                contentDescription = if (isCloseUp) {
                    AvatarCameraMode.FULL_BODY.labelAr
                } else {
                    AvatarCameraMode.HEAD_CLOSE_UP.labelAr
                },
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCameraModeChange(
                        if (isCloseUp) AvatarCameraMode.FULL_BODY else AvatarCameraMode.HEAD_CLOSE_UP,
                    )
                },
                backgroundColor = if (isCloseUp) KhizanaPalette.AcidLime else KhizanaPalette.CoolWhite,
                iconTint = KhizanaPalette.CoolBlack,
                borderColor = KhizanaPalette.CoolBlack,
                shadowColor = KhizanaPalette.CoolBlack,
                size = 40.dp,
                shadowOffset = 3.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
            )
        }

        // 5. Bottom Controls: Optional 4-Angle Quick Turnaround Bar, Caller Bottom-Start Slot, or 360° Reset Pill
        if (bottomStartOverlay != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp),
                content = bottomStartOverlay,
            )
        } else if (!showAngleQuickBar && interactive) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
                    .clip(CircleShape)
                    .background(KhizanaPalette.CoolBlack.copy(alpha = 0.52f))
                    .border(BorderStroke(1.5.dp, KhizanaPalette.CoolWhite.copy(alpha = 0.45f)), CircleShape)
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        animateToAngle(0f)
                    }
                    .padding(horizontal = 9.dp, vertical = 5.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Autorenew,
                    contentDescription = "تدوير الشخصية",
                    tint = KhizanaPalette.AcidLime,
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        if (showAngleQuickBar) {
            TurnaroundAngleBar(
                activeAngle = activeOrbitAngle,
                onSelectAngle = { angle ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    animateToAngle(angle.degrees)
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp),
            )
        }

        // 6. Optional Caller Bottom-End Slot
        if (bottomEndOverlay != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp),
                content = bottomEndOverlay,
            )
        }
    }
}

@Composable
private fun StudioEdgeVignette(
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to Color.Transparent,
                    0.62f to Color.Transparent,
                    1.0f to KhizanaPalette.CoolBlack.copy(alpha = 0.55f),
                ),
                center = Offset(w * 0.5f, h * 0.46f),
                radius = maxOf(w, h) * 0.72f,
            ),
        )
    }
}

@Composable
private fun TurnaroundAngleBar(
    activeAngle: AvatarOrbitAngle,
    onSelectAngle: (AvatarOrbitAngle) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(KhizanaPalette.CoolBlack.copy(alpha = 0.68f))
            .border(BorderStroke(1.5.dp, KhizanaPalette.CoolWhite.copy(alpha = 0.35f)), CircleShape)
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AvatarOrbitAngle.entries.forEach { angle ->
            val selected = angle == activeAngle
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (selected) KhizanaPalette.AcidLime else Color.Transparent)
                    .clickable { onSelectAngle(angle) }
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = angle.labelAr,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) KhizanaPalette.CoolBlack else KhizanaPalette.CoolWhite,
                )
            }
        }
    }
}

@Composable
private fun PreviewStudioPlaceholder(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(110.dp)
            .clip(CircleShape)
            .background(KhizanaPalette.MidnightSlate.copy(alpha = 0.75f))
            .border(BorderStroke(2.dp, KhizanaPalette.AcidLime), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Person,
            contentDescription = null,
            tint = KhizanaPalette.CoolWhite,
            modifier = Modifier.size(64.dp),
        )
    }
}

private fun nearestOrbitAngle(yawDegrees: Float): AvatarOrbitAngle {
    val normalized = ((yawDegrees % 360f) + 360f) % 360f
    val quadrant = ((normalized / 90f).roundToInt() % 4 + 4) % 4
    return when (quadrant) {
        0 -> AvatarOrbitAngle.FRONT
        1 -> AvatarOrbitAngle.RIGHT
        2 -> AvatarOrbitAngle.BACK
        else -> AvatarOrbitAngle.LEFT
    }
}
