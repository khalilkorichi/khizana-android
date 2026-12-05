package com.khizana.app.presentation.avatar_editor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.khizana.app.domain.model.BodyBuild

/**
 * Custom crisp vector icons for the horizontal Avatar Editor category bar,
 * echoing the studio silhouette icon grammar with Neo-Brutalist clarity.
 */
@Composable
fun CategoryTabIcon(
    category: AvatarEditorCategory,
    tint: Color,
    modifier: Modifier = Modifier.size(24.dp),
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (category) {
            AvatarEditorCategory.SELFIE -> {
                // Camera body + lens
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.12f, h * 0.28f),
                    size = Size(w * 0.76f, h * 0.54f),
                    cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
                    style = stroke,
                )
                drawPath(
                    path = Path().apply {
                        moveTo(w * 0.34f, h * 0.28f)
                        lineTo(w * 0.41f, h * 0.17f)
                        lineTo(w * 0.59f, h * 0.17f)
                        lineTo(w * 0.66f, h * 0.28f)
                    },
                    color = tint,
                    style = stroke,
                )
                drawCircle(color = tint, radius = w * 0.14f, center = Offset(w * 0.5f, h * 0.55f), style = stroke)
            }

            AvatarEditorCategory.SKIN_TONE -> {
                // Head circle + droplet accent
                drawCircle(color = tint, radius = w * 0.28f, center = Offset(w * 0.54f, h * 0.56f), style = stroke)
                val drop = Path().apply {
                    moveTo(w * 0.26f, h * 0.14f)
                    quadraticTo(w * 0.40f, h * 0.32f, w * 0.26f, h * 0.42f)
                    quadraticTo(w * 0.12f, h * 0.32f, w * 0.26f, h * 0.14f)
                    close()
                }
                drawPath(drop, color = tint)
            }

            AvatarEditorCategory.HAIRSTYLE -> {
                // Stylized hair crown silhouette
                val hair = Path().apply {
                    moveTo(w * 0.20f, h * 0.68f)
                    quadraticTo(w * 0.14f, h * 0.22f, w * 0.50f, h * 0.18f)
                    quadraticTo(w * 0.86f, h * 0.22f, w * 0.80f, h * 0.68f)
                    quadraticTo(w * 0.72f, h * 0.44f, w * 0.50f, h * 0.42f)
                    quadraticTo(w * 0.28f, h * 0.44f, w * 0.20f, h * 0.68f)
                    close()
                }
                drawPath(hair, color = tint)
            }

            AvatarEditorCategory.HAIR_COLOR -> {
                // Filled color droplet
                val drop = Path().apply {
                    moveTo(w * 0.50f, h * 0.14f)
                    cubicTo(w * 0.78f, h * 0.44f, w * 0.82f, h * 0.78f, w * 0.50f, h * 0.86f)
                    cubicTo(w * 0.18f, h * 0.78f, w * 0.22f, h * 0.44f, w * 0.50f, h * 0.14f)
                    close()
                }
                drawPath(drop, color = tint)
            }

            AvatarEditorCategory.FACIAL_HAIR -> {
                // Classic mustache + goatee dot
                val stache = Path().apply {
                    moveTo(w * 0.12f, h * 0.48f)
                    quadraticTo(w * 0.28f, h * 0.24f, w * 0.50f, h * 0.40f)
                    quadraticTo(w * 0.72f, h * 0.24f, w * 0.88f, h * 0.48f)
                    quadraticTo(w * 0.70f, h * 0.58f, w * 0.50f, h * 0.48f)
                    quadraticTo(w * 0.30f, h * 0.58f, w * 0.12f, h * 0.48f)
                    close()
                }
                drawPath(stache, color = tint)
                val goatee = Path().apply {
                    moveTo(w * 0.40f, h * 0.66f)
                    lineTo(w * 0.60f, h * 0.66f)
                    lineTo(w * 0.50f, h * 0.84f)
                    close()
                }
                drawPath(goatee, color = tint)
            }

            AvatarEditorCategory.FACE_JAW_CHIN -> {
                // Sculpted face & jawline contour
                val face = Path().apply {
                    moveTo(w * 0.22f, h * 0.34f)
                    cubicTo(w * 0.22f, h * 0.14f, w * 0.78f, h * 0.14f, w * 0.78f, h * 0.34f)
                    lineTo(w * 0.76f, h * 0.58f)
                    quadraticTo(w * 0.74f, h * 0.76f, w * 0.50f, h * 0.86f)
                    quadraticTo(w * 0.26f, h * 0.76f, w * 0.24f, h * 0.58f)
                    close()
                }
                drawPath(face, color = tint, style = stroke)
            }

            AvatarEditorCategory.EYES -> {
                val eye = Path().apply {
                    moveTo(w * 0.12f, h * 0.50f)
                    quadraticTo(w * 0.50f, h * 0.20f, w * 0.88f, h * 0.50f)
                    quadraticTo(w * 0.50f, h * 0.80f, w * 0.12f, h * 0.50f)
                    close()
                }
                drawPath(eye, color = tint, style = stroke)
                drawCircle(color = tint, radius = w * 0.13f, center = Offset(w * 0.50f, h * 0.50f))
            }

            AvatarEditorCategory.EYEBROWS -> {
                val brow = Path().apply {
                    moveTo(w * 0.14f, h * 0.60f)
                    quadraticTo(w * 0.44f, h * 0.26f, w * 0.86f, h * 0.52f)
                    quadraticTo(w * 0.46f, h * 0.44f, w * 0.14f, h * 0.60f)
                    close()
                }
                drawPath(brow, color = tint)
            }

            AvatarEditorCategory.NOSE -> {
                val nose = Path().apply {
                    moveTo(w * 0.44f, h * 0.18f)
                    lineTo(w * 0.40f, h * 0.56f)
                    quadraticTo(w * 0.22f, h * 0.68f, w * 0.34f, h * 0.78f)
                    quadraticTo(w * 0.50f, h * 0.84f, w * 0.66f, h * 0.78f)
                    quadraticTo(w * 0.78f, h * 0.68f, w * 0.60f, h * 0.56f)
                    lineTo(w * 0.56f, h * 0.18f)
                }
                drawPath(nose, color = tint, style = stroke)
            }

            AvatarEditorCategory.MOUTH_LIPS -> {
                val lips = Path().apply {
                    moveTo(w * 0.14f, h * 0.52f)
                    quadraticTo(w * 0.34f, h * 0.30f, w * 0.50f, h * 0.42f)
                    quadraticTo(w * 0.66f, h * 0.30f, w * 0.86f, h * 0.52f)
                    quadraticTo(w * 0.50f, h * 0.82f, w * 0.14f, h * 0.52f)
                    close()
                }
                drawPath(lips, color = tint)
            }

            AvatarEditorCategory.EARS -> {
                val ear = Path().apply {
                    moveTo(w * 0.38f, h * 0.28f)
                    cubicTo(w * 0.44f, h * 0.12f, w * 0.76f, h * 0.16f, w * 0.74f, h * 0.46f)
                    cubicTo(w * 0.72f, h * 0.68f, w * 0.58f, h * 0.86f, w * 0.42f, h * 0.82f)
                    quadraticTo(w * 0.32f, h * 0.78f, w * 0.34f, h * 0.66f)
                }
                drawPath(ear, color = tint, style = stroke)
                val inner = Path().apply {
                    moveTo(w * 0.46f, h * 0.36f)
                    quadraticTo(w * 0.60f, h * 0.36f, w * 0.56f, h * 0.58f)
                }
                drawPath(inner, color = tint, style = stroke)
            }

            AvatarEditorCategory.GLASSES -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.10f, h * 0.36f),
                    size = Size(w * 0.34f, h * 0.28f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                    style = stroke,
                )
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.56f, h * 0.36f),
                    size = Size(w * 0.34f, h * 0.28f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                    style = stroke,
                )
                drawLine(tint, Offset(w * 0.44f, h * 0.48f), Offset(w * 0.56f, h * 0.48f), strokeWidth = w * 0.085f)
            }

            AvatarEditorCategory.BODY_BUILD -> {
                drawCircle(color = tint, radius = w * 0.12f, center = Offset(w * 0.50f, h * 0.20f))
                val body = Path().apply {
                    moveTo(w * 0.24f, h * 0.44f)
                    lineTo(w * 0.76f, h * 0.44f)
                    moveTo(w * 0.50f, h * 0.34f)
                    lineTo(w * 0.50f, h * 0.66f)
                    lineTo(w * 0.34f, h * 0.88f)
                    moveTo(w * 0.50f, h * 0.66f)
                    lineTo(w * 0.66f, h * 0.88f)
                }
                drawPath(body, color = tint, style = stroke)
            }
        }
    }
}

