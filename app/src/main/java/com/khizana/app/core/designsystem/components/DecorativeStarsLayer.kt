package com.khizana.app.core.designsystem.components

import android.provider.Settings
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.khizana.app.core.designsystem.KhizanaPalette
import com.khizana.app.core.designsystem.KhizanaTheme

private data class StarSpec(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val color: Color,
    val phaseOffset: Float,
)

private val DefaultBrandStars = listOf(
    StarSpec(xFraction = 0.14f, yFraction = 0.24f, radiusDp = 12f, color = KhizanaPalette.AcidLime, phaseOffset = 0f),
    StarSpec(xFraction = 0.86f, yFraction = 0.28f, radiusDp = 10f, color = KhizanaPalette.ElectricBlueEnd, phaseOffset = 0.35f),
    StarSpec(xFraction = 0.20f, yFraction = 0.74f, radiusDp = 8f, color = KhizanaPalette.ElectricBlueEnd, phaseOffset = 0.65f),
    StarSpec(xFraction = 0.82f, yFraction = 0.68f, radiusDp = 13f, color = KhizanaPalette.AcidLime, phaseOffset = 0.9f),
)

/**
 * Geometric 4-point decorative stars layer rendered with Modifier.drawWithCache
 * (zero per-frame Path allocations) and automatic reduced-motion compliance.
 */
@Composable
fun DecorativeStarsLayer(
    modifier: Modifier = Modifier,
    enableSubtleMotion: Boolean = true,
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val reducedMotion = remember(context, isPreview) {
        if (isPreview) {
            true
        } else {
            runCatching {
                Settings.Global.getFloat(
                    context.contentResolver,
                    Settings.Global.ANIMATOR_DURATION_SCALE,
                    1f,
                ) == 0f
            }.getOrDefault(false)
        }
    }

    val pulseState = if (enableSubtleMotion && !reducedMotion) {
        val transition = rememberInfiniteTransition(label = "khizana_stars_pulse")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "star_pulse_progress",
        )
    } else {
        null
    }

    Box(
        modifier = modifier.drawWithCache {
            val unitStarPath = buildFourPointStarPath()
            val strokePx = 1.5.dp.toPx()
            val strokeStyle = Stroke(width = strokePx)

            onDrawBehind {
                val basePulse = pulseState?.value ?: 0.5f
                for (star in DefaultBrandStars) {
                    val cx = size.width * star.xFraction
                    val cy = size.height * star.yFraction
                    val radiusPx = star.radiusDp.dp.toPx()

                    val phaseWave = kotlin.math.abs(((basePulse + star.phaseOffset) % 1f) * 2f - 1f)
                    val scale = if (pulseState != null) 0.90f + 0.16f * phaseWave else 1f
                    val alpha = if (pulseState != null) 0.72f + 0.28f * phaseWave else 0.92f

                    withTransform({
                        translate(left = cx, top = cy)
                        scale(scaleX = radiusPx * scale, scaleY = radiusPx * scale)
                    }) {
                        drawPath(
                            path = unitStarPath,
                            color = star.color.copy(alpha = alpha),
                        )
                    }

                    // Crisp outline scaled in screen space to preserve Neo-Brutalist ink weight
                    val outlinePath = Path().apply {
                        buildFourPointStarPathInto(this, cx, cy, radiusPx * scale)
                    }
                    drawPath(
                        path = outlinePath,
                        color = KhizanaPalette.CoolBlack.copy(alpha = 0.65f * alpha),
                        style = strokeStyle,
                    )
                }
            }
        },
    )
}

private fun buildFourPointStarPath(): Path = Path().apply {
    val inner = 0.28f
    moveTo(0f, -1f)
    quadraticTo(inner * 0.45f, -inner * 0.45f, 1f, 0f)
    quadraticTo(inner * 0.45f, inner * 0.45f, 0f, 1f)
    quadraticTo(-inner * 0.45f, inner * 0.45f, -1f, 0f)
    quadraticTo(-inner * 0.45f, -inner * 0.45f, 0f, -1f)
    close()
}

private fun buildFourPointStarPathInto(path: Path, cx: Float, cy: Float, r: Float) {
    val ctrl = r * 0.13f
    path.moveTo(cx, cy - r)
    path.quadraticTo(cx + ctrl, cy - ctrl, cx + r, cy)
    path.quadraticTo(cx + ctrl, cy + ctrl, cx, cy + r)
    path.quadraticTo(cx - ctrl, cy + ctrl, cx - r, cy)
    path.quadraticTo(cx - ctrl, cy - ctrl, cx, cy - r)
    path.close()
}

@Preview(name = "Decorative Stars on Avatar Stage", showBackground = true)
@Composable
private fun DecorativeStarsLayerPreview() {
    KhizanaTheme(darkTheme = false) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .background(KhizanaPalette.AvatarStageGradient),
        ) {
            DecorativeStarsLayer(modifier = Modifier.matchParentSize())
        }
    }
}
