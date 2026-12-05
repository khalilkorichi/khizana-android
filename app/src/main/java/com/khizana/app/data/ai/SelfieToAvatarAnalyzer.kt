package com.khizana.app.data.ai

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.util.Base64
import com.khizana.app.BuildConfig
import com.khizana.app.core.di.IoDispatcher
import com.khizana.app.domain.model.AvatarConfig
import com.khizana.app.domain.model.Gender
import com.khizana.app.presentation.avatar_editor.AvatarEditorCatalog
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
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
import kotlin.math.sqrt

data class SelfieAnalysisOutcome(
    val updatedConfig: AvatarConfig,
    val usedCloudVision: Boolean,
    val statusMessageAr: String,
)

@Serializable
private data class ExtractedSelfieTraits(
    val skinToneHex: String? = null,
    val hairStyleId: String? = null,
    val hairColorHex: String? = null,
    val facialHairId: String? = null,
    val faceShapeId: String? = null,
    val jawShapeId: String? = null,
    val chinShapeId: String? = null,
    val eyeShapeId: String? = null,
    val eyeColorHex: String? = null,
    val eyebrowShapeId: String? = null,
    val noseShapeId: String? = null,
    val mouthShapeId: String? = null,
    val earShapeId: String? = null,
    val glassesId: String? = null,
)

/**
 * Extracts facial attributes from a user selfie (scaled to <= 512px JPEG for speed & privacy)
 * via Gemini Vision (`gemini-4-hydrogen` Interactions API) with automatic on-device colorimetric
 * fallback when offline or before an API key is configured.
 */