/**
 * Neutral sculpted mannequin head preview used in 4-column grids for Hairstyles, Facial Hair, and Glasses
 * (directly matching the clean sculpted preview grammar in the reference screenshots).
 */
@Composable
fun NeutralHeadPreviewCanvas(
    hairStyleId: String? = null,
    facialHairId: String? = null,
    glassesId: String? = null,
    accentHex: String = "#1C1C1C",
    modifier: Modifier = Modifier,
) {
    val accentColor = remember(accentHex) { parseSafeColor(accentHex, Color(0xFF22242C)) }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Back hair behind head silhouette (long female/male hair & hijab drape)
        if (hairStyleId != null) {
            drawBackHairLayer(hairStyleId, accentColor, w, h)
        }

        // Sculpted neutral alabaster head + neck
        val headBrush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFFFFF), Color(0xFFE7EAF2), Color(0xFFD0D5E2)),
            center = Offset(w * 0.46f, h * 0.42f),
            radius = w * 0.48f,
        )
        // Neck
        drawRoundRect(
            brush = headBrush,
            topLeft = Offset(w * 0.40f, h * 0.72f),
            size = Size(w * 0.20f, h * 0.18f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
        )
        // Ears
        drawOval(color = Color(0xFFDCE0EC), topLeft = Offset(w * 0.21f, h * 0.44f), size = Size(w * 0.08f, h * 0.15f))
        drawOval(color = Color(0xFFDCE0EC), topLeft = Offset(w * 0.71f, h * 0.44f), size = Size(w * 0.08f, h * 0.15f))
        // Head oval
        val headPath = Path().apply {
            moveTo(w * 0.26f, h * 0.44f)
            cubicTo(w * 0.26f, h * 0.20f, w * 0.74f, h * 0.20f, w * 0.74f, h * 0.44f)
            cubicTo(w * 0.74f, h * 0.68f, w * 0.62f, h * 0.78f, w * 0.50f, h * 0.78f)
            cubicTo(w * 0.38f, h * 0.78f, w * 0.26f, h * 0.68f, w * 0.26f, h * 0.44f)
            close()
        }
        drawPath(headPath, brush = headBrush)
        drawPath(headPath, color = Color(0xFF9EA5B8).copy(alpha = 0.45f), style = Stroke(width = 1.4.dp.toPx()))

        // Front hair / hijab wrap
        if (hairStyleId != null) {
            drawFrontHairLayer(hairStyleId, accentColor, w, h)
        }

        // Facial hair overlay
        if (facialHairId != null) {
            drawFacialHairLayer(facialHairId, accentColor, w, h)
        }

        // Glasses overlay
        if (glassesId != null) {
            drawGlassesLayer(glassesId, w, h)
        }
    }
}

