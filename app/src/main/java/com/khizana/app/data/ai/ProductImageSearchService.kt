package com.khizana.app.data.ai

import android.graphics.Bitmap
import android.util.Base64
import com.khizana.app.BuildConfig
import com.khizana.app.core.di.IoDispatcher
import com.khizana.app.domain.model.GarmentCategory
import com.khizana.app.domain.model.Gender
import com.khizana.app.domain.model.OccasionTag
import com.khizana.app.domain.model.SeasonTag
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
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max

data class ProductImageCandidate(
    val title: String,
    val imageUrl: String,
    val thumbnailUrl: String,
)

data class GarmentVisionAnalysis(
    val suggestedNameAr: String? = null,
    val suggestedCategory: GarmentCategory? = null,
    val suggestedSubCategory: String? = null,
    val suggestedBrand: String? = null,
    val suggestedFabricAr: String? = null,
    val seasonTags: List<SeasonTag> = emptyList(),
    val occasionTags: List<OccasionTag> = emptyList(),
    val productCandidates: List<ProductImageCandidate> = emptyList(),
)

@Serializable
private data class GeminiGarmentMetadata(
    val nameAr: String? = null,
    val category: String? = null,
    val subCategory: String? = null,
    val brand: String? = null,
    val fabricAr: String? = null,
    val searchQueryEn: String? = null,
    val seasons: List<String> = emptyList(),
    val occasions: List<String> = emptyList(),
)

/**
 * Identifies garment metadata via Gemini Vision (`gemini-4-hydrogen`) and searches for up to 3
 * clean studio product images via Google Custom Search Image API when configured.
 */
@Singleton
class ProductImageSearchService @Inject constructor(
    private val okHttpClient: OkHttpClient,
    private val json: Json,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {

    suspend fun analyzeAndSearchProducts(
        bitmap: Bitmap,
        gender: Gender,
    ): GarmentVisionAnalysis = withContext(ioDispatcher) {
        val geminiKey = BuildConfig.GEMINI_API_KEY.trim()
        val meta = if (geminiKey.isNotEmpty()) {
            runCatching { identifyGarmentWithGemini(bitmap, gender, geminiKey) }.getOrNull()
        } else {
            null
        }

        val searchKey = BuildConfig.GOOGLE_SEARCH_API_KEY.trim()
        val searchCx = BuildConfig.GOOGLE_SEARCH_CX.trim()
        val query = meta?.searchQueryEn?.trim().orEmpty()
        val candidates = if (searchKey.isNotEmpty() && searchCx.isNotEmpty() && query.isNotEmpty()) {
            runCatching { searchStudioProductImages("$query studio product white background", searchKey, searchCx) }
                .getOrDefault(emptyList())
        } else {
            emptyList()
        }

        GarmentVisionAnalysis(
            suggestedNameAr = meta?.nameAr?.takeIf { it.isNotBlank() },
            suggestedCategory = meta?.category?.let { runCatching { GarmentCategory.valueOf(it) }.getOrNull() },
            suggestedSubCategory = meta?.subCategory?.takeIf { it.isNotBlank() },
            suggestedBrand = meta?.brand?.takeIf { it.isNotBlank() },
            suggestedFabricAr = meta?.fabricAr?.takeIf { it.isNotBlank() },
            seasonTags = meta?.seasons.orEmpty().mapNotNull { runCatching { SeasonTag.valueOf(it) }.getOrNull() },
            occasionTags = meta?.occasions.orEmpty().mapNotNull { runCatching { OccasionTag.valueOf(it) }.getOrNull() },
            productCandidates = candidates,
        )
    }

    private fun identifyGarmentWithGemini(
        bitmap: Bitmap,
        gender: Gender,
        apiKey: String,
    ): GeminiGarmentMetadata? {
        val scaled = scaleMax(bitmap, 512)
        val bytes = ByteArrayOutputStream().use {
            scaled.compress(Bitmap.CompressFormat.JPEG, 82, it)
            it.toByteArray()
        }
        val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)

        val prompt = """
            Identify this clothing item for a wardrobe app (user gender=${gender.name}).
            Return ONLY compact JSON without markdown fences:
            {
              "nameAr": "concise natural Arabic garment title",
              "category": one of ["TOPS","BOTTOMS","OUTERWEAR","DRESSES","SHOES","ACCESSORIES"],
              "subCategory": one of ["BUTTON_SHIRT","TSHIRT","POLO","BLOUSE","JEANS","CHINOS","TROUSERS","SKIRT","PUFFER","BLAZER","ABAYA","TRENCH","MIDI_DRESS","SNEAKERS","LOAFERS","CAP","HANDBAG"],
              "brand": "brand name if clearly visible else empty string",
              "fabricAr": "estimated fabric in Arabic e.g. قطن 100%",
              "searchQueryEn": "clean English e-commerce product search query",
              "seasons": subset of ["SPRING","SUMMER","AUTUMN","WINTER","ALL_YEAR"],
              "occasions": subset of ["CASUAL","WORK","SMART_CASUAL","FORMAL","SPORT","EVENING"]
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
            val text = extractInteractionsText(resp.body.string()) ?: return null
            val cleanJson = text
                .substringAfter("{", "")
                .let { if (it.isBlank()) return null else "{$it" }
                .substringBeforeLast("}", "")
                .let { if (it.isBlank()) return null else "$it}" }
            return runCatching { json.decodeFromString<GeminiGarmentMetadata>(cleanJson) }.getOrNull()
        }
    }

    private fun searchStudioProductImages(
        query: String,
        apiKey: String,
        cx: String,
    ): List<ProductImageCandidate> {
        val url = "https://www.googleapis.com/customsearch/v1".toHttpUrl().newBuilder()
            .addQueryParameter("key", apiKey)
            .addQueryParameter("cx", cx)
            .addQueryParameter("q", query)
            .addQueryParameter("searchType", "image")
            .addQueryParameter("num", "3")
            .addQueryParameter("safe", "active")
            .build()

        val req = Request.Builder().url(url).get().build()
        okHttpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return emptyList()
            val root = runCatching { json.parseToJsonElement(resp.body.string()).jsonObject }.getOrNull()
                ?: return emptyList()
            val items = root["items"] as? JsonArray ?: return emptyList()
            return items.mapNotNull { elem ->
                val obj = elem as? JsonObject ?: return@mapNotNull null
                val link = obj["link"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
                val title = obj["title"]?.jsonPrimitive?.contentOrNull.orEmpty()
                val thumb = (obj["image"] as? JsonObject)?.get("thumbnailLink")?.jsonPrimitive?.contentOrNull ?: link
                ProductImageCandidate(title = title, imageUrl = link, thumbnailUrl = thumb)
            }.take(3)
        }
    }

    private fun extractInteractionsText(raw: String): String? {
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
