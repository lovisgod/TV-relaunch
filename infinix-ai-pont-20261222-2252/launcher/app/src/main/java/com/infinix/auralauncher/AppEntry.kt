package com.infinix.auralauncher

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.drawable.Drawable
import android.util.LruCache

data class AppEntry(
    val packageName: String,
    val activityName: String,
    val label: String,
    val isLeanback: Boolean,
    val isSystem: Boolean
)

class AppRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences("aura_launcher_prefs", Context.MODE_PRIVATE)
    private val pm: PackageManager = context.packageManager

    // Lightweight in-memory drawable cache (~16–32 drawables, avoids repeated binder/disk reads)
    private val bannerCache = LruCache<String, Drawable>(48)
    private val iconCache = LruCache<String, Drawable>(48)

    companion object {
        private const val KEY_DOCK_PACKAGES = "dock_packages"
        private const val KEY_LAST_FOCUSED_DOCK = "last_focused_dock"
        const val DOCK_SIZE = 5

        val DEFAULT_DOCK_PRIORITY = listOf(
            "com.netflix.ninja",
            "com.google.android.youtube.tv",
            "com.spotify.tv.android",
            "com.amazon.amazonvideo.livingroom",
            "com.mediatek.wwtv.tvcenter"
        )
    }

    fun loadInstalledApps(): List<AppEntry> {
        val selfPkg = context.packageName
        val map = LinkedHashMap<String, AppEntry>()

        // 1. Android TV Leanback apps (primary TV-native apps)
        val leanbackIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        val leanbackResolved = pm.queryIntentActivities(leanbackIntent, PackageManager.MATCH_ALL)
        for (ri in leanbackResolved) {
            val pkg = ri.activityInfo.packageName
            if (pkg == selfPkg || map.containsKey(pkg)) continue
            map[pkg] = toAppEntry(ri, isLeanback = true)
        }

        // 2. User-installed standard LAUNCHER apps (so sideloaded TV apps remain accessible)
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val launcherResolved = pm.queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
        for (ri in launcherResolved) {
            val pkg = ri.activityInfo.packageName
            if (pkg == selfPkg || map.containsKey(pkg)) continue
            val isSystem = (ri.activityInfo.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            // Skip non-TV system clutter (like factory/setup/settings duplicates), keep user-installed apps
            if (isSystem) continue
            map[pkg] = toAppEntry(ri, isLeanback = false)
        }

        return map.values.sortedBy { it.label.lowercase() }
    }

    private fun toAppEntry(ri: ResolveInfo, isLeanback: Boolean): AppEntry {
        val ai = ri.activityInfo
        val label = runCatching { ri.loadLabel(pm).toString().trim() }
            .getOrDefault(ai.packageName)
            .ifEmpty { ai.packageName }
        val isSystem = (ai.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
        return AppEntry(
            packageName = ai.packageName,
            activityName = ai.name,
            label = label,
            isLeanback = isLeanback,
            isSystem = isSystem
        )
    }

    fun getBanner(entry: AppEntry): Drawable? {
        bannerCache.get(entry.packageName)?.let { return it }
        val drawable = runCatching {
            val ai = pm.getApplicationInfo(entry.packageName, 0)
            pm.getApplicationBanner(ai)
        }.getOrNull()
        if (drawable != null) {
            bannerCache.put(entry.packageName, drawable)
        }
        return drawable
    }

    fun getIcon(entry: AppEntry): Drawable? {
        iconCache.get(entry.packageName)?.let { return it }
        val drawable = runCatching {
            pm.getApplicationIcon(entry.packageName)
        }.getOrNull()
        if (drawable != null) {
            iconCache.put(entry.packageName, drawable)
        }
        return drawable
    }

    fun getLaunchIntent(entry: AppEntry): Intent? {
        pm.getLeanbackLaunchIntentForPackage(entry.packageName)?.let { return it }
        pm.getLaunchIntentForPackage(entry.packageName)?.let { return it }
        return Intent(Intent.ACTION_MAIN).apply {
            setClassName(entry.packageName, entry.activityName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun getDockApps(allApps: List<AppEntry>): List<AppEntry> {
        val byPkg = allApps.associateBy { it.packageName }
        val saved = prefs.getString(KEY_DOCK_PACKAGES, null)
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }

        val result = ArrayList<AppEntry>(DOCK_SIZE)
        val used = HashSet<String>()

        if (!saved.isNullOrEmpty()) {
            for (pkg in saved) {
                val app = byPkg[pkg]
                if (app != null && used.add(pkg) && result.size < DOCK_SIZE) {
                    result.add(app)
                }
            }
        }

        // Fill remaining slots using preferred defaults (Netflix, YouTube, Spotify, Prime Video...)
        for (pkg in DEFAULT_DOCK_PRIORITY) {
            val app = byPkg[pkg]
            if (app != null && used.add(pkg) && result.size < DOCK_SIZE) {
                result.add(app)
            }
        }

        // Fallback to any installed apps if fewer than DOCK_SIZE
        for (app in allApps) {
            if (used.add(app.packageName) && result.size < DOCK_SIZE) {
                result.add(app)
            }
        }

        return result
    }

    fun setDockSlot(slotIndex: Int, packageName: String, currentDock: List<AppEntry>) {
        val list = currentDock.map { it.packageName }.toMutableList()
        while (list.size < DOCK_SIZE) list.add("")
        // If package already exists in another slot, swap cleanly
        val existingIdx = list.indexOf(packageName)
        if (existingIdx in 0 until DOCK_SIZE && existingIdx != slotIndex) {
            val temp = list[slotIndex]
            list[slotIndex] = packageName
            list[existingIdx] = temp
        } else if (slotIndex in 0 until DOCK_SIZE) {
            list[slotIndex] = packageName
        }
        prefs.edit().putString(KEY_DOCK_PACKAGES, list.joinToString(",")).apply()
    }

    fun getLastFocusedDockIndex(): Int =
        prefs.getInt(KEY_LAST_FOCUSED_DOCK, 0).coerceIn(0, DOCK_SIZE - 1)

    fun saveLastFocusedDockIndex(index: Int) {
        prefs.edit().putInt(KEY_LAST_FOCUSED_DOCK, index.coerceIn(0, DOCK_SIZE - 1)).apply()
    }

    fun clearCaches() {
        bannerCache.evictAll()
        iconCache.evictAll()
    }
}