private fun DrawScope.drawBackHairLayer(styleId: String, color: Color, w: Float, h: Float) {
    val backColor = color.copy(alpha = 0.90f)
    when (styleId) {
        "hair_long_wavy_01", "hair_long_straight" -> {
            val back = Path().apply {
                moveTo(w * 0.16f, h * 0.36f)
                cubicTo(w * 0.12f, h * 0.66f, w * 0.14f, h * 0.90f, w * 0.24f, h * 0.94f)
                lineTo(w * 0.76f, h * 0.94f)
                cubicTo(w * 0.86f, h * 0.90f, w * 0.88f, h * 0.66f, w * 0.84f, h * 0.36f)
                cubicTo(w * 0.80f, h * 0.10f, w * 0.20f, h * 0.10f, w * 0.16f, h * 0.36f)
                close()
            }
            drawPath(back, color = backColor)
        }
        "hair_bob_02", "hair_lob_layered" -> {
            val bottom = if (styleId == "hair_bob_02") h * 0.76f else h * 0.86f
            drawRoundRect(
                color = backColor,
                topLeft = Offset(w * 0.17f, h * 0.16f),
                size = Size(w * 0.66f, bottom - h * 0.16f),
                cornerRadius = CornerRadius(w * 0.24f, w * 0.24f),
            )
        }
        "hair_curly_vol" -> {
            listOf(
                Offset(w * 0.22f, h * 0.36f),
                Offset(w * 0.78f, h * 0.36f),
                Offset(w * 0.18f, h * 0.56f),
                Offset(w * 0.82f, h * 0.56f),
                Offset(w * 0.22f, h * 0.74f),
                Offset(w * 0.78f, h * 0.74f),
                Offset(w * 0.50f, h * 0.20f),
            ).forEach { c ->
                drawCircle(color = backColor, radius = w * 0.16f, center = c)
            }
        }
        "hair_ponytail" -> {
            drawOval(color = backColor, topLeft = Offset(w * 0.62f, h * 0.24f), size = Size(w * 0.26f, h * 0.58f))
        }
        "hair_high_bun", "hair_man_bun" -> {
            drawCircle(color = backColor, radius = w * 0.15f, center = Offset(w * 0.50f, h * 0.15f))
        }
        "hair_braids" -> {
            drawRoundRect(color = backColor, topLeft = Offset(w * 0.16f, h * 0.38f), size = Size(w * 0.13f, h * 0.54f), cornerRadius = CornerRadius(12f, 12f))
            drawRoundRect(color = backColor, topLeft = Offset(w * 0.71f, h * 0.38f), size = Size(w * 0.13f, h * 0.54f), cornerRadius = CornerRadius(12f, 12f))
        }
        "hair_hijab_03", "hair_hijab_modern", "hair_hijab_draped" -> {
            val drape = Path().apply {
                moveTo(w * 0.16f, h * 0.42f)
                cubicTo(w * 0.16f, h * 0.12f, w * 0.84f, h * 0.12f, w * 0.84f, h * 0.42f)
                lineTo(w * 0.88f, h * 0.94f)
                lineTo(w * 0.12f, h * 0.94f)
                close()
            }
            drawPath(drape, color = backColor)
        }
    }
}

