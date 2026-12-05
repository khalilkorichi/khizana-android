package com.khizana.app.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalLaundryService
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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

enum class NeoBrutalistTagTone {
    Clean,
    NeedsWash,
    Worn,
    AccentLime,
    ElectricBlue,
    Neutral,
}

/**
 * Circular pill badge (CircleShape / 999.dp) with 2.dp border and optional 3.dp hard shadow
 * for wardrobe lifecycle status, fit verdicts, and category chips.
 */
@Composable
fun NeoBrutalistTag(
    text: String,
    modifier: Modifier = Modifier,
    tone: NeoBrutalistTagTone = NeoBrutalistTagTone.Neutral,
    leadingIcon: ImageVector? = null,
    shadowOffset: Dp = KhizanaShapeTokens.TagShadowOffset,
    onClick: (() -> Unit)? = null,
) {
    val colors = KhizanaTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressProgressState = rememberTactilePressProgress(
        interactionSource = interactionSource,
        enabled = onClick != null && shadowOffset > 0.dp,
    )

    val (bgColor, textColor, borderColor) = when (tone) {
        NeoBrutalistTagTone.Clean -> Triple(
            KhizanaPalette.StatusCleanMint,
            KhizanaPalette.CoolBlack,
            KhizanaPalette.CoolBlack,
        )
        NeoBrutalistTagTone.NeedsWash -> Triple(
            KhizanaPalette.StatusNeedsWashAmber,
            KhizanaPalette.CoolBlack,
            KhizanaPalette.CoolBlack,
        )
        NeoBrutalistTagTone.Worn -> Triple(
            KhizanaPalette.StatusWornCoral,
            KhizanaPalette.PureWhite,
            KhizanaPalette.CoolBlack,
        )
        NeoBrutalistTagTone.AccentLime -> Triple(
            KhizanaPalette.AcidLime,
            KhizanaPalette.CoolBlack,
            KhizanaPalette.CoolBlack,
        )
        NeoBrutalistTagTone.ElectricBlue -> Triple(
            KhizanaPalette.ElectricBlueStart,
            KhizanaPalette.PureWhite,
            colors.border,
        )
        NeoBrutalistTagTone.Neutral -> Triple(
            colors.surfaceMuted,
            colors.textPrimary,
            colors.border,
        )
    }

    Row(
        modifier = modifier
            .then(
                if (shadowOffset > 0.dp) {
                    Modifier
                        .tactilePressTranslation(
                            maxOffset = shadowOffset,
                            pressProgress = { pressProgressState.value },
                        )
                        .neoBrutalistDynamicShadow(
                            color = colors.shadow,
                            cornerRadius = 999.dp,
                            maxOffset = shadowOffset,
                            pressProgress = { pressProgressState.value },
                        )
                } else {
                    Modifier
                }
            )
            .clip(CircleShape)
            .background(bgColor)
            .border(BorderStroke(KhizanaShapeTokens.BorderWidth, borderColor), CircleShape)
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
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview(name = "Tags Light RTL", showBackground = true)
@Composable
private fun NeoBrutalistTagPreview() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        KhizanaTheme(darkTheme = false) {
            Row(
                modifier = Modifier
                    .background(KhizanaTheme.colors.canvas)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                NeoBrutalistTag(
                    text = "نظيف 96%",
                    tone = NeoBrutalistTagTone.Clean,
                    leadingIcon = Icons.Rounded.CheckCircle,
                )
                NeoBrutalistTag(
                    text = "يحتاج غسيل",
                    tone = NeoBrutalistTagTone.NeedsWash,
                    leadingIcon = Icons.Rounded.LocalLaundryService,
                )
                NeoBrutalistTag(
                    text = "ضيق",
                    tone = NeoBrutalistTagTone.Worn,
                    leadingIcon = Icons.Rounded.WarningAmber,
                )
            }
        }
    }
}
