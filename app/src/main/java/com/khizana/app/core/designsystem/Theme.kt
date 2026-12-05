package com.khizana.app.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

private val KhizanaLightColorScheme = lightColorScheme(
    primary = KhizanaPalette.ElectricBlueStart,
    onPrimary = KhizanaPalette.PureWhite,
    primaryContainer = KhizanaPalette.ElectricBlueEnd,
    onPrimaryContainer = KhizanaPalette.CoolBlack,
    secondary = KhizanaPalette.MidnightSlate,
    onSecondary = KhizanaPalette.CoolWhite,
    secondaryContainer = KhizanaPalette.CoolMist,
    onSecondaryContainer = KhizanaPalette.CoolBlack,
    tertiary = KhizanaPalette.AcidLime,
    onTertiary = KhizanaPalette.CoolBlack,
    tertiaryContainer = KhizanaPalette.AcidLime,
    onTertiaryContainer = KhizanaPalette.CoolBlack,
    background = KhizanaPalette.CoolWhite,
    onBackground = KhizanaPalette.CoolBlack,
    surface = KhizanaPalette.PureWhite,
    onSurface = KhizanaPalette.CoolBlack,
    surfaceVariant = KhizanaPalette.CoolMist,
    onSurfaceVariant = KhizanaPalette.MutedSlateText,
    outline = KhizanaPalette.CoolBlack,
    outlineVariant = KhizanaPalette.CoolMist,
    error = KhizanaPalette.StatusWornCoral,
    onError = KhizanaPalette.PureWhite,
)

private val KhizanaDarkColorScheme = darkColorScheme(
    primary = KhizanaPalette.ElectricBlueEnd,
    onPrimary = KhizanaPalette.CoolBlack,
    primaryContainer = KhizanaPalette.ElectricBlueStart,
    onPrimaryContainer = KhizanaPalette.CoolWhite,
    secondary = KhizanaPalette.CoolMist,
    onSecondary = KhizanaPalette.CoolBlack,
    secondaryContainer = KhizanaPalette.MidnightSlate,
    onSecondaryContainer = KhizanaPalette.CoolWhite,
    tertiary = KhizanaPalette.AcidLime,
    onTertiary = KhizanaPalette.CoolBlack,
    tertiaryContainer = KhizanaPalette.AcidLime,
    onTertiaryContainer = KhizanaPalette.CoolBlack,
    background = KhizanaPalette.CoolDarkCanvas,
    onBackground = KhizanaPalette.CoolWhite,
    surface = KhizanaPalette.MidnightSlate,
    onSurface = KhizanaPalette.CoolWhite,
    surfaceVariant = KhizanaPalette.DarkSurfaceElevated,
    onSurfaceVariant = KhizanaPalette.MutedMistText,
    outline = KhizanaPalette.CoolWhite,
    outlineVariant = KhizanaPalette.MidnightSlate,
    error = KhizanaPalette.StatusWornCoral,
    onError = KhizanaPalette.CoolBlack,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun KhizanaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val extendedColors = if (darkTheme) DarkKhizanaColors else LightKhizanaColors
    val colorScheme = if (darkTheme) KhizanaDarkColorScheme else KhizanaLightColorScheme

    CompositionLocalProvider(LocalKhizanaColors provides extendedColors) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = MotionScheme.expressive(),
            shapes = KhizanaShapes,
            typography = KhizanaTypography,
            content = content,
        )
    }
}

object KhizanaTheme {
    val colors: KhizanaExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalKhizanaColors.current

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    val motionScheme: MotionScheme
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.motionScheme
}