private fun DrawScope.drawFrontHairLayer(styleId: String, color: Color, w: Float, h: Float) {
    when (styleId) {
        "hair_bald" -> {
            // Subtle glossy specular arc on bare crown
            drawArc(
                color = Color.White.copy(alpha = 0.75f),
                startAngle = 215f,
                sweepAngle = 55f,
                useCenter = false,
                topLeft = Offset(w * 0.32f, h * 0.25f),
                size = Size(w * 0.36f, h * 0.20f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
            )
        }
        "hair_buzz" -> {
            val cap = Path().apply {
                moveTo(w * 0.26f, h * 0.42f)
                cubicTo(w * 0.27f, h * 0.20f, w * 0.73f, h * 0.20f, w * 0.74f, h * 0.42f)
                quadraticTo(w * 0.50f, h * 0.31f, w * 0.26f, h * 0.42f)
                close()
            }
            drawPath(cap, color = color.copy(alpha = 0.65f))
        }
        "hair_short_01", "hair_fade_03", "hair_side_part", "hair_pixie" -> {
            val topLift = if (styleId == "hair_fade_03") h * 0.14f else h * 0.16f
            val crown = Path().apply {
                moveTo(w * 0.24f, h * 0.44f)
                cubicTo(w * 0.22f, topLift, w * 0.78f, topLift, w * 0.76f, h * 0.44f)
                quadraticTo(w * 0.66f, h * 0.32f, w * 0.48f, h * 0.34f)
                quadraticTo(w * 0.32f, h * 0.36f, w * 0.24f, h * 0.44f)
                close()
            }
            drawPath(crown, color = color)
        }
        "hair_quiff", "hair_textured_crop" -> {
            val quiff = Path().apply {
                moveTo(w * 0.24f, h * 0.42f)
                cubicTo(w * 0.20f, h * 0.10f, w * 0.80f, h * 0.08f, w * 0.76f, h * 0.42f)
                quadraticTo(w * 0.54f, h * 0.30f, w * 0.24f, h * 0.42f)
                close()
            }
            drawPath(quiff, color = color)
        }
        "hair_curly_02", "hair_curly_vol" -> {
            listOf(
                Offset(w * 0.32f, h * 0.27f),
                Offset(w * 0.44f, h * 0.23f),
                Offset(w * 0.56f, h * 0.23f),
                Offset(w * 0.68f, h * 0.27f),
                Offset(w * 0.27f, h * 0.35f),
                Offset(w * 0.73f, h * 0.35f),
            ).forEach { c ->
                drawCircle(color = color, radius = w * 0.105f, center = c)
            }
        }
        "hair_curtains", "hair_medium_wavy" -> {
            val leftPart = Path().apply {
                moveTo(w * 0.50f, h * 0.20f)
                cubicTo(w * 0.28f, h * 0.16f, w * 0.18f, h * 0.38f, w * 0.24f, h * 0.54f)
                quadraticTo(w * 0.32f, h * 0.38f, w * 0.48f, h * 0.32f)
                close()
            }
            val rightPart = Path().apply {
                moveTo(w * 0.50f, h * 0.20f)
                cubicTo(w * 0.72f, h * 0.16f, w * 0.82f, h * 0.38f, w * 0.76f, h * 0.54f)
                quadraticTo(w * 0.68f, h * 0.38f, w * 0.52f, h * 0.32f)
                close()
            }
            drawPath(leftPart, color = color)
            drawPath(rightPart, color = color)
        }
        "hair_hijab_03", "hair_hijab_modern", "hair_hijab_draped" -> {
            val fold = Path().apply {
                moveTo(w * 0.22f, h * 0.38f)
                quadraticTo(w * 0.50f, h * 0.22f, w * 0.78f, h * 0.38f)
                quadraticTo(w * 0.78f, h * 0.16f, w * 0.50f, h * 0.15f)
                quadraticTo(w * 0.22f, h * 0.16f, w * 0.22f, h * 0.38f)
                close()
            }
            drawPath(fold, color = color)
            // Chin wrap scarf band
            val wrap = Path().apply {
                moveTo(w * 0.24f, h * 0.66f)
                quadraticTo(w * 0.50f, h * 0.86f, w * 0.76f, h * 0.66f)
                lineTo(w * 0.82f, h * 0.90f)
                lineTo(w * 0.18f, h * 0.90f)
                close()
            }
            drawPath(wrap, color = color.copy(alpha = 0.92f))
        }
        else -> {
            // Sweeping parted bangs for long/bob/ponytail/bun
            val sweep = Path().apply {
                moveTo(w * 0.24f, h * 0.45f)
                cubicTo(w * 0.22f, h * 0.17f, w * 0.78f, h * 0.17f, w * 0.76f, h * 0.45f)
                quadraticTo(w * 0.64f, h * 0.30f, w * 0.50f, h * 0.30f)
                quadraticTo(w * 0.36f, h * 0.30f, w * 0.24f, h * 0.45f)
                close()
            }
            drawPath(sweep, color = color)
        }
    }
}

private fun DrawScope.drawFacialHairLayer(facialHairId: String, color: Color, w: Float, h: Float) {
    when (facialHairId) {
        "none" -> {
            // Subtle clean-shaven indicator slash
            drawLine(
                color = Color(0xFF9EA5B8).copy(alpha = 0.5f),
                start = Offset(w * 0.38f, h * 0.66f),
                end = Offset(w * 0.62f, h * 0.66f),
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
        "beard_stubble" -> {
            val stubble = Path().apply {
                moveTo(w * 0.28f, h * 0.56f)
                quadraticTo(w * 0.30f, h * 0.77f, w * 0.50f, h * 0.78f)
                quadraticTo(w * 0.70f, h * 0.77f, w * 0.72f, h * 0.56f)
                quadraticTo(w * 0.62f, h * 0.65f, w * 0.50f, h * 0.65f)
                quadraticTo(w * 0.38f, h * 0.65f, w * 0.28f, h * 0.56f)
                close()
            }
            drawPath(stubble, color = color.copy(alpha = 0.38f))
        }
        "beard_trimmed_01", "beard_boxed" -> {
            val beard = Path().apply {
                moveTo(w * 0.27f, h * 0.52f)
                cubicTo(w * 0.27f, h * 0.78f, w * 0.40f, h * 0.82f, w * 0.50f, h * 0.82f)
                cubicTo(w * 0.60f, h * 0.82f, w * 0.73f, h * 0.78f, w * 0.73f, h * 0.52f)
                quadraticTo(w * 0.66f, h * 0.64f, w * 0.50f, h * 0.64f)
                quadraticTo(w * 0.34f, h * 0.64f, w * 0.27f, h * 0.52f)
                close()
            }
            drawPath(beard, color = color.copy(alpha = 0.85f))
        }
        "beard_full_02" -> {
            val full = Path().apply {
                moveTo(w * 0.25f, h * 0.50f)
                cubicTo(w * 0.23f, h * 0.84f, w * 0.38f, h * 0.90f, w * 0.50f, h * 0.90f)
                cubicTo(w * 0.62f, h * 0.90f, w * 0.77f, h * 0.84f, w * 0.75f, h * 0.50f)
                quadraticTo(w * 0.64f, h * 0.62f, w * 0.50f, h * 0.62f)
                quadraticTo(w * 0.36f, h * 0.62f, w * 0.25f, h * 0.50f)
                close()
            }
            drawPath(full, color = color)
        }
        "beard_goatee" -> {
            drawOval(color = color, topLeft = Offset(w * 0.39f, h * 0.65f), size = Size(w * 0.22f, h * 0.16f))
            drawLine(color, Offset(w * 0.38f, h * 0.62f), Offset(w * 0.62f, h * 0.62f), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
        }
        "mustache_classic", "mustache_light" -> {
            val thickness = if (facialHairId == "mustache_classic") 4.2.dp.toPx() else 2.2.dp.toPx()
            val m = Path().apply {
                moveTo(w * 0.33f, h * 0.62f)
                quadraticTo(w * 0.42f, h * 0.56f, w * 0.50f, h * 0.60f)
                quadraticTo(w * 0.58f, h * 0.56f, w * 0.67f, h * 0.62f)
            }
            drawPath(m, color = color, style = Stroke(width = thickness, cap = StrokeCap.Round))
        }
    }
}

private fun DrawScope.drawGlassesLayer(glassesId: String, w: Float, h: Float) {
    if (glassesId == "none") return
    val isSun = glassesId.startsWith("sunglasses")
    val frameColor = when (glassesId) {
        "glasses_wire_gold" -> Color(0xFFB88A3E)
        "sunglasses_lime" -> Color(0xFF0F111A)
        else -> Color(0xFF1A1D29)
    }
    val lensFill = when {
        glassesId == "sunglasses_lime" -> Color(0xFFE3FF3B).copy(alpha = 0.58f)
        isSun -> Color(0xFF1A1E2E).copy(alpha = 0.85f)
        else -> Color(0xFF33A4FA).copy(alpha = 0.14f)
    }
    val strokeW = when (glassesId) {
        "glasses_wire_gold", "glasses_round_thin" -> 1.6.dp.toPx()
        "glasses_bold_square" -> 3.4.dp.toPx()
        else -> 2.4.dp.toPx()
    }
    val corner = when (glassesId) {
        "glasses_round_thin", "glasses_wire_gold" -> w * 0.12f
        "sunglasses_aviator" -> w * 0.10f
        else -> w * 0.045f
    }

    val leftRect = Offset(w * 0.26f, h * 0.42f)
    val rightRect = Offset(w * 0.54f, h * 0.42f)
    val lensSize = Size(w * 0.20f, h * 0.13f)

    drawRoundRect(lensFill, leftRect, lensSize, CornerRadius(corner, corner))
    drawRoundRect(lensFill, rightRect, lensSize, CornerRadius(corner, corner))
    drawRoundRect(frameColor, leftRect, lensSize, CornerRadius(corner, corner), style = Stroke(strokeW))
    drawRoundRect(frameColor, rightRect, lensSize, CornerRadius(corner, corner), style = Stroke(strokeW))
    drawLine(frameColor, Offset(w * 0.46f, h * 0.47f), Offset(w * 0.54f, h * 0.47f), strokeWidth = strokeW)
}

/**
 * High-precision sculpted anatomical feature preview card canvas (3-column grids),
 * echoing Screenshot #1's crisp sculpted relief style for Face/Jaw/Chin, Eyes, Eyebrows,
 * Nose, Mouth/Lips, Ears, and Body Build.
 */
@Composable
fun AnatomicalFeaturePreviewCanvas(
    category: AvatarEditorCategory,
    optionId: String,
    faceSubTab: FaceSculptSubTab = FaceSculptSubTab.FACE,
    irisHex: String = "#4B3621",
    browHex: String = "#1C1C1C",
    lipHex: String = "#C98276",
    modifier: Modifier = Modifier,
) {
    val irisColor = remember(irisHex) { parseSafeColor(irisHex, Color(0xFF4B3621)) }
    val browColor = remember(browHex) { parseSafeColor(browHex, Color(0xFF1C1C1C)) }
    val lipColor = remember(lipHex) { parseSafeColor(lipHex, Color(0xFFC98276)) }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Subtle sculpted marble relief backdrop
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFECEDF3), Color(0xFFDCE0EB)),
                center = Offset(w * 0.5f, h * 0.45f),
                radius = maxOf(w, h) * 0.72f,
            ),
        )

        when (category) {
            AvatarEditorCategory.FACE_JAW_CHIN -> drawFaceJawChinSculpt(faceSubTab, optionId, w, h)
            AvatarEditorCategory.EYES -> drawEyesSculpt(optionId, irisColor, w, h)
            AvatarEditorCategory.EYEBROWS -> drawEyebrowsSculpt(optionId, browColor, w, h)
            AvatarEditorCategory.NOSE -> drawNoseSculpt(optionId, w, h)
            AvatarEditorCategory.MOUTH_LIPS -> drawMouthLipsSculpt(optionId, lipColor, w, h)
            AvatarEditorCategory.EARS -> drawEarSculpt(optionId, w, h)
            AvatarEditorCategory.BODY_BUILD -> drawBodyBuildSculpt(optionId, w, h)
            else -> Unit
        }
    }
}

