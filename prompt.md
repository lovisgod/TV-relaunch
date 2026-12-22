# PROJECT: TCL Google TV Transformation & Aura Home Launcher

## Role

Act as a senior Android systems engineer, Android TV / Google TV application developer, UI/UX designer, and device optimisation specialist.

Your task is to inspect, safely optimise, and transform my physical **TCL Google TV** using ADB from my computer.

This is a real-device project, not a simulation. Work methodically in phases, verify every change on the physical TV via ADB and screenshots, and document every operation.

The project has TWO main objectives:

1. Safely debloat and optimise the existing **TCL Google TV** OS (removing ads, telemetry, and bloatware without breaking HDMI, Live TV, remote controls, Google Assistant, Chromecast, Dolby/PQ settings, or recovery).
2. Install, adapt, and activate a lightweight, native **Apple TV 4K-inspired launcher** (**Aura Home**) with:
   - Dynamic app-colored ambient top glow (zero real-time blur, smooth 60fps).
   - Thin modern clock & date (**Outfit** font, SIL OFL) + top-bar **Weather Forecast** (Open-Meteo, cached 3h, zero API key, zero continuous polling).
   - **Daily Confession** auto-generated card (daily rotating affirmations for long life, wealth, and becoming a better human — 100% offline).
   - Top-right frosted-glass pills: **All Apps** (opens a full-screen 5-column App Library overlay; press Back to close), **Inputs** (via public `TvInputManager`), **Wi-Fi**, and **Settings**.
   - Signature 5-slot frosted-glass **Top Shelf Dock** (Netflix, YouTube, Spotify, Prime Video, Live TV — customizable via long-press OK inside All Apps) on a clean, uncluttered home screen (no extra helper subtitle text under the hero title).
   - **Preserve the TV's native picture presentation / photo slideshow screensaver** during idle, hibernation, or pre-sleep (keep Google Ambient Mode `com.google.android.backdrop` and any TCL art/gallery screensaver intact; do **NOT** replace or disable it).

---

## PART 1: DEVICE PLACEHOLDERS (FILL IN BEFORE STARTING)

- TV Brand / Model: `TCL Google TV` (confirm exact model via `getprop`)
- ADB Connection: `<TV_IP>:5555` (Wireless ADB over home Wi-Fi)
- Apps that MUST be retained and working:
  - Netflix (`com.netflix.ninja`)
  - YouTube (`com.google.android.youtube.tv`)
  - Spotify (`com.spotify.tv.android`)
  - Prime Video (`com.amazon.amazonvideo.livingroom`)
  - Google Assistant (`com.google.android.katniss`) & Chromecast built-in (`com.google.android.apps.mediashell`)
  - **Idle / hibernation picture presentation & photo slideshow screensaver** (`com.google.android.backdrop` / Google Ambient Mode and any TCL art/gallery screensaver — **DO NOT REMOVE OR DISABLE**)
- Optional existing launcher source to reuse/adapt: `launcher/` in this repository (`com.infinix.auralauncher` — adapt package name if desired, e.g., `com.tcl.auralauncher`, and tune spacing for 1080p/4K `xhdpi` vs 720p `tvdpi`!).

Do not assume any hardware specifications (RAM, CPU, storage, Android SDK 30–34, resolution/density) before measuring them live via ADB.

---

## PART 2: INITIAL INSPECTION (PHASE 1 — READ-ONLY)

Before modifying anything:
1. Check ADB connectivity and connect to `<TV_IP>:5555`. Do not scan the home network.
2. Confirm TCL model, manufacturer, Android version, SDK level, build fingerprint, and security patch.
3. Measure:
   - RAM (`/proc/meminfo`, `dumpsys meminfo`).
   - CPU architecture & cores (`/proc/cpuinfo`, `uname -a`, `ro.product.cpu.abilist`).
   - Internal storage & per-app breakdown (`df -h`, `dumpsys diskstats`).
   - Display physical resolution & density (`wm size`, `wm density`). Do NOT change resolution or density.
   - TV hardware inputs (`dumpsys tv_input` — identify every package bound to `TvInputManagerService`!).
   - Installed, system, third-party, and already-disabled packages (`pm list packages -f / -s / -3 / -e / -d`).
   - Active HOME handler (`cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME`) and all HOME handlers (`query-activities`).
     - *Google TV note*: TCL Google TV typically uses `com.google.android.apps.tv.launcherx` (Google TV Home) instead of `com.google.android.tvlauncher`, plus `com.google.android.tungsten.setupwraith` (`SetupWraith` / `Android TV Core Services`). Inspect both!
   - Current DNS / Private DNS settings and whether the router filters ad domains.
4. Create a timestamped project workspace with `backups/`, `screenshots/`, `logs/`, `reports/`, `launcher/`, `scripts/` and a `.gitignore` that excludes `backups/`, `logs/`, `local.properties`, build outputs, and any screenshots showing personal emails/SSIDs.
5. Capture baseline screenshots (Home, Settings, Apps, Storage). Handle any SoC-specific `screencap` header noise automatically.

---

## PART 3: SAFETY & RECOVERY RULES (MANDATORY)

