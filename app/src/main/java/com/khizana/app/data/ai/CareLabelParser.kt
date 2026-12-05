package com.khizana.app.data.ai

import android.graphics.Bitmap
import android.util.Base64
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.khizana.app.BuildConfig
import com.khizana.app.core.di.IoDispatcher
import com.khizana.app.domain.model.CareProfile
import com.khizana.app.domain.model.GarmentCategory
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max

data class CareLabelParseResult(
    val careProfile: CareProfile,
    val summaryMessageAr: String,
    val rawDetectedText: String = "",
)

@Serializable
private data class GeminiCareLabelPayload(
    val fabricComposition: String? = null,
    val washTempCelsius: Int? = null,
    val washCycle: String? = null,
    val allowBleach: Boolean? = null,
    val tumbleDry: Boolean? = null,
    val ironTemp: String? = null,
    val dryCleanOnly: Boolean? = null,
)

/**
 * Dual-engine ISO 3758 Care Label parser:
 * 1. Gemini Vision (`gemini-4-hydrogen`) when online & key is present (reads both icons and text).
 * 2. Offline ML Kit Text Recognition (`TextRecognition`) parsing fabric percentages, wash temp,
 *    bleach/dryer/iron/dry-clean cues, plus smart [maxWearsBeforeWash] defaults per category/fabric.
 */
