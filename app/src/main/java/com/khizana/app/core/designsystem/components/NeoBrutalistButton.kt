package com.khizana.app.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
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

enum class NeoBrutalistButtonStyle {
    PrimaryGradient,
    AccentLime,
    Surface,
    Danger,
}

/**
 * Tactile Neo-Brutalist action button with hard 4.dp zero-blur shadow, 2.dp solid border,
 * and Material 3 Expressive mechanical spring press.
 */
@Composable
fun NeoBrutalistButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: NeoBrutalistButtonStyle = NeoBrutalistButtonStyle.PrimaryGradient,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    isPill: Boolean = false,
    shadowOffset: Dp = KhizanaShapeTokens.ShadowOffset,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
) {
    val colors = KhizanaTheme.colors
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressProgressState = rememberTactilePressProgress(
        interactionSource = interactionSource,
        enabled = enabled,
    )

    val cornerRadius = if (isPill) 999.dp else KhizanaShapeTokens.CardCornerRadius
    val shape = remember(isPill) { if (isPill) CircleShape else RoundedCornerShape(KhizanaShapeTokens.CardCornerRadius) }

    val (bgColor, bgBrush, contentColor) = when (style) {
        NeoBrutalistButtonStyle.PrimaryGradient -> Triple(
            KhizanaPalette.ElectricBlueStart,
            KhizanaPalette.HeroBlueGradient,
            KhizanaPalette.PureWhite,
        )
        NeoBrutalistButtonStyle.AccentLime -> Triple(
            KhizanaPalette.AcidLime,
            null,
            KhizanaPalette.CoolBlack,
        )
        NeoBrutalistButtonStyle.Surface -> Triple(
            colors.surfaceCard,
            null,
            colors.textPrimary,
        )
        NeoBrutalistButtonStyle.Danger -> Triple(
            KhizanaPalette.StatusWornCoral,
            null,
            KhizanaPalette.PureWhite,
        )
    }

    val effectiveAlpha = if (enabled) 1f else 0.5f
    val borderColor = if (style == NeoBrutalistButtonStyle.AccentLime) {
        KhizanaPalette.CoolBlack
    } else {
        colors.border
    }

    val bgModifier = if (bgBrush != null && enabled) {
        Modifier.background(bgBrush)
    } else {
        Modifier.background(bgColor.copy(alpha = effectiveAlpha))
    }

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .tactilePressTranslation(
                maxOffset = shadowOffset,
                pressProgress = { pressProgressState.value },
            )
            .neoBrutalistDynamicShadow(
                color = colors.shadow.copy(alpha = effectiveAlpha),
                cornerRadius = cornerRadius,
                maxOffset = shadowOffset,
                pressProgress = { pressProgressState.value },
            )
            .clip(shape)
            .then(bgModifier)
            .border(BorderStroke(KhizanaShapeTokens.BorderWidth, borderColor.copy(alpha = effectiveAlpha)), shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            )
            .padding(contentPadding),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = contentColor.copy(alpha = effectiveAlpha),
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor.copy(alpha = effectiveAlpha),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Circular floating Neo-Brutalist icon button (CircleShape / 999.dp)
 * for Avatar Stage controls (Undo, Redo, Settings, Add Garment).
 */
@Composable
fun NeoBrutalistIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = KhizanaTheme.colors.surfaceCard,
    backgroundBrush: Brush? = null,
    iconTint: Color = KhizanaTheme.colors.textPrimary,
    borderColor: Color = KhizanaTheme.colors.border,
    shadowColor: Color = KhizanaTheme.colors.shadow,
    size: Dp = 48.dp,
    shadowOffset: Dp = 3.dp,
    enabled: Boolean = true,
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressProgressState = rememberTactilePressProgress(
        interactionSource = interactionSource,
        enabled = enabled,
    )
    val alpha = if (enabled) 1f else 0.45f
    val bgModifier = if (backgroundBrush != null && enabled) {
        Modifier.background(backgroundBrush)
    } else {
        Modifier.background(backgroundColor.copy(alpha = alpha))
    }

    Box(
        modifier = modifier
            .size(size)
            .tactilePressTranslation(
                maxOffset = shadowOffset,
                pressProgress = { pressProgressState.value },
            )
            .neoBrutalistDynamicShadow(
                color = shadowColor.copy(alpha = alpha),
                cornerRadius = size / 2,
                maxOffset = shadowOffset,
                pressProgress = { pressProgressState.value },
            )
            .clip(CircleShape)
            .then(bgModifier)
            .border(BorderStroke(KhizanaShapeTokens.BorderWidth, borderColor.copy(alpha = alpha)), CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint.copy(alpha = alpha),
            modifier = Modifier.size(22.dp),
        )
    }
}

@Preview(name = "Buttons Light RTL", showBackground = true)
@Composable
private fun NeoBrutalistButtonsLightPreview() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        KhizanaTheme(darkTheme = false) {
            Column(
                modifier = Modifier
                    .background(KhizanaTheme.colors.canvas)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                NeoBrutalistButton(
                    text = "تنسيق إطلالة بالذكاء الاصطناعي",
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                    style = NeoBrutalistButtonStyle.PrimaryGradient,
                    leadingIcon = Icons.Rounded.AutoAwesome,
                )
                NeoBrutalistButton(
                    text = "حفظ الإطلالة",
                    onClick = {},
                    style = NeoBrutalistButtonStyle.AccentLime,
                    leadingIcon = Icons.Rounded.Checkroom,
                    isPill = true,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    NeoBrutalistIconButton(
                        icon = Icons.AutoMirrored.Rounded.Undo,
                        contentDescription = "تراجع",
                        onClick = {},
                    )
                    NeoBrutalistButton(
                        text = "إلغاء",
                        onClick = {},
                        style = NeoBrutalistButtonStyle.Danger,
                    )
                }
            }
        }
    }
}
