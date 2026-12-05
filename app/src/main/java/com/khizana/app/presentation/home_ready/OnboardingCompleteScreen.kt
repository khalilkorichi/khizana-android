package com.khizana.app.presentation.home_ready

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.khizana.app.core.designsystem.KhizanaPalette
import com.khizana.app.core.designsystem.KhizanaShapeTokens
import com.khizana.app.core.designsystem.KhizanaTheme
import com.khizana.app.core.designsystem.MeasurementNumberStyle
import com.khizana.app.core.designsystem.components.DecorativeStarsLayer
import com.khizana.app.core.designsystem.components.NeoBrutalistButton
import com.khizana.app.core.designsystem.components.NeoBrutalistButtonStyle
import com.khizana.app.core.designsystem.components.NeoBrutalistCard
import com.khizana.app.core.designsystem.components.NeoBrutalistIconButton
import com.khizana.app.core.designsystem.components.NeoBrutalistTag
import com.khizana.app.core.designsystem.components.NeoBrutalistTagTone
import com.khizana.app.domain.model.BodyMeasurements
import com.khizana.app.domain.model.UserProfile
import com.khizana.app.presentation.onboarding.components.StarterAvatarPreview

/**
 * Post-onboarding profile & calibrated measurements hub bridging cleanly into
 * Phase 3's Split-Screen Closet & Avatar Studio.
 */
@Composable
fun OnboardingCompleteScreen(
    profile: UserProfile,
    measurements: BodyMeasurements,
    isGuest: Boolean,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onEditProfileClick: () -> Unit,
    onOpenDesignShowcase: () -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = KhizanaTheme.colors

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "أهلاً، ${profile.displayName.ifBlank { "خليل" }}",
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.textPrimary,
                )
                NeoBrutalistTag(
                    text = if (isGuest) "محفوظ محلياً (ضيف)" else "متزامن مع Firebase",
                    tone = if (isGuest) NeoBrutalistTagTone.Neutral else NeoBrutalistTagTone.Clean,
                    leadingIcon = if (isGuest) Icons.Rounded.CloudOff else Icons.Rounded.CloudDone,
                    shadowOffset = 0.dp,
                )
            }

            NeoBrutalistIconButton(
                icon = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                contentDescription = if (isDarkTheme) "الوضع الفاتح" else "الوضع الداكن",
                onClick = onToggleTheme,
                backgroundColor = if (isDarkTheme) KhizanaPalette.AcidLime else KhizanaPalette.MidnightSlate,
                iconTint = if (isDarkTheme) KhizanaPalette.CoolBlack else KhizanaPalette.AcidLime,
            )
        }

        // Personalized Avatar Stage Card
        NeoBrutalistCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundBrush = KhizanaPalette.AvatarStageGradient,
            borderColor = colors.border,
            shadowColor = colors.shadow,
            borderWidth = KhizanaShapeTokens.HeavyBorderWidth,
            cornerRadius = 20.dp,
            contentPadding = PaddingValues(0.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(276.dp),
            ) {
                DecorativeStarsLayer(modifier = Modifier.matchParentSize())

                StarterAvatarPreview(
                    gender = profile.gender,
                    avatarConfig = profile.avatarConfig,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .height(240.dp),
                )

                NeoBrutalistTag(
                    text = "${profile.gender.labelAr} • ${profile.heightCm.toInt()}cm / ${profile.weightKg.toInt()}kg",
                    tone = NeoBrutalistTagTone.AccentLime,
                    shadowOffset = 3.dp,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp),
                )

                NeoBrutalistTag(
                    text = profile.preferredFit.labelAr.substringBefore(" "),
                    tone = NeoBrutalistTagTone.ElectricBlue,
                    shadowOffset = 3.dp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(14.dp),
                )
            }
        }

        // Standard Sizes Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SummarySizeCard("العلوي", measurements.standardTopSize, Modifier.weight(1f))
            SummarySizeCard("السفلي", measurements.standardBottomSize, Modifier.weight(1f))
            SummarySizeCard("الحذاء", "EU ${measurements.shoeSizeEu.toInt()}", Modifier.weight(1f))
        }

        // Calibrated cm Measurements Card (shadowless info card)
        NeoBrutalistCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = colors.surfaceMuted,
            shadowOffset = 0.dp,
            contentPadding = PaddingValues(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "قياسات جسمك المرجعية (cm)",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                )
                MeasurementRow("عرض الأكتاف", "${measurements.shoulderWidthCm} cm", "محيط الصدر", "${measurements.chestCm} cm")
                MeasurementRow("محيط الخصر", "${measurements.waistCm} cm", "محيط الأرداف", "${measurements.hipsCm} cm")
                MeasurementRow("طول الكم", "${measurements.sleeveLengthCm} cm", "الساق الداخلي", "${measurements.inseamCm} cm")
                MeasurementRow("طول القدم", "${measurements.footLengthCm} cm", "بنية الجسم", profile.avatarConfig.bodyBuild.labelAr)
            }
        }

        // Actions
        NeoBrutalistButton(
            text = "تعديل المقاسات والشخصية",
            onClick = onEditProfileClick,
            modifier = Modifier.fillMaxWidth(),
            style = NeoBrutalistButtonStyle.PrimaryGradient,
            leadingIcon = Icons.Rounded.Edit,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            NeoBrutalistButton(
                text = "نظام التصميم",
                onClick = onOpenDesignShowcase,
                modifier = Modifier.weight(1f),
                style = NeoBrutalistButtonStyle.Surface,
                leadingIcon = Icons.Rounded.Palette,
            )
            NeoBrutalistButton(
                text = "تسجيل الخروج",
                onClick = onSignOutClick,
                modifier = Modifier.weight(1f),
                style = NeoBrutalistButtonStyle.Danger,
                leadingIcon = Icons.AutoMirrored.Rounded.Logout,
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun SummarySizeCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val colors = KhizanaTheme.colors
    NeoBrutalistCard(
        modifier = modifier,
        backgroundColor = colors.surfaceCard,
        shadowOffset = 3.dp,
        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 8.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
            )
            Text(
                text = value,
                style = MeasurementNumberStyle,
                color = if (colors.isDark) KhizanaPalette.AcidLime else KhizanaPalette.ElectricBlueStart,
            )
        }
    }
}

@Composable
private fun MeasurementRow(
    leftLabel: String,
    leftValue: String,
    rightLabel: String,
    rightValue: String,
) {
    val colors = KhizanaTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(leftLabel, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(leftValue, style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
            }
        }
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(rightLabel, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(rightValue, style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
            }
        }
    }
}

@Preview(name = "Onboarding Complete Light", showSystemUi = true)
@Composable
private fun OnboardingCompletePreview() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        KhizanaTheme(darkTheme = false) {
            OnboardingCompleteScreen(
                profile = UserProfile(displayName = "خليل", onboardingCompleted = true),
                measurements = BodyMeasurements(),
                isGuest = false,
                isDarkTheme = false,
                onToggleTheme = {},
                onEditProfileClick = {},
                onOpenDesignShowcase = {},
                onSignOutClick = {},
            )
        }
    }
}
