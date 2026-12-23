# Package Inventory — TCL Google TV (`G13` / Android 14)

**Baseline**: 155 packages (143 system, 12 third-party, 2 pre-existing disabled: `com.tpa.ci`, `com.google.android.videos`).

## Essential System, TCL Hardware & Preserved Services (Kept Enabled)
- **Android 14 Core**: Framework, SystemUI, TV Settings, Play Services (`com.google.android.gms`), Play Store (`com.android.vending`), WebView, Gboard, Bluetooth, Wi-Fi, APEX modules.
- **TV Hardware & Dolby**: `com.mediatek.tvinput` (HDMI 1/2, Composite, Analog/Cable/Digital Tuners), `com.mediatek.tv.service`, `com.mediatek.wwtv.tvcenter`, `com.mediatek.wwtv.setupwizard`, `com.mediatek.wwtv.mediaplayer`, `com.dolby.android.audio.service` (Dolby Audio), `com.netflix.tokenmanager` (Netflix DRM), `com.tcl.suspension` (Quick Panel / source order), `com.tcl.keyhelp` (remote key helper), `com.tcl.ttvs`, `com.tcl.partnercustomizer` (`TKeyActivity`), `com.tcl.factory.view`, `mediatek.factorymenu.ui`.
- **Google TV Preserved Features**: **`com.google.android.apps.tv.dreamx`** (Idle Picture Slideshow / Ambient Mode — **100% preserved**), `com.google.android.katniss` (Google Assistant), `com.google.android.apps.mediashell` (Chromecast built-in), `com.google.android.tts`, `com.google.android.tv.remote.service`, `com.google.android.tv.googletvremotepairer`, `com.google.android.tv.inputplayer`.
- **Retained Streaming & User Apps**: `com.netflix.ninja`, `com.google.android.youtube.tv`, `com.spotify.tv.android`, `com.amazon.amazonvideo.livingroom`, `com.google.android.youtube.tvmusic`, `com.cricfytv.sports`, `com.internet.tvbrowser`, `com.player.bear`, `com.blaze.sportzfy`, `com.yablio.sendfilestotv`.

## System Packages Disabled by Project (Reversible via `scripts/restore.sh`)
- `fusion.android.tv.demo` — Retail showroom display demo
- `com.mediatek.MtkDemo` — MediaTek demo app
- `com.tcl.logkit` — TCL background diagnostic log collector
- `com.tcl.messagebox` — TCL promotional push message box
- `com.tcl.browser` — TCL preinstalled browser
- `com.google.android.feedback` — Google Feedback bug reporter
- `com.google.android.play.games` — Google Play Games
- `com.google.android.apps.tv.launcherx` — Stock Google TV launcher (disabled during Phase 7 takeover)
- `com.google.android.tungsten.setupwraith` — Intercepted HOME with `priority=1` when `launcherx` was disabled (disabled during Phase 7 takeover)

## Third-Party Apps Uninstalled (User Approved)
- `com.community.mbox.tv` (416.6 MB), `com.iqiyi.i18n.tv` (241.1 MB), `com.dramarush.shortin` (142.4 MB), `com.adguard.android` (128.0 MB — replaced by zero-overhead Private DNS), `com.tcl.waterfall.overseas` (70.7 MB — TCL Channel), `com.booking.okrtravel` (67.9 MB — CinePlus).

## Leftover Files Cleaned (`/sdcard/Download` — 343 MB)
11 unused `.apk` / `.apkm` installer files removed.

## Custom Launcher Added
- `com.infinix.auralauncher` — **Aura Home v4** (806 KB release APK).
