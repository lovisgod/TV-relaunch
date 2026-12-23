# Universal Android TV & Google TV Guide + AI Prompt (Aura Home)

Use this guide and prompt to safely debloat **any Android TV or Google TV** (Sony, Hisense, TCL, Xiaomi/Mi TV, Philips, Nvidia Shield, Chromecast with Google TV, Onn, Infinix, Skyworth, Panasonic, etc.) and install **Aura Home** by **reusing the existing codebase in this repository — without rewriting the launcher code**.

---

## 1. Which Existing Codebase to Use (Zero Code Rewrite)

Aura Home is hardware-agnostic. It uses standard Android APIs (`PackageManager` dynamic app discovery, public `TvInputManager` for HDMI/AV/Live TV, `MediaSessionManager` for the Now Playing widget, Open-Meteo IP-based weather, and responsive `dp` layouts that scale across 720p, 1080p, and 4K displays).

Pick **one** of the two ready-to-build launcher folders based on your TV's OS:

| Your TV OS | Folder to Reuse | Best For | Key Difference |
| :--- | :--- | :--- | :--- |
| **Android TV (Android 8 – 11)** | `infinix-ai-pont-20261222-2252/launcher/` | Standard Android TV (`com.google.android.tvlauncher`), Nvidia Shield, Mi Box, older Sony/Hisense/Infinix/Philips | **Cleanest & safest**: No AccessibilityService. Avoids Android 11 Bluetooth pairing dialog freezes. |
| **Google TV (Android 12 – 14+)** | `tcl-google-tv-20261223-0032/launcher/` | Google TV (`com.google.android.apps.tv.launcherx`), TCL, Hisense, Sony Bravia, Chromecast, Onn 4K | Includes optional `AuraRemoteKeyService` (key-only AccessibilityService) to restore physical **Settings (Gear)** and **Channels/Guide** remote buttons if disabling `launcherx` breaks them. |

> **Tip:** Both folders contain the exact same **Aura Home** UI and features: Apple TV 4K-inspired Top Shelf, 5-app customizable glass dock, full-screen 5-column All Apps overlay, live Weather Forecast, 365-day offline Christian Daily Confession + OurManna daily Scripture reader, and Now Playing Spotify/YouTube Music widget.

---

## 2. Step-by-Step Instructions (Run on Any Android TV Without Rewriting Code)

### Prerequisites on your computer
- **ADB** (`brew install android-platform-tools` on macOS, `apt install adb` on Linux, or Android Platform Tools on Windows).
- **Java 17–21 + Android SDK** (only needed if rebuilding from source; if you use the prebuilt `app-release.apk`, you only need `adb`).

### Step 1: Enable Developer Options & Wireless ADB on the TV
1. On your TV, go to **Settings → System (or Device Preferences) → About**.
2. Click **Android TV OS build** 7 times until *"You are now a developer!"* appears.
3. Go back to **Settings → System → Developer options** and turn **ON**:
   - **USB debugging** (and **Network debugging** / **Wireless debugging** if shown).
4. Note your TV's local IP address under **Settings → Network & Internet → Wi-Fi → [Your Network]**.

### Step 2: Connect via ADB and Save a Safety Backup
Replace `<TV_IP>` with your TV's IP address (e.g., `192.168.1.50`):

```bash
adb connect <TV_IP>:5555
```
Accept the **"Allow USB debugging?"** prompt on the TV screen (check *Always allow*).

Save a read-only snapshot of your TV's original package state before changing anything:
```bash
mkdir -p tv-backup
adb -s <TV_IP>:5555 shell pm list packages -e > tv-backup/enabled_packages.txt
adb -s <TV_IP>:5555 shell pm list packages -d > tv-backup/disabled_packages.txt
adb -s <TV_IP>:5555 shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME > tv-backup/original_home.txt
```

### Step 3: Build (Optional) and Install Aura Home Side-by-Side
Choose the folder matching your TV (`infinix-ai-pont-20261222-2252` for Android TV 8–11, or `tcl-google-tv-20261223-0032` for Google TV 12–14):

```bash
# Set your chosen variant folder:
VARIANT="infinix-ai-pont-20261222-2252"   # or "tcl-google-tv-20261223-0032"
```

