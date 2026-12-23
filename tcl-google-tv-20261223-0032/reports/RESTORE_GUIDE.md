# Restore & Emergency Recovery Guide — TCL Google TV (`G13` / Android 14)

Reverses **only** changes made by this project. Does **not** touch pre-existing disabled packages (`com.tpa.ci`, `com.google.android.videos`) or the TV's idle picture slideshow (`com.google.android.apps.tv.dreamx`, which was never disabled).

## 1. Automated Restore
```bash
./scripts/restore.sh <TV_IP>:5555
```

## 2. Manual Step-by-Step Restore

### Re-enable Disabled System Packages
```bash
DEV=<TV_IP>:5555
adb -s "$DEV" shell pm enable fusion.android.tv.demo
adb -s "$DEV" shell pm enable com.mediatek.MtkDemo
adb -s "$DEV" shell pm enable com.tcl.logkit
adb -s "$DEV" shell pm enable com.tcl.messagebox
adb -s "$DEV" shell pm enable com.tcl.browser
adb -s "$DEV" shell pm enable com.google.android.feedback
adb -s "$DEV" shell pm enable com.google.android.play.games
```

### Restore Stock Google TV Launcher
```bash
DEV=<TV_IP>:5555
adb -s "$DEV" shell pm enable com.google.android.tungsten.setupwraith
adb -s "$DEV" shell pm enable com.google.android.apps.tv.launcherx
adb -s "$DEV" shell cmd package set-home-activity com.google.android.apps.tv.launcherx/.home.HomeActivity
adb -s "$DEV" shell input keyevent KEYCODE_HOME
```

### Disable Built-In Private DNS
```bash
DEV=<TV_IP>:5555
adb -s "$DEV" shell settings delete global private_dns_mode
adb -s "$DEV" shell settings delete global private_dns_specifier
```

### Emergency Blank-Screen Recovery
1. Connect via ADB (`adb connect <TV_IP>:5555`) and run the Stock Google TV Launcher restore commands above.
2. Without ADB: Press the **Settings** or **Quick Settings** button on your physical TCL remote → Apps → See all apps → Aura Home → Uninstall (or re-enable Google TV Home).