private fun DrawScope.drawFaceJawChinSculpt(subTab: FaceSculptSubTab, optionId: String, w: Float, h: Float) {
    val cx = w * 0.5f
    val outline = Color(0xFF252943)
    val highlight = Color(0xFF3A4EFB)

    val topW = when (optionId) {
        "face_heart" -> w * 0.28f
        "face_square", "face_round" -> w * 0.26f
        "face_diamond" -> w * 0.20f
        else -> w * 0.24f
    }
    val cheekW = when (optionId) {
        "face_round", "face_diamond" -> w * 0.29f
        "face_oblong" -> w * 0.22f
        else -> w * 0.26f
    }
    val jawW = when (optionId) {
        "jaw_wide", "face_square" -> w * 0.24f
        "jaw_sharp", "jaw_angular", "face_heart", "face_diamond" -> w * 0.16f
        "jaw_defined" -> w * 0.21f
        else -> w * 0.19f
    }
    val chinY = when (optionId) {
        "face_oblong", "chin_pointed", "chin_prominent" -> h * 0.88f
        "face_round" -> h * 0.80f
        else -> h * 0.84f
    }
    val chinFlat = when (optionId) {
        "chin_wide", "face_square" -> w * 0.10f
        "chin_pointed", "face_heart" -> w * 0.02f
        else -> w * 0.055f
    }

    val facePath = Path().apply {
        moveTo(cx - topW, h * 0.26f)
        cubicTo(cx - topW, h * 0.10f, cx + topW, h * 0.10f, cx + topW, h * 0.26f)
        cubicTo(cx + cheekW, h * 0.44f, cx + jawW, h * 0.68f, cx + chinFlat, chinY)
        if (optionId == "chin_cleft") {
            quadraticTo(cx, chinY - h * 0.03f, cx - chinFlat, chinY)
        } else {
            quadraticTo(cx, chinY + h * 0.03f, cx - chinFlat, chinY)
        }
        cubicTo(cx - jawW, h * 0.68f, cx - cheekW, h * 0.44f, cx - topW, h * 0.26f)
        close()
    }

    drawPath(facePath, color = Color(0xFFF6F7FB))
    drawPath(facePath, color = outline.copy(alpha = 0.72f), style = Stroke(width = 2.dp.toPx()))

    // Emphasize active anatomical zone (Jawline or Chin)
    if (subTab == FaceSculptSubTab.JAW) {
        val jawArc = Path().apply {
            moveTo(cx - cheekW * 0.92f, h * 0.56f)
            quadraticTo(cx - jawW, h * 0.72f, cx, chinY + h * 0.01f)
            quadraticTo(cx + jawW, h * 0.72f, cx + cheekW * 0.92f, h * 0.56f)
        }
        drawPath(jawArc, color = highlight, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
    } else if (subTab == FaceSculptSubTab.CHIN) {
        val chinArc = Path().apply {
            moveTo(cx - jawW * 0.55f, h * 0.75f)
            quadraticTo(cx, chinY + h * 0.04f, cx + jawW * 0.55f, h * 0.75f)
        }
        drawPath(chinArc, color = highlight, style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round))
        if (optionId == "chin_cleft") {
            drawLine(highlight, Offset(cx, chinY - h * 0.06f), Offset(cx, chinY), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
        }
    }
}

private fun DrawScope.drawEyesSculpt(optionId: String, irisColor: Color, w: Float, h: Float) {
    val eyeH = when (optionId) {
        "eye_wide", "eye_round" -> h * 0.24f
        "eye_narrow" -> h * 0.13f
        else -> h * 0.18f
    }
    val tilt = when (optionId) {
        "eye_upturned" -> -h * 0.055f
        "eye_hooded" -> h * 0.02f
        else -> 0f
    }

    listOf(w * 0.30f to -1f, w * 0.70f to 1f).forEach { (cx, side) ->
        val halfW = w * 0.145f
        val cy = h * 0.52f
        val innerX = cx - side * halfW
        val outerX = cx + side * halfW
        val outerY = cy + tilt

        val eyePath = Path().apply {
            moveTo(innerX, cy)
            quadraticTo(cx, cy - eyeH, outerX, outerY)
            quadraticTo(cx, cy + eyeH * 0.92f, innerX, cy)
            close()
        }
        drawPath(eyePath, color = Color.White)
        val irisR = minOf(halfW * 0.52f, eyeH * 0.62f)
        drawCircle(color = irisColor, radius = irisR, center = Offset(cx, cy + tilt * 0.2f))
        drawCircle(color = Color(0xFF10121A), radius = irisR * 0.48f, center = Offset(cx, cy + tilt * 0.2f))
        drawCircle(color = Color.White, radius = irisR * 0.18f, center = Offset(cx - irisR * 0.25f, cy - irisR * 0.25f))
        drawPath(eyePath, color = Color(0xFF1F2336), style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round))

        if (optionId == "eye_hooded") {
            val crease = Path().apply {
                moveTo(innerX, cy - eyeH * 0.45f)
                quadraticTo(cx, cy - eyeH * 1.05f, outerX, outerY - eyeH * 0.25f)
            }
            drawPath(crease, color = Color(0xFF8C93A8), style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round))
        }
    }
}

