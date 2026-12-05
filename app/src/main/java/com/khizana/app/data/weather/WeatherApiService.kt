package com.khizana.app.data.weather

import com.khizana.app.core.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

enum class WeatherCondition(val labelAr: String) {
    SUNNY("صافي ومشمس"),
    PARTLY_CLOUDY("غائم جزئياً"),
    CLOUDY("غائم"),
    RAINY("ممطر"),
    STORMY("عاصف"),
    SNOWY("بارد ومثلج"),
}

data class DailyForecastPoint(
    val dateIso: String,
    val maxTempC: Float,
    val minTempC: Float,
    val rainProbabilityPct: Int,
    val condition: WeatherCondition,
)

data class WeatherSnapshot(
    val cityNameAr: String,
    val currentTempC: Float,
    val highTempC: Float,
    val lowTempC: Float,
    val humidityPct: Int,
    val rainProbabilityPct: Int,
    val windKmh: Float,
    val condition: WeatherCondition,
    val dailyForecast: List<DailyForecastPoint> = emptyList(),
    val isLiveNetwork: Boolean = true,
) {
    val isCold: Boolean get() = currentTempC < 16f || lowTempC < 14f
    val isHot: Boolean get() = currentTempC >= 28f || highTempC >= 30f
    val isRainLikely: Boolean get() = rainProbabilityPct >= 45 || condition == WeatherCondition.RAINY || condition == WeatherCondition.STORMY
}

/**
 * Live weather service backed by Open-Meteo (free, no API key required)
 * with geocoding support and instant offline climate fallback.
 */