@Singleton
class CareLabelParser @Inject constructor(
    private val okHttpClient: OkHttpClient,
    private val json: Json,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {

    private val latinRecognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    suspend fun parseCareLabel(
        bitmap: Bitmap,
        category: GarmentCategory,
        subCategory: String = "",
    ): CareLabelParseResult = withContext(ioDispatcher) {
        val geminiKey = BuildConfig.GEMINI_API_KEY.trim()
        if (geminiKey.isNotEmpty()) {
            val cloudCare = runCatching { parseWithGeminiVision(bitmap, category, subCategory, geminiKey) }.getOrNull()
            if (cloudCare != null) {
                return@withContext CareLabelParseResult(
                    careProfile = cloudCare,
                    summaryMessageAr = "تمت قراءة رموز الغسيل وتكوين القماش من الملصق بنجاح",
                )
            }
        }

        // 100% Offline ML Kit OCR path
        val ocrText = runCatching {
            val image = InputImage.fromBitmap(bitmap, 0)
            latinRecognizer.process(image).await().text
        }.getOrDefault("")

        val parsed = parseFromRawText(ocrText, category, subCategory)
        CareLabelParseResult(
            careProfile = parsed,
            summaryMessageAr = if (ocrText.isNotBlank()) {
                "تم استخراج تعليمات العناية من نص الملصق، ويمكنك تعديلها يدوياً"
            } else {
                "لم يُعثر على نص واضح في الملصق؛ تم ضبط القيم الافتراضية المناسبة للقطعة"
            },
            rawDetectedText = ocrText,
        )
    }

    private fun parseWithGeminiVision(
        bitmap: Bitmap,
        category: GarmentCategory,
        subCategory: String,
        apiKey: String,
    ): CareProfile? {
        val scaled = scaleMax(bitmap, 640)
        val bytes = ByteArrayOutputStream().use {
            scaled.compress(Bitmap.CompressFormat.JPEG, 85, it)
            it.toByteArray()
        }
        val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)

        val prompt = """
            Read the laundry care label symbols (ISO 3758) and fabric composition from this photo.
            Return ONLY compact JSON without markdown:
            {
              "fabricComposition": "Arabic composition e.g. قطن 95% إيلاستان 5%",
              "washTempCelsius": 30 or 40 or 60 or 0 (if dry clean only),
              "washCycle": one of ["GENTLE","NORMAL","HAND_WASH","DRY_CLEAN"],
              "allowBleach": true/false,
              "tumbleDry": true/false,
              "ironTemp": one of ["NONE","LOW","MEDIUM","HIGH"],
              "dryCleanOnly": true/false
            }
        """.trimIndent()

        val payload = buildJsonObject {
            put("model", GEMINI_MODEL)
            put("store", false)
            put(
                "input",
                buildJsonArray {
                    add(buildJsonObject { put("type", "text"); put("text", prompt) })
                    add(buildJsonObject { put("type", "image"); put("mime_type", "image/jpeg"); put("data", b64) })
                },
            )
        }

        val req = Request.Builder()
            .url(GEMINI_ENDPOINT)
            .addHeader("x-goog-api-key", apiKey)
            .addHeader("Content-Type", "application/json")
            .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        okHttpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return null
            val text = extractText(resp.body.string()) ?: return null
            val cleanJson = text
                .substringAfter("{", "")
                .let { if (it.isBlank()) return null else "{$it" }
                .substringBeforeLast("}", "")
                .let { if (it.isBlank()) return null else "$it}" }
            val dto = runCatching { json.decodeFromString<GeminiCareLabelPayload>(cleanJson) }.getOrNull()
                ?: return null

            val fabric = dto.fabricComposition?.takeIf { it.isNotBlank() } ?: defaultFabricAr(category)
            val (maxWears, lifespan) = recommendWearLimits(category, subCategory, fabric)
            return CareProfile(
                fabricComposition = fabric,
                washTempCelsius = (dto.washTempCelsius ?: 30).coerceIn(0, 60),
                washCycle = dto.washCycle ?: "GENTLE",
                allowBleach = dto.allowBleach ?: false,
                tumbleDry = dto.tumbleDry ?: false,
                ironTemp = dto.ironTemp ?: "MEDIUM",
                dryCleanOnly = dto.dryCleanOnly ?: false,
                maxWearsBeforeWash = maxWears,
                estimatedMaxLifespanWears = lifespan,
            )
        }
    }

    internal fun parseFromRawText(
        rawText: String,
        category: GarmentCategory,
        subCategory: String,
    ): CareProfile {
        val text = rawText.lowercase()

        val washTemp = when {
            Regex("""(60\s*°?\s*c|140\s*°?\s*f)""").containsMatchIn(text) -> 60
            Regex("""(40\s*°?\s*c|105\s*°?\s*f)""").containsMatchIn(text) -> 40
            Regex("""(30\s*°?\s*c|85\s*°?\s*f|cold|بارد)""").containsMatchIn(text) -> 30
            else -> 30
        }

        val dryCleanOnly = text.contains("dry clean only") || text.contains("تنظيف جاف فقط")
        val handWash = text.contains("hand wash") || text.contains("غسيل يدوي")
        val allowBleach = !text.contains("do not bleach") && !text.contains("no bleach") && text.contains("bleach")
        val tumbleDry = !text.contains("do not tumble") && !text.contains("no tumble") && text.contains("tumble dry")
        val ironTemp = when {
            text.contains("do not iron") || text.contains("no iron") -> "NONE"
            text.contains("low iron") || text.contains("cool iron") -> "LOW"
            text.contains("high iron") || text.contains("hot iron") -> "HIGH"
            else -> "MEDIUM"
        }

        val detectedFabrics = buildList {
            if (text.contains("cotton") || text.contains("coton")) add("قطن")
            if (text.contains("polyester")) add("بوليستر")
            if (text.contains("wool") || text.contains("laine")) add("صوف")
            if (text.contains("linen") || text.contains("lin")) add("كتان")
            if (text.contains("silk") || text.contains("soie")) add("حرير")
            if (text.contains("denim")) add("دنيم")
            if (text.contains("viscose") || text.contains("rayon")) add("فيسكوز")
            if (text.contains("elastane") || text.contains("spandex")) add("إيلاستان")
            if (text.contains("nylon") || text.contains("polyamide")) add("نايلون")
        }
        val fabricComposition = if (detectedFabrics.isNotEmpty()) {
            detectedFabrics.joinToString(" / ")
        } else {
            defaultFabricAr(category)
        }

        val (maxWears, lifespan) = recommendWearLimits(category, subCategory, fabricComposition)

        return CareProfile(
            fabricComposition = fabricComposition,
            washTempCelsius = if (dryCleanOnly) 0 else washTemp,
            washCycle = when {
                dryCleanOnly -> "DRY_CLEAN"
                handWash -> "HAND_WASH"
                washTemp <= 30 -> "GENTLE"
                else -> "NORMAL"
            },
            allowBleach = allowBleach,
            tumbleDry = tumbleDry,
            ironTemp = ironTemp,
            dryCleanOnly = dryCleanOnly,
            maxWearsBeforeWash = maxWears,
            estimatedMaxLifespanWears = lifespan,
        )
    }

    fun recommendWearLimits(
        category: GarmentCategory,
        subCategory: String,
        fabricAr: String,
    ): Pair<Int, Int> {
        val isDenim = subCategory.equals("JEANS", ignoreCase = true) || fabricAr.contains("دنيم")
        val isWool = fabricAr.contains("صوف")
        val isSilk = fabricAr.contains("حرير")

        return when {
            isDenim -> 6 to 150
            category == GarmentCategory.OUTERWEAR -> 8 to 140
            category == GarmentCategory.SHOES -> 15 to 180
            category == GarmentCategory.ACCESSORIES -> 12 to 200
            category == GarmentCategory.BOTTOMS -> 4 to 100
            category == GarmentCategory.DRESSES -> if (isSilk) 1 to 50 else 2 to 75
            isWool -> 3 to 90
            subCategory.equals("TSHIRT", ignoreCase = true) -> 1 to 65
            else -> 2 to 80
        }
    }

    private fun defaultFabricAr(category: GarmentCategory): String = when (category) {
        GarmentCategory.BOTTOMS -> "دنيم قطني 98%"
        GarmentCategory.OUTERWEAR -> "نسيج مبطن مقاوم"
        GarmentCategory.SHOES -> "جلد / نسيج رياضي"
        GarmentCategory.ACCESSORIES -> "قماش متين"
        else -> "قطن 100%"
    }

    private fun extractText(raw: String): String? {
        val root = runCatching { json.parseToJsonElement(raw).jsonObject }.getOrNull() ?: return null
        (root["outputs"] as? JsonArray)?.let { outputs ->
            val joined = outputs.mapNotNull { (it as? JsonObject)?.get("text")?.jsonPrimitive?.contentOrNull }
                .joinToString("\n").trim()
            if (joined.isNotEmpty()) return joined
        }
        (root["steps"] as? JsonArray)?.let { steps ->
            val parts = mutableListOf<String>()
            for (step in steps) {
                val content = (step as? JsonObject)?.get("content") as? JsonArray ?: continue
                for (block in content) {
                    val t = (block as? JsonObject)?.get("text")?.jsonPrimitive?.contentOrNull
                    if (!t.isNullOrBlank()) parts.add(t)
                }
            }
            if (parts.isNotEmpty()) return parts.joinToString("\n")
        }
        return (root["output_text"] as? JsonPrimitive)?.contentOrNull
    }

    private fun scaleMax(src: Bitmap, maxEdge: Int): Bitmap {
        val longest = max(src.width, src.height)
        if (longest <= maxEdge) return src
        val ratio = maxEdge.toFloat() / longest.toFloat()
        return Bitmap.createScaledBitmap(
            src,
            (src.width * ratio).toInt().coerceAtLeast(1),
            (src.height * ratio).toInt().coerceAtLeast(1),
            true,
        )
    }

    companion object {
        private const val GEMINI_MODEL = "gemini-4-hydrogen"
        private const val GEMINI_ENDPOINT = "https://generativelanguage.googleapis.com/v1/interactions"
    }
}