private fun DrawScope.drawEyebrowsSculpt(optionId: String, browColor: Color, w: Float, h: Float) {
    val thickness = when (optionId) {
        "brow_thick", "brow_bold" -> h * 0.12f
        "brow_thin" -> h * 0.045f
        else -> h * 0.08f
    }
    val arch = when (optionId) {
        "brow_arched" -> h * 0.18f
        "brow_straight" -> h * 0.02f
        "brow_bold" -> h * 0.10f
        else -> h * 0.09f
    }

    listOf(w * 0.30f to -1f, w * 0.70f to 1f).forEach { (cx, side) ->
        val halfW = w * 0.16f
        val innerX = cx - side * halfW
        val outerX = cx + side * halfW
        val midX = cx + side * halfW * 0.22f
        val cy = h * 0.56f

        val brow = Path().apply {
            moveTo(innerX, cy)
            quadraticTo(midX, cy - arch, outerX, cy + h * 0.04f)
            lineTo(outerX, cy + h * 0.04f + thickness * 0.55f)
            quadraticTo(midX, cy - arch + thickness, innerX, cy + thickness)
            close()
        }
        drawPath(brow, color = browColor)
    }
}

private fun DrawScope.drawNoseSculpt(optionId: String, w: Float, h: Float) {
    val cx = w * 0.5f
    val bridgeW = when (optionId) {
        "nose_wide" -> w * 0.09f
        "nose_small" -> w * 0.045f
        else -> w * 0.065f
    }
    val tipW = when (optionId) {
        "nose_wide" -> w * 0.20f
        "nose_small" -> w * 0.11f
        "nose_upturned" -> w * 0.13f
        else -> w * 0.155f
    }
    val tipY = when (optionId) {
        "nose_small", "nose_upturned" -> h * 0.68f
        "nose_aquiline" -> h * 0.78f
        else -> h * 0.74f
    }
    val shadow = Color(0xFF9EA6BC)
    val line = Color(0xFF2D324A)

    // Soft sculpted nose bridge shadow
    val shade = Path().apply {
        moveTo(cx - bridgeW, h * 0.20f)
        lineTo(cx - tipW * 0.85f, tipY - h * 0.04f)
        quadraticTo(cx, tipY + h * 0.08f, cx + tipW * 0.85f, tipY - h * 0.04f)
        lineTo(cx + bridgeW, h * 0.20f)
        close()
    }
    drawPath(shade, color = shadow.copy(alpha = 0.28f))

    // Bridge & nostril contour
    val contour = Path().apply {
        moveTo(cx - bridgeW, h * 0.20f)
        if (optionId == "nose_aquiline") {
            quadraticTo(cx - bridgeW * 1.45f, h * 0.44f, cx - tipW * 0.65f, tipY - h * 0.05f)
        } else {
            lineTo(cx - tipW * 0.60f, tipY - h * 0.06f)
        }
        quadraticTo(cx - tipW, tipY + h * 0.04f, cx - tipW * 0.35f, tipY + h * 0.04f)
        quadraticTo(cx, tipY + h * 0.10f, cx + tipW * 0.35f, tipY + h * 0.04f)
        quadraticTo(cx + tipW, tipY + h * 0.04f, cx + tipW * 0.60f, tipY - h * 0.06f)
        if (optionId == "nose_aquiline") {
            quadraticTo(cx + bridgeW * 1.45f, h * 0.44f, cx + bridgeW, h * 0.20f)
        } else {
            lineTo(cx + bridgeW, h * 0.20f)
        }
    }
    drawPath(contour, color = line, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))

    // Nostrils
    drawOval(color = line.copy(alpha = 0.65f), topLeft = Offset(cx - tipW * 0.68f, tipY - h * 0.02f), size = Size(tipW * 0.30f, h * 0.055f))
    drawOval(color = line.copy(alpha = 0.65f), topLeft = Offset(cx + tipW * 0.38f, tipY - h * 0.02f), size = Size(tipW * 0.30f, h * 0.055f))
}

