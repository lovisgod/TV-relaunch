# Changelog — TCL Google TV (`G13` / Android 14) Transformation

## 2026-12-23
- **Phase 1**: Connected via wireless ADB, captured full read-only baseline telemetry and screenshots (`01_initial_home.png` – `04_initial_storage.png`). Measured Android 14 (SDK 34), MediaTek `mt5867`, 932 MB RAM (140.9 MB free), 4.0 GB `/data` (572 MB free, 87% used), and confirmed idle picture slideshow is `com.google.android.apps.tv.dreamx/.service.Backdrop`.
- **Phase 2 & 3**: Audited all 155 packages plus `/sdcard/Download` (found 343 MB of 11 unused `.apk`/`.apkm` installers); obtained user approval.
- **Phase 4**: Removed 343 MB of leftover installers, disabled 7 Tier 1 bloat/demo/logging packages, uninstalled 6 approved third-party apps (freeing +1.4 GB total → 1.9 GB free, 53% used), and enabled built-in Android Private DNS (`dns.adguard-dns.com`, zero app overhead).
- **Phase 6 & 7**: Installed Aura Home v4 (806 KB), verified Home, Full-Screen All Apps, Weather, Daily Confession, Inputs (`HDMI 1`, `HDMI 2`, `Composite`, `Live TV`), Netflix, YouTube, and Spotify. Disabled `com.google.android.apps.tv.launcherx` and `com.google.android.tungsten.setupwraith` for HOME takeover, confirmed automatic boot into Aura Home (`09_tcl_after_reboot_final.png`), and confirmed `com.google.android.apps.tv.dreamx` idle picture slideshow remained enabled and untouched.
- **Phase 8**: Generated GitHub-clean documentation and executable restore/verify scripts with zero sensitive data.
