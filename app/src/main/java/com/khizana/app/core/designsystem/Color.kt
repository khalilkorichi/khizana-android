package com.khizana.app.core.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Core brand and semantic color tokens for Khizana (خزانة).
 * Aligned strictly with .agent/skills/01-neobrutalism-md3e-ui/DESIGN_TOKENS.md.
 */
object KhizanaPalette {
    // Brand Core Palette
    val ElectricBlueStart = Color(0xFF3A4EFB)
    val ElectricBlueEnd = Color(0xFF33A4FA)
    val AcidLime = Color(0xFFE3FF3B)
    val MidnightSlate = Color(0xFF252943)
    val CoolMist = Color(0xFFDEE0ED)
    val CoolBlack = Color(0xFF0F111A)
    val CoolDarkCanvas = Color(0xFF0B0D14)
    val CoolWhite = Color(0xFFF7F9FC)
    val PureWhite = Color(0xFFFFFFFF)

    // Supporting neutral tones derived strictly from MidnightSlate / CoolMist
    val MutedSlateText = Color(0xFF565C7A)
    val MutedMistText = Color(0xFFB5BAD1)
    val DarkSurfaceElevated = Color(0xFF1A1E33)

    // Semantic Wardrobe & Fit Status Tokens
    val StatusCleanMint = Color(0xFF2CEAA3)
    val StatusNeedsWashAmber = Color(0xFFFFB800)
    val StatusWornCoral = Color(0xFFFF4D6D)
    val CardPureWhite = PureWhite

    // Brand Gradients
    val HeroBlueGradient: Brush = Brush.linearGradient(
        colors = listOf(ElectricBlueStart, ElectricBlueEnd)
    )

    val AvatarStageGradient: Brush = Brush.verticalGradient(
        colors = listOf(MidnightSlate, CoolBlack)
    )
}

@Immutable
data class KhizanaExtendedColors(
    val border: Color,
    val shadow: Color,
    val canvas: Color,
    val surfaceCard: Color,
    val surfaceMuted: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accentLime: Color,
    val accentBlueStart: Color,
    val accentBlueEnd: Color,
    val avatarStageTop: Color,
    val avatarStageBottom: Color,
    val statusClean: Color,
    val statusNeedsWash: Color,
    val statusWorn: Color,
    val isDark: Boolean,
)

val LightKhizanaColors = KhizanaExtendedColors(
    border = KhizanaPalette.CoolBlack,
    shadow = KhizanaPalette.CoolBlack,
    canvas = KhizanaPalette.CoolWhite,
    surfaceCard = KhizanaPalette.PureWhite,
    surfaceMuted = KhizanaPalette.CoolMist,
    textPrimary = KhizanaPalette.CoolBlack,
    textSecondary = KhizanaPalette.MutedSlateText,
    accentLime = KhizanaPalette.AcidLime,
    accentBlueStart = KhizanaPalette.ElectricBlueStart,
    accentBlueEnd = KhizanaPalette.ElectricBlueEnd,
    avatarStageTop = KhizanaPalette.MidnightSlate,
    avatarStageBottom = KhizanaPalette.CoolBlack,
    statusClean = KhizanaPalette.StatusCleanMint,
    statusNeedsWash = KhizanaPalette.StatusNeedsWashAmber,
    statusWorn = KhizanaPalette.StatusWornCoral,
    isDark = false,
)

val DarkKhizanaColors = KhizanaExtendedColors(
    border = KhizanaPalette.CoolWhite,
    shadow = KhizanaPalette.CoolWhite,
    canvas = KhizanaPalette.CoolDarkCanvas,
    surfaceCard = KhizanaPalette.MidnightSlate,
    surfaceMuted = KhizanaPalette.DarkSurfaceElevated,
    textPrimary = KhizanaPalette.CoolWhite,
    textSecondary = KhizanaPalette.MutedMistText,
    accentLime = KhizanaPalette.AcidLime,
    accentBlueStart = KhizanaPalette.ElectricBlueStart,
    accentBlueEnd = KhizanaPalette.ElectricBlueEnd,
    avatarStageTop = KhizanaPalette.MidnightSlate,
    avatarStageBottom = KhizanaPalette.CoolDarkCanvas,
    statusClean = KhizanaPalette.StatusCleanMint,
    statusNeedsWash = KhizanaPalette.StatusNeedsWashAmber,
    statusWorn = KhizanaPalette.StatusWornCoral,
    isDark = true,
)

val LocalKhizanaColors = staticCompositionLocalOf { LightKhizanaColors }
