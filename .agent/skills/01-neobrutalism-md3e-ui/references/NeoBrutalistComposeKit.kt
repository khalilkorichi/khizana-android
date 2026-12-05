package com.wardrobefit.app.core.designsystem.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// لوحة الألوان المعتمدة للتطبيق
object WardrobePalette {
    val ElectricBlueStart = Color(0xFF3A4EFB)
    val ElectricBlueEnd = Color(0xFF33A4FA)
    val AcidLime = Color(0xFFE3FF3B)
    val MidnightSlate = Color(0xFF252943)
    val CoolMist = Color(0xFFDEE0ED)
    val CoolBlack = Color(0xFF0F111A)
    val CoolDarkCanvas = Color(0xFF0B0D14)
    val CoolWhite = Color(0xFFF7F9FC)
    val PureWhite = Color(0xFFFFFFFF)

    val PrimaryBlueGradient = Brush.linearGradient(
        colors = listOf(ElectricBlueStart, ElectricBlueEnd)
    )
}

/**
 * يرسم ظلاً صلباً بدون أي تمويه (Zero Blur) وفق قواعد Neo Brutalism.
 */
fun Modifier.neoBrutalistShadow(
    color: Color = WardrobePalette.CoolBlack,
    offsetX: Dp = 4.dp,
    offsetY: Dp = 4.dp,
    cornerRadius: Dp = 12.dp
): Modifier = this.drawBehind {
    val pxOffsetX = offsetX.toPx()
    val pxOffsetY = offsetY.toPx()
    val pxRadius = cornerRadius.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(pxOffsetX, pxOffsetY),
        size = size,
        cornerRadius = CornerRadius(pxRadius, pxRadius)
    )
}

/**
 * بطاقة Neo Brutalist قياسية مع دعم الضغط الميكانيكي وفيزياء Material 3 Expressive.
 */
@Composable
fun NeoBrutalistCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = WardrobePalette.PureWhite,
    borderColor: Color = WardrobePalette.CoolBlack,
    shadowColor: Color = WardrobePalette.CoolBlack,
    borderWidth: Dp = 2.dp,
    shadowOffset: Dp = 4.dp,
    cornerRadius: Dp = 12.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // فيزياء نابضية مستوحاة من Material 3 Expressive
    val pressProgress by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.65f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "neo_press"
    )

    val currentOffset = shadowOffset * (1f - pressProgress)
    val translationPx = shadowOffset * pressProgress
    val shape: Shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .graphicsLayer {
                translationX = translationPx.toPx()
                translationY = translationPx.toPx()
            }
            .then(
                if (currentOffset > 0.dp) {
                    Modifier.neoBrutalistShadow(
                        color = shadowColor,
                        offsetX = currentOffset,
                        offsetY = currentOffset,
                        cornerRadius = cornerRadius
                    )
                } else Modifier
            )
            .clip(shape)
            .background(backgroundColor)
            .border(BorderStroke(borderWidth, borderColor), shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else Modifier
            )
            .padding(contentPadding),
        content = content
    )
}
