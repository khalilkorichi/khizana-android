package com.khizana.app.data.ai

import android.graphics.Bitmap
import android.util.Base64
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.khizana.app.BuildConfig
import com.khizana.app.core.di.IoDispatcher
import com.khizana.app.domain.usecase.GarmentInputMeasurements
import com.khizana.app.domain.usecase.MatcherGarmentType
import com.khizana.app.domain.usecase.SizeChartRow
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.math.roundToInt

data class ParsedSizeChartResult(
    val rows: List<SizeChartRow>,
    val convertedFromInches: Boolean,
    val noticeAr: String,
)

/**
 * Dual-engine size chart and garment tag scanner:
 * 1. Gemini Multimodal Vision (`gemini-4-hydrogen`) when API key is available.
 * 2. 100% offline Google ML Kit Text Recognition parser as immediate local fallback,
 *    with automatic inch -> cm (`* 2.54`) conversion.
 */
@Singleton
class SizeChartScannerService @Inject constructor(
    private val okHttpClient: OkHttpClient,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {
    private val textRecognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    suspend fun scanSizeChart(
        bitmap: Bitmap,
        garmentType: MatcherGarmentType,
    ): ParsedSizeChartResult = withContext(ioDispatcher) {
        val apiKey = BuildConfig.GEMINI_API_KEY.trim()
        if (apiKey.isNotEmpty()) {
            runCatching { scanWithGemini(bitmap, garmentType, apiKey) }
                .getOrNull()
                ?.takeIf { it.rows.isNotEmpty() }
                ?.let { return@withContext it }
        }

        val ocrText = runCatching { extractTextOnDevice(bitmap) }.getOrDefault("")
        parseOcrSizeChart(ocrText, garmentType)
    }

    private fun scanWithGemini(
        bitmap: Bitmap,
        garmentType: MatcherGarmentType,
        apiKey: String,
    ): ParsedSizeChartResult? {
        val scaled = scaleBitmap(bitmap, 1024)
        val baos = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 85, baos)
        val b64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)

        val prompt = """
            Extract the clothing size chart or garment measurement tag from this image for category: ${garmentType.name}.
            If values are in inches (in or "), convert EVERY measurement to centimeters (cm = inch * 2.54) and set "converted_from_inches": true.
            Return ONLY valid JSON:
            {
              "converted_from_inches": false,
              "rows": [
                {
                  "size": "M",
                  "chest_cm": 102.0,
                  "shoulder_cm": 46.0,
                  "sleeve_cm": 62.0,
                  "length_cm": 71.0,
                  "waist_cm": null,
                  "hips_cm": null,
                  "inseam_cm": null,
                  "outseam_cm": null,
                  "foot_cm": null
                }
              ]
            }
        """.trimIndent()

        val payload = JSONObject().apply {
            put("model", GEMINI_MODEL)
            put(
                "input",
                JSONArray().apply {
                    put(JSONObject().apply {
                        put("type", "text")
                        put("text", prompt)
                    })
                    put(JSONObject().apply {
                        put("type", "image")
                        put("mime_type", "image/jpeg")
                        put("data", b64)
                    })
                },
            )
            put("generation_config", JSONObject().apply { put("temperature", 0.1) })
        }

        val request = Request.Builder()
            .url("https://generativelanguage.googleapis.com/v1/interactions")
            .header("x-goog-api-key", apiKey)
            .header("Content-Type", "application/json")
            .post(payload.toString().toRequestBody("application/json".toMediaType()))
            .build()

        okHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            val body = response.body?.string().orEmpty()
            val text = extractInteractionText(body) ?: return null
            val cleanJson = text.substringAfter("{").substringBeforeLast("}")
            if (cleanJson.isBlank()) return null
            val root = JSONObject("{$cleanJson}")
            val converted = root.optBoolean("converted_from_inches", false)
            val arr = root.optJSONArray("rows") ?: return null
            val parsedRows = mutableListOf<SizeChartRow>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val size = obj.optString("size").trim().ifBlank { "Row ${i + 1}" }
                val input = GarmentInputMeasurements(
                    chestCm = obj.optNullableFloat("chest_cm"),
                    shoulderCm = obj.optNullableFloat("shoulder_cm"),
                    sleeveCm = obj.optNullableFloat("sleeve_cm"),
                    topLengthCm = obj.optNullableFloat("length_cm"),
                    waistCm = obj.optNullableFloat("waist_cm"),
                    hipsCm = obj.optNullableFloat("hips_cm"),
                    inseamCm = obj.optNullableFloat("inseam_cm"),
                    outseamCm = obj.optNullableFloat("outseam_cm"),
                    footLengthCm = obj.optNullableFloat("foot_cm"),
                )
                if (input.hasAnyMeasurement()) {
                    parsedRows += SizeChartRow(sizeLabel = size, input = input)
                }
            }
            if (parsedRows.isEmpty()) return null
            val notice = if (converted) {
                "تمت قراءة الجدول وتحويل البوصة تلقائياً إلى سنتيمتر"
            } else {
                "تم استخراج صفوف جدول المقاسات ومقارنتها بقياساتك"
            }
            return ParsedSizeChartResult(parsedRows, converted, notice)
        }
    }

    private suspend fun extractTextOnDevice(bitmap: Bitmap): String =
        suspendCancellableCoroutine { cont ->
            val image = InputImage.fromBitmap(bitmap, 0)
            textRecognizer.process(image)
                .addOnSuccessListener { result ->
                    if (cont.isActive) cont.resume(result.text.orEmpty())
                }
                .addOnFailureListener {
                    if (cont.isActive) cont.resume("")
                }
        }

    private fun parseOcrSizeChart(
        rawText: String,
        garmentType: MatcherGarmentType,
    ): ParsedSizeChartResult {
        if (rawText.isBlank()) {
            return ParsedSizeChartResult(
                rows = emptyList(),
                convertedFromInches = false,
                noticeAr = "تعذر قراءة أرقام واضحة في الصورة — جرّب تقريب الكاميرا من الجدول أو أدخل الأرقام يدوياً",
            )
        }

        val lower = rawText.lowercase()
        val isInches = lower.contains("inch") || lower.contains(" in ") || lower.contains("(in)") || lower.contains("\"")
        val factor = if (isInches) 2.54f else 1f

        val sizeTokenRegex = Regex("""\b(XXS|XS|S|M|L|XL|XXL|2XL|3XL|EU\s*\d{2})\b""", RegexOption.IGNORE_CASE)
        val numberRegex = Regex("""\d{2,3}(?:\.\d+)?""")

        val rows = mutableListOf<SizeChartRow>()
        val lines = rawText.lines().map { it.trim() }.filter { it.isNotEmpty() }

        for (line in lines) {
            val sizeMatch = sizeTokenRegex.find(line) ?: continue
            val sizeLabel = sizeMatch.value.uppercase().replace(" ", "")
            val nums = numberRegex.findAll(line.removeRange(sizeMatch.range))
                .mapNotNull { it.value.toFloatOrNull() }
                .map { raw -> ((raw * factor) * 10f).roundToInt() / 10f }
                .filter { it in 18f..160f }
                .toList()

            if (nums.isEmpty()) continue

            val input = when (garmentType) {
                MatcherGarmentType.TOPS, MatcherGarmentType.OUTERWEAR -> GarmentInputMeasurements(
                    chestCm = nums.getOrNull(0),
                    topLengthCm = nums.getOrNull(1),
                    shoulderCm = nums.getOrNull(2),
                    sleeveCm = nums.getOrNull(3),
                )
                MatcherGarmentType.DRESSES -> GarmentInputMeasurements(
                    chestCm = nums.getOrNull(0),
                    waistCm = nums.getOrNull(1),
                    hipsCm = nums.getOrNull(2),
                    topLengthCm = nums.getOrNull(3),
                )
                MatcherGarmentType.BOTTOMS -> GarmentInputMeasurements(
                    waistCm = nums.getOrNull(0),
                    hipsCm = nums.getOrNull(1),
                    outseamCm = nums.getOrNull(2),
                    inseamCm = nums.getOrNull(3),
                )
                MatcherGarmentType.SHOES -> {
                    val first = nums.first()
                    if (first > 34f) {
                        GarmentInputMeasurements(shoeEu = first)
                    } else {
                        GarmentInputMeasurements(footLengthCm = first)
                    }
                }
            }

            if (input.hasAnyMeasurement()) {
                rows += SizeChartRow(sizeLabel = sizeLabel, input = input)
            }
        }

        return if (rows.isNotEmpty()) {
            val msg = if (isInches) {
                "تمت قراءة ${rows.size} مقاسات وتحويل البوصة تلقائياً إلى سنتيمتر"
            } else {
                "تمت قراءة ${rows.size} مقاسات من الجدول ومقارنتها بقياساتك"
            }
            ParsedSizeChartResult(rows.distinctBy { it.sizeLabel }, isInches, msg)
        } else {
            ParsedSizeChartResult(
                rows = emptyList(),
                convertedFromInches = isInches,
                noticeAr = "لم يتم العثور على صفوف مقاسات منظمة (S/M/L/XL) — يمكنك إدخال الأرقام يدوياً في ثوانٍ",
            )
        }
    }

    private fun JSONObject.optNullableFloat(key: String): Float? {
        if (!has(key) || isNull(key)) return null
        val v = optDouble(key, Double.NaN)
        return if (v.isNaN() || v <= 0.0) null else v.toFloat()
    }

    private fun extractInteractionText(rawJson: String): String? {
        val root = runCatching { JSONObject(rawJson) }.getOrNull() ?: return null
        val outputs = root.optJSONArray("outputs") ?: return null
        for (i in 0 until outputs.length()) {
            val item = outputs.optJSONObject(i) ?: continue
            if (item.optString("type") == "text") {
                val t = item.optString("text")
                if (t.isNotBlank()) return t
            }
        }
        return null
    }

    private fun scaleBitmap(source: Bitmap, maxEdge: Int): Bitmap {
        val w = source.width
        val h = source.height
        val longest = maxOf(w, h)
        if (longest <= maxEdge) return source
        val scale = maxEdge.toFloat() / longest.toFloat()
        return Bitmap.createScaledBitmap(
            source,
            (w * scale).toInt().coerceAtLeast(1),
            (h * scale).toInt().coerceAtLeast(1),
            true,
        )
    }

    companion object {
        private const val GEMINI_MODEL = "gemini-4-hydrogen"
    }
}
