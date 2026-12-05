package com.khizana.app.core.designsystem.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalLaundryService
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.khizana.app.core.designsystem.KhizanaPalette
import com.khizana.app.core.designsystem.KhizanaTheme
import com.khizana.app.core.designsystem.components.DecorativeStarsLayer
import com.khizana.app.core.designsystem.components.NeoBrutalistButton
import com.khizana.app.core.designsystem.components.NeoBrutalistButtonStyle
import com.khizana.app.core.designsystem.components.NeoBrutalistCard
import com.khizana.app.core.designsystem.components.NeoBrutalistTag
import com.khizana.app.core.designsystem.components.NeoBrutalistTagTone
import com.khizana.app.core.designsystem.components.NeoBrutalistTextField

/**
 * Android Studio @Preview-only design system visual verification sheet.
 * Strictly private and never wired into AppNavGraph or runtime navigation.
 */
@Composable
private fun DesignSystemPreviewSheet() {
    val colors = KhizanaTheme.colors
    Column(
        modifier = Modifier
            .background(colors.canvas)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        NeoBrutalistCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundBrush = KhizanaPalette.AvatarStageGradient,
            cornerRadius = 20.dp,
            contentPadding = PaddingValues(0.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
            ) {
                DecorativeStarsLayer(modifier = Modifier.matchParentSize())
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NeoBrutalistTag(text = "نظيف", tone = NeoBrutalistTagTone.Clean, leadingIcon = Icons.Rounded.CheckCircle)
            NeoBrutalistTag(text = "يحتاج غسيل", tone = NeoBrutalistTagTone.NeedsWash, leadingIcon = Icons.Rounded.LocalLaundryService)
            NeoBrutalistTag(text = "تطابق مثالي", tone = NeoBrutalistTagTone.AccentLime)
        }

        NeoBrutalistButton(
            text = "تنسيق إطلالة اليوم",
            onClick = {},
            modifier = Modifier.fillMaxWidth(),
            style = NeoBrutalistButtonStyle.PrimaryGradient,
            leadingIcon = Icons.Rounded.AutoAwesome,
        )

        NeoBrutalistButton(
            text = "حفظ الإطلالة",
            onClick = {},
            modifier = Modifier.fillMaxWidth(),
            style = NeoBrutalistButtonStyle.AccentLime,
            isPill = true,
        )

        NeoBrutalistTextField(
            value = "94.0",
            onValueChange = {},
            label = "محيط الصدر",
            unitSuffix = "cm",
            leadingIcon = Icons.Rounded.Straighten,
            numericEmphasis = true,
        )

        NeoBrutalistCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = colors.surfaceMuted,
            shadowOffset = 0.dp,
        ) {
            Text(
                text = "بطاقة معلومات فرعية بدون ظل",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textPrimary,
            )
        }
    }
}

@Preview(name = "Design Kit Light RTL", showBackground = true)
@Composable
private fun DesignSystemPreviewLight() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        KhizanaTheme(darkTheme = false) {
            DesignSystemPreviewSheet()
        }
    }
}

@Preview(name = "Design Kit Dark RTL", showBackground = true)
@Composable
private fun DesignSystemPreviewDark() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        KhizanaTheme(darkTheme = true) {
            DesignSystemPreviewSheet()
        }
    }
}
