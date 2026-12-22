package com.infinix.auralauncher

import android.os.Handler
import android.os.Looper
import android.service.dreams.DreamService
import android.view.View
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

/**
 * Ultra-lightweight OLED-black minimalist screensaver (<5 MB RAM, 0 network, 0 video).
 * Gently shifts the clock every 60s to prevent static burn-in.
 */
class AuraDreamService : DreamService() {

    private val handler = Handler(Looper.getMainLooper())
    private var clockContainer: View? = null
    private var dateView: TextView? = null
    private val dateFmt = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault())

    private val driftRunnable = object : Runnable {
        override fun run() {
            updateDateAndDrift()
            handler.postDelayed(this, 60_000L)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = false
        isFullscreen = true
        isScreenBright = false
        setContentView(R.layout.dream_clock)
        clockContainer = findViewById(R.id.dreamClockContainer)
        dateView = findViewById(R.id.dreamDate)
        updateDateAndDrift()
    }

    override fun onDreamingStarted() {
        super.onDreamingStarted()
        handler.postDelayed(driftRunnable, 60_000L)
    }

    override fun onDreamingStopped() {
        super.onDreamingStopped()
        handler.removeCallbacks(driftRunnable)
    }

    private fun updateDateAndDrift() {
        dateView?.text = dateFmt.format(Date())
        val container = clockContainer ?: return
        val maxShiftX = 120f
        val maxShiftY = 60f
        val tx = (Random.nextFloat() * 2f - 1f) * maxShiftX
        val ty = (Random.nextFloat() * 2f - 1f) * maxShiftY
        container.animate()
            .translationX(tx)
            .translationY(ty)
            .setDuration(1200L)
            .start()
    }
}
