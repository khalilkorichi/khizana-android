package com.khizana.app.data.vision

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import com.google.firebase.storage.FirebaseStorage
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.segmentation.subject.SubjectSegmentation
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenterOptions
import com.khizana.app.core.di.IoDispatcher
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max
import kotlin.math.min

data class ProcessedGarmentImage(
    val bitmap: Bitmap,
    val segmentedSuccess: Boolean,
    val dominantColorHex: String,
    val colorFamily: String,
)

/**
 * On-device ML Kit Subject Segmentation pipeline for clean garment background removal,
 * automatic brightness/contrast enhancement, tight studio cropping, dominant color extraction,
 * and offline-first local + optional Firebase Storage PNG persistence.
 */
@Singleton
class GarmentImageProcessor @Inject constructor(
    @ApplicationContext private val context: Context,
    private val firebaseStorage: FirebaseStorage,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {

    private val segmenter by lazy {
        SubjectSegmentation.getClient(
            SubjectSegmenterOptions.Builder()
                .enableForegroundBitmap()
                .build(),
        )
    }

    suspend fun removeBackgroundAndEnhance(source: Bitmap): ProcessedGarmentImage =
        withContext(ioDispatcher) {
            val scaledInput = scaleMaxEdge(source, MAX_PROCESSING_EDGE)

            val foregroundBitmap = runCatching {
                val inputImage = InputImage.fromBitmap(scaledInput, 0)
                val result = segmenter.process(inputImage).await()
                result.foregroundBitmap
            }.getOrNull()

            val segmented = foregroundBitmap != null
            val trimmed = if (foregroundBitmap != null) {
                cropTransparentBounds(foregroundBitmap)
            } else {
                scaledInput
            }
            val enhanced = enhanceStudioContrast(trimmed)
            val (hex, family) = extractDominantColor(enhanced)

            ProcessedGarmentImage(
                bitmap = enhanced,
                segmentedSuccess = segmented,
                dominantColorHex = hex,
                colorFamily = family,
            )
        }

    /**
     * Persists a clean PNG locally for immediate offline-first display, and attempts
     * background Firebase Storage upload when signed in (gracefully keeping the local file URI
     * if offline or Storage bucket is not yet provisioned).
     */
    suspend fun persistGarmentImage(
        bitmap: Bitmap,
        uid: String,
        garmentId: String,
        isGuest: Boolean,
    ): String = withContext(ioDispatcher) {
        val studioBitmap = scaleMaxEdge(bitmap, MAX_SAVED_EDGE)
        val dir = File(context.filesDir, "wardrobe_images").apply { mkdirs() }
        val localFile = File(dir, "${garmentId}_clean.png")

        FileOutputStream(localFile).use { fos ->
            studioBitmap.compress(Bitmap.CompressFormat.PNG, 95, fos)
        }
        val localUriString = localFile.toURI().toString()

        if (isGuest || uid.isBlank()) return@withContext localUriString

        val remoteUrl = runCatching {
            val pngBytes = ByteArrayOutputStream().use { baos ->
                studioBitmap.compress(Bitmap.CompressFormat.PNG, 92, baos)
                baos.toByteArray()
            }
            val ref = firebaseStorage.reference.child("users/$uid/wardrobe/${garmentId}_clean.png")
            withTimeoutOrNull(STORAGE_UPLOAD_TIMEOUT_MS) {
                ref.putBytes(pngBytes).await()
                ref.downloadUrl.await().toString()
            }
        }.getOrNull()

        remoteUrl ?: localUriString
    }

    private fun cropTransparentBounds(bitmap: Bitmap): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        val pixels = IntArray(w * h)
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h)

        var minX = w
        var minY = h
        var maxX = -1
        var maxY = -1

        for (y in 0 until h) {
            val rowOffset = y * w
            for (x in 0 until w) {
                val alpha = (pixels[rowOffset + x] ushr 24) and 0xFF
                if (alpha > 28) {
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }

        if (maxX <= minX || maxY <= minY) return bitmap

        val pad = max(12, ((maxX - minX) * 0.05f).toInt())
        val left = max(0, minX - pad)
        val top = max(0, minY - pad)
        val right = min(w, maxX + pad + 1)
        val bottom = min(h, maxY + pad + 1)
        return Bitmap.createBitmap(bitmap, left, top, right - left, bottom - top)
    }

    private fun enhanceStudioContrast(source: Bitmap): Bitmap {
        val out = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val contrast = 1.06f
        val brightness = 4f
        val translate = (-0.5f * contrast + 0.5f) * 255f + brightness
        val cm = ColorMatrix(
            floatArrayOf(
                contrast, 0f, 0f, 0f, translate,
                0f, contrast, 0f, 0f, translate,
                0f, 0f, contrast, 0f, translate,
                0f, 0f, 0f, 1f, 0f,
            ),
        )
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(cm)
        }
        canvas.drawBitmap(source, 0f, 0f, paint)
        return out
    }

    private fun extractDominantColor(bitmap: Bitmap): Pair<String, String> {
        val w = bitmap.width
        val h = bitmap.height
        val stepX = max(1, w / 24)
        val stepY = max(1, h / 24)
        var rSum = 0L
        var gSum = 0L
        var bSum = 0L
        var count = 0L

        var y = (h * 0.15f).toInt()
        val yEnd = (h * 0.85f).toInt()
        while (y < yEnd) {
            var x = (w * 0.15f).toInt()
            val xEnd = (w * 0.85f).toInt()
            while (x < xEnd) {
                val px = bitmap.getPixel(x, y)
                if (AndroidColor.alpha(px) > 160) {
                    rSum += AndroidColor.red(px)
                    gSum += AndroidColor.green(px)
                    bSum += AndroidColor.blue(px)
                    count++
                }
                x += stepX
            }
            y += stepY
        }

        if (count == 0L) return "#3A4EFB" to "BLUE"
        val r = (rSum / count).toInt().coerceIn(0, 255)
        val g = (gSum / count).toInt().coerceIn(0, 255)
        val b = (bSum / count).toInt().coerceIn(0, 255)
        val hex = String.format("#%02X%02X%02X", r, g, b)
        val family = classifyColorFamily(r, g, b)
        return hex to family
    }

    private fun classifyColorFamily(r: Int, g: Int, b: Int): String {
        val hsv = FloatArray(3)
        AndroidColor.RGBToHSV(r, g, b, hsv)
        val hue = hsv[0]
        val sat = hsv[1]
        val value = hsv[2]
        return when {
            value < 0.22f -> "BLACK"
            sat < 0.14f && value > 0.82f -> "WHITE"
            sat < 0.16f -> "GRAY"
            hue < 18f || hue >= 342f -> "RED"
            hue < 48f -> if (value < 0.55f) "BROWN" else "BEIGE"
            hue < 75f -> "YELLOW"
            hue < 165f -> "GREEN"
            hue < 255f -> if (value < 0.42f) "NAVY" else "BLUE"
            hue < 305f -> "PURPLE"
            else -> "PINK"
        }
    }

    private fun scaleMaxEdge(source: Bitmap, maxEdge: Int): Bitmap {
        val longest = max(source.width, source.height)
        if (longest <= maxEdge) return source
        val ratio = maxEdge.toFloat() / longest.toFloat()
        return Bitmap.createScaledBitmap(
            source,
            (source.width * ratio).toInt().coerceAtLeast(1),
            (source.height * ratio).toInt().coerceAtLeast(1),
            true,
        )
    }

    companion object {
        private const val MAX_PROCESSING_EDGE = 768
        private const val MAX_SAVED_EDGE = 1024
        private const val STORAGE_UPLOAD_TIMEOUT_MS = 6_000L
    }
}
