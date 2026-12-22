# Operations Report — Infinix AI PONT (`ikebukuro`) Transformation

**Date**: 2026-12-22  
**Workspace**: `infinix-ai-pont-20261222-2252/`  
**Original Backup (Untouched)**: `local pre-project backup (stored outside this repo)` (configuration/package inventory backup; not a full firmware backup)

---

## 1. Initial Device Condition & Baseline Measurements
- **Model / Manufacturer**: Infinix `AI PONT` (`DVB91IX`) / Changhong
- **Platform / Kernel**: MediaTek `m5621`, quad-core ARM Cortex-A53 (`armeabi-v7a`), Linux `4.9.243+ armv7l`
- **OS / Build**: Android 11 (SDK 30), Build `RTO2.250804.001`, Security Patch `2025-06-01`
- **Display**: 1280×720 (`tvdpi`, 213 dpi) — unchanged
- **RAM**: 929,000 kB (~907 MB) total; 282,684 kB free (`dumpsys meminfo`); 710,945 kB used; 80,516 kB ZRAM physical (244,972 kB swap)
- **Internal Storage (`/data`)**: 4.2 GB total, 3.3 GB used, **884 MB available (80% used)**
- **Packages**: 132 total (118 system, 14 third-party, 130 enabled, 2 pre-existing disabled: `com.google.android.marvin.talkback`, `com.cltv.fast`)
- **Active Launcher**: `com.google.android.tvlauncher/.MainActivity` (`priority=2`)
- **DNS**: Router-assigned (`192.168.1.1`), Private DNS off (`pagead2.googlesyndication.com` resolved to `142.251.154.155`)

---

## 2. Packages Investigated & Left Enabled
Every package below was inspected via `dumpsys package` and `dumpsys tv_input` and deliberately kept enabled:
- **`com.mediatek.tvinput`**, **`com.mediatek.tv.service`**, **`com.mediatek.autopair`**: Bound directly to `TvInputManagerService` (HDMI 1/2, AV, Tuner, remote service agent, Bluetooth remote auto-pairing).
- **`com.mediatek.wwtv.tvcenter`**, **`com.mediatek.wwtv.setupwizard`**, **`com.mediatek.network`**, **`com.mediatek.testpq`**, **`com.homwee.overlay.tvservice`**, and MediaTek RRO overlays: Essential TV hardware, Live TV, PQ, and remote key handling.
- **`com.homwee.dmt.upgrade`**: Local/OTA firmware update service (preserved per Safety Rule 7).
- **`com.homwee.synckey`** & **`com.homwee.factory`**: System-UID OEM key sync and calibration/factory services (`WhiteBalanceAjustService`, `KeyService`); never launched, kept enabled for hardware safety.
- **`com.google.android.katniss`** (Google Assistant), **`com.google.android.apps.mediashell`** (Chromecast built-in), **`com.google.android.tts`** (kept for Assistant spoken responses), **`com.homwee.multiscreenshare`** (kept alongside Chromecast for cross-platform casting), **`com.amazon.amazonvideo.livingroom`** (Prime Video), **`com.google.android.apps.nbu.smartconnect.tv`**: Retained per user preference.
- **`com.netflix.ninja`**, **`com.google.android.youtube.tv`**, **`com.spotify.tv.android`**: Mandatory streaming apps — kept and verified.
- **`com.cricfytv.sports`**, **`com.booking.okrtravel`**, **`com.internet.tvbrowser`**, **`com.yablio.sendfilestotv`**, **`com.hitv.explore`**: Retained untouched per user instruction.
- **`com.google.android.tungsten.setupwraith`**: Contains `SystemUpdateService` & `RecoveryActivity`; kept enabled.

---

## 3. Packages Disabled or Uninstalled (Approved & Verified)

