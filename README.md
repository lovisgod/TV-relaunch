# Aura Home — Apple TV 4K-Inspired Launcher & Android TV Optimisation

A lightweight, native Kotlin Android TV launcher (**Aura Home**, 799 KB release APK), an ultra-lightweight OLED-black clock screensaver (**Aura Minimal Clock**), and a safe, fully reversible debloating & optimisation workflow built for low-RAM Android TVs (tested on **Infinix AI PONT** / Changhong / MediaTek `m5621`, Android 11, 1 GB RAM, 4.2 GB `/data`, 720p).

![Aura Home — Clean Apple TV 4K Home](screenshots/22_final_home_clean.png)
![Aura Home — Full-Screen All Apps Drawer](screenshots/23_final_allapps_fullscreen.png)

---

## Key Features
- **Apple TV 4K Top Shelf Experience**: Open cinematic top hero stage with a smooth, zero-blur dynamic ambient top glow matching the focused app (crimson for Netflix/YouTube, emerald for Spotify, sapphire for Prime Video, slate for Live TV).
- **Signature Frosted-Glass Top Shelf Dock**: 5 customizable favourite slots with animated translucent focus highlight, lift/scale transition, and last-focused slot memory.
- **Full-Screen All Apps Drawer**: Dedicated **All Apps** pill in the top-right bar (or pressing Down from the dock) opens a full-screen 5-column App Library overlay of all installed Android TV (`LEANBACK_LAUNCHER`) and user-installed apps, cached in an `LruCache`. Press **Back** to close cleanly.
- **Top-Bar Weather Forecast**: Lightweight Open-Meteo weather summary (`temperature`, condition, city, daily high/low) cached for 3 hours — zero API key and zero continuous polling.
- **Daily Confession Card**: Deterministic, 100% offline daily rotating affirmation focused on long life, wealth, and becoming a better human.
- **Top-Right Pill Controls**:
  - **All Apps**: Dedicated Apple TV-style button to jump straight into the full App Library.
  - **Inputs**: Uses Android's public `TvInputManager` API to list and switch HDMI, AV/Composite, and Live TV inputs ([screenshot](screenshots/14_launcher_inputs_dialog.png)).
  - **Wi-Fi**: Shows connection status and opens TV Network Settings.
  - **Settings**: Opens Android TV Settings directly.
- **Ultra-Lightweight Native Screensaver (`AuraDreamService`)**: Pure OLED-black minimalist thin **Outfit** clock + date with gentle 60-second anti-burn-in drift, replacing the 94.5 MB / 49 MB RAM Google Ambient Mode.
- **Built for 1 GB RAM TVs**: Pure native AndroidX Views + Kotlin (no Compose, no WebView, no real-time blur, no analytics/ads). Release APK is **799 KB** with ~1.1 s cold start.

---

## Measured Results (Infinix AI PONT, Android 11, 1 GB RAM)

| Metric | Before | After |
|---|---|---|
| Internal Storage Free (`/data`) | 884 MB (80% used) | **1.5 GB (64% used)** |
| Stock Launcher + Recommendations + Ambient Mode RAM | ~124.6 MB combined | **Replaced by Aura Home (~43–55 MB PSS) + Aura Minimal Clock** |
| Launcher APK Size | Stock (29.9 MB total) | **799 KB** |
| DNS Ad Blocking | Off | **Active (`dns.adguard-dns.com`, 0 MB RAM/storage)** |

---

## DIY Guide: How to Do This Yourself

> **Disclaimer**: Always inspect packages on *your* specific TV before disabling anything. Never disable Google Play Services, Play Store, SystemUI, TV Settings, PackageInstaller, or your TV's `TvInputService` (HDMI/Tuner/Remote) packages. All `pm disable-user --user 0` changes are 100% reversible.

