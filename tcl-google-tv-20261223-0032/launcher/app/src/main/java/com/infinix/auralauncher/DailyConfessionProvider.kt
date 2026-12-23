package com.infinix.auralauncher

import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class ConfessionEntry(
    val dayIndex: Int,
    val category: String,
    val title: String,
    val declaration: String,
    val scriptures: List<String>
)

data class DailyScripture(
    val text: String,
    val reference: String,
    val version: String
)

/**
 * Primary source: local bundled 365-day JSON database (assets/daily_confessions_365.json)
 * so the feature works 100% offline with zero repeats across the 365-day cycle.
 * Optional enhancement: retrieves a daily Scripture from the OurManna API, cached per
 * calendar day in SharedPreferences with graceful offline fallback.
 */
object DailyConfessionProvider {

    private const val ASSET_FILE = "daily_confessions_365.json"
    private const val PREFS = "aura_ourmanna_cache"
    private const val KEY_DATE = "verse_date"
    private const val KEY_TEXT = "verse_text"
    private const val KEY_REF = "verse_ref"
    private const val KEY_VER = "verse_ver"
    private const val OURMANNA_URL = "https://beta.ourmanna.com/api/v1/get?format=json&order=daily"

    @Volatile
    private var cachedList: List<ConfessionEntry>? = null

    fun loadAll(context: Context): List<ConfessionEntry> {
        cachedList?.let { return it }
        val parsed = runCatching {
            val raw = context.assets.open(ASSET_FILE).bufferedReader().use { it.readText() }
            val root = JSONObject(raw)
            val arr = root.getJSONArray("confessions")
            val list = ArrayList<ConfessionEntry>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val refsArr = obj.getJSONArray("scriptures")
                val refs = ArrayList<String>(refsArr.length())
                for (r in 0 until refsArr.length()) {
                    refs.add(refsArr.getString(r))
                }
                list.add(
                    ConfessionEntry(
                        dayIndex = obj.getInt("dayIndex"),
                        category = obj.getString("category"),
                        title = obj.getString("title"),
                        declaration = obj.getString("declaration"),
                        scriptures = refs
                    )
                )
            }
            list
        }.getOrDefault(emptyList())

        if (parsed.isNotEmpty()) {
            cachedList = parsed
        }
        return parsed
    }

    fun getTodayDayIndex(): Int {
        val doy = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return ((doy - 1) % 365) + 1
    }

    fun getByDayIndex(context: Context, dayIndex: Int): ConfessionEntry? {
        val all = loadAll(context)
        if (all.isEmpty()) return null
        val wrapped = ((dayIndex - 1) % all.size + all.size) % all.size
        return all[wrapped]
    }

    fun getTodayConfession(context: Context): ConfessionEntry? =
        getByDayIndex(context, getTodayDayIndex())

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun getCachedScripture(context: Context): DailyScripture? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val text = prefs.getString(KEY_TEXT, null)?.takeIf { it.isNotBlank() } ?: return null
        val ref = prefs.getString(KEY_REF, "") ?: ""
        val ver = prefs.getString(KEY_VER, "") ?: ""
        return DailyScripture(text, ref, ver)
    }

    fun isScriptureFreshToday(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getString(KEY_DATE, null) == todayKey() &&
            !prefs.getString(KEY_TEXT, null).isNullOrBlank()
    }

    /** Optional daily Scripture from OurManna API (call off main thread). */
    fun fetchOurMannaScripture(context: Context): DailyScripture? {
        return runCatching {
            val conn = (URL(OURMANNA_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 5000
                readTimeout = 5000
                requestMethod = "GET"
                setRequestProperty("User-Agent", "AuraHomeTV/1.0")
            }
            val raw = try {
                if (conn.responseCode !in 200..299) return null
                conn.inputStream.bufferedReader().use { it.readText() }
            } finally {
                conn.disconnect()
            }

            val details = JSONObject(raw)
                .optJSONObject("verse")
                ?.optJSONObject("details")
                ?: return null
            val text = details.optString("text", "").trim()
            val ref = details.optString("reference", "").trim()
            val ver = details.optString("version", "").trim()
            if (text.isEmpty() || ref.isEmpty()) return null

            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString(KEY_DATE, todayKey())
                .putString(KEY_TEXT, text)
                .putString(KEY_REF, ref)
                .putString(KEY_VER, ver)
                .apply()

            DailyScripture(text, ref, ver)
        }.getOrNull()
    }
}