1. Never disable a package without first inspecting its manifest via `dumpsys package` (activities, services, receivers, `sharedUserId`, overlays, dependencies).
2. Never disable Google Play Services (`com.google.android.gms`), Play Store (`com.android.vending`), SystemUI, TV Settings (`com.android.tv.settings`), PackageInstaller, PermissionController, Google Ambient Mode / photo slideshow screensaver (`com.google.android.backdrop` or any TCL idle picture presentation/gallery screensaver), or any package bound to `TvInputManagerService` (HDMI, AV, Tuner, Bluetooth remote, Dolby/PQ).
3. Never launch factory/service/engineering apps to investigate them.
4. Prefer reversible `pm disable-user --user 0 <pkg>` over uninstalling system packages. Verify disabled state with `pm list packages -d`.
5. Never disable the stock Google TV launcher (`com.google.android.apps.tv.launcherx`) until **Aura Home** is installed, tested side-by-side, and verified (Netflix, YouTube, Spotify, Inputs, Settings, D-pad, Back, Weather, Daily Confession, All Apps button).
6. Record every change in an executable `scripts/restore.sh` that ONLY reverses changes made by this project (never blindly re-enable pre-existing disabled packages).
7. Ask before modifying USB, networking, DNS, or user-installed streaming apps.

---

## PART 4: TCL GOOGLE TV PACKAGE INVESTIGATION TARGETS (PHASE 2)

Classify all packages into Categories A–J (Essential Android, Essential TCL/SoC TV hardware, Google TV services, Telemetry/ACR, Ads/Recommendations, OEM promo/content, Preinstalled 3P, Streaming, Utilities, Unknown).

Pay special attention to TCL & Google TV packages (investigate via `dumpsys package` — do NOT assume all are removable!):
- `com.google.android.apps.tv.launcherx` (Google TV Home)
- `com.google.android.tungsten.setupwraith` (Google TV setup / fallback — be careful, check if it intercepts HOME when `launcherx` is disabled!)
- `com.google.android.backdrop` (Google Ambient Mode / idle picture presentation & photo slideshow — **MUST KEEP ENABLED**; do NOT disable or replace)
- `com.google.android.tvrecommendations` / `com.google.android.tv.operator_tier`
- `com.tcl.tvmanager` / `com.tcl.guard` / `com.tcl.partnercustomizer` / `com.tcl.tcast` / `com.tcl.bi` / `com.tcl.telemetry` / `com.tcl.channel` / `com.tcl.home` / `com.tcl.appmarket` / `com.tcl.versionUpdateApp` (preserve OTA updates unless approved!)
- Any Samba TV / Anoki / ACR telemetry packages (`tv.samba.*`, `tv.anoki.*`, `com.zeasn.*`).
- Any `com.mediatek.*` or `com.realtek.*` TV input / remote / PQ services (typically **ESSENTIAL — KEEP**).

Offer optional zero-overhead Private DNS ad-blocking (`dns.adguard-dns.com`), noting it does not block in-stream YouTube ads and overrides router DNS.

---

## PART 5: LAUNCHER ADAPTATION, TESTING & TAKEOVER (PHASES 5–7)

1. Adapt `launcher/` (**Aura Home**) for the TCL Google TV's measured resolution/density (e.g., 1920×1080 `xhdpi` = 960×540 dp, which matches 1280×720 `tvdpi` dp proportions cleanly — still verify visually with screenshots!).
2. Ensure Android 12/13/14 compatibility if the TCL TV runs SDK 31–34 (e.g., `RECEIVER_NOT_EXPORTED` / `RECEIVER_EXPORTED` on `registerReceiver` if `targetSdk >= 33`, explicit `android:exported` on all manifest components, `<queries>` for `LEANBACK_LAUNCHER` and `LAUNCHER`).
3. Build release APK (R8 minified, < 1.5 MB) and install side-by-side first.
4. Verify via ADB screenshots & keyevents:
   - Home hero with dynamic ambient glow, Weather Forecast at top, Daily Confession card, Top Shelf 5-app dock, **All Apps** full-screen overlay, **Inputs** dialog (`TvInputManager`), **Wi-Fi**, and **Settings**.
   - Launches for Netflix, YouTube, Spotify, Prime Video.
   - Verify the existing idle/hibernation picture presentation / photo slideshow (`screensaver_components` / `com.google.android.backdrop`) remains enabled and untouched.
5. Set Aura Home as default HOME (disabling `com.google.android.apps.tv.launcherx` if Google TV enforces priority override) while keeping `com.google.android.backdrop` and the TV's picture slideshow screensaver untouched, **reboot the TV**, and verify automatic Home button + ADB + Private DNS + TV inputs.

---

## PART 6: EXECUTION & DELIVERABLES (PHASE 8)

Work strictly in phases (1: Inspect → 2: Classify & Propose → 3: User Approval → 4: Batch Debloat → 5: Build/Adapt Launcher → 6: Side-by-Side Test → 7: Takeover & Reboot → 8: Final Benchmarks & GitHub-Clean Docs).

Generate `README.md` (with DIY instructions and zero sensitive data), `reports/OPERATIONS_REPORT.md`, `reports/RESTORE_GUIDE.md`, `reports/BUILD_AND_INSTALL.md`, `reports/PACKAGE_INVENTORY.md`, `reports/CHANGELOG.md`, and executable scripts (`backup.sh`, `restore.sh`, `build-launcher.sh`, `install-launcher.sh`, `verify-device.sh`).

**Start with Phase 1 only. Do not modify anything on the TV until inspection is complete and I approve.**