### Prerequisites
- An Android TV (Android 8.0 / API 26 or higher; tested on Android 11 / API 30).
- A computer (macOS, Linux, or Windows) on the **same Wi-Fi network** as the TV.
- [Android Platform Tools (`adb`)](https://developer.android.com/tools/releases/platform-tools).
- **JDK 17 or 21** (Android Studio's bundled JBR works out of the box) and **Android SDK** (`compileSdk 34` installed) to build the APK.

---

### Step 1: Enable ADB Debugging on Your TV & Connect
1. On your TV, go to **Settings → Device Preferences → About**.
2. Click **Build** 7 times until *"You are now a developer!"* appears.
3. Go to **Settings → Device Preferences → Developer Options** and enable **USB debugging** (and **Network debugging** if shown).
4. Note your TV's local IP address under **Settings → Network & Internet → [Your Wi-Fi]**.
5. On your computer, connect via ADB and accept the authorization prompt on the TV screen:
   ```bash
   adb connect <TV_IP>:5555
   adb devices
   ```

---

### Step 2: Back Up Your TV's Package & Settings Inventory
Before changing anything, capture a read-only baseline snapshot (stored locally in `backups/`, which is gitignored):
```bash
./scripts/backup.sh <TV_IP>:5555
```
*(Note: This is a configuration & package inventory backup, not a full firmware image backup.)*

---

### Step 3: Safely Debloat Telemetry, Ads & Bloatware (Optional)
First, check which packages are bound to your TV's hardware inputs (HDMI, AV, Live TV, Remote) so you **never** touch them:
```bash
adb -s <TV_IP>:5555 shell dumpsys tv_input | grep -E "packageSet|TvInputInfo"
```
To safely disable Google TV home-screen ad rows, feedback, and unused OEM promo/telemetry apps (example list verified on Infinix/Changhong Android 11 — adjust for your brand):
```bash
DEV=<TV_IP>:5555

# Google TV recommendations & feedback (safe across Android TV devices)
adb -s "$DEV" shell pm disable-user --user 0 com.google.android.tvrecommendations
adb -s "$DEV" shell pm disable-user --user 0 com.google.android.feedback

# Optional: Google Play Games (if unused)
adb -s "$DEV" shell pm disable-user --user 0 com.google.android.play.games

# Infinix / Changhong / Homwee specific telemetry & promo packages (skip on other brands)
adb -s "$DEV" shell pm disable-user --user 0 tv.anoki.acr.controller
adb -s "$DEV" shell pm disable-user --user 0 com.homwee.aipont
adb -s "$DEV" shell pm disable-user --user 0 com.homwee.store
adb -s "$DEV" shell pm disable-user --user 0 com.homwee.help
adb -s "$DEV" shell pm disable-user --user 0 com.homwee.chtvmanager
adb -s "$DEV" shell pm disable-user --user 0 com.homwee.chinstallapk
adb -s "$DEV" shell pm disable-user --user 0 android.autoinstalls.config.homwee
```
Always verify after disabling:
```bash
adb -s "$DEV" shell pm list packages -d
```

---

### Step 4: Enable Zero-Overhead AdGuard Private DNS (Optional)
Block ad & tracker domains system-wide without running a heavy VPN app:
```bash
adb -s <TV_IP>:5555 shell settings put global private_dns_mode hostname
adb -s <TV_IP>:5555 shell settings put global private_dns_specifier dns.adguard-dns.com
```
*Note: DNS filtering does not block in-stream YouTube video ads and overrides router-level DNS filtering. To revert, delete both global settings.*

---

### Step 5: Build & Install Aura Home (Side-by-Side First)
1. Create `launcher/local.properties` pointing to your Android SDK (gitignored):
   ```properties
   sdk.dir=/path/to/your/Android/sdk
   ```
2. Build the minified release APK (`launcher/app/build/outputs/apk/release/app-release.apk`):
   ```bash
   ./scripts/build-launcher.sh
   ```
3. Install it **without** disabling the stock launcher yet:
   ```bash
   ./scripts/install-launcher.sh <TV_IP>:5555
   ```
4. Launch Aura Home manually and test D-pad navigation, your streaming apps, Inputs, and Settings:
   ```bash
   adb -s <TV_IP>:5555 shell am start -n com.infinix.auralauncher/.MainActivity
   ```

---

### Step 6: Switch Screensaver & Make Aura Home Your Default Launcher
Only after Step 5 works cleanly on your TV:

1. **Activate Aura Minimal Clock screensaver** (and optionally disable heavy Google Ambient Mode):
   ```bash
   DEV=<TV_IP>:5555
   adb -s "$DEV" shell settings put secure screensaver_components com.infinix.auralauncher/com.infinix.auralauncher.AuraDreamService
   adb -s "$DEV" shell pm clear com.google.android.backdrop
   adb -s "$DEV" shell pm disable-user --user 0 com.google.android.backdrop
   ```
2. **Set Aura Home as default HOME**:
   - Try the standard command first:
     ```bash
     adb -s "$DEV" shell cmd package set-home-activity com.infinix.auralauncher/.MainActivity
     ```
   - On Android TV 11, stock `com.google.android.tvlauncher` declares `priority=2` and overrides third-party launchers while enabled. If `cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME` still shows `tvlauncher`, disable the stock launcher (100% reversible):
     ```bash
     adb -s "$DEV" shell pm disable-user --user 0 com.google.android.tvlauncher
     ```
3. **Reboot & Verify**:
   ```bash
   adb -s "$DEV" reboot
   ```
   After rebooting, press the **Home** button on your remote — Aura Home opens immediately.

---

## Using & Customizing Aura Home
- **Customize Top Shelf Dock**: Open **All Apps**, highlight any app, **long-press OK** (or press **Menu**), and choose Slot 1–5.
- **Change App Ambient Glow Colors**: Edit `accentColorForPackage()` in `launcher/app/src/main/java/com/infinix/auralauncher/MainActivity.kt`.
- **Change Grid Columns**: Edit `spanCount` in `MainActivity.kt` (default `5`).
- **Rebuild & Upgrade In-Place**: Run `./scripts/build-launcher.sh && ./scripts/install-launcher.sh <TV_IP>:5555` (preserves your saved dock preferences).

---

## Full Restore / Emergency Recovery
Every change made by this project is reversible in one command:
```bash
./scripts/restore.sh <TV_IP>:5555
```
See [reports/RESTORE_GUIDE.md](reports/RESTORE_GUIDE.md) for manual rollback and emergency blank-screen recovery steps.

---

## Project Documentation
- [prompt.md](prompt.md) — Reusable AI engineering prompt tailored for **TCL Google TV**
- [reports/OPERATIONS_REPORT.md](reports/OPERATIONS_REPORT.md) — Full technical audit, package decisions, and before/after benchmarks
- [reports/RESTORE_GUIDE.md](reports/RESTORE_GUIDE.md) — Step-by-step rollback & emergency recovery
- [reports/BUILD_AND_INSTALL.md](reports/BUILD_AND_INSTALL.md) — Build environment, APK output, and upgrade workflow
- [reports/PACKAGE_INVENTORY.md](reports/PACKAGE_INVENTORY.md) — Classification of all 132 packages on the test device
- [reports/CHANGELOG.md](reports/CHANGELOG.md) — Chronological log of all operations

## License & Attribution
- Font: **Outfit** (SIL Open Font License 1.1).
- No proprietary Apple assets are used; the UI is an original native Android implementation inspired by Apple TV 4K design principles.
