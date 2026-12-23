# TCL Google TV (`G13` / Android 14) — Optimisation & Aura Home Launcher

A safe, fully reversible optimisation and **Apple TV 4K-inspired launcher (Aura Home)** setup for **TCL Google TV** (tested on TCL `Smart TV` `G13_2K_GB`, MediaTek `mt5867`, Android 14 / SDK 34, 1 GB RAM, 4.0 GB `/data`), **preserving your TV's native idle picture presentation / photo slideshow (`com.google.android.apps.tv.dreamx`)**, Dolby Audio, HDMI/Tuner inputs, Google Assistant, and Chromecast built-in.

![Aura Home on TCL Google TV](screenshots/06_tcl_aura_home.png)
![Full-Screen All Apps Drawer on TCL Google TV](screenshots/07_tcl_allapps_fullscreen.png)

---

## Measured Results (TCL Google TV, Android 14, 1 GB RAM)

| Metric | Baseline | Final (Post-Reboot) | Change |
|---|---|---|---|
| Internal Storage Free (`/data`) | **572 MB** (87% used) | **1.9 GB** (53% used) | **+~1.4 GB freed** (343 MB leftover APKs + 6 uninstalled apps) |
| Stock Google TV Launcher RAM | 80.2 MB (`launcherx` + `coreservices`) | **Replaced by Aura Home (~44.8 MB PSS)** | Lighter footprint, zero ad rows |
| Launcher APK Size | Stock (62.7 MB) | **806 KB** (`app-release.apk`) | Ultra-lightweight native Kotlin |
| Idle Picture Slideshow (`dreamx`) | Enabled (`com.google.android.apps.tv.dreamx`) | **Enabled & Untouched** | 100% preserved |
| Ad Blocking | 128 MB AdGuard app (inactive) | **Built-in Android Private DNS (0 MB RAM/storage)** | Verified post-reboot (`127.0.0.1`) |

---

## How Built-In Private DNS Ad-Blocking Works (No App Needed!)

Android 9+ (including Android 14 Google TV) includes native **Private DNS (DNS-over-TLS / DoT)** inside the OS network stack (`netd`). Instead of installing a heavy 128 MB VPN ad-blocker app that consumes RAM and storage, you configure Android's system DNS directly via ADB:

```bash
adb -s <TV_IP>:5555 shell settings put global private_dns_mode hostname
adb -s <TV_IP>:5555 shell settings put global private_dns_specifier dns.adguard-dns.com
```

### Why this is better on a 1 GB RAM TV
- **Zero apps installed, 0 MB storage, 0 MB RAM overhead** — runs natively in Android's system resolver.
- **Encrypted DNS-over-TLS** — queries are encrypted end-to-end and persist automatically across reboots.
- **System-wide ad & tracker blocking** — ad domains (such as `pagead2.googlesyndication.com`) resolve to `127.0.0.1` in `<1 ms`.
- **Verification**:
  ```bash
  adb -s <TV_IP>:5555 shell ping -c 1 google.com                    # resolves normally
  adb -s <TV_IP>:5555 shell ping -c 1 pagead2.googlesyndication.com # resolves to 127.0.0.1 (blocked)
  ```
- **Caveats**: DNS-level blocking does **not** block in-stream YouTube video ads (served from YouTube's own video domains) and overrides router-level DNS filtering.
- **How to Disable / Revert**:
  ```bash
  adb -s <TV_IP>:5555 shell settings delete global private_dns_mode
  adb -s <TV_IP>:5555 shell settings delete global private_dns_specifier
  ```

---

## Key Features of Aura Home
- **Apple TV 4K Top Shelf**: Dynamic app-colored ambient top glow (zero real-time blur), clean hero title, 5-app frosted-glass Top Shelf dock (**Netflix, YouTube, Spotify, Prime Video, Live TV**).
- **Top-Bar Weather Forecast**: Open-Meteo weather summary cached for 3 hours (no API key, no continuous polling).
- **365-Day Biblical Daily Confession & Reader**: Bundled offline JSON database (`assets/daily_confessions_365.json`) of 365 original Christian confessions across 7 categories (*Identity in Christ*, *Wealth Creation and Financial Wisdom*, *Pure Mind and Discipline*, *Excellence and Greatness*, *Faith and Spiritual Authority*, *Purpose and Destiny*, *Influence and Shining as a Star*) with zero repeats across the 365-day cycle. Focus the card and press **OK** to open the full-screen editorial reader, browse previous/next days, view supporting Bible references, and see an optional daily Scripture fetched from the **OurManna API** (cached daily, graceful offline fallback).
- **Full-Screen `All Apps` Drawer**: Top-right **All Apps** pill (or Down from the dock) opens a full-screen 5-column App Library. Hold **OK** on any app to pin it to Dock Slots 1–5; press **Back** to close.
- **Native Inputs Picker**: Uses Android's public `TvInputManager` (`HDMI 1`, `HDMI 2`, `Composite`, `Live TV`).
- **Idle Picture Slideshow Preserved**: `com.google.android.apps.tv.dreamx` (Google Ambient Mode photo presentation) is completely untouched.

---

## Quick Rebuild, Install & Restore Commands
- **Backup**: `./scripts/backup.sh <TV_IP>:5555`
- **Build APK**: `./scripts/build-launcher.sh`
- **Install APK** *(on Android 14, temporarily set `verifier_verify_adb_installs 0` if Play Protect blocks debug-signed ADB sideload, then set it back to `1`)*:
  `./scripts/install-launcher.sh <TV_IP>:5555`
- **Full Reversible Restore**: `./scripts/restore.sh <TV_IP>:5555`

## Documentation Index
- [reports/OPERATIONS_REPORT.md](reports/OPERATIONS_REPORT.md)
- [reports/RESTORE_GUIDE.md](reports/RESTORE_GUIDE.md)
- [reports/BUILD_AND_INSTALL.md](reports/BUILD_AND_INSTALL.md)
- [reports/PACKAGE_INVENTORY.md](reports/PACKAGE_INVENTORY.md)
- [reports/CHANGELOG.md](reports/CHANGELOG.md)
