package com.infinix.auralauncher

import android.animation.ValueAnimator
import android.app.Dialog
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.Outline
import android.graphics.drawable.GradientDrawable
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {

    private lateinit var repo: AppRepository
    private lateinit var gridAdapter: AppGridAdapter

    private lateinit var ambientGlow: View
    private lateinit var homeContent: ViewGroup
    private lateinit var allAppsOverlay: ViewGroup
    private lateinit var confessionOverlay: ViewGroup
    private lateinit var confessionCard: LinearLayout
    private lateinit var tvGreeting: TextView
    private lateinit var tvDate: TextView
    private lateinit var tvHeroTitle: TextView
    private lateinit var tvConfessionCategory: TextView
    private lateinit var tvConfessionTitle: TextView
    private lateinit var tvDailyConfession: TextView
    private lateinit var tvConfessionRefs: TextView
    private lateinit var weatherBlock: View
    private lateinit var tvWeatherPrimary: TextView
    private lateinit var tvWeatherDetail: TextView
    private lateinit var pillAllApps: LinearLayout
    private lateinit var pillInputs: LinearLayout
    private lateinit var pillWifi: LinearLayout
    private lateinit var pillSettings: LinearLayout
    private lateinit var labelWifi: TextView
    private lateinit var rvApps: RecyclerView
    private lateinit var dockHighlight: View
    private lateinit var dockItemsRow: LinearLayout

    // Full-screen Confession Reader views
    private lateinit var tvReaderCategory: TextView
    private lateinit var tvReaderDay: TextView
    private lateinit var tvReaderTitle: TextView
    private lateinit var tvReaderDeclaration: TextView
    private lateinit var tvReaderScriptures: TextView
    private lateinit var ourMannaBox: View
    private lateinit var tvOurMannaHeader: TextView
    private lateinit var tvOurMannaText: TextView
    private lateinit var btnConfessionPrev: TextView
    private lateinit var btnConfessionToday: TextView
    private lateinit var btnConfessionNext: TextView
    private lateinit var btnConfessionClose: TextView

    // Now Playing widget views (Spotify / YouTube Music)
    private lateinit var nowPlayingBar: View
    private lateinit var ivMusicArt: ImageView
    private lateinit var tvMusicTitle: TextView
    private lateinit var tvMusicSubtitle: TextView
    private lateinit var btnMusicPrev: ImageView
    private lateinit var btnMusicPause: ImageView
    private lateinit var btnMusicNext: ImageView

    private var mediaSessionManager: MediaSessionManager? = null
    private var activeMusicController: MediaController? = null
    private val trackedControllers = ArrayList<Pair<MediaController, MediaController.Callback>>()

    private val allowedMusicPackages = setOf(
        "com.spotify.tv.android",
        "com.google.android.youtube.tvmusic"
    )

    private val sessionsChangedListener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
        runOnUiThread { attachMediaControllers(controllers ?: emptyList()) }
    }

    private val dockViews = ArrayList<View>()
    private var allApps: List<AppEntry> = emptyList()
    private var dockApps: List<AppEntry> = emptyList()
    private var lastFocusedDockIdx = 0
    private var initialFocusApplied = false
    private var isAllAppsOpen = false
    private var isConfessionReaderOpen = false
    private var readerDayIndex = 1
    private var currentGlowColor = Color.parseColor("#3B1016")
    private var glowAnimator: ValueAnimator? = null

    private val ioExecutor = Executors.newSingleThreadExecutor()
    private val interpolator = DecelerateInterpolator(2f)

    private val timeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            updateGreetingAndDate()
            loadConfessionAsync()
        }
    }

    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            repo.clearCaches()
            reloadAppsAsync()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        repo = AppRepository(this)
        lastFocusedDockIdx = repo.getLastFocusedDockIndex()
        readerDayIndex = DailyConfessionProvider.getTodayDayIndex()

        ambientGlow = findViewById(R.id.ambientGlow)
        homeContent = findViewById(R.id.homeContent)
        allAppsOverlay = findViewById(R.id.allAppsOverlay)
        confessionOverlay = findViewById(R.id.confessionOverlay)
        confessionCard = findViewById(R.id.confessionCard)
        tvGreeting = findViewById(R.id.tvGreeting)
        tvDate = findViewById(R.id.tvDate)
        tvHeroTitle = findViewById(R.id.tvHeroTitle)
        tvConfessionCategory = findViewById(R.id.tvConfessionCategory)
        tvConfessionTitle = findViewById(R.id.tvConfessionTitle)
        tvDailyConfession = findViewById(R.id.tvDailyConfession)
        tvConfessionRefs = findViewById(R.id.tvConfessionRefs)
        weatherBlock = findViewById(R.id.weatherBlock)
        tvWeatherPrimary = findViewById(R.id.tvWeatherPrimary)
        tvWeatherDetail = findViewById(R.id.tvWeatherDetail)
        pillAllApps = findViewById(R.id.pillAllApps)
        pillInputs = findViewById(R.id.pillInputs)
        pillWifi = findViewById(R.id.pillWifi)
        pillSettings = findViewById(R.id.pillSettings)
        labelWifi = findViewById(R.id.labelWifi)
        rvApps = findViewById(R.id.rvApps)
        dockHighlight = findViewById(R.id.dockHighlight)
        dockItemsRow = findViewById(R.id.dockItemsRow)

        tvReaderCategory = findViewById(R.id.tvReaderCategory)
        tvReaderDay = findViewById(R.id.tvReaderDay)
        tvReaderTitle = findViewById(R.id.tvReaderTitle)
        tvReaderDeclaration = findViewById(R.id.tvReaderDeclaration)
        tvReaderScriptures = findViewById(R.id.tvReaderScriptures)
        ourMannaBox = findViewById(R.id.ourMannaBox)
        tvOurMannaHeader = findViewById(R.id.tvOurMannaHeader)
        tvOurMannaText = findViewById(R.id.tvOurMannaText)
        btnConfessionPrev = findViewById(R.id.btnConfessionPrev)
        btnConfessionToday = findViewById(R.id.btnConfessionToday)
        btnConfessionNext = findViewById(R.id.btnConfessionNext)
        btnConfessionClose = findViewById(R.id.btnConfessionClose)

        nowPlayingBar = findViewById(R.id.nowPlayingBar)
        ivMusicArt = findViewById(R.id.ivMusicArt)
        tvMusicTitle = findViewById(R.id.tvMusicTitle)
        tvMusicSubtitle = findViewById(R.id.tvMusicSubtitle)
        btnMusicPrev = findViewById(R.id.btnMusicPrev)
        btnMusicPause = findViewById(R.id.btnMusicPause)
        btnMusicNext = findViewById(R.id.btnMusicNext)

        applyAmbientGlow(currentGlowColor)
        setupTopPills()
        setupNowPlayingWidget()
        setupConfessionCardAndReader()
        setupAppGrid()
        updateGreetingAndDate()
        loadConfessionAsync()
        updateWifiStatus()
        loadWeatherAsync()
        reloadAppsAsync()
    }

    override fun onStart() {
        super.onStart()
        val timeFilter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_DATE_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        registerReceiver(timeReceiver, timeFilter)

        val pkgFilter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        registerReceiver(packageReceiver, pkgFilter)
        startObservingMediaSessions()
    }

    override fun onResume() {
        super.onResume()
        updateGreetingAndDate()
        loadConfessionAsync()
        updateWifiStatus()
        loadWeatherAsync()
        refreshMediaSessionsOnce()
    }

    override fun onStop() {
        super.onStop()
        runCatching { unregisterReceiver(timeReceiver) }
        runCatching { unregisterReceiver(packageReceiver) }
        stopObservingMediaSessions()
    }

    override fun onDestroy() {
        super.onDestroy()
        glowAnimator?.cancel()
        ioExecutor.shutdownNow()
    }

    private fun accentColorForPackage(pkg: String): Int = when (pkg) {
        "com.netflix.ninja" -> Color.parseColor("#4E1118")
        "com.google.android.youtube.tv" -> Color.parseColor("#4B1416")
        "com.spotify.tv.android" -> Color.parseColor("#0F3B24")
        "com.amazon.amazonvideo.livingroom" -> Color.parseColor("#0F2D4E")
        "com.mediatek.wwtv.tvcenter" -> Color.parseColor("#1D2842")
        else -> Color.parseColor("#1D2238")
    }

    private fun animateAmbientGlowTo(targetColor: Int) {
        if (targetColor == currentGlowColor) return
        val startColor = currentGlowColor
        glowAnimator?.cancel()
        glowAnimator = ValueAnimator.ofArgb(startColor, targetColor).apply {
            duration = 320L
            interpolator = this@MainActivity.interpolator
            addUpdateListener { anim ->
                val color = anim.animatedValue as Int
                currentGlowColor = color
                applyAmbientGlow(color)
            }
            start()
        }
    }

    private fun applyAmbientGlow(topColor: Int) {
        val gd = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(topColor, Color.parseColor("#08090F"), Color.parseColor("#0005060A"))
        )
        ambientGlow.background = gd
    }

    private fun setupTopPills() {
        val pills = listOf(
            Triple(pillAllApps, findViewById<ImageView>(R.id.iconAllApps), findViewById<TextView>(R.id.labelAllApps)),
            Triple(pillInputs, findViewById<ImageView>(R.id.iconInputs), findViewById<TextView>(R.id.labelInputs)),
            Triple(pillWifi, findViewById<ImageView>(R.id.iconWifi), labelWifi),
            Triple(pillSettings, findViewById<ImageView>(R.id.iconSettings), findViewById<TextView>(R.id.labelSettings))
        )

        for ((pill, icon, label) in pills) {
            pill.setOnFocusChangeListener { v, hasFocus ->
                val scale = if (hasFocus) 1.06f else 1.0f
                v.animate().scaleX(scale).scaleY(scale).setDuration(130L).setInterpolator(interpolator).start()
                val fgColor = ContextCompat.getColor(this, if (hasFocus) R.color.text_dark else R.color.text_primary)
                icon.setColorFilter(fgColor)
                label.setTextColor(fgColor)
                if (hasFocus) hideDockHighlight()
            }
            pill.setOnKeyListener { _, keyCode, event ->
                if (event.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
                    confessionCard.requestFocus()
                    true
                } else false
            }
        }

        pillAllApps.setOnClickListener { openAllAppsDrawer() }
        pillInputs.setOnClickListener { showInputsDialog() }
        pillWifi.setOnClickListener { openWifiSettings() }
        pillSettings.setOnClickListener { openTvSettings() }
    }

    private fun setupNowPlayingWidget() {
        val radiusPx = resources.displayMetrics.density * 8f
        ivMusicArt.outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                outline.setRoundRect(0, 0, view.width, view.height, radiusPx)
            }
        }
        ivMusicArt.clipToOutline = true

        val btns = listOf(btnMusicPrev, btnMusicPause, btnMusicNext)
        for (btn in btns) {
            btn.setOnFocusChangeListener { v, hasFocus ->
                val scale = if (hasFocus) 1.12f else 1.0f
                v.animate().scaleX(scale).scaleY(scale).setDuration(130L).setInterpolator(interpolator).start()
                val fg = ContextCompat.getColor(this, if (hasFocus) R.color.text_dark else R.color.text_primary)
                btn.setColorFilter(fg)
                if (hasFocus) hideDockHighlight()
            }
            btn.setOnKeyListener { _, keyCode, event ->
                if (event.action != KeyEvent.ACTION_DOWN) return@setOnKeyListener false
                when (keyCode) {
                    KeyEvent.KEYCODE_DPAD_UP -> {
                        pillAllApps.requestFocus()
                        true
                    }
                    KeyEvent.KEYCODE_DPAD_DOWN -> {
                        focusDockSlot(lastFocusedDockIdx)
                        true
                    }
                    else -> false
                }
            }
        }

        btnMusicPrev.setOnClickListener { activeMusicController?.transportControls?.skipToPrevious() }
        btnMusicPause.setOnClickListener { activeMusicController?.transportControls?.pause() }
        btnMusicNext.setOnClickListener { activeMusicController?.transportControls?.skipToNext() }
    }

    private fun startObservingMediaSessions() {
        val mgr = getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager ?: return
        mediaSessionManager = mgr
        val listenerComponent = ComponentName(this, AuraMediaListenerService::class.java)
        runCatching {
            mgr.addOnActiveSessionsChangedListener(sessionsChangedListener, listenerComponent)
            attachMediaControllers(mgr.getActiveSessions(listenerComponent))
        }.onFailure {
            nowPlayingBar.visibility = View.GONE
        }
    }

    private fun refreshMediaSessionsOnce() {
        val mgr = mediaSessionManager ?: return
        val listenerComponent = ComponentName(this, AuraMediaListenerService::class.java)
        runCatching {
            attachMediaControllers(mgr.getActiveSessions(listenerComponent))
        }
    }

    private fun stopObservingMediaSessions() {
        runCatching { mediaSessionManager?.removeOnActiveSessionsChangedListener(sessionsChangedListener) }
        for ((controller, cb) in trackedControllers) {
            runCatching { controller.unregisterCallback(cb) }
        }
        trackedControllers.clear()
        activeMusicController = null
    }

    private fun attachMediaControllers(controllers: List<MediaController>) {
        for ((controller, cb) in trackedControllers) {
            runCatching { controller.unregisterCallback(cb) }
        }
        trackedControllers.clear()

        for (controller in controllers) {
            if (controller.packageName !in allowedMusicPackages) continue
            val cb = object : MediaController.Callback() {
                override fun onPlaybackStateChanged(state: PlaybackState?) {
                    runOnUiThread { updateNowPlayingUi() }
                }
                override fun onMetadataChanged(metadata: MediaMetadata?) {
                    runOnUiThread { updateNowPlayingUi() }
                }
            }
            runCatching {
                controller.registerCallback(cb)
                trackedControllers.add(controller to cb)
            }
        }
        updateNowPlayingUi()
    }

    private fun updateNowPlayingUi() {
        // Show ONLY when Spotify or YouTube Music is actively playing (or buffering)
        val playing = trackedControllers.map { it.first }.firstOrNull { ctrl ->
            val st = ctrl.playbackState?.state
            st == PlaybackState.STATE_PLAYING || st == PlaybackState.STATE_BUFFERING
        }

        activeMusicController = playing
        if (playing == null) {
            if (nowPlayingBar.visibility == View.VISIBLE) {
                val hadFocus = nowPlayingBar.hasFocus()
                nowPlayingBar.visibility = View.GONE
                if (hadFocus && !isAllAppsOpen && !isConfessionReaderOpen) {
                    focusDockSlot(lastFocusedDockIdx)
                }
            }
            return
        }

        val meta = playing.metadata
        val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)?.takeIf { it.isNotBlank() }
            ?: "Playing Music"
        val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)?.takeIf { it.isNotBlank() }
            ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)?.takeIf { it.isNotBlank() }
            ?: ""
        val appLabel = when (playing.packageName) {
            "com.spotify.tv.android" -> "Spotify"
            "com.google.android.youtube.tvmusic" -> "YouTube Music"
            else -> "Music"
        }

        tvMusicTitle.text = title
        tvMusicSubtitle.text = if (artist.isNotEmpty()) "$artist  ·  $appLabel" else appLabel

        val art = meta?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_ART)
        if (art != null) {
            ivMusicArt.setPadding(0, 0, 0, 0)
            ivMusicArt.setImageBitmap(art)
        } else {
            val pad = (7 * resources.displayMetrics.density).toInt()
            ivMusicArt.setPadding(pad, pad, pad, pad)
            ivMusicArt.setImageResource(R.drawable.ic_music_note)
        }

        if (nowPlayingBar.visibility != View.VISIBLE) {
            nowPlayingBar.alpha = 0f
            nowPlayingBar.visibility = View.VISIBLE
            nowPlayingBar.animate().alpha(1f).setDuration(180L).start()
        }
    }

    private fun setupConfessionCardAndReader() {
        confessionCard.setOnFocusChangeListener { v, hasFocus ->
            val scale = if (hasFocus) 1.03f else 1.0f
            v.animate().scaleX(scale).scaleY(scale).setDuration(140L).setInterpolator(interpolator).start()
            v.elevation = if (hasFocus) 12f else 0f
            if (hasFocus) hideDockHighlight()
        }
        confessionCard.setOnClickListener {
            openConfessionReader(DailyConfessionProvider.getTodayDayIndex())
        }
        confessionCard.setOnKeyListener { _, keyCode, event ->
            if (event.action != KeyEvent.ACTION_DOWN) return@setOnKeyListener false
            when (keyCode) {
                KeyEvent.KEYCODE_DPAD_UP -> {
                    pillAllApps.requestFocus()
                    true
                }
                KeyEvent.KEYCODE_DPAD_DOWN -> {
                    focusDockSlot(lastFocusedDockIdx)
                    true
                }
                else -> false
            }
        }

        val readerBtns = listOf(btnConfessionPrev, btnConfessionToday, btnConfessionNext, btnConfessionClose)
        for ((idx, btn) in readerBtns.withIndex()) {
            btn.setOnFocusChangeListener { v, hasFocus ->
                val scale = if (hasFocus) 1.06f else 1.0f
                v.animate().scaleX(scale).scaleY(scale).setDuration(130L).setInterpolator(interpolator).start()
                btn.setTextColor(ContextCompat.getColor(this, if (hasFocus) R.color.text_dark else R.color.text_primary))
            }
            btn.setOnKeyListener { _, keyCode, event ->
                if (event.action != KeyEvent.ACTION_DOWN) return@setOnKeyListener false
                when (keyCode) {
                    KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN -> true // trap vertical focus inside reader
                    KeyEvent.KEYCODE_DPAD_LEFT -> {
                        if (idx > 0) readerBtns[idx - 1].requestFocus()
                        true
                    }
                    KeyEvent.KEYCODE_DPAD_RIGHT -> {
                        if (idx < readerBtns.size - 1) readerBtns[idx + 1].requestFocus()
                        true
                    }
                    else -> false
                }
            }
        }

        btnConfessionPrev.setOnClickListener {
            readerDayIndex = if (readerDayIndex <= 1) 365 else readerDayIndex - 1
            renderReaderDay(readerDayIndex)
        }
        btnConfessionToday.setOnClickListener {
            readerDayIndex = DailyConfessionProvider.getTodayDayIndex()
            renderReaderDay(readerDayIndex)
        }
        btnConfessionNext.setOnClickListener {
            readerDayIndex = if (readerDayIndex >= 365) 1 else readerDayIndex + 1
            renderReaderDay(readerDayIndex)
        }
        btnConfessionClose.setOnClickListener { closeConfessionReader() }
    }

    private fun loadConfessionAsync() {
        ioExecutor.execute {
            val today = DailyConfessionProvider.getTodayConfession(this)
            val cachedVerse = DailyConfessionProvider.getCachedScripture(this)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                if (today != null) renderHomeConfession(today)
                if (cachedVerse != null) renderOurMannaScripture(cachedVerse)
            }
            if (!DailyConfessionProvider.isScriptureFreshToday(this)) {
                val freshVerse = DailyConfessionProvider.fetchOurMannaScripture(this)
                if (freshVerse != null) {
                    runOnUiThread {
                        if (!isFinishing && !isDestroyed) renderOurMannaScripture(freshVerse)
                    }
                }
            }
        }
    }

    private fun renderHomeConfession(entry: ConfessionEntry) {
        tvConfessionCategory.text = "DAILY CONFESSION  ·  ${entry.category.uppercase(Locale.getDefault())}"
        tvConfessionTitle.text = entry.title
        tvDailyConfession.text = entry.declaration
        tvConfessionRefs.text = entry.scriptures.joinToString("  ·  ")
    }

    private fun renderOurMannaScripture(verse: DailyScripture) {
        ourMannaBox.visibility = View.VISIBLE
        val verSuffix = if (verse.version.isNotBlank()) " (${verse.version})" else ""
        tvOurMannaHeader.text = "DAILY SCRIPTURE  ·  ${verse.reference}$verSuffix"
        tvOurMannaText.text = "\"${verse.text}\""
    }

    private fun openConfessionReader(dayIndex: Int) {
        readerDayIndex = dayIndex
        renderReaderDay(dayIndex)
        isConfessionReaderOpen = true
        // Strictly block background homeContent from ever receiving D-pad focus
        homeContent.descendantFocusability = ViewGroup.FOCUS_BLOCK_DESCENDANTS
        homeContent.visibility = View.INVISIBLE
        confessionOverlay.descendantFocusability = ViewGroup.FOCUS_AFTER_DESCENDANTS
        confessionOverlay.alpha = 0f
        confessionOverlay.visibility = View.VISIBLE
        confessionOverlay.animate().alpha(1f).setDuration(160L).setInterpolator(interpolator).start()
        btnConfessionPrev.post { btnConfessionPrev.requestFocus() }
    }

    private fun renderReaderDay(dayIndex: Int) {
        val entry = DailyConfessionProvider.getByDayIndex(this, dayIndex) ?: return
        val isToday = dayIndex == DailyConfessionProvider.getTodayDayIndex()
        tvReaderCategory.text = entry.category.uppercase(Locale.getDefault())
        tvReaderDay.text = if (isToday) "Day ${entry.dayIndex} of 365  ·  Today" else "Day ${entry.dayIndex} of 365"
        tvReaderTitle.text = entry.title
        tvReaderDeclaration.text = entry.declaration
        tvReaderScriptures.text = "Scriptures:  " + entry.scriptures.joinToString("  ·  ")
    }

    private fun closeConfessionReader() {
        if (!isConfessionReaderOpen) return
        isConfessionReaderOpen = false
        confessionOverlay.animate()
            .alpha(0f)
            .setDuration(140L)
            .withEndAction {
                confessionOverlay.visibility = View.GONE
                homeContent.visibility = View.VISIBLE
                homeContent.descendantFocusability = ViewGroup.FOCUS_AFTER_DESCENDANTS
                confessionCard.requestFocus()
            }
            .start()
    }

    private fun openAllAppsDrawer() {
        if (isAllAppsOpen) return
        isAllAppsOpen = true
        // Strictly block background homeContent from ever receiving D-pad focus
        homeContent.descendantFocusability = ViewGroup.FOCUS_BLOCK_DESCENDANTS
        homeContent.visibility = View.INVISIBLE
        allAppsOverlay.descendantFocusability = ViewGroup.FOCUS_AFTER_DESCENDANTS
        allAppsOverlay.alpha = 0f
        allAppsOverlay.visibility = View.VISIBLE
        allAppsOverlay.animate().alpha(1f).setDuration(160L).setInterpolator(interpolator).start()
        rvApps.scrollToPosition(0)
        rvApps.post {
            rvApps.findViewHolderForAdapterPosition(0)?.itemView?.requestFocus()
                ?: rvApps.getChildAt(0)?.requestFocus()
        }
    }

    private fun closeAllAppsDrawer() {
        if (!isAllAppsOpen) return
        isAllAppsOpen = false
        allAppsOverlay.animate()
            .alpha(0f)
            .setDuration(140L)
            .withEndAction {
                allAppsOverlay.visibility = View.GONE
                homeContent.visibility = View.VISIBLE
                homeContent.descendantFocusability = ViewGroup.FOCUS_AFTER_DESCENDANTS
                focusDockSlot(lastFocusedDockIdx)
            }
            .start()
    }

    private fun loadWeatherAsync() {
        WeatherHelper.getCached(this)?.let { renderWeather(it) }
        if (WeatherHelper.isCacheFresh(this)) return
        ioExecutor.execute {
            val fresh = WeatherHelper.fetchAndCache(this)
            if (fresh != null) {
                runOnUiThread {
                    if (!isFinishing && !isDestroyed) renderWeather(fresh)
                }
            }
        }
    }

    private fun renderWeather(summary: WeatherSummary) {
        weatherBlock.visibility = View.VISIBLE
        tvWeatherPrimary.text = summary.displayText
        tvWeatherDetail.text = summary.detailText
        tvWeatherDetail.visibility = if (summary.detailText.isBlank()) View.GONE else View.VISIBLE
    }

    private fun setupAppGrid() {
        val spanCount = 5
        rvApps.layoutManager = GridLayoutManager(this, spanCount)
        rvApps.itemAnimator = null
        rvApps.setHasFixedSize(false)

        gridAdapter = AppGridAdapter(
            repo = repo,
            spanCount = spanCount,
            onAppClick = { launchApp(it) },
            onAppLongClick = { showPinToDockDialog(it) },
            onMoveUpFromTopRow = { true },
            onMoveDownFromBottomRow = { true }
        )
        rvApps.adapter = gridAdapter
    }

    private fun reloadAppsAsync() {
        ioExecutor.execute {
            val loaded = repo.loadInstalledApps()
            for (app in loaded) {
                if (repo.getBanner(app) == null) {
                    repo.getIcon(app)
                }
            }
            val dock = repo.getDockApps(loaded)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                allApps = loaded
                dockApps = dock
                gridAdapter.submitList(loaded)
                renderDock(dock)
                if (!initialFocusApplied) {
                    initialFocusApplied = true
                    dockItemsRow.post { focusDockSlot(lastFocusedDockIdx) }
                }
            }
        }
    }

    private fun renderDock(apps: List<AppEntry>) {
        dockItemsRow.removeAllViews()
        dockViews.clear()

        val dp = resources.displayMetrics.density
        val tileH = (86 * dp).toInt()
        val marginH = (8 * dp).toInt()
        val radiusPx = 16f * dp

        apps.forEachIndexed { index, entry ->
            val container = FrameLayout(this).apply {
                id = View.generateViewId()
                isFocusable = true
                isClickable = true
                layoutParams = LinearLayout.LayoutParams(0, tileH, 1f).apply {
                    marginStart = marginH
                    marginEnd = marginH
                }
                setBackgroundResource(R.drawable.bg_app_tile)
                val pad = (2 * dp).toInt()
                setPadding(pad, pad, pad, pad)
            }

            val banner = repo.getBanner(entry)
            if (banner != null) {
                val iv = ImageView(this).apply {
                    layoutParams = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT
                    )
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    setImageDrawable(banner)
                    outlineProvider = object : ViewOutlineProvider() {
                        override fun getOutline(view: View, outline: Outline) {
                            outline.setRoundRect(0, 0, view.width, view.height, radiusPx)
                        }
                    }
                    clipToOutline = true
                }
                container.addView(iv)
            } else {
                val iv = ImageView(this).apply {
                    val iconSize = (42 * dp).toInt()
                    layoutParams = FrameLayout.LayoutParams(iconSize, iconSize, Gravity.CENTER)
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    setImageDrawable(repo.getIcon(entry))
                }
                container.addView(iv)
            }

            container.setOnClickListener {
                lastFocusedDockIdx = index
                repo.saveLastFocusedDockIndex(index)
                launchApp(entry)
            }

            container.setOnFocusChangeListener { v, hasFocus ->
                val scale = if (hasFocus) 1.09f else 1.0f
                v.animate().scaleX(scale).scaleY(scale).setDuration(150L).setInterpolator(interpolator).start()
                v.elevation = if (hasFocus) 16f else 0f
                if (hasFocus) {
                    lastFocusedDockIdx = index
                    repo.saveLastFocusedDockIndex(index)
                    animateDockHighlightTo(v)
                    tvHeroTitle.text = entry.label
                    animateAmbientGlowTo(accentColorForPackage(entry.packageName))
                } else {
                    dockItemsRow.post {
                        if (dockViews.none { it.hasFocus() }) {
                            hideDockHighlight()
                        }
                    }
                }
            }

            container.setOnKeyListener { _, keyCode, event ->
                if (event.action != KeyEvent.ACTION_DOWN) return@setOnKeyListener false
                when (keyCode) {
                    KeyEvent.KEYCODE_DPAD_UP -> {
                        if (index >= 2) {
                            confessionCard.requestFocus()
                        } else if (nowPlayingBar.visibility == View.VISIBLE) {
                            btnMusicPause.requestFocus()
                        } else {
                            pillAllApps.requestFocus()
                        }
                        true
                    }
                    KeyEvent.KEYCODE_DPAD_DOWN -> {
                        openAllAppsDrawer()
                        true
                    }
                    KeyEvent.KEYCODE_DPAD_LEFT -> {
                        if (index > 0) {
                            dockViews[index - 1].requestFocus()
                            true
                        } else true
                    }
                    KeyEvent.KEYCODE_DPAD_RIGHT -> {
                        if (index < dockViews.size - 1) {
                            dockViews[index + 1].requestFocus()
                            true
                        } else true
                    }
                    else -> false
                }
            }

            dockItemsRow.addView(container)
            dockViews.add(container)
        }
    }

    private fun animateDockHighlightTo(targetView: View) {
        if (targetView.width == 0 || targetView.height == 0) {
            targetView.post { animateDockHighlightTo(targetView) }
            return
        }
        val dp = resources.displayMetrics.density
        val extra = (10 * dp).toInt()
        val lp = dockHighlight.layoutParams
        lp.width = targetView.width + extra
        lp.height = targetView.height + extra
        dockHighlight.layoutParams = lp

        val targetX = targetView.left - (extra / 2f)
        val targetY = targetView.top - (extra / 2f)

        if (dockHighlight.alpha < 0.1f) {
            dockHighlight.translationX = targetX
            dockHighlight.translationY = targetY
            dockHighlight.animate().alpha(1f).setDuration(150L).start()
        } else {
            dockHighlight.animate()
                .translationX(targetX)
                .translationY(targetY)
                .alpha(1f)
                .setDuration(170L)
                .setInterpolator(interpolator)
                .start()
        }
    }

    private fun hideDockHighlight() {
        dockHighlight.animate().alpha(0f).setDuration(130L).start()
    }

    private fun focusDockSlot(index: Int) {
        if (dockViews.isEmpty()) return
        val safeIdx = index.coerceIn(0, dockViews.size - 1)
        dockViews[safeIdx].requestFocus()
    }

    private fun launchApp(entry: AppEntry) {
        val intent = repo.getLaunchIntent(entry)
        if (intent != null) {
            runCatching { startActivity(intent) }.onFailure {
                Toast.makeText(this, "Unable to open ${entry.label}", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Unable to open ${entry.label}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateGreetingAndDate() {
        val cal = Calendar.getInstance()
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        tvGreeting.text = when (hour) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..21 -> "Good evening"
            else -> "Good night"
        }
        val fmt = SimpleDateFormat("EEE, d MMM", Locale.getDefault())
        tvDate.text = fmt.format(cal.time)
    }

    @Suppress("DEPRECATION")
    private fun updateWifiStatus() {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val activeNet = cm?.activeNetwork
        val caps = if (activeNet != null) cm.getNetworkCapabilities(activeNet) else null
        val isWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val isEthernet = caps?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true

        if (isEthernet) {
            labelWifi.text = "Ethernet"
            return
        }
        if (!isWifi) {
            labelWifi.text = "Offline"
            return
        }

        val wm = applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        val rawSsid = runCatching { wm?.connectionInfo?.ssid }.getOrNull()
        val cleanSsid = rawSsid?.trim()?.removePrefix("\"")?.removeSuffix("\"")?.trim()
        labelWifi.text = if (!cleanSsid.isNullOrEmpty() && cleanSsid != "<unknown ssid>") {
            cleanSsid
        } else {
            getString(R.string.wifi)
        }
    }

    private fun openTvSettings() {
        val explicit = Intent().apply {
            setClassName("com.android.tv.settings", "com.android.tv.settings.MainSettings")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        runCatching { startActivity(explicit) }.onFailure {
            val fallback = Intent(Settings.ACTION_SETTINGS).apply {
                setPackage("com.android.tv.settings")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            runCatching { startActivity(fallback) }.onFailure {
                runCatching {
                    startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            }
        }
    }

    private fun openWifiSettings() {
        // Open main TV Settings cleanly so Back navigates properly within Settings
        val intent = Intent(Settings.ACTION_WIFI_SETTINGS).apply {
            setPackage("com.android.tv.settings")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { startActivity(intent) }.onFailure { openTvSettings() }
    }

    private fun openLiveTv() {
        val intent = Intent(Intent.ACTION_VIEW, android.media.tv.TvContract.Channels.CONTENT_URI).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { startActivity(intent) }.onFailure {
            val fallback = packageManager.getLeanbackLaunchIntentForPackage("com.mediatek.wwtv.tvcenter")
                ?: packageManager.getLaunchIntentForPackage("com.mediatek.wwtv.tvcenter")
            if (fallback != null) {
                runCatching { startActivity(fallback) }
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        when (keyCode) {
            KeyEvent.KEYCODE_SETTINGS, KeyEvent.KEYCODE_NOTIFICATION -> {
                if (!isAllAppsOpen) {
                    openTvSettings()
                    return true
                }
            }
            KeyEvent.KEYCODE_GUIDE, KeyEvent.KEYCODE_TV -> {
                openLiveTv()
                return true
            }
            KeyEvent.KEYCODE_TV_INPUT -> {
                showInputsDialog()
                return true
            }
            KeyEvent.KEYCODE_ALL_APPS, KeyEvent.KEYCODE_APP_SWITCH,  KeyEvent.KEYCODE_MENU -> {
                openAllAppsDrawer()
                return true
            }
            KeyEvent.KEYCODE_SEARCH, KeyEvent.KEYCODE_ASSIST, KeyEvent.KEYCODE_VOICE_ASSIST -> {
                runCatching {
                    startActivity(Intent(Intent.ACTION_ASSIST).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }.onFailure {
                    runCatching {
                        startActivity(Intent(Intent.ACTION_SEARCH).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }
                }
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun showInputsDialog() {
        val inputs = TvInputHelper.getAvailableInputs(this)
        val dialog = Dialog(this, R.style.Theme_AuraDialog)
        dialog.setContentView(R.layout.dialog_picker)

        dialog.findViewById<TextView>(R.id.tvDialogTitle).text = getString(R.string.select_input)
        val container = dialog.findViewById<LinearLayout>(R.id.dialogItemsContainer)
        val dp = resources.displayMetrics.density
        val fontMedium = ResourcesCompat.getFont(this, R.font.outfit_medium)
        val fontRegular = ResourcesCompat.getFont(this, R.font.outfit_regular)

        if (inputs.isEmpty()) {
            val emptyTv = TextView(this).apply {
                text = getString(R.string.no_inputs)
                setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
                typeface = fontRegular
                textSize = 14f
            }
            container.addView(emptyTv)
        } else {
            inputs.forEachIndexed { idx, option ->
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    isFocusable = true
                    isClickable = true
                    setBackgroundResource(R.drawable.bg_dialog_item)
                    val padH = (16 * dp).toInt()
                    val padV = (12 * dp).toInt()
                    setPadding(padH, padV, padH, padV)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        topMargin = if (idx == 0) 0 else (8 * dp).toInt()
                    }
                }

                val tvName = TextView(this).apply {
                    text = option.label
                    typeface = fontMedium
                    textSize = 15f
                    setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                }

                val tvState = TextView(this).apply {
                    text = option.subtitle
                    typeface = fontRegular
                    textSize = 12f
                    setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
                }

                row.addView(tvName)
                row.addView(tvState)

                row.setOnFocusChangeListener { _, hasFocus ->
                    tvName.setTextColor(
                        ContextCompat.getColor(this, if (hasFocus) R.color.text_dark else R.color.text_primary)
                    )
                    tvState.setTextColor(
                        if (hasFocus) Color.parseColor("#880D0D12")
                        else ContextCompat.getColor(this, R.color.text_secondary)
                    )
                }

                row.setOnClickListener {
                    dialog.dismiss()
                    if (!TvInputHelper.switchToInput(this, option)) {
                        Toast.makeText(this, "Could not switch to ${option.label}", Toast.LENGTH_SHORT).show()
                    }
                }

                container.addView(row)
                if (idx == 0) row.requestFocus()
            }
        }

        dialog.show()
    }

    private fun showPinToDockDialog(app: AppEntry) {
        val dialog = Dialog(this, R.style.Theme_AuraDialog)
        dialog.setContentView(R.layout.dialog_picker)

        dialog.findViewById<TextView>(R.id.tvDialogTitle).text = getString(R.string.pin_to_dock_title)
        val sub = dialog.findViewById<TextView>(R.id.tvDialogSubtitle)
        sub.visibility = View.VISIBLE
        sub.text = "Place ${app.label} in which Top Shelf slot?"

        val container = dialog.findViewById<LinearLayout>(R.id.dialogItemsContainer)
        val dp = resources.displayMetrics.density
        val fontMedium = ResourcesCompat.getFont(this, R.font.outfit_medium)

        for (slot in 0 until AppRepository.DOCK_SIZE) {
            val currentName = dockApps.getOrNull(slot)?.label ?: "Empty"
            val row = TextView(this).apply {
                text = "Slot ${slot + 1}  ·  $currentName"
                typeface = fontMedium
                textSize = 14f
                isFocusable = true
                isClickable = true
                setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                setBackgroundResource(R.drawable.bg_dialog_item)
                val padH = (16 * dp).toInt()
                val padV = (12 * dp).toInt()
                setPadding(padH, padV, padH, padV)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = if (slot == 0) 0 else (8 * dp).toInt()
                }
                setOnFocusChangeListener { _, hasFocus ->
                    setTextColor(
                        ContextCompat.getColor(context, if (hasFocus) R.color.text_dark else R.color.text_primary)
                    )
                }
                setOnClickListener {
                    repo.setDockSlot(slot, app.packageName, dockApps)
                    dockApps = repo.getDockApps(allApps)
                    renderDock(dockApps)
                    dialog.dismiss()
                    Toast.makeText(context, "${app.label} pinned to Slot ${slot + 1}", Toast.LENGTH_SHORT).show()
                }
            }
            container.addView(row)
            if (slot == 0) row.requestFocus()
        }

        dialog.show()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (isConfessionReaderOpen) {
            closeConfessionReader()
            return
        }
        if (isAllAppsOpen) {
            closeAllAppsDrawer()
            return
        }
        if (dockViews.none { it.hasFocus() }) {
            focusDockSlot(lastFocusedDockIdx)
        }
    }
}
