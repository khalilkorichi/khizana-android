package com.khizana.app.core.designsystem

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Geometry & structural constants for Neo Brutalism + Material 3 Expressive.
 * Zero 0.dp card corners are permitted anywhere in Khizana.
 */
object KhizanaShapeTokens {
    val CardCornerRadius = 12.dp
    val ContainerCornerRadius = 16.dp
    val BottomSheetTopRadius = 20.dp
    val FieldCornerRadius = 12.dp

    val BorderWidth = 2.dp
    val HeavyBorderWidth = 3.dp

    val ShadowOffset = 4.dp
    val TagShadowOffset = 3.dp

    val CardShape = RoundedCornerShape(CardCornerRadius)
    val ContainerShape = RoundedCornerShape(ContainerCornerRadius)
    val BottomSheetShape = RoundedCornerShape(
        topStart = BottomSheetTopRadius,
        topEnd = BottomSheetTopRadius,
    )
    val FieldShape = RoundedCornerShape(FieldCornerRadius)
    val PillShape = CircleShape
}

/**
 * Full 8-step Material 3 Expressive Shapes scale (M3 5 tiers + M3E 3 tiers).
 */
val KhizanaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
    largeIncreased = RoundedCornerShape(24.dp),
    extraLargeIncreased = RoundedCornerShape(28.dp),
    extraExtraLarge = RoundedCornerShape(32.dp),
)
