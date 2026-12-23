package com.infinix.auralauncher

import android.service.notification.NotificationListenerService

/**
 * Minimal NotificationListenerService required by Android's MediaSessionManager
 * to observe active playback sessions (Spotify, YouTube Music) and send transport
 * controls (Previous / Pause / Next) with zero polling.
 */
class AuraMediaListenerService : NotificationListenerService()