private fun DrawScope.drawMouthLipsSculpt(optionId: String, lipColor: Color, w: Float, h: Float) {
    val cx = w * 0.5f
    val cy = h * 0.52f
    val halfW = when (optionId) {
        "mouth_wide" -> w * 0.32f
        "mouth_thin" -> w * 0.23f
        else -> w * 0.27f
    }
    val upperH = when (optionId) {
        "mouth_full", "mouth_bow" -> h * 0.14f
        "mouth_thin" -> h * 0.055f
        "mouth_lower_full" -> h * 0.075f
        else -> h * 0.10f
    }
    val lowerH = when (optionId) {
        "mouth_full", "mouth_lower_full" -> h * 0.19f
        "mouth_thin" -> h * 0.075f
        else -> h * 0.135f
    }
    val smileLift = if (optionId == "mouth_soft_smile") -h * 0.07f else 0f
    val bowDip = if (optionId == "mouth_bow") h * 0.05f else h * 0.025f

    // Sculpted upper lip
    val upperLip = Path().apply {
        moveTo(cx - halfW, cy + smileLift)
        quadraticTo(cx - halfW * 0.42f, cy - upperH, cx - halfW * 0.16f, cy - upperH * 0.85f)
        quadraticTo(cx, cy - upperH * 0.55f + bowDip, cx + halfW * 0.16f, cy - upperH * 0.85f)
        quadraticTo(cx + halfW * 0.42f, cy - upperH, cx + halfW, cy + smileLift)
        quadraticTo(cx, cy + h * 0.02f, cx - halfW, cy + smileLift)
        close()
    }
    // Sculpted lower lip
    val lowerLip = Path().apply {
        moveTo(cx - halfW, cy + smileLift)
        quadraticTo(cx, cy + h * 0.02f, cx + halfW, cy + smileLift)
        quadraticTo(cx + halfW * 0.48f, cy + lowerH, cx, cy + lowerH)
        quadraticTo(cx - halfW * 0.48f, cy + lowerH, cx - halfW, cy + smileLift)
        close()
    }

    drawPath(upperLip, color = lipColor.copy(alpha = 0.86f))
    drawPath(lowerLip, color = lipColor.copy(alpha = 0.72f))
    drawPath(upperLip, color = Color(0xFF473A40).copy(alpha = 0.45f), style = Stroke(width = 1.2.dp.toPx()))
    drawPath(lowerLip, color = Color(0xFF473A40).copy(alpha = 0.45f), style = Stroke(width = 1.2.dp.toPx()))
}

