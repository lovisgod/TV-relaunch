package com.infinix.auralauncher

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.media.tv.TvContract
import android.provider.Settings
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

/**
 * Ultra-lightweight key-only AccessibilityService (no window inspection, zero polling).
 * Restores physical TCL/Google TV remote buttons whose OS GlobalKey targets live in
 * the disabled stock launcherx package:
 *  - KEYCODE_NOTIFICATION (TCL physical Settings / Gear button) -> TV Settings
 *  - KEYCODE_GUIDE (TCL physical Channels / Guide button)       -> Live TV
 */
class AuraRemoteKeyService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Intentionally unused — key events only.
    }

    override fun onInterrupt() {
        // No-op.
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.action != KeyEvent.ACTION_DOWN) {
            return event.keyCode == KeyEvent.KEYCODE_NOTIFICATION ||
                event.keyCode == KeyEvent.KEYCODE_GUIDE
        }

        return when (event.keyCode) {
            KeyEvent.KEYCODE_NOTIFICATION -> {
                openTvSettings()
                true
            }
            KeyEvent.KEYCODE_GUIDE -> {
                openLiveTv()
                true
            }
            else -> false
        }
    }

    private fun openTvSettings() {
        val explicit = Intent().apply {
            setClassName("com.android.tv.settings", "com.android.tv.settings.MainSettings")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        runCatching { startActivity(explicit) }.onFailure {
            runCatching {
                startActivity(
                    Intent(Settings.ACTION_SETTINGS).apply {
                        setPackage("com.android.tv.settings")
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    }
                )
            }
        }
    }

    private fun openLiveTv() {
        val tvCenter = packageManager.getLeanbackLaunchIntentForPackage("com.mediatek.wwtv.tvcenter")
            ?: packageManager.getLaunchIntentForPackage("com.mediatek.wwtv.tvcenter")
        if (tvCenter != null) {
            tvCenter.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching {
                startActivity(tvCenter)
                return
            }
        }
        runCatching {
            startActivity(
                Intent(Intent.ACTION_VIEW, TvContract.Channels.CONTENT_URI).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
        }
    }
}
