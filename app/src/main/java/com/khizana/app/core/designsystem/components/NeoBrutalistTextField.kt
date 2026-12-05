package com.khizana.app.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.khizana.app.core.designsystem.KhizanaPalette
import com.khizana.app.core.designsystem.KhizanaShapeTokens
import com.khizana.app.core.designsystem.KhizanaTheme
import com.khizana.app.core.designsystem.MeasurementNumberStyle
import com.khizana.app.core.designsystem.neoBrutalistShadow

/**
 * Neo-Brutalist input field engineered for crisp cm body/garment measurements and search.
 * Shifts its hard 4.dp shadow color to ElectricBlue / AcidLime on focus using M3E motion.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NeoBrutalistTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "",
    unitSuffix: String? = null,
    leadingIcon: ImageVector? = null,
    isError: Boolean = false,
    supportingText: String? = null,
    singleLine: Boolean = true,
    enabled: Boolean = true,
    numericEmphasis: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val colors = KhizanaTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val effectsSpec = MaterialTheme.motionScheme.fastEffectsSpec<androidx.compose.ui.graphics.Color>()

    val targetShadowColor = when {
        isError -> KhizanaPalette.StatusWornCoral
        isFocused -> if (colors.isDark) KhizanaPalette.AcidLime else KhizanaPalette.ElectricBlueStart
        else -> colors.shadow
    }
    val targetBorderColor = when {
        isError -> KhizanaPalette.StatusWornCoral
        isFocused -> if (colors.isDark) KhizanaPalette.AcidLime else KhizanaPalette.ElectricBlueStart
        else -> colors.border
    }

    val shadowColor by animateColorAsState(
        targetValue = targetShadowColor,
        animationSpec = effectsSpec,
        label = "field_shadow_color",
    )
    val borderColor by animateColorAsState(
        targetValue = targetBorderColor,
        animationSpec = effectsSpec,
        label = "field_border_color",
    )

    val shape = remember { RoundedCornerShape(KhizanaShapeTokens.FieldCornerRadius) }
    val baseTextStyle: TextStyle = if (numericEmphasis) {
        MeasurementNumberStyle.copy(color = colors.textPrimary)
    } else {
        MaterialTheme.typography.bodyLarge.copy(color = colors.textPrimary)
    }

    Column(modifier = modifier) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary,
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = singleLine,
            textStyle = baseTextStyle,
            cursorBrush = SolidColor(
                if (colors.isDark) KhizanaPalette.AcidLime else KhizanaPalette.ElectricBlueStart
            ),
            interactionSource = interactionSource,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .neoBrutalistShadow(
                            color = shadowColor,
                            offsetX = KhizanaShapeTokens.ShadowOffset,
                            offsetY = KhizanaShapeTokens.ShadowOffset,
                            cornerRadius = KhizanaShapeTokens.FieldCornerRadius,
                        )
                        .clip(shape)
                        .background(colors.surfaceCard)
                        .border(BorderStroke(KhizanaShapeTokens.BorderWidth, borderColor), shape)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (leadingIcon != null) {
                            Icon(
                                imageVector = leadingIcon,
                                contentDescription = null,
                                tint = if (isFocused) borderColor else colors.textSecondary,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            if (value.isEmpty() && placeholder.isNotEmpty()) {
                                Text(
                                    text = placeholder,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary,
                                )
                            }
                            innerTextField()
                        }
                    }

                    if (!unitSuffix.isNullOrBlank()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (isFocused) KhizanaPalette.AcidLime else colors.surfaceMuted
                                )
                                .border(
                                    BorderStroke(1.5.dp, KhizanaPalette.CoolBlack),
                                    CircleShape,
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = unitSuffix,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isFocused) KhizanaPalette.CoolBlack else colors.textPrimary,
                            )
                        }
                    }
                }
            },
        )

        if (!supportingText.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = supportingText,
                style = MaterialTheme.typography.bodySmall,
                color = if (isError) KhizanaPalette.StatusWornCoral else colors.textSecondary,
            )
        }
    }
}

@Preview(name = "TextField Light RTL", showBackground = true)
@Composable
private fun NeoBrutalistTextFieldPreview() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        KhizanaTheme(darkTheme = false) {
            Column(
                modifier = Modifier
                    .background(KhizanaTheme.colors.canvas)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                NeoBrutalistTextField(
                    value = "94.0",
                    onValueChange = {},
                    label = "محيط الصدر",
                    unitSuffix = "cm",
                    leadingIcon = Icons.Rounded.Straighten,
                    numericEmphasis = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    supportingText = "قياس الجسم المرجعي للمقارنة السريعة",
                )
            }
        }
    }
}