*(Optional — only if you edited anything or want a fresh build)*:
```bash
cd "$VARIANT/launcher"
./gradlew assembleRelease
cd ../..
```

**Install the APK** (the `verifier_verify_adb_installs` toggle prevents Android 14 Google TV Play Protect from blocking locally signed debug/release APKs, and immediately re-enables protection right after):
```bash
APK="$VARIANT/launcher/app/build/outputs/apk/release/app-release.apk"

adb -s <TV_IP>:5555 shell settings put global verifier_verify_adb_installs 0
adb -s <TV_IP>:5555 install -r "$APK"
adb -s <TV_IP>:5555 shell settings put global verifier_verify_adb_installs 1
```

### Step 4: Enable the Now Playing Music Widget (Spotify / YouTube Music)
Grant notification-listener access so the Now Playing bar appears automatically when music is playing and hides when paused:
```bash
adb -s <TV_IP>:5555 shell cmd notification allow_listener com.infinix.auralauncher/com.infinix.auralauncher.AuraMediaListenerService
```

### Step 5: Test Side-by-Side Before Disabling the Stock Launcher
Launch Aura Home manually while keeping your original launcher intact:
```bash
adb -s <TV_IP>:5555 shell am start -n com.infinix.auralauncher/.MainActivity
```
Verify with your physical TV remote:
- D-pad navigation across the 5-slot dock, Daily Confession card, and top-right pills.
- **All Apps** opens full-screen (long-press **OK** on any app inside All Apps to pin/unpin it to the 5-slot dock).
- **Inputs** lists your HDMI / AV / Live TV inputs.
- **Settings** opens Android TV Settings cleanly.
- Netflix, YouTube, Spotify, and your other essential apps launch normally.

### Step 6: Set Aura Home as the Default Home Launcher
First check which stock launcher currently owns `HOME`:
```bash
adb -s <TV_IP>:5555 shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME
```

- **On Android TV 8–11** (stock launcher is `com.google.android.tvlauncher`):
  ```bash
  adb -s <TV_IP>:5555 shell pm disable-user --user 0 com.google.android.tvlauncher
  adb -s <TV_IP>:5555 shell cmd package set-home-activity com.infinix.auralauncher/.MainActivity
  ```
- **On Google TV 12–14** (stock launcher is `com.google.android.apps.tv.launcherx` + fallback `com.google.android.tungsten.setupwraith`):
  ```bash
  adb -s <TV_IP>:5555 shell pm disable-user --user 0 com.google.android.apps.tv.launcherx
  adb -s <TV_IP>:5555 shell pm disable-user --user 0 com.google.android.tungsten.setupwraith
  adb -s <TV_IP>:5555 shell cmd package set-home-activity com.infinix.auralauncher/.MainActivity
  ```

### Step 7: (Google TV Only) Restore Physical Settings & Guide Remote Buttons if Needed
Test the physical **Settings (Gear)** and **Channels/Guide** buttons on your remote.
- If they **already work**, skip this step.
- If they stopped working after disabling `launcherx` (and you installed the `tcl-google-tv-20261223-0032` variant), enable `AuraRemoteKeyService`:
  ```bash
  adb -s <TV_IP>:5555 shell settings put secure enabled_accessibility_services com.infinix.auralauncher/com.infinix.auralauncher.AuraRemoteKeyService
  adb -s <TV_IP>:5555 shell settings put secure accessibility_enabled 1
  ```
  > **Important:** Do **not** run `am force-stop com.infinix.auralauncher` after enabling the AccessibilityService, or Android will unbind it until the next reboot.

### Step 8: Optional — Built-In Private DNS Ad-Blocking (Zero RAM / Zero App)
```bash
adb -s <TV_IP>:5555 shell settings put global private_dns_mode hostname
adb -s <TV_IP>:5555 shell settings put global private_dns_specifier dns.adguard-dns.com
```
*(Note: Blocks system/app ad trackers without installing an ad-blocker app. Does not block in-stream YouTube ads. Revert anytime with `settings put global private_dns_mode off`.)*

