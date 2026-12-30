package com.sakeena.launcher.system

import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.FilterDrama
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.ui.graphics.vector.ImageVector
import com.sakeena.launcher.islamic.CityPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

@Serializable
data class LiveWeatherState(
    val cityId: String = "cairo",
    val tempC: Int? = null,
    val feelsLikeC: Int? = null,
    val windKmh: Int? = null,
    val weatherCode: Int = 0,
    val isDay: Boolean = true,
    val isLive: Boolean = false,
    val updatedAtMs: Long = 0L
) {
    fun tempLabel(): String = tempC?.let { String.format(Locale.US, "%d°C", it) } ?: "--°C"

    fun conditionLabel(arabic: Boolean): String = WeatherService.conditionText(weatherCode, isDay, arabic)

    fun icon(): ImageVector = WeatherService.weatherIcon(weatherCode, isDay)
}

/**
 * Zero-API-key live weather engine powered by Open-Meteo with offline SharedPreferences caching.
 * Automatically tracks the user's selected city preset from PrayerTimesCalculator.
 */
object WeatherService {

    private const val PREFS_NAME = "sakina_weather_cache"
    private const val CACHE_TTL_MS = 25 * 60 * 1000L // 25 minutes

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val client = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .build()

    fun loadCached(context: Context, cityId: String): LiveWeatherState {
        return runCatching {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val raw = prefs.getString("city_$cityId", null) ?: return LiveWeatherState(cityId = cityId)
            json.decodeFromString<LiveWeatherState>(raw)
        }.getOrElse { LiveWeatherState(cityId = cityId) }
    }

    private fun saveCached(context: Context, state: LiveWeatherState) {
        runCatching {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putString("city_${state.cityId}", json.encodeToString(state)).apply()
        }
    }

    suspend fun fetchOrCached(
        context: Context,
        city: CityPreset,
        forceRefresh: Boolean = false
    ): LiveWeatherState = withContext(Dispatchers.IO) {
        val cached = loadCached(context, city.id)
        val now = System.currentTimeMillis()
        if (!forceRefresh && cached.tempC != null && (now - cached.updatedAtMs) < CACHE_TTL_MS) {
            return@withContext cached
        }

        val url = String.format(
            Locale.US,
            "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f&current=temperature_2m,apparent_temperature,is_day,weather_code,wind_speed_10m&timezone=auto",
            city.latitude,
            city.longitude
        )

        val fetched = runCatching {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "SakinaLauncher/4.1.0")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val body = resp.body?.string().orEmpty()
                parseOpenMeteoJson(city.id, body, now)
            }
        }.getOrNull()

        if (fetched != null) {
            saveCached(context, fetched)
            fetched
        } else {
            cached
        }
    }

    fun parseOpenMeteoJson(
        cityId: String,
        body: String,
        timestampMs: Long = System.currentTimeMillis()
    ): LiveWeatherState? {
        return runCatching {
            val root = json.parseToJsonElement(body).jsonObject
            val current = root["current"]?.jsonObject ?: return null
            val temp = current["temperature_2m"]?.jsonPrimitive?.doubleOrNull?.roundToInt() ?: return null
            val feels = current["apparent_temperature"]?.jsonPrimitive?.doubleOrNull?.roundToInt() ?: temp
            val wind = current["wind_speed_10m"]?.jsonPrimitive?.doubleOrNull?.roundToInt() ?: 0
            val code = current["weather_code"]?.jsonPrimitive?.intOrNull ?: 0
            val isDay = (current["is_day"]?.jsonPrimitive?.intOrNull ?: 1) == 1
            LiveWeatherState(
                cityId = cityId,
                tempC = temp,
                feelsLikeC = feels,
                windKmh = wind,
                weatherCode = code,
                isDay = isDay,
                isLive = true,
                updatedAtMs = timestampMs
            )
        }.getOrNull()
    }

    fun weatherIcon(code: Int, isDay: Boolean): ImageVector = when (code) {
        0 -> if (isDay) Icons.Rounded.WbSunny else Icons.Rounded.NightsStay
        1, 2 -> if (isDay) Icons.Rounded.FilterDrama else Icons.Rounded.NightsStay
        3, 45, 48 -> Icons.Rounded.Cloud
        in 51..67, in 80..82 -> Icons.Rounded.WaterDrop
        in 71..77, 85, 86 -> Icons.Rounded.AcUnit
        in 95..99 -> Icons.Rounded.Thunderstorm
        else -> if (isDay) Icons.Rounded.WbSunny else Icons.Rounded.NightsStay
    }

    fun conditionText(code: Int, isDay: Boolean, arabic: Boolean): String = when (code) {
        0 -> if (arabic) (if (isDay) "صافٍ ومشمس" else "صافٍ ليلاً") else (if (isDay) "Clear Sky" else "Clear Night")
        1, 2 -> if (arabic) "غائم جزئيًا" else "Partly Cloudy"
        3 -> if (arabic) "غائم" else "Overcast"
        45, 48 -> if (arabic) "ضباب خفيف" else "Foggy"
        in 51..57 -> if (arabic) "رذاذ خفيف" else "Drizzle"
        in 61..67, in 80..82 -> if (arabic) "أمطار" else "Rainy"
        in 71..77, 85, 86 -> if (arabic) "ثلوج" else "Snow"
        in 95..99 -> if (arabic) "عاصفة رعدية" else "Thunderstorm"
        else -> if (arabic) "معتدل" else "Fair"
    }
}