### A. System Packages Disabled (`pm disable-user --user 0`, reversible via `scripts/restore.sh`)
1. `tv.anoki.acr.controller` — Anoki ACR telemetry & FAST ad controller (Batch 1). *(Note: marked `PERSISTENT` in `/system/priv-app`; disabled-user prevents user-0 component execution, though Android's persistent process flag may still spawn an idle process on boot).*
2. `com.homwee.aipont` — AI PONT promotional brand hub & channel publisher (Batch 2a).
3. `com.homwee.store` — Changhong retail showroom demo (`STARTSTOREMODE`) service (Batch 2a).
4. `com.homwee.help` — Built-in Help manual (Batch 2a).
5. `android.autoinstalls.config.homwee` — Play Auto Installs OEM preload stub (Batch 2a).
6. `com.homwee.chtvmanager` — Changhong TV Manager cleaner/optimizer (Batch 2b).
7. `com.homwee.chinstallapk` — Companion APK installer for `CHTvManager` (Batch 2b).
8. `com.homwee.mmp.screenshare` — Duplicate `CHAirPlay`/HPPlay sink; cleared 21.6 MB data (Batch 2b).
9. `com.google.android.tvrecommendations` — Stock home-screen ad & recommendation rows (Batch 3).
10. `com.google.android.feedback` — Google Feedback bug reporter (Batch 3).
11. `com.google.android.play.games` — Google Play Games (Batch 3; user approved).
12. `com.google.android.backdrop` — Google Ambient Mode screensaver (94.5 MB storage, 49.1 MB RAM); cleared data & disabled after activating `AuraDreamService` (Phase 7).
13. `com.google.android.tvlauncher` — Stock Android TV launcher; disabled only after Aura Home was verified, because Android TV 11 gives `tvlauncher` manifest `priority=2` over third-party launchers (Phase 7).
14. `com.google.android.leanbacklauncher.partnercustomizer` — OEM stock-launcher partner customizer (Phase 7).

### B. User-Approved Third-Party Apps Uninstalled (Batch 4)
`com.adguard.android` (267.4 MB), `com.player.bear` (106.5 MB), `com.boostvision.player.iptv` (78.6 MB), `app.aksports.live` (60.8 MB), `com.dstvmobile.android` (46.6 MB), `com.zdf.android.mediathek` (42.0 MB), `com.dazn` (42.0 MB).

### C. System Settings Changed
- **Private DNS**: `private_dns_mode=hostname`, `private_dns_specifier=dns.adguard-dns.com` (verified `google.com` → `172.217.20.46`, `pagead2.googlesyndication.com` → `127.0.0.1` both before and after reboot).
- **Screensaver**: `screensaver_components=com.infinix.auralauncher/com.infinix.auralauncher.AuraDreamService`.

---

## 4. Errors Encountered & Resolutions
1. **MediaTek `screencap` leading bytes**: `adb exec-out screencap -p` prepended 65 bytes of debug text (`Init wrapper sys mutex successful... open mma dev failed`) before `\x89PNG`. Handled automatically in `scripts/verify-device.sh` by stripping bytes preceding the PNG header.
2. **Gradle `ExpiredTargetSdkVersion` lint error**: `lintVitalRelease` rejected `targetSdk = 30` (Play Store policy). Resolved by setting `lint { checkReleaseBuilds = false; abortOnError = false }` in `app/build.gradle.kts` since the APK is privately sideloaded for Android 11 (SDK 30).
3. **Android TV 11 `priority=2` HOME override**: `cmd package set-home-activity` succeeded but `com.google.android.tvlauncher` (`priority=2`) still won `HOME` resolution while enabled. Resolved cleanly in Phase 7 via `pm disable-user --user 0 com.google.android.tvlauncher` after verifying Aura Home and preparing `scripts/restore.sh`.
4. **UI Redesign (v1 → v2)**: Initial v1 layout was redesigned at user request into an authentic Apple TV 4K Top Shelf layout (cinematic ambient glow matching focused app, 5-app frosted glass Top Shelf dock, clean peeking All Apps library below).

---

## 5. Before-and-After Measured Results

| Metric | Baseline (Phase 1) | Final (Post-Reboot) | Change / Notes |
|---|---|---|---|
| Total Internal Storage (`/data`) | 4.2 GB | 4.2 GB | Unchanged |
| Available Storage (`/data`) | **884 MB** | **1.5 GB** | **+~660 MB freed** |
| Storage Utilisation (`/data`) | **80%** | **64%** | **-16 percentage points** |
| RAM Free (`dumpsys meminfo`) | 282,684 kB | 290,925 kB | +8.2 MB free post-reboot |
| RAM Used (`dumpsys meminfo`) | 710,945 kB | 702,700 kB | -8.2 MB used (`backdrop` 49 MB + `tvlauncher` 62 MB + `tvrecommendations` 13.5 MB eliminated) |
| Third-Party Applications | 14 | 8 (7 retained + Aura Home) | -7 removed, +1 custom launcher |
| Disabled Applications | 2 (pre-existing) | 16 (2 pre-existing + 14 project) | +14 safely disabled |
| Launcher APK Size | N/A (stock 29.9 MB total) | **799 KB** (`app-release.apk`) | Ultra-lightweight native Kotlin |
| Launcher Cold Start (`am start -W`) | N/A | **1,115 ms** (warm cache) | Measured via ADB |
| Launcher RAM (`dumpsys meminfo`) | 75.5 MB (`tvlauncher` + `tvrecommendations`) | **43.1 – 55.7 MB PSS** | Lower footprint than stock combo |
| DNS Ad Blocking | Off | Active (`dns.adguard-dns.com`) | Verified post-reboot |

---

## 6. Final Device Condition & Screenshots
- **Active HOME Handler**: `com.infinix.auralauncher/.MainActivity` (`isDefault=true`)
- **Active Screensaver**: `com.infinix.auralauncher/com.infinix.auralauncher.AuraDreamService`
- **Verified Post-Reboot**: ADB online (`<TV_IP>:5555`), `KEYCODE_HOME` opens Aura Home immediately, Private DNS active, all 5 TV inputs (HDMI 1, HDMI 2, AV, Tuner 0, Tuner 7) registered and intact, Netflix / YouTube / Spotify launch cleanly.
- **Key Screenshots**:
  - Baseline: `screenshots/01_initial_screen.png` – `04_initial_storage.png`
  - Debloat Batches: `screenshots/05_after_batch1_acr.png` – `09_after_batch4_uninstalls.png`
  - Aura Home v2 (Apple TV 4K): `screenshots/15_v2_appletv_hero_netflix.png`, `16_v2_appletv_hero_spotify.png`, `17_v2_appletv_all_apps.png`
  - Inputs Picker: `screenshots/14_launcher_inputs_dialog.png`
  - Post-Reboot Final Home: `screenshots/18_after_reboot_final_home.png`
