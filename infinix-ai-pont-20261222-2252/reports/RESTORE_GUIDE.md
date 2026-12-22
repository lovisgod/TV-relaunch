# Restore & Emergency Recovery Guide — Infinix AI PONT (`ikebukuro`)

This guide explains how to safely reverse **every** change made by this project without touching packages that were already disabled before the project started (`com.google.android.marvin.talkback` and `com.cltv.fast`).

---

## 1. Automated Full Restore Script
The fastest way to reverse all package disables, launcher changes, screensaver changes, and Private DNS settings is:
```bash
./scripts/restore.sh <TV_IP>:5555
```

---

## 2. Manual Step-by-Step Restoration

### A. Re-enable All Packages Disabled by This Project
```bash
DEV=<TV_IP>:5555
adb -s "$DEV" shell pm enable tv.anoki.acr.controller
adb -s "$DEV" shell pm enable com.homwee.aipont
adb -s "$DEV" shell pm enable com.homwee.store
adb -s "$DEV" shell pm enable com.homwee.help
adb -s "$DEV" shell pm enable android.autoinstalls.config.homwee
adb -s "$DEV" shell pm enable com.homwee.chtvmanager
adb -s "$DEV" shell pm enable com.homwee.chinstallapk
adb -s "$DEV" shell pm enable com.homwee.mmp.screenshare
adb -s "$DEV" shell pm enable com.google.android.tvrecommendations
adb -s "$DEV" shell pm enable com.google.android.feedback
adb -s "$DEV" shell pm enable com.google.android.play.games
```
*(If `com.google.android.backdrop` or `com.google.android.tvlauncher` were disabled during Phase 7, re-enable them too:)*
```bash
adb -s "$DEV" shell pm enable com.google.android.backdrop
adb -s "$DEV" shell pm enable com.google.android.tvlauncher
```

### B. Restore Original Stock Android TV Launcher as HOME
```bash
DEV=<TV_IP>:5555
adb -s "$DEV" shell pm enable com.google.android.tvlauncher
adb -s "$DEV" shell cmd package set-home-activity com.google.android.tvlauncher/.MainActivity
adb -s "$DEV" shell am start -n com.google.android.tvlauncher/.MainActivity
```
Optional: uninstall the custom launcher if you no longer want it:
```bash
adb -s "$DEV" uninstall com.infinix.auralauncher
```

### C. Restore Original Screensaver (Google Ambient Mode)
```bash
DEV=<TV_IP>:5555
adb -s "$DEV" shell pm enable com.google.android.backdrop
adb -s "$DEV" shell settings put secure screensaver_components com.google.android.backdrop/com.google.android.backdrop.Backdrop
```

### D. Restore Original DNS Settings (Disable Private DNS)
```bash
DEV=<TV_IP>:5555
adb -s "$DEV" shell settings delete global private_dns_mode
adb -s "$DEV" shell settings delete global private_dns_specifier
```

### E. Reinstall Any Removed Third-Party Apps (Optional)
The following 7 third-party apps were uninstalled with your approval and can be reinstalled from Google Play Store (or APK) if ever needed:
- `com.adguard.android`
- `com.player.bear`
- `com.boostvision.player.iptv`
- `app.aksports.live`
- `com.dstvmobile.android`
- `com.zdf.android.mediathek`
- `com.dazn`

---

## 3. Emergency Recovery Scenarios

### Scenario 1: Custom Launcher Crashes or Fails to Open
1. Connect via ADB: `adb connect <TV_IP>:5555`
2. Re-enable and launch stock launcher immediately:
   ```bash
   adb -s <TV_IP>:5555 shell pm enable com.google.android.tvlauncher
   adb -s <TV_IP>:5555 shell cmd package set-home-activity com.google.android.tvlauncher/.MainActivity
   adb -s <TV_IP>:5555 shell input keyevent KEYCODE_HOME
   ```

### Scenario 2: TV Boots Into a Blank / Black Screen
1. Wait 30 seconds for Wi-Fi and `adbd` to start, then run `adb connect <TV_IP>:5555`.
2. Run the 3 commands in Scenario 1 above — `com.android.tv.settings` and `FallbackHome` are never disabled, so Settings can also be launched directly:
   ```bash
   adb -s <TV_IP>:5555 shell am start -p com.android.tv.settings -a android.settings.SETTINGS
   ```
3. **Without ADB (Physical Remote Only)**: Press the **Settings** button or **Input/Source** button on the physical remote to open TV Settings → Apps → See all apps → Aura Home → Uninstall (or Android TV Home → Enable).