@Singleton
class SelfieToAvatarAnalyzer @Inject constructor(
    private val okHttpClient: OkHttpClient,
    private val json: Json,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {

    suspend fun analyzeSelfie(
        bitmap: Bitmap,
        gender: Gender,
        currentConfig: AvatarConfig,
    ): SelfieAnalysisOutcome = withContext(ioDispatcher) {
        val resized = resizeToMaxEdge(bitmap, MAX_SELFIE_EDGE_PX)
        val apiKey = BuildConfig.GEMINI_API_KEY.trim()

        if (apiKey.isNotEmpty()) {
            val cloudResult = runCatching {
                callGeminiVision(resized, gender, currentConfig, apiKey)
            }.getOrNull()

            if (cloudResult != null) {
                return@withContext SelfieAnalysisOutcome(
                    updatedConfig = cloudResult,
                    usedCloudVision = true,
                    statusMessageAr = "تم استخراج ملامح وجهك وتطبيقها على الشخصية بنجاح",
                )
            }
        }

        // Fast, privacy-first on-device colorimetric estimation (skin & hair tone matching)
        val localUpdated = extractOnDevicePalette(resized, currentConfig)
        SelfieAnalysisOutcome(
            updatedConfig = localUpdated,
            usedCloudVision = false,
            statusMessageAr = "تم استخلاص درجة البشرة ولون الشعر من صورتك، ويمكنك تعديل بقية الملامح يدوياً",
        )
    }

    private fun callGeminiVision(
        bitmap: Bitmap,
        gender: Gender,
        current: AvatarConfig,
        apiKey: String,
    ): AvatarConfig? {
        val jpegBytes = ByteArrayOutputStream().use { baos ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 82, baos)
            baos.toByteArray()
        }
        val base64Image = Base64.encodeToString(jpegBytes, Base64.NO_WRAP)

        val validHairs = AvatarEditorCatalog.hairstylesForGender(gender).joinToString(",") { it.id }
        val validBeards = AvatarEditorCatalog.facialHairOptions.joinToString(",") { it.id }
        val validFaces = AvatarEditorCatalog.faceShapes.joinToString(",") { it.id }
        val validJaws = AvatarEditorCatalog.jawShapes.joinToString(",") { it.id }
        val validChins = AvatarEditorCatalog.chinShapes.joinToString(",") { it.id }
        val validEyes = AvatarEditorCatalog.eyeShapes.joinToString(",") { it.id }
        val validBrows = AvatarEditorCatalog.eyebrowShapes.joinToString(",") { it.id }
        val validNoses = AvatarEditorCatalog.noseShapes.joinToString(",") { it.id }
        val validMouths = AvatarEditorCatalog.mouthShapes.joinToString(",") { it.id }
        val validEars = AvatarEditorCatalog.earShapes.joinToString(",") { it.id }
        val validGlasses = AvatarEditorCatalog.glassesOptions.joinToString(",") { it.id }

        val prompt = """
            Analyze this portrait selfie for a stylized 3D fashion avatar (gender=${gender.name}).
            Return ONLY valid compact JSON (no markdown fences) with these keys chosen strictly from the allowed IDs or closest HEX color:
            {
              "skinToneHex": "#RRGGBB",
              "hairStyleId": one of [$validHairs],
              "hairColorHex": "#RRGGBB",
              "facialHairId": one of [$validBeards],
              "faceShapeId": one of [$validFaces],
              "jawShapeId": one of [$validJaws],
              "chinShapeId": one of [$validChins],
              "eyeShapeId": one of [$validEyes],
              "eyeColorHex": "#RRGGBB",
              "eyebrowShapeId": one of [$validBrows],
              "noseShapeId": one of [$validNoses],
              "mouthShapeId": one of [$validMouths],
              "earShapeId": one of [$validEars],
              "glassesId": one of [$validGlasses]
            }
        """.trimIndent()

        val payload = buildJsonObject {
            put("model", GEMINI_VISION_MODEL)
            put("store", false)
            put(
                "input",
                buildJsonArray {
                    add(
                        buildJsonObject {
                            put("type", "text")
                            put("text", prompt)
                        },
                    )
                    add(
                        buildJsonObject {
                            put("type", "image")
                            put("mime_type", "image/jpeg")
                            put("data", base64Image)
                        },
                    )
                },
            )
        }

        val request = Request.Builder()
            .url(GEMINI_INTERACTIONS_ENDPOINT)
            .addHeader("x-goog-api-key", apiKey)
            .addHeader("Content-Type", "application/json")
            .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        okHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            val body = response.body?.string() ?: return null
            val rawText = extractOutputText(body) ?: return null
            val cleanJson = rawText
                .substringAfter("{", "")
                .let { if (it.isBlank()) return null else "{$it" }
                .substringBeforeLast("}", "")
                .let { if (it.isBlank()) return null else "$it}" }

            val extracted = runCatching {
                json.decodeFromString<ExtractedSelfieTraits>(cleanJson)
            }.getOrNull() ?: return null

            val resolvedSkin = extracted.skinToneHex?.let {
                nearestSwatchHex(it, AvatarEditorCatalog.skinTones.map { s -> s.hex })
            } ?: current.skinToneHex
            val resolvedHairColor = extracted.hairColorHex?.let {
                nearestSwatchHex(it, AvatarEditorCatalog.hairColors.map { s -> s.hex })
            } ?: current.hairColorHex
            val resolvedEyeColor = extracted.eyeColorHex?.let {
                nearestSwatchHex(it, AvatarEditorCatalog.eyeColors.map { s -> s.hex })
            } ?: current.eyeColorHex

            fun validOrCurrent(candidate: String?, allowed: List<String>, fallback: String): String =
                if (candidate != null && candidate in allowed) candidate else fallback

            return current.copy(
                skinToneHex = resolvedSkin,
                hairStyleId = validOrCurrent(
                    extracted.hairStyleId,
                    AvatarEditorCatalog.hairstylesForGender(gender).map { it.id },
                    current.hairStyleId,
                ),
                hairColorHex = resolvedHairColor,
                facialHairId = if (gender == Gender.MALE) {
                    validOrCurrent(
                        extracted.facialHairId,
                        AvatarEditorCatalog.facialHairOptions.map { it.id },
                        current.facialHairId,
                    )
                } else {
                    "none"
                },
                facialHairColorHex = resolvedHairColor,
                eyebrowColorHex = resolvedHairColor,
                faceShapeId = validOrCurrent(extracted.faceShapeId, AvatarEditorCatalog.faceShapes.map { it.id }, current.faceShapeId),
                jawShapeId = validOrCurrent(extracted.jawShapeId, AvatarEditorCatalog.jawShapes.map { it.id }, current.jawShapeId),
                chinShapeId = validOrCurrent(extracted.chinShapeId, AvatarEditorCatalog.chinShapes.map { it.id }, current.chinShapeId),
                eyeShapeId = validOrCurrent(extracted.eyeShapeId, AvatarEditorCatalog.eyeShapes.map { it.id }, current.eyeShapeId),
                eyeColorHex = resolvedEyeColor,
                eyebrowShapeId = validOrCurrent(extracted.eyebrowShapeId, AvatarEditorCatalog.eyebrowShapes.map { it.id }, current.eyebrowShapeId),
                noseShapeId = validOrCurrent(extracted.noseShapeId, AvatarEditorCatalog.noseShapes.map { it.id }, current.noseShapeId),
                mouthShapeId = validOrCurrent(extracted.mouthShapeId, AvatarEditorCatalog.mouthShapes.map { it.id }, current.mouthShapeId),
                earShapeId = validOrCurrent(extracted.earShapeId, AvatarEditorCatalog.earShapes.map { it.id }, current.earShapeId),
                glassesId = validOrCurrent(extracted.glassesId, AvatarEditorCatalog.glassesOptions.map { it.id }, current.glassesId),
            )
        }
    }

    private fun extractOutputText(rawResponseJson: String): String? {
        val root = runCatching { json.parseToJsonElement(rawResponseJson).jsonObject }.getOrNull() ?: return null
        // Supports both Interactions API `outputs` / `steps` text blocks
        val outputs = root["outputs"] as? JsonArray
        if (outputs != null) {
            val text = outputs.mapNotNull { elem ->
                (elem as? JsonObject)?.get("text")?.jsonPrimitive?.contentOrNull
            }.joinToString("\n").trim()
            if (text.isNotEmpty()) return text
        }
        val steps = root["steps"] as? JsonArray
        if (steps != null) {
            val parts = mutableListOf<String>()
            for (step in steps) {
                val obj = step as? JsonObject ?: continue
                val content = obj["content"] as? JsonArray ?: continue
                for (block in content) {
                    val text = (block as? JsonObject)?.get("text")?.jsonPrimitive?.contentOrNull
                    if (!text.isNullOrBlank()) parts.add(text)
                }
            }
            if (parts.isNotEmpty()) return parts.joinToString("\n")
        }
        return (root["output_text"] as? JsonPrimitive)?.contentOrNull
    }

    private fun extractOnDevicePalette(bitmap: Bitmap, current: AvatarConfig): AvatarConfig {
        val skinSample = sampleRegionRgb(bitmap, 0.36f, 0.64f, 0.38f, 0.62f)
        val hairSample = sampleRegionRgb(bitmap, 0.32f, 0.68f, 0.08f, 0.24f)

        val skinHex = nearestSwatchFromRgb(skinSample, AvatarEditorCatalog.skinTones.map { it.hex })
        val hairHex = nearestSwatchFromRgb(hairSample, AvatarEditorCatalog.hairColors.map { it.hex })

        return current.copy(
            skinToneHex = skinHex,
            hairColorHex = hairHex,
            facialHairColorHex = hairHex,
            eyebrowColorHex = hairHex,
        )
    }

    private fun sampleRegionRgb(
        bitmap: Bitmap,
        xStart: Float,
        xEnd: Float,
        yStart: Float,
        yEnd: Float,
    ): Triple<Int, Int, Int> {
        val w = bitmap.width
        val h = bitmap.height
        val x0 = (w * xStart).toInt().coerceIn(0, (w - 1).coerceAtLeast(0))
        val x1 = (w * xEnd).toInt().coerceIn(x0 + 1, w)
        val y0 = (h * yStart).toInt().coerceIn(0, (h - 1).coerceAtLeast(0))
        val y1 = (h * yEnd).toInt().coerceIn(y0 + 1, h)

        var rSum = 0L
        var gSum = 0L
        var bSum = 0L
        var count = 0L
        val step = max(1, (x1 - x0) / 14)

        var y = y0
        while (y < y1) {
            var x = x0
            while (x < x1) {
                val pixel = bitmap.getPixel(x, y)
                rSum += AndroidColor.red(pixel)
                gSum += AndroidColor.green(pixel)
                bSum += AndroidColor.blue(pixel)
                count++
                x += step
            }
            y += step
        }
        if (count == 0L) return Triple(224, 172, 105)
        return Triple((rSum / count).toInt(), (gSum / count).toInt(), (bSum / count).toInt())
    }

    private fun nearestSwatchHex(hex: String, palette: List<String>): String {
        val parsed = runCatching { AndroidColor.parseColor(hex.trim()) }.getOrNull() ?: return palette.first()
        return nearestSwatchFromRgb(
            Triple(AndroidColor.red(parsed), AndroidColor.green(parsed), AndroidColor.blue(parsed)),
            palette,
        )
    }

    private fun nearestSwatchFromRgb(target: Triple<Int, Int, Int>, palette: List<String>): String {
        var bestHex = palette.first()
        var bestDist = Double.MAX_VALUE
        for (candidate in palette) {
            val c = runCatching { AndroidColor.parseColor(candidate) }.getOrNull() ?: continue
            val dr = (target.first - AndroidColor.red(c)).toDouble()
            val dg = (target.second - AndroidColor.green(c)).toDouble()
            val db = (target.third - AndroidColor.blue(c)).toDouble()
            val dist = sqrt(dr * dr + dg * dg + db * db)
            if (dist < bestDist) {
                bestDist = dist
                bestHex = candidate
            }
        }
        return bestHex
    }

    private fun resizeToMaxEdge(source: Bitmap, maxEdge: Int): Bitmap {
        val w = source.width
        val h = source.height
        val longest = max(w, h)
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
        private const val MAX_SELFIE_EDGE_PX = 512
        private const val GEMINI_VISION_MODEL = "gemini-4-hydrogen"
        private const val GEMINI_INTERACTIONS_ENDPOINT =
            "https://generativelanguage.googleapis.com/v1/interactions"
    }
}
