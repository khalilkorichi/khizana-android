package com.khizana.app.core.designsystem

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Draws a hard zero-blur Neo-Brutalist offset shadow directly in Draw phase
 * using Modifier.Node (zero Modifier.composed overhead).
 */
fun Modifier.neoBrutalistShadow(
    color: Color = KhizanaPalette.CoolBlack,
    offsetX: Dp = KhizanaShapeTokens.ShadowOffset,
    offsetY: Dp = KhizanaShapeTokens.ShadowOffset,
    cornerRadius: Dp = KhizanaShapeTokens.CardCornerRadius,
): Modifier = this then NeoBrutalistShadowElement(
    color = color,
    cornerRadius = cornerRadius,
    offsetXProvider = { offsetX },
    offsetYProvider = { offsetY },
)

/**
 * Deferred draw-phase Neo-Brutalist shadow that evaluates animated press progress
 * strictly inside the Draw pass without triggering recomposition.
 */
fun Modifier.neoBrutalistDynamicShadow(
    color: Color,
    cornerRadius: Dp = KhizanaShapeTokens.CardCornerRadius,
    maxOffset: Dp = KhizanaShapeTokens.ShadowOffset,
    pressProgress: () -> Float,
): Modifier = this then NeoBrutalistShadowElement(
    color = color,
    cornerRadius = cornerRadius,
    offsetXProvider = { maxOffset * (1f - pressProgress()) },
    offsetYProvider = { maxOffset * (1f - pressProgress()) },
)

/**
 * Translates an interactive Neo-Brutalist surface mechanically by (offset, offset) on press
 * using graphicsLayer phase deferral (zero composition or layout invalidation).
 */
fun Modifier.tactilePressTranslation(
    maxOffset: Dp = KhizanaShapeTokens.ShadowOffset,
    pressProgress: () -> Float,
): Modifier = this.graphicsLayer {
    val shiftPx = (maxOffset * pressProgress()).toPx()
    translationX = shiftPx
    translationY = shiftPx
}

/**
 * Animates tactile press progress using Material 3 Expressive spring physics
 * from MaterialTheme.motionScheme.fastSpatialSpec().
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun rememberTactilePressProgress(
    interactionSource: InteractionSource,
    enabled: Boolean = true,
): State<Float> {
    val isPressed by interactionSource.collectIsPressedAsState()
    val spatialSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    return animateFloatAsState(
        targetValue = if (isPressed && enabled) 1f else 0f,
        animationSpec = spatialSpec,
        label = "khizana_tactile_press",
    )
}

private data class NeoBrutalistShadowElement(
    val color: Color,
    val cornerRadius: Dp,
    val offsetXProvider: () -> Dp,
    val offsetYProvider: () -> Dp,
) : ModifierNodeElement<NeoBrutalistShadowNode>() {

    override fun create(): NeoBrutalistShadowNode = NeoBrutalistShadowNode(
        color = color,
        cornerRadius = cornerRadius,
        offsetXProvider = offsetXProvider,
        offsetYProvider = offsetYProvider,
    )

    override fun update(node: NeoBrutalistShadowNode) {
        node.color = color
        node.cornerRadius = cornerRadius
        node.offsetXProvider = offsetXProvider
        node.offsetYProvider = offsetYProvider
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "neoBrutalistShadow"
        properties["color"] = color
        properties["cornerRadius"] = cornerRadius
    }
}

private class NeoBrutalistShadowNode(
    var color: Color,
    var cornerRadius: Dp,
    var offsetXProvider: () -> Dp,
    var offsetYProvider: () -> Dp,
) : DrawModifierNode, Modifier.Node() {

    override fun ContentDrawScope.draw() {
        val dx = offsetXProvider().toPx()
        val dy = offsetYProvider().toPx()
        if (dx > 0.1f || dy > 0.1f) {
            val radiusPx = cornerRadius.toPx().coerceAtMost(size.minDimension / 2f)
            drawRoundRect(
                color = color,
                topLeft = Offset(dx, dy),
                size = size,
                cornerRadius = CornerRadius(radiusPx, radiusPx),
            )
        }
        drawContent()
    }
}
