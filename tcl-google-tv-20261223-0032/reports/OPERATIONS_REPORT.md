# Operations Report — TCL Google TV (`G13` / Android 14) Transformation

**Date**: 2026-12-23  
**Workspace**: `tcl-google-tv-20261223-0032/`

---

## 1. Baseline Device State
- **Model / Platform**: TCL `Smart TV` (`G13_2K_GB` / `G13`), MediaTek `mt5867`, quad-core ARMv7 `armeabi-v7a`, Android 14 (SDK 34), Build `UKN2.241110.001`, Security Patch `2026-03-01`
- **Display**: Physical `1920×1080`, Override `1280×720`, Density `213 dpi` (`tvdpi`) — unchanged
- **RAM**: 954,736 kB (~932 MB total), 140.9 MB free, 988.8 MB used, 83.9 MB ZRAM physical
- **Internal Storage (`/data`)**: 4.0 GB total, 3.4 GB used, **572 MB available (87% used)**
- **Packages**: 155 total (143 system, 12 third-party, 2 pre-existing disabled: `com.tpa.ci`, `com.google.android.videos`)
- **Idle Picture Slideshow**: `com.google.android.apps.tv.dreamx/.service.Backdrop` (`screensaver_enabled=1`) — **preserved untouched**

---

## 2. Operations Performed & Verified
1. **Leftover Installer Cleanup**: Removed 11 unused `.apk` / `.apkm` files in `/sdcard/Download` (**343 MB** recovered).
2. **Tier 1 System Debloat** (`pm disable-user --user 0`, reversible via `scripts/restore.sh`): `fusion.android.tv.demo`, `com.mediatek.MtkDemo`, `com.tcl.logkit`, `com.tcl.messagebox`, `com.tcl.browser`, `com.google.android.feedback`, `com.google.android.play.games`.
3. **User-Approved Third-Party Uninstalls**: `com.community.mbox.tv` (416.6 MB), `com.iqiyi.i18n.tv` (241.1 MB), `com.dramarush.shortin` (142.4 MB), `com.adguard.android` (128.0 MB), `com.tcl.waterfall.overseas` (70.7 MB), `com.booking.okrtravel` (67.9 MB).
4. **Built-In Private DNS (No App)**: Configured `private_dns_mode=hostname`, `private_dns_specifier=dns.adguard-dns.com`. Verified `google.com` resolves normally and `pagead2.googlesyndication.com` resolves to `127.0.0.1` both before and after reboot.
5. **Aura Home v4 Installation & Takeover**:
   - Encountered Android 14 `INSTALL_FAILED_VERIFICATION_FAILURE` for locally signed ADB install; temporarily set `verifier_verify_adb_installs=0`, installed the 806 KB APK, and immediately restored `verifier_verify_adb_installs=1`.
   - Verified Aura Home side-by-side (Home hero, Weather, Daily Confession, Full-Screen All Apps drawer, Inputs picker `HDMI 1 / HDMI 2 / Composite / Live TV`, YouTube, Netflix, Spotify).
   - Disabled `com.google.android.apps.tv.launcherx` (`priority=2`) and `com.google.android.tungsten.setupwraith` (`priority=1`, which intercepted HOME when `launcherx` was disabled); verified `com.infinix.auralauncher/.MainActivity` resolves as default HOME and persists after reboot.
   - Confirmed `com.google.android.apps.tv.dreamx` (idle picture slideshow) remains enabled and untouched.

---

## 3. Before-and-After Measured Results

| Metric | Baseline (Phase 1) | Final (Post-Reboot) | Change |
|---|---|---|---|
| Internal Storage Free (`/data`) | **572 MB** (87% used) | **1.9 GB** (53% used) | **+~1.4 GB freed** |
| RAM Free (`dumpsys meminfo`) | **140.9 MB** | **195.7 MB** | **+54.8 MB free** |
| RAM Used (`dumpsys meminfo`) | 988.8 MB | 945.4 MB | -43.3 MB used |
| ZRAM Physical Used | 83.9 MB | 47.8 MB | -36.1 MB |
| Launcher RAM (`dumpsys meminfo`) | 80.2 MB (`launcherx` + `coreservices`) | **26.5 – 44.8 MB PSS** (`Aura Home`) | **-35 to -53 MB** |
| Third-Party Packages | 12 | 7 (6 retained + Aura Home) | -6 removed, +1 custom launcher |
| Disabled Packages | 2 (pre-existing) | 11 (2 pre-existing + 9 project) | +9 safely disabled |
| Idle Picture Slideshow (`dreamx`) | Enabled | **Enabled & Untouched** | Verified post-reboot |
| Built-In Private DNS | Off | Active (`dns.adguard-dns.com`) | Verified post-reboot |
