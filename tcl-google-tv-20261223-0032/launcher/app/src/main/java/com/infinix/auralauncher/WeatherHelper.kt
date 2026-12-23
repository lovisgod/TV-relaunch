package com.infinix.auralauncher

import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.roundToInt

data class WeatherSummary(
    val displayText: String,
    val detailText: String
)

/**
 * Ultra-lightweight weather fetcher using Open-Meteo (no API key required).
 * Caches result in SharedPreferences for 3 hours so there is zero continuous polling.
 */
object WeatherHelper {

    private const val PREFS = "aura_weather_cache"
    private const val KEY_DISPLAY = "display"
    private const val KEY_DETAIL = "detail"
    private const val KEY_TIMESTAMP = "timestamp"
    private const val CACHE_TTL_MS = 3 * 60 * 60 * 1000L // 3 hours

    fun getCached(context: Context): WeatherSummary? {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val disp = p.getString(KEY_DISPLAY, null) ?: return null
        val det = p.getString(KEY_DETAIL, "") ?: ""
        return WeatherSummary(disp, det)
    }

    fun isCacheFresh(context: Context): Boolean {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val ts = p.getLong(KEY_TIMESTAMP, 0L)
        return (System.currentTimeMillis() - ts) < CACHE_TTL_MS
    }

    fun fetchAndCache(context: Context): WeatherSummary? {
        return runCatching {
            val geo = fetchJson("https://ipwho.is/") ?: return null
            if (!geo.optBoolean("success", true)) return null
            val lat = geo.optDouble("latitude", Double.NaN)
            val lon = geo.optDouble("longitude", Double.NaN)
            val city = geo.optString("city", "").trim()
            if (lat.isNaN() || lon.isNaN()) return null

            val url = "https://api.open-meteo.com/v1/forecast" +
                "?latitude=$lat&longitude=$lon" +
                "&current=temperature_2m,weather_code" +
                "&daily=temperature_2m_max,temperature_2m_min" +
                "&timezone=auto&forecast_days=1"
            val weather = fetchJson(url) ?: return null
            val current = weather.optJSONObject("current") ?: return null
            val temp = current.optDouble("temperature_2m", Double.NaN)
            val code = current.optInt("weather_code", -1)
            if (temp.isNaN()) return null

            val daily = weather.optJSONObject("daily")
            val hiArr = daily?.optJSONArray("temperature_2m_max")
            val loArr = daily?.optJSONArray("temperature_2m_min")
            val hiLo = if (hiArr != null && loArr != null && hiArr.length() > 0 && loArr.length() > 0) {
                "H:${hiArr.optDouble(0).roundToInt()}° L:${loArr.optDouble(0).roundToInt()}°"
            } else ""

            val (symbol, condition) = describeWmoCode(code)
            val display = "$symbol ${temp.roundToInt()}°  $condition"
            val detail = listOf(city, hiLo).filter { it.isNotBlank() }.joinToString("  ·  ")

            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString(KEY_DISPLAY, display)
                .putString(KEY_DETAIL, detail)
                .putLong(KEY_TIMESTAMP, System.currentTimeMillis())
                .apply()

            WeatherSummary(display, detail)
        }.getOrNull()
    }

    private fun fetchJson(urlStr: String): JSONObject? {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            connectTimeout = 5000
            readTimeout = 5000
            requestMethod = "GET"
            setRequestProperty("User-Agent", "AuraHomeTV/1.0")
        }
        return try {
            if (conn.responseCode !in 200..299) null
            else JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
        } finally {
            conn.disconnect()
        }
    }

    private fun describeWmoCode(code: Int): Pair<String, String> = when (code) {
        0 -> "☀" to "Clear"
        1, 2 -> "⛅" to "Partly Cloudy"
        3 -> "☁" to "Cloudy"
        45, 48 -> "〰" to "Foggy"
        51, 53, 55, 56, 57 -> "☂" to "Drizzle"
        61, 63, 65, 66, 67, 80, 81, 82 -> "☂" to "Rain"
        71, 73, 75, 77, 85, 86 -> "❄" to "Snow"
        95, 96, 99 -> "⚡" to "Thunderstorm"
        else -> "☁" to "Fair"
    }
}