### Step 9: Reboot & Verify
```bash
adb -s <TV_IP>:5555 reboot
```
Wait ~45 seconds and confirm your TV boots directly into Aura Home and the physical **Home** button returns to it.

### Instant Rollback (Restore Original Launcher Anytime)
```bash
# Re-enable whichever stock launcher your TV originally used:
adb -s <TV_IP>:5555 shell pm enable com.google.android.tvlauncher
# OR on Google TV:
adb -s <TV_IP>:5555 shell pm enable com.google.android.apps.tv.launcherx
adb -s <TV_IP>:5555 shell pm enable com.google.android.tungsten.setupwraith

# Optional: remove Aura Home
adb -s <TV_IP>:5555 uninstall com.infinix.auralauncher
```

---

## 3. Copy-Paste Universal AI Prompt (For Any Android TV / Google TV)

Copy everything inside the block below, fill in your TV's brand/IP/kept apps in **PART 1**, and paste it into your AI coding agent inside this repository:

```markdown
# PROJECT: Universal Android TV / Google TV Optimisation & Aura Home Setup

## Role
Act as a senior Android systems engineer, Android TV / Google TV developer, and device optimisation specialist.

Your task is to inspect, safely optimise, and transform my physical **Android TV / Google TV** using ADB from my computer.

This is a real-device project, not a simulation. Work methodically in phases, verify every change on the physical TV via ADB and screenshots, and document every operation.

## Primary Objectives
1. **Safely debloat and optimise** the existing TV OS (remove adware, demo modes, OEM bloat, unused third-party apps, and leftover APK downloads) without breaking HDMI, Live TV, Bluetooth/remote pairing, Wi-Fi, Dolby/PQ settings, streaming DRM, or recovery.
2. **Reuse and deploy the existing Aura Home launcher codebase** already in this repository **without rewriting the launcher from scratch**:
   - Use `infinix-ai-pont-20261222-2252/launcher/` if the TV runs **Android TV (Android 8–11 / `com.google.android.tvlauncher`)** — this variant omits `AuraRemoteKeyService` so Android 11 Bluetooth pairing dialogs are never blocked.
   - Use `tcl-google-tv-20261223-0032/launcher/` if the TV runs **Google TV (Android 12–14+ / `com.google.android.apps.tv.launcherx`)** — this variant includes the optional `AuraRemoteKeyService` in case disabling `launcherx` breaks the physical Settings/Guide remote buttons.
   - Only modify launcher code if live testing on this TV reveals a real device-specific issue (e.g., resolution scaling, Settings intent component, or remote keycode mapping).

---

## PART 1: MY TV DETAILS (FILL IN BEFORE STARTING)
- **TV Brand / Model:** `<e.g., Sony Bravia / Hisense / Xiaomi / Nvidia Shield / Chromecast / Onn / TCL / Infinix>`
- **ADB IP Address:** `<TV_IP>:5555`
- **Apps that MUST be kept working:** Netflix, YouTube, Spotify, Prime Video, Google Assistant, Chromecast built-in `<add any others you use>`
- **Screensaver preference:** `<Keep TV's native picture slideshow / Google Ambient Mode OR switch to Aura Home's OLED-black clock screensaver>`
- **Private DNS Ad-Blocking (`dns.adguard-dns.com`):** `<Ask me first / Yes / No>`

---

## PART 2: PHASE 1 — READ-ONLY INSPECTION
Before modifying anything on the TV:
1. Connect via ADB to `<TV_IP>:5555`. Do not scan my home network.
2. Measure actual hardware & software via ADB (do not guess):
   - Brand, model, device codename, manufacturer, Android version, SDK level, build fingerprint.
   - RAM (`/proc/meminfo`, `dumpsys meminfo`), CPU (`/proc/cpuinfo`, ABI list), storage (`df -h`, leftover files/APKs in `/sdcard/Download`).
   - Display resolution & density (`wm size`, `wm density`). Never change resolution or density.
   - Active HOME handler & all HOME handlers (`cmd package resolve-activity` / `query-activities`).
   - All TV hardware input packages (`dumpsys tv_input`).
   - Active screensaver (`settings get secure screensaver_components` and `screensaver_enabled`).
   - Installed, system, third-party, enabled, and already-disabled packages (`pm list packages -f / -s / -3 / -e / -d`).
   - Current Private DNS / network DNS settings.
3. Create a new timestamped workspace folder (e.g., `<brand>-<model>-<YYYYMMDD>/`) with `backups/`, `screenshots/`, `logs/`, `reports/`, `scripts/`, and a `.gitignore` excluding `backups/`, `logs/`, and any screenshots containing personal emails/SSIDs.
4. Save a full read-only baseline package/settings backup and capture baseline screenshots (Home, Settings, Apps, Storage). If `screencap -p` outputs SoC debug bytes before `\x89PNG`, strip them automatically.

---

## PART 3: MANDATORY SAFETY & RECOVERY RULES
1. Never disable a package without inspecting it first with `dumpsys package` (activities, services, receivers, overlays, dependencies).
2. Never disable Google Play Services (`com.google.android.gms`), Play Store (`com.android.vending`), SystemUI, TV Settings (`com.android.tv.settings`), PackageInstaller, PermissionController, Bluetooth services, or any package bound to `TvInputManagerService` (HDMI, AV, Tuner, remote, Dolby/PQ).
3. Respect my screensaver preference above (if keeping native photo slideshow / Ambient Mode, NEVER disable `com.google.android.backdrop` or `com.google.android.apps.tv.dreamx`).
4. Never launch factory/service/engineering menus to investigate them.
5. Prefer reversible `pm disable-user --user 0 <pkg>` over uninstalling system packages. Verify disabled state with `pm list packages -d`.
6. Never disable the stock launcher until Aura Home is installed, launched side-by-side, and verified with screenshots and remote keyevents.
7. Maintain an executable `scripts/restore.sh` that ONLY reverses changes made by this project (never blindly re-enable packages that were already disabled before we started).
8. Ask my approval before disabling packages, deleting user apps/APKs, changing DNS, or taking over HOME.

---

## PART 4: EXECUTION PHASES
Work strictly one phase at a time and report findings before proceeding:
- **Phase 1:** Read-only inspection, baseline backup, and baseline screenshots.
- **Phase 2:** Classify all packages (Essential Android, Essential OEM/SoC TV Hardware, Google Services, Telemetry/ACR, Ads/Recommendations, OEM Promo, Preinstalled 3P, Streaming, Utilities, Unknown) and propose a safe debloat list + leftover `/sdcard/Download` APK cleanup + which existing Aura Home variant (`infinix-ai-pont-20261222-2252/launcher` vs `tcl-google-tv-20261223-0032/launcher`) matches this TV.
- **Phase 3:** Wait for my approval on debloat items, DNS, and screensaver preference.
- **Phase 4:** Execute approved debloat in small batches, verifying ADB, Home, and logs after each batch.
- **Phase 5:** Reuse the matching `launcher/` folder directly (do NOT rewrite the app). Build or install `app-release.apk` (temporarily toggling `verifier_verify_adb_installs 0` → `1` on Android 12–14 if Play Protect blocks sideloading). Enable `AuraMediaListenerService` for the Now Playing Spotify/YouTube Music widget.
- **Phase 6:** Test Aura Home side-by-side (Home hero, Weather, 365-day Daily Confession + full-screen reader, All Apps full-screen overlay, 5-app dock, Inputs, Settings, Netflix, YouTube, Spotify, Back/D-pad). Capture screenshots and visually verify.
- **Phase 7:** Perform default HOME takeover, test physical remote buttons (only enable `AuraRemoteKeyService` on Google TV if physical Settings/Guide buttons actually broke, and never run `am force-stop` afterward), reboot the TV, and verify automatic boot into Aura Home + Bluetooth pairing + HDMI inputs + screensaver.
- **Phase 8:** Record before-and-after measurements (storage, RAM, disabled packages, APK size) and generate GitHub-clean documentation (`README.md`, `reports/OPERATIONS_REPORT.md`, `reports/RESTORE_GUIDE.md`, `reports/PACKAGE_INVENTORY.md`, `reports/CHANGELOG.md`) and `scripts/restore.sh` with zero personal emails, Wi-Fi SSIDs, or local IPs.

**Start with Phase 1 only. Do not modify anything on the TV until inspection is complete and I approve.**
```