private fun DrawScope.drawEarSculpt(optionId: String, w: Float, h: Float) {
    val cx = w * 0.50f
    val earW = when (optionId) {
        "ear_small", "ear_close" -> w * 0.18f
        "ear_prominent", "ear_wide" -> w * 0.29f
        else -> w * 0.23f
    }
    val earH = when (optionId) {
        "ear_small" -> h * 0.48f
        "ear_tapered" -> h * 0.64f
        else -> h * 0.58f
    }
    val topY = (h - earH) * 0.5f

    val outer = Path().apply {
        moveTo(cx - earW * 0.35f, topY + earH * 0.18f)
        cubicTo(
            cx - earW * 0.15f, topY - earH * 0.08f,
            cx + earW, topY + earH * 0.02f,
            cx + earW * 0.88f, topY + earH * 0.48f,
        )
        cubicTo(
            cx + earW * 0.78f, topY + earH * 0.88f,
            cx + earW * 0.15f, topY + earH * 1.06f,
            cx - earW * 0.22f, topY + earH * 0.90f,
        )
        quadraticTo(cx - earW * 0.45f, topY + earH * 0.80f, cx - earW * 0.38f, topY + earH * 0.62f)
    }
    val inner = Path().apply {
        moveTo(cx - earW * 0.10f, topY + earH * 0.32f)
        cubicTo(
            cx + earW * 0.45f, topY + earH * 0.22f,
            cx + earW * 0.56f, topY + earH * 0.56f,
            cx + earW * 0.12f, topY + earH * 0.74f,
        )
    }

    drawPath(outer, color = Color(0xFFF3F4F9))
    drawPath(outer, color = Color(0xFF252943), style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round))
    drawPath(inner, color = Color(0xFF6B7394), style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round))
}

private fun DrawScope.drawBodyBuildSculpt(optionId: String, w: Float, h: Float) {
    val build = runCatching { BodyBuild.valueOf(optionId) }.getOrDefault(BodyBuild.REGULAR)
    val cx = w * 0.50f
    val shoulderW = when (build) {
        BodyBuild.SLIM -> w * 0.14f
        BodyBuild.ATHLETIC -> w * 0.21f
        BodyBuild.REGULAR -> w * 0.17f
        BodyBuild.CURVY -> w * 0.18f
        BodyBuild.BROAD -> w * 0.24f
    }
    val waistW = when (build) {
        BodyBuild.SLIM -> w * 0.095f
        BodyBuild.ATHLETIC -> w * 0.125f
        BodyBuild.REGULAR -> w * 0.135f
        BodyBuild.CURVY -> w * 0.145f
        BodyBuild.BROAD -> w * 0.185f
    }
    val hipW = when (build) {
        BodyBuild.SLIM -> w * 0.115f
        BodyBuild.ATHLETIC -> w * 0.14f
        BodyBuild.REGULAR -> w * 0.15f
        BodyBuild.CURVY -> w * 0.20f
        BodyBuild.BROAD -> w * 0.185f
    }
    val fill = Color(0xFF252943)

    // Head
    drawCircle(color = fill, radius = h * 0.11f, center = Offset(cx, h * 0.20f))

    // Sculpted torso + legs silhouette
    val torso = Path().apply {
        moveTo(cx - shoulderW, h * 0.36f)
        lineTo(cx + shoulderW, h * 0.36f)
        quadraticTo(cx + waistW, h * 0.56f, cx + hipW, h * 0.66f)
        lineTo(cx + hipW * 0.72f, h * 0.90f)
        lineTo(cx + hipW * 0.14f, h * 0.90f)
        lineTo(cx, h * 0.70f)
        lineTo(cx - hipW * 0.14f, h * 0.90f)
        lineTo(cx - hipW * 0.72f, h * 0.90f)
        lineTo(cx - hipW, h * 0.66f)
        quadraticTo(cx - waistW, h * 0.56f, cx - shoulderW, h * 0.36f)
        close()
    }
    drawPath(torso, color = fill)
}

internal fun parseSafeColor(hex: String, fallback: Color): Color =
    runCatching { Color(android.graphics.Color.parseColor(hex.trim())) }.getOrDefault(fallback)