@Singleton
class WeatherApiService @Inject constructor(
    okHttpClient: OkHttpClient,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {
    private val fastWeatherClient: OkHttpClient = okHttpClient.newBuilder()
        .connectTimeout(4, TimeUnit.SECONDS)
        .readTimeout(4, TimeUnit.SECONDS)
        .callTimeout(5, TimeUnit.SECONDS)
        .build()
    suspend fun fetchWeatherForCity(
        cityQuery: String,
        forecastDays: Int = 7,
    ): WeatherSnapshot = withContext(ioDispatcher) {
        val cleanCity = cityQuery.trim().ifBlank { "الرياض" }
        val known = KnownCityCoordinates[cleanCity]

        val coords = known ?: runCatching { geocodeCity(cleanCity) }.getOrNull()
        if (coords != null) {
            runCatching {
                fetchOpenMeteoForecast(
                    lat = coords.lat,
                    lon = coords.lon,
                    displayName = coords.displayNameAr,
                    forecastDays = forecastDays.coerceIn(1, 14),
                )
            }.getOrNull()?.let { return@withContext it }
        }

        buildOfflineFallbackWeather(cleanCity, forecastDays)
    }

    private fun geocodeCity(query: String): CityGeo? {
        val url = "https://geocoding-api.open-meteo.com/v1/search".toHttpUrl().newBuilder()
            .addQueryParameter("name", query)
            .addQueryParameter("count", "1")
            .addQueryParameter("language", "ar")
            .addQueryParameter("format", "json")
            .build()

        val request = Request.Builder().url(url).get().build()
        fastWeatherClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            val root = JSONObject(response.body.string())
            val results = root.optJSONArray("results") ?: return null
            val first = results.optJSONObject(0) ?: return null
            val lat = first.optDouble("latitude", Double.NaN)
            val lon = first.optDouble("longitude", Double.NaN)
            if (lat.isNaN() || lon.isNaN()) return null
            val name = first.optString("name").ifBlank { query }
            return CityGeo(displayNameAr = name, lat = lat, lon = lon)
        }
    }

    private fun fetchOpenMeteoForecast(
        lat: Double,
        lon: Double,
        displayName: String,
        forecastDays: Int,
    ): WeatherSnapshot? {
        val url = "https://api.open-meteo.com/v1/forecast".toHttpUrl().newBuilder()
            .addQueryParameter("latitude", lat.toString())
            .addQueryParameter("longitude", lon.toString())
            .addQueryParameter("current", "temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m")
            .addQueryParameter("daily", "temperature_2m_max,temperature_2m_min,precipitation_probability_max,weather_code")
            .addQueryParameter("forecast_days", forecastDays.toString())
            .addQueryParameter("timezone", "auto")
            .build()

        val request = Request.Builder().url(url).get().build()
        fastWeatherClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            val root = JSONObject(response.body.string())
            val current = root.optJSONObject("current") ?: return null
            val daily = root.optJSONObject("daily")

            val currentTemp = current.optDouble("temperature_2m", 22.0).toFloat()
            val humidity = current.optInt("relative_humidity_2m", 45)
            val wind = current.optDouble("wind_speed_10m", 10.0).toFloat()
            val currentCode = current.optInt("weather_code", 0)

            val points = mutableListOf<DailyForecastPoint>()
            if (daily != null) {
                val dates = daily.optJSONArray("time")
                val maxArr = daily.optJSONArray("temperature_2m_max")
                val minArr = daily.optJSONArray("temperature_2m_min")
                val rainArr = daily.optJSONArray("precipitation_probability_max")
                val codeArr = daily.optJSONArray("weather_code")
                val count = dates?.length() ?: 0
                for (i in 0 until count) {
                    points += DailyForecastPoint(
                        dateIso = dates?.optString(i).orEmpty(),
                        maxTempC = maxArr?.optDouble(i, currentTemp.toDouble())?.toFloat() ?: currentTemp,
                        minTempC = minArr?.optDouble(i, (currentTemp - 6f).toDouble())?.toFloat() ?: (currentTemp - 6f),
                        rainProbabilityPct = rainArr?.optInt(i, 10) ?: 10,
                        condition = mapWmoCode(codeArr?.optInt(i, currentCode) ?: currentCode),
                    )
                }
            }

            val today = points.firstOrNull()
            return WeatherSnapshot(
                cityNameAr = displayName,
                currentTempC = (currentTemp * 10f).roundToInt() / 10f,
                highTempC = today?.maxTempC ?: (currentTemp + 3f),
                lowTempC = today?.minTempC ?: (currentTemp - 5f),
                humidityPct = humidity,
                rainProbabilityPct = today?.rainProbabilityPct ?: 10,
                windKmh = (wind * 10f).roundToInt() / 10f,
                condition = mapWmoCode(currentCode),
                dailyForecast = points,
                isLiveNetwork = true,
            )
        }
    }

    private fun mapWmoCode(code: Int): WeatherCondition = when (code) {
        0, 1 -> WeatherCondition.SUNNY
        2 -> WeatherCondition.PARTLY_CLOUDY
        3, 45, 48 -> WeatherCondition.CLOUDY
        51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> WeatherCondition.RAINY
        71, 73, 75, 77, 85, 86 -> WeatherCondition.SNOWY
        95, 96, 99 -> WeatherCondition.STORMY
        else -> WeatherCondition.PARTLY_CLOUDY
    }

    private fun buildOfflineFallbackWeather(city: String, days: Int): WeatherSnapshot {
        val lower = city.lowercase()
        val (baseTemp, rainPct, cond) = when {
            lower.contains("لندن") || lower.contains("london") || lower.contains("باريس") || lower.contains("paris") ->
                Triple(12f, 60, WeatherCondition.RAINY)
            lower.contains("إسطنبول") || lower.contains("اسطنبول") || lower.contains("istanbul") ->
                Triple(15f, 35, WeatherCondition.PARTLY_CLOUDY)
            lower.contains("دبي") || lower.contains("dubai") || lower.contains("جدة") ->
                Triple(29f, 5, WeatherCondition.SUNNY)
            lower.contains("الرياض") || lower.contains("riyadh") || lower.contains("القاهرة") || lower.contains("cairo") ->
                Triple(23f, 10, WeatherCondition.SUNNY)
            else -> Triple(21f, 15, WeatherCondition.PARTLY_CLOUDY)
        }
        val daily = (1..days.coerceIn(1, 14)).map { idx ->
            DailyForecastPoint(
                dateIso = "اليوم $idx",
                maxTempC = baseTemp + 3f,
                minTempC = baseTemp - 6f,
                rainProbabilityPct = rainPct,
                condition = cond,
            )
        }
        return WeatherSnapshot(
            cityNameAr = city,
            currentTempC = baseTemp,
            highTempC = baseTemp + 3f,
            lowTempC = baseTemp - 6f,
            humidityPct = 42,
            rainProbabilityPct = rainPct,
            windKmh = 12f,
            condition = cond,
            dailyForecast = daily,
            isLiveNetwork = false,
        )
    }

    private data class CityGeo(val displayNameAr: String, val lat: Double, val lon: Double)

    companion object {
        val PopularCitiesAr = listOf(
            "الرياض",
            "دبي",
            "جدة",
            "القاهرة",
            "الجزائر",
            "إسطنبول",
            "لندن",
            "باريس",
        )

        private val KnownCityCoordinates = mapOf(
            "الرياض" to CityGeo("الرياض", 24.7136, 46.6753),
            "دبي" to CityGeo("دبي", 25.2048, 55.2708),
            "جدة" to CityGeo("جدة", 21.4858, 39.1925),
            "القاهرة" to CityGeo("القاهرة", 30.0444, 31.2357),
            "الجزائر" to CityGeo("الجزائر", 36.7538, 3.0588),
            "إسطنبول" to CityGeo("إسطنبول", 41.0082, 28.9784),
            "اسطنبول" to CityGeo("إسطنبول", 41.0082, 28.9784),
            "لندن" to CityGeo("لندن", 51.5072, -0.1276),
            "باريس" to CityGeo("باريس", 48.8566, 2.3522),
            "المغرب" to CityGeo("الدار البيضاء", 33.5731, -7.5898),
            "الدار البيضاء" to CityGeo("الدار البيضاء", 33.5731, -7.5898),
            "الدوحة" to CityGeo("الدوحة", 25.2854, 51.5310),
            "الكويت" to CityGeo("الكويت", 29.3759, 47.9774),
            "عمان" to CityGeo("عمّان", 31.9539, 35.9106),
        )
    }
}
