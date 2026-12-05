package com.khizana.app.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.khizana.app.core.designsystem.KhizanaPalette
import com.khizana.app.core.designsystem.KhizanaShapeTokens
import com.khizana.app.core.designsystem.KhizanaTheme
import com.khizana.app.core.designsystem.neoBrutalistDynamicShadow
import com.khizana.app.core.designsystem.rememberTactilePressProgress
import com.khizana.app.core.designsystem.tactilePressTranslation

/**
 * Standard Neo-Brutalist card with 12.dp rounded corners, 2.dp solid border,
 * selective zero-blur hard shadow (default 4.dp; pass 0.dp for secondary info cards),
 * and mechanical M3 Expressive spring depression when clickable.
 */
@Composable
fun NeoBrutalistCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = KhizanaTheme.colors.surfaceCard,
    backgroundBrush: Brush? = null,
    borderColor: Color = KhizanaTheme.colors.border,
    shadowColor: Color = KhizanaTheme.colors.shadow,
    borderWidth: Dp = KhizanaShapeTokens.BorderWidth,
    shadowOffset: Dp = KhizanaShapeTokens.ShadowOffset,
    cornerRadius: Dp = KhizanaShapeTokens.CardCornerRadius,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val safeRadius = cornerRadius.coerceAtLeast(8.dp)
    val shape = remember(safeRadius) { RoundedCornerShape(safeRadius) }
    val interactionSource = remember { MutableInteractionSource() }
    val pressProgressState = rememberTactilePressProgress(
        interactionSource = interactionSource,
        enabled = onClick != null && shadowOffset > 0.dp,
    )

    val backgroundModifier = if (backgroundBrush != null) {
        Modifier.background(backgroundBrush)
    } else {
        Modifier.background(backgroundColor)
    }

    Box(
        modifier = modifier
            .then(
                if (shadowOffset > 0.dp) {
                    Modifier
                        .tactilePressTranslation(
                            maxOffset = shadowOffset,
                            pressProgress = { pressProgressState.value },
                        )
                        .neoBrutalistDynamicShadow(
                            color = shadowColor,
                            cornerRadius = safeRadius,
                            maxOffset = shadowOffset,
                            pressProgress = { pressProgressState.value },
                        )
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .then(backgroundModifier)
            .border(BorderStroke(borderWidth, borderColor), shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Button,
                        onClick = onClick,
                    )
                } else {
                    Modifier
                }
            )
            .padding(contentPadding),
        content = content,
    )
}

@Preview(name = "Card Light RTL", showBackground = true)
@Composable
private fun NeoBrutalistCardLightPreview() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        KhizanaTheme(darkTheme = false) {
            Column(
                modifier = Modifier
                    .background(KhizanaTheme.colors.canvas)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                NeoBrutalistCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {},
                ) {
                    Text(
                        text = "بطاقة تفاعلية بظل صلب 4dp",
                        style = MaterialTheme.typography.titleMedium,
                        color = KhizanaTheme.colors.textPrimary,
                    )
                }
                NeoBrutalistCard(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = KhizanaTheme.colors.surfaceMuted,
                    borderColor = KhizanaPalette.AcidLime,
                    shadowColor = KhizanaPalette.ElectricBlueStart,
                    onClick = {},
                ) {
                    Text(
                        text = "قطعة مختارة بإطار ليموني وظل أزرق",
                        style = MaterialTheme.typography.titleMedium,
                        color = KhizanaTheme.colors.textPrimary,
                    )
                }
            }
        }
    }
}

@Preview(name = "Card Dark RTL", showBackground = true)
@Composable
private fun NeoBrutalistCardDarkPreview() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        KhizanaTheme(darkTheme = true) {
            Box(
                modifier = Modifier
                    .background(KhizanaTheme.colors.canvas)
                    .padding(20.dp),
            ) {
                NeoBrutalistCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {},
                ) {
                    Text(
                        text = "بطاقة الوضع الداكن بحدود بيضاء باردة",
                        style = MaterialTheme.typography.titleMedium,
                        color = KhizanaTheme.colors.textPrimary,
                    )
                }
            }
        }
    }
}
