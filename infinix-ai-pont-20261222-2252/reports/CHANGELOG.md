# Changelog — Infinix AI PONT (`ikebukuro`) Transformation

## 2026-12-22

### Phase 1 — Initial Device Inspection & Baseline Capture
- Verified wireless ADB connection to `<TV_IP>:5555` (`Infinix AI PONT`, `DVB91IX`, Changhong, MediaTek `m5621`, Android 11 / SDK 30, build `RTO2.250804.001`).
- Located and verified existing configuration/package inventory backup at `local pre-project backup (stored outside this repo)` (untouched).
- Created timestamped workspace `infinix-ai-pont-20261222-2252/` with `backups/`, `screenshots/`, `logs/`, `reports/`, `launcher/`, and `scripts/`.
- Recorded baseline hardware metrics: 929,000 kB (~907 MB) usable RAM, quad-core ARMv7 Cortex-A53 (`m5621`), 1280×720 @ 213 dpi (`tvdpi`), 4.2 GB `/data` with 884 MB free (80% used), 132 packages (118 system, 14 third-party, 2 pre-existing disabled).
- Captured and verified 4 baseline screenshots (`01_initial_screen.png` – `04_initial_storage.png`), handling MediaTek's 65-byte leading `screencap` debug output.

### Phase 2 & 3 — Package Classification & User Approval
- Classified all 132 packages into Categories A–J using `dumpsys package`, `dumpsys diskstats`, and `dumpsys tv_input`.
- Confirmed `com.mediatek.tvinput`, `com.mediatek.tv.service`, and `com.mediatek.autopair` are bound to `TvInputManagerService` (preserved).
- Confirmed `com.homwee.store` is retail store-demo mode (`STARTSTOREMODE`), `tv.anoki.acr.controller` is persistent Anoki ACR telemetry, and router DNS does not filter ad domains.
- Obtained explicit user approval for debloating, third-party app removals, Private DNS, and custom launcher + lightweight screensaver.

### Phase 4 — Safe Debloating & Optimisation
- Created `scripts/restore.sh` to log and reverse every project change.
- **Batch 1**: Disabled `tv.anoki.acr.controller` (Anoki ACR telemetry). Verified via `pm list packages -d`, screenshot `05_after_batch1_acr.png`, and `logcat`.
- **Batch 2a**: Disabled `com.homwee.aipont`, `com.homwee.store`, `com.homwee.help`, `android.autoinstalls.config.homwee`. Verified (`06_after_batch2a_oem_promo.png`).
- **Batch 2b**: Cleared data and disabled `com.homwee.mmp.screenshare` (duplicate CHAirPlay), plus disabled `com.homwee.chtvmanager` and `com.homwee.chinstallapk`. Kept `com.homwee.multiscreenshare` and Chromecast built-in (`com.google.android.apps.mediashell`). Verified (`07_after_batch2b_oem_utils.png`).
- **Batch 3**: Disabled `com.google.android.tvrecommendations`, `com.google.android.feedback`, `com.google.android.play.games`. Verified "Featured by Google Play" ad row removed (`08_after_batch3_google_bloat.png`).
- **Batch 4**: Uninstalled 7 user-approved third-party apps (`com.adguard.android`, `com.player.bear`, `com.boostvision.player.iptv`, `app.aksports.live`, `com.dstvmobile.android`, `com.zdf.android.mediathek`, `com.dazn`). Free `/data` storage increased from **884 MB (80% used)** to **1.5 GB (64% used)**. Verified (`09_after_batch4_uninstalls.png`).
- **Batch 5**: Enabled Android Private DNS (`private_dns_mode=hostname`, `private_dns_specifier=dns.adguard-dns.com`). Verified `google.com` resolves normally and `pagead2.googlesyndication.com` resolves to `127.0.0.1`.

### Phase 5 — Custom Native Apple TV-Inspired Launcher & Screensaver
- Built native Kotlin Android TV launcher **Aura Home** (`com.infinix.auralauncher`) with bundled Outfit font (SIL OFL), OLED-black ambient background, greeting/clock/date, translucent top-right pills (Inputs via `TvInputManager`, Wi-Fi SSID, Settings), 5-column app grid, animated-highlight bottom glass dock (4 customizable slots defaulting to Netflix, YouTube, Spotify, Prime Video), and bundled `AuraDreamService` minimalist OLED-black clock screensaver.

### Phase 6 & Redesign (v2) — Apple TV 4K Top Shelf UI & Verification
- Built and verified initial 799 KB release APK; tested Netflix, YouTube, Spotify, Inputs picker (`HDMI 1`, `HDMI 2`, `AV`, `Live TV`), D-pad navigation, and last-focused dock memory.
- Redesigned Aura Home (v2) per user feedback to an authentic Apple TV 4K Top Shelf layout: dynamic app-colored ambient top glow, thin Outfit clock & date, frosted top-right pills, 5-app frosted-glass Top Shelf dock (Netflix, YouTube, Spotify, Prime Video, Live TV), and clean peeking All Apps grid below (`15_v2_appletv_hero_netflix.png`, `16_v2_appletv_hero_spotify.png`, `17_v2_appletv_all_apps.png`).

### Phase 7 & 8 — Screensaver Switch, Launcher Takeover, Reboot Verification & Documentation
- Activated `AuraDreamService` as screensaver; cleared data and disabled Google Ambient Mode (`com.google.android.backdrop`).
- Disabled `com.google.android.tvlauncher` and `com.google.android.leanbacklauncher.partnercustomizer` (required on Android TV 11 due to `priority=2` stock manifest), confirmed `com.infinix.auralauncher/.MainActivity` resolves as default HOME.
- Rebooted TV, reconnected via ADB, verified `KEYCODE_HOME` opens Aura Home (`18_after_reboot_final_home.png`), verified Private DNS persistence, TV inputs, and updated all scripts and reports (`README.md`, `OPERATIONS_REPORT.md`, `RESTORE_GUIDE.md`, `BUILD_AND_INSTALL.md`, `PACKAGE_INVENTORY.md`, `CHANGELOG.md`).
