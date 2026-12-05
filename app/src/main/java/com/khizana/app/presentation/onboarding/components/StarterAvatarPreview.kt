package com.khizana.app.presentation.onboarding.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.khizana.app.core.designsystem.KhizanaPalette
import com.khizana.app.core.designsystem.KhizanaTheme
import com.khizana.app.domain.model.AvatarConfig
import com.khizana.app.domain.model.BodyBuild
import com.khizana.app.domain.model.Gender

/**
 * Stylized Neo-Brutalist full-body starter avatar rendered purely offline with crisp
 * CoolBlack ink outlines, reacting live to Gender, BodyBuild, Skin Tone, Hair, Beard, and Glasses.
 */
@Composable
fun StarterAvatarPreview(
    gender: Gender,
    avatarConfig: AvatarConfig,
    modifier: Modifier = Modifier,
) {
    val skinColor = remember(avatarConfig.skinToneHex) { parseHexColor(avatarConfig.skinToneHex, Color(0xFFE0AC69)) }
    val hairColor = remember(avatarConfig.hairColorHex) { parseHexColor(avatarConfig.hairColorHex, Color(0xFF1C1C1C)) }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxHeight()
                .aspectRatio(0.58f),
        ) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val ink = KhizanaPalette.CoolBlack
            val stroke = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            val thinStroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

            val buildWidthFactor = when (avatarConfig.bodyBuild) {
                BodyBuild.SLIM -> 0.88f
                BodyBuild.ATHLETIC -> 1.02f
                BodyBuild.REGULAR -> 1.00f
                BodyBuild.CURVY -> 1.08f
                BodyBuild.BROAD -> 1.14f
            }

            // Ground soft Neo-Brutalist floor shadow oval
            drawOval(
                color = KhizanaPalette.CoolBlack.copy(alpha = 0.45f),
                topLeft = Offset(cx - w * 0.28f, h * 0.90f),
                size = Size(w * 0.56f, h * 0.055f),
            )

            // Back hair layer for long female styles / hijab
            val headRadius = w * 0.175f
            val headCenterY = h * 0.20f
            if (avatarConfig.hairStyleId == "hair_long_wavy_01") {
                val backHair = Path().apply {
                    moveTo(cx - headRadius * 1.15f, headCenterY - headRadius * 0.1f)
                    quadraticTo(cx - headRadius * 1.35f, headCenterY + headRadius * 1.7f, cx - headRadius * 0.95f, h * 0.44f)
                    lineTo(cx + headRadius * 0.95f, h * 0.44f)
                    quadraticTo(cx + headRadius * 1.35f, headCenterY + headRadius * 1.7f, cx + headRadius * 1.15f, headCenterY - headRadius * 0.1f)
                    close()
                }
                drawPath(backHair, color = hairColor)
                drawPath(backHair, color = ink, style = stroke)
            } else if (avatarConfig.hairStyleId == "hair_hijab_03") {
                val hijabPath = Path().apply {
                    moveTo(cx - headRadius * 1.25f, headCenterY - headRadius * 0.15f)
                    quadraticTo(cx, headCenterY - headRadius * 1.65f, cx + headRadius * 1.25f, headCenterY - headRadius * 0.15f)
                    lineTo(cx + headRadius * 1.45f, h * 0.43f)
                    quadraticTo(cx, h * 0.49f, cx - headRadius * 1.45f, h * 0.43f)
                    close()
                }
                drawPath(hijabPath, color = hairColor)
                drawPath(hijabPath, color = ink, style = stroke)
            }

            // Legs / Trousers (Midnight Slate)
            val legW = w * 0.135f * buildWidthFactor
            val hipW = (if (gender == Gender.FEMALE) w * 0.42f else w * 0.36f) * buildWidthFactor
            val waistY = h * 0.54f
            val ankleY = h * 0.86f

            if (gender == Gender.FEMALE && avatarConfig.hairStyleId == "hair_hijab_03") {
                // Modest long skirt silhouette
                val skirt = Path().apply {
                    moveTo(cx - hipW * 0.46f, waistY)
                    lineTo(cx + hipW * 0.46f, waistY)
                    lineTo(cx + hipW * 0.62f, ankleY)
                    lineTo(cx - hipW * 0.62f, ankleY)
                    close()
                }
                drawPath(skirt, color = KhizanaPalette.MidnightSlate)
                drawPath(skirt, color = ink, style = stroke)
            } else {
                val leftLegX = cx - legW - w * 0.025f
                val rightLegX = cx + w * 0.025f
                drawRoundRect(
                    color = KhizanaPalette.MidnightSlate,
                    topLeft = Offset(leftLegX, waistY),
                    size = Size(legW, ankleY - waistY),
                    cornerRadius = CornerRadius(12f, 12f),
                )
                drawRoundRect(
                    color = ink,
                    topLeft = Offset(leftLegX, waistY),
                    size = Size(legW, ankleY - waistY),
                    cornerRadius = CornerRadius(12f, 12f),
                    style = stroke,
                )
                drawRoundRect(
                    color = KhizanaPalette.MidnightSlate,
                    topLeft = Offset(rightLegX, waistY),
                    size = Size(legW, ankleY - waistY),
                    cornerRadius = CornerRadius(12f, 12f),
                )
                drawRoundRect(
                    color = ink,
                    topLeft = Offset(rightLegX, waistY),
                    size = Size(legW, ankleY - waistY),
                    cornerRadius = CornerRadius(12f, 12f),
                    style = stroke,
                )
            }

            // Sneakers (Acid Lime accents!)
            val shoeW = w * 0.17f
            val shoeH = h * 0.055f
            val leftShoeX = cx - shoeW - w * 0.03f
            val rightShoeX = cx + w * 0.03f
            listOf(leftShoeX, rightShoeX).forEach { sx ->
                drawRoundRect(
                    color = KhizanaPalette.AcidLime,
                    topLeft = Offset(sx, ankleY - shoeH * 0.15f),
                    size = Size(shoeW, shoeH),
                    cornerRadius = CornerRadius(16f, 16f),
                )
                drawRoundRect(
                    color = ink,
                    topLeft = Offset(sx, ankleY - shoeH * 0.15f),
                    size = Size(shoeW, shoeH),
                    cornerRadius = CornerRadius(16f, 16f),
                    style = stroke,
                )
            }

            // Arms
            val shoulderW = (if (gender == Gender.MALE) w * 0.48f else w * 0.40f) * buildWidthFactor
            val torsoTopY = h * 0.32f
            val armW = w * 0.095f
            val armH = h * 0.23f
            listOf(cx - shoulderW * 0.56f - armW * 0.35f, cx + shoulderW * 0.56f - armW * 0.65f).forEach { ax ->
                drawRoundRect(
                    color = skinColor,
                    topLeft = Offset(ax, torsoTopY + h * 0.02f),
                    size = Size(armW, armH),
                    cornerRadius = CornerRadius(18f, 18f),
                )
                drawRoundRect(
                    color = ink,
                    topLeft = Offset(ax, torsoTopY + h * 0.02f),
                    size = Size(armW, armH),
                    cornerRadius = CornerRadius(18f, 18f),
                    style = stroke,
                )
            }

            // Starter Top (Electric Blue Hero Gradient)
            val topPath = Path().apply {
                val halfShoulder = shoulderW * 0.52f
                val halfWaist = (if (gender == Gender.FEMALE) shoulderW * 0.42f else shoulderW * 0.46f)
                moveTo(cx - halfShoulder, torsoTopY + 12f)
                quadraticTo(cx, torsoTopY - 8f, cx + halfShoulder, torsoTopY + 12f)
                lineTo(cx + halfWaist, waistY + h * 0.02f)
                quadraticTo(cx, waistY + h * 0.045f, cx - halfWaist, waistY + h * 0.02f)
                close()
            }
            drawPath(
                path = topPath,
                brush = Brush.linearGradient(
                    colors = listOf(KhizanaPalette.ElectricBlueStart, KhizanaPalette.ElectricBlueEnd),
                    start = Offset(cx - shoulderW * 0.5f, torsoTopY),
                    end = Offset(cx + shoulderW * 0.5f, waistY),
                ),
            )
            drawPath(path = topPath, color = ink, style = stroke)

            // Subtle chest monogram accent on starter shirt
            drawCircle(
                color = KhizanaPalette.AcidLime,
                radius = w * 0.032f,
                center = Offset(cx + shoulderW * 0.18f, torsoTopY + h * 0.075f),
            )
            drawCircle(
                color = ink,
                radius = w * 0.032f,
                center = Offset(cx + shoulderW * 0.18f, torsoTopY + h * 0.075f),
                style = thinStroke,
            )

            // Neck
            val neckW = w * 0.11f
            val neckH = h * 0.065f
            drawRoundRect(
                color = skinColor,
                topLeft = Offset(cx - neckW / 2f, headCenterY + headRadius * 0.65f),
                size = Size(neckW, neckH),
                cornerRadius = CornerRadius(8f, 8f),
            )
            drawRoundRect(
                color = ink,
                topLeft = Offset(cx - neckW / 2f, headCenterY + headRadius * 0.65f),
                size = Size(neckW, neckH),
                cornerRadius = CornerRadius(8f, 8f),
                style = thinStroke,
            )

            // Head
            drawCircle(
                color = skinColor,
                radius = headRadius,
                center = Offset(cx, headCenterY),
            )
            drawCircle(
                color = ink,
                radius = headRadius,
                center = Offset(cx, headCenterY),
                style = stroke,
            )

            // Facial Hair (Male options) - clean lower jawline & chin beard below smile
            if (gender == Gender.MALE && avatarConfig.facialHairId != "none") {
                val isFull = avatarConfig.facialHairId == "beard_full_02"
                val jawTopY = headCenterY + headRadius * (if (isFull) 0.12f else 0.34f)
                val chinBottomY = headCenterY + headRadius * (if (isFull) 1.14f else 1.02f)
                val jawHalfW = headRadius * (if (isFull) 0.96f else 0.88f)
                val beardPath = Path().apply {
                    moveTo(cx - jawHalfW, jawTopY)
                    quadraticTo(cx - headRadius * 0.65f, headCenterY + headRadius * 0.62f, cx, headCenterY + headRadius * 0.64f)
                    quadraticTo(cx + headRadius * 0.65f, headCenterY + headRadius * 0.62f, cx + jawHalfW, jawTopY)
                    quadraticTo(cx + headRadius * 0.98f, headCenterY + headRadius * 0.95f, cx, chinBottomY)
                    quadraticTo(cx - headRadius * 0.98f, headCenterY + headRadius * 0.95f, cx - jawHalfW, jawTopY)
                    close()
                }
                drawPath(beardPath, color = hairColor.copy(alpha = 0.94f))
                drawPath(beardPath, color = ink, style = thinStroke)
            }

            // Eyes & Confident Smile
            val eyeOffsetX = headRadius * 0.34f
            val eyeY = headCenterY - headRadius * 0.08f
            drawCircle(color = ink, radius = headRadius * 0.085f, center = Offset(cx - eyeOffsetX, eyeY))
            drawCircle(color = ink, radius = headRadius * 0.085f, center = Offset(cx + eyeOffsetX, eyeY))

            val smilePath = Path().apply {
                moveTo(cx - headRadius * 0.24f, headCenterY + headRadius * 0.28f)
                quadraticTo(cx, headCenterY + headRadius * 0.44f, cx + headRadius * 0.24f, headCenterY + headRadius * 0.28f)
            }
            drawPath(smilePath, color = ink, style = thinStroke)

            // Front Hair Layer
            when (avatarConfig.hairStyleId) {
                "hair_hijab_03" -> {
                    val drape = Path().apply {
                        moveTo(cx - headRadius * 1.08f, headCenterY - headRadius * 0.1f)
                        quadraticTo(cx, headCenterY - headRadius * 1.25f, cx + headRadius * 1.08f, headCenterY - headRadius * 0.1f)
                        quadraticTo(cx, headCenterY - headRadius * 0.68f, cx - headRadius * 1.08f, headCenterY - headRadius * 0.1f)
                        close()
                    }
                    drawPath(drape, color = hairColor)
                    drawPath(drape, color = ink, style = stroke)
                }
                "hair_curly_02" -> {
                    val puffs = listOf(
                        Offset(cx - headRadius * 0.65f, headCenterY - headRadius * 0.72f) to headRadius * 0.42f,
                        Offset(cx, headCenterY - headRadius * 0.92f) to headRadius * 0.48f,
                        Offset(cx + headRadius * 0.65f, headCenterY - headRadius * 0.72f) to headRadius * 0.42f,
                    )
                    puffs.forEach { (center, r) ->
                        drawCircle(color = hairColor, radius = r, center = center)
                        drawCircle(color = ink, radius = r, center = center, style = thinStroke)
                    }
                }
                "hair_bob_02" -> {
                    val bob = Path().apply {
                        moveTo(cx - headRadius * 1.1f, headCenterY + headRadius * 0.35f)
                        quadraticTo(cx - headRadius * 1.15f, headCenterY - headRadius * 1.15f, cx, headCenterY - headRadius * 1.12f)
                        quadraticTo(cx + headRadius * 1.15f, headCenterY - headRadius * 1.15f, cx + headRadius * 1.1f, headCenterY + headRadius * 0.35f)
                        quadraticTo(cx + headRadius * 0.72f, headCenterY - headRadius * 0.52f, cx, headCenterY - headRadius * 0.58f)
                        quadraticTo(cx - headRadius * 0.72f, headCenterY - headRadius * 0.52f, cx - headRadius * 1.1f, headCenterY + headRadius * 0.35f)
                        close()
                    }
                    drawPath(bob, color = hairColor)
                    drawPath(bob, color = ink, style = stroke)
                }
                else -> {
                    // Clean modern hair crown (works for short, fade, and long wavy top)
                    val crown = Path().apply {
                        moveTo(cx - headRadius * 0.96f, headCenterY - headRadius * 0.16f)
                        quadraticTo(cx - headRadius * 0.85f, headCenterY - headRadius * 1.25f, cx, headCenterY - headRadius * 1.14f)
                        quadraticTo(cx + headRadius * 0.92f, headCenterY - headRadius * 1.22f, cx + headRadius * 0.96f, headCenterY - headRadius * 0.16f)
                        quadraticTo(cx + headRadius * 0.40f, headCenterY - headRadius * 0.62f, cx, headCenterY - headRadius * 0.56f)
                        quadraticTo(cx - headRadius * 0.45f, headCenterY - headRadius * 0.62f, cx - headRadius * 0.96f, headCenterY - headRadius * 0.16f)
                        close()
                    }
                    drawPath(crown, color = hairColor)
                    drawPath(crown, color = ink, style = stroke)
                }
            }

            // Glasses Accessories
            when (avatarConfig.glassesId) {
                "glasses_rect_black" -> {
                    val gw = headRadius * 0.58f
                    val gh = headRadius * 0.36f
                    val gy = eyeY - gh / 2f
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.22f),
                        topLeft = Offset(cx - eyeOffsetX - gw / 2f, gy),
                        size = Size(gw, gh),
                        cornerRadius = CornerRadius(6f, 6f),
                    )
                    drawRoundRect(
                        color = ink,
                        topLeft = Offset(cx - eyeOffsetX - gw / 2f, gy),
                        size = Size(gw, gh),
                        cornerRadius = CornerRadius(6f, 6f),
                        style = thinStroke,
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.22f),
                        topLeft = Offset(cx + eyeOffsetX - gw / 2f, gy),
                        size = Size(gw, gh),
                        cornerRadius = CornerRadius(6f, 6f),
                    )
                    drawRoundRect(
                        color = ink,
                        topLeft = Offset(cx + eyeOffsetX - gw / 2f, gy),
                        size = Size(gw, gh),
                        cornerRadius = CornerRadius(6f, 6f),
                        style = thinStroke,
                    )
                    drawLine(
                        color = ink,
                        start = Offset(cx - eyeOffsetX + gw / 2f, eyeY),
                        end = Offset(cx + eyeOffsetX - gw / 2f, eyeY),
                        strokeWidth = 2.dp.toPx(),
                    )
                }
                "sunglasses_lime" -> {
                    val gw = headRadius * 0.62f
                    val gh = headRadius * 0.38f
                    val gy = eyeY - gh / 2f
                    listOf(cx - eyeOffsetX - gw / 2f, cx + eyeOffsetX - gw / 2f).forEach { gx ->
                        drawRoundRect(
                            color = KhizanaPalette.CoolBlack,
                            topLeft = Offset(gx, gy),
                            size = Size(gw, gh),
                            cornerRadius = CornerRadius(10f, 10f),
                        )
                        drawRoundRect(
                            color = KhizanaPalette.AcidLime,
                            topLeft = Offset(gx, gy),
                            size = Size(gw, gh),
                            cornerRadius = CornerRadius(10f, 10f),
                            style = thinStroke,
                        )
                    }
                    drawLine(
                        color = KhizanaPalette.AcidLime,
                        start = Offset(cx - eyeOffsetX + gw / 2f, eyeY),
                        end = Offset(cx + eyeOffsetX - gw / 2f, eyeY),
                        strokeWidth = 2.2.dp.toPx(),
                    )
                }
            }
        }
    }
}

private fun parseHexColor(hex: String, fallback: Color): Color =
    runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(fallback)

@Preview(name = "Starter Avatar Male", showBackground = true)
@Composable
private fun StarterAvatarMalePreview() {
    KhizanaTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .width(180.dp)
                .height(260.dp)
                .background(KhizanaPalette.AvatarStageGradient),
            contentAlignment = Alignment.Center,
        ) {
            StarterAvatarPreview(
                gender = Gender.MALE,
                avatarConfig = AvatarConfig(
                    skinToneHex = "#E0AC69",
                    hairStyleId = "hair_short_01",
                    facialHairId = "beard_trimmed_01",
                    glassesId = "glasses_rect_black",
                    bodyBuild = BodyBuild.ATHLETIC,
                ),
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
