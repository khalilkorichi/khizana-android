package com.khizana.app.presentation.home_closet

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.khizana.app.core.designsystem.KhizanaPalette
import com.khizana.app.domain.model.GarmentCategory

/**
 * Clean Neo-Brutalist vector garment preview rendered for wardrobe items before a camera photo
 * is attached, tinted dynamically with the garment's [primaryColorHex].
 */
@Composable
fun GarmentIllustrationCanvas(
    category: GarmentCategory,
    subCategory: String,
    primaryColorHex: String,
    modifier: Modifier = Modifier,
) {
    val fill = remember(primaryColorHex) {
        runCatching { Color(android.graphics.Color.parseColor(primaryColorHex.trim())) }
            .getOrDefault(KhizanaPalette.ElectricBlueStart)
    }
    val outline = KhizanaPalette.CoolBlack
    val detailStroke = remember(fill) {
        if (fill.luminance() > 0.65f) Color(0xFF3A4159) else Color.White.copy(alpha = 0.55f)
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val thinStroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (category) {
            GarmentCategory.TOPS -> {
                val shirt = Path().apply {
                    moveTo(w * 0.34f, h * 0.16f)
                    quadraticTo(w * 0.50f, h * 0.25f, w * 0.66f, h * 0.16f)
                    lineTo(w * 0.88f, h * 0.30f)
                    lineTo(w * 0.78f, h * 0.48f)
                    lineTo(w * 0.70f, h * 0.43f)
                    lineTo(w * 0.70f, h * 0.84f)
                    lineTo(w * 0.30f, h * 0.84f)
                    lineTo(w * 0.30f, h * 0.43f)
                    lineTo(w * 0.22f, h * 0.48f)
                    lineTo(w * 0.12f, h * 0.30f)
                    close()
                }
                drawPath(shirt, color = fill)
                drawPath(shirt, color = outline, style = stroke)
                if (subCategory == "BUTTON_SHIRT" || subCategory == "POLO") {
                    drawLine(detailStroke, Offset(w * 0.50f, h * 0.24f), Offset(w * 0.50f, h * 0.80f), strokeWidth = 1.6.dp.toPx())
                    // Collar wings
                    val collar = Path().apply {
                        moveTo(w * 0.34f, h * 0.16f)
                        lineTo(w * 0.45f, h * 0.30f)
                        lineTo(w * 0.50f, h * 0.24f)
                        lineTo(w * 0.55f, h * 0.30f)
                        lineTo(w * 0.66f, h * 0.16f)
                    }
                    drawPath(collar, color = detailStroke, style = thinStroke)
                }
            }

            GarmentCategory.BOTTOMS -> {
                if (subCategory == "SKIRT") {
                    val skirt = Path().apply {
                        moveTo(w * 0.30f, h * 0.18f)
                        lineTo(w * 0.70f, h * 0.18f)
                        lineTo(w * 0.84f, h * 0.84f)
                        lineTo(w * 0.16f, h * 0.84f)
                        close()
                    }
                    drawPath(skirt, color = fill)
                    drawPath(skirt, color = outline, style = stroke)
                    drawLine(detailStroke, Offset(w * 0.42f, h * 0.26f), Offset(w * 0.36f, h * 0.80f), strokeWidth = 1.4.dp.toPx())
                    drawLine(detailStroke, Offset(w * 0.58f, h * 0.26f), Offset(w * 0.64f, h * 0.80f), strokeWidth = 1.4.dp.toPx())
                } else {
                    val pants = Path().apply {
                        moveTo(w * 0.28f, h * 0.16f)
                        lineTo(w * 0.72f, h * 0.16f)
                        lineTo(w * 0.78f, h * 0.86f)
                        lineTo(w * 0.56f, h * 0.86f)
                        lineTo(w * 0.50f, h * 0.44f)
                        lineTo(w * 0.44f, h * 0.86f)
                        lineTo(w * 0.22f, h * 0.86f)
                        close()
                    }
                    drawPath(pants, color = fill)
                    drawPath(pants, color = outline, style = stroke)
                    drawLine(detailStroke, Offset(w * 0.29f, h * 0.24f), Offset(w * 0.71f, h * 0.24f), strokeWidth = 1.4.dp.toPx())
                    drawLine(detailStroke, Offset(w * 0.50f, h * 0.24f), Offset(w * 0.50f, h * 0.40f), strokeWidth = 1.4.dp.toPx())
                }
            }

            GarmentCategory.OUTERWEAR -> {
                val coatBottom = if (subCategory == "ABAYA" || subCategory == "TRENCH") h * 0.90f else h * 0.80f
                val jacket = Path().apply {
                    moveTo(w * 0.34f, h * 0.14f)
                    lineTo(w * 0.66f, h * 0.14f)
                    lineTo(w * 0.88f, h * 0.34f)
                    lineTo(w * 0.82f, h * 0.68f)
                    lineTo(w * 0.70f, h * 0.64f)
                    lineTo(w * 0.72f, coatBottom)
                    lineTo(w * 0.28f, coatBottom)
                    lineTo(w * 0.30f, h * 0.64f)
                    lineTo(w * 0.18f, h * 0.68f)
                    lineTo(w * 0.12f, h * 0.34f)
                    close()
                }
                drawPath(jacket, color = fill)
                drawPath(jacket, color = outline, style = stroke)
                drawLine(detailStroke, Offset(w * 0.50f, h * 0.18f), Offset(w * 0.50f, coatBottom - h * 0.04f), strokeWidth = 1.8.dp.toPx())
                if (subCategory == "PUFFER") {
                    for (y in listOf(0.36f, 0.50f, 0.64f)) {
                        drawLine(detailStroke.copy(alpha = 0.45f), Offset(w * 0.31f, h * y), Offset(w * 0.69f, h * y), strokeWidth = 1.2.dp.toPx())
                    }
                }
            }

            GarmentCategory.DRESSES -> {
                val dress = Path().apply {
                    moveTo(w * 0.36f, h * 0.14f)
                    quadraticTo(w * 0.50f, h * 0.22f, w * 0.64f, h * 0.14f)
                    lineTo(w * 0.70f, h * 0.38f)
                    lineTo(w * 0.62f, h * 0.44f)
                    lineTo(w * 0.82f, h * 0.88f)
                    lineTo(w * 0.18f, h * 0.88f)
                    lineTo(w * 0.38f, h * 0.44f)
                    lineTo(w * 0.30f, h * 0.38f)
                    close()
                }
                drawPath(dress, color = fill)
                drawPath(dress, color = outline, style = stroke)
                drawLine(detailStroke, Offset(w * 0.38f, h * 0.44f), Offset(w * 0.62f, h * 0.44f), strokeWidth = 1.6.dp.toPx())
            }

            GarmentCategory.SHOES -> {
                val shoe = Path().apply {
                    moveTo(w * 0.18f, h * 0.42f)
                    lineTo(w * 0.36f, h * 0.36f)
                    lineTo(w * 0.56f, h * 0.52f)
                    quadraticTo(w * 0.84f, h * 0.54f, w * 0.86f, h * 0.68f)
                    lineTo(w * 0.86f, h * 0.74f)
                    lineTo(w * 0.16f, h * 0.74f)
                    close()
                }
                drawPath(shoe, color = fill)
                drawPath(shoe, color = outline, style = stroke)
                // Clean sneaker sole band
                drawLine(KhizanaPalette.AcidLime, Offset(w * 0.18f, h * 0.70f), Offset(w * 0.84f, h * 0.70f), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
            }

            GarmentCategory.ACCESSORIES -> {
                if (subCategory == "HANDBAG") {
                    drawArc(
                        color = outline,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(w * 0.34f, h * 0.18f),
                        size = Size(w * 0.32f, h * 0.32f),
                        style = stroke,
                    )
                    drawRoundRect(
                        color = fill,
                        topLeft = Offset(w * 0.20f, h * 0.34f),
                        size = Size(w * 0.60f, h * 0.48f),
                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                    )
                    drawRoundRect(
                        color = outline,
                        topLeft = Offset(w * 0.20f, h * 0.34f),
                        size = Size(w * 0.60f, h * 0.48f),
                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                        style = stroke,
                    )
                    drawLine(detailStroke, Offset(w * 0.44f, h * 0.50f), Offset(w * 0.56f, h * 0.50f), strokeWidth = 2.4.dp.toPx(), cap = StrokeCap.Round)
                } else {
                    // Baseball cap
                    val dome = Path().apply {
                        moveTo(w * 0.20f, h * 0.62f)
                        cubicTo(w * 0.20f, h * 0.24f, w * 0.72f, h * 0.24f, w * 0.72f, h * 0.62f)
                        lineTo(w * 0.90f, h * 0.68f)
                        quadraticTo(w * 0.68f, h * 0.74f, w * 0.20f, h * 0.68f)
                        close()
                    }
                    drawPath(dome, color = fill)
                    drawPath(dome, color = outline, style = stroke)
                    drawCircle(color = detailStroke, radius = 3.dp.toPx(), center = Offset(w * 0.46f, h * 0.30f))
                }
            }
        }
    }
}
