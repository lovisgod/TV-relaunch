#!/usr/bin/env bash
# Restore script for TCL Google TV (G13 / Android 14) Transformation
# Reverses ONLY changes made by this project. Does NOT touch pre-existing
# disabled packages (com.tpa.ci, com.google.android.videos) or the TV's
# idle picture slideshow (com.google.android.apps.tv.dreamx).
set -euo pipefail

DEV="${1:?Usage: $0 <TV_IP>:5555}"
echo "Target ADB device: $DEV"
adb -s "$DEV" get-state >/dev/null

# --- PROJECT CHANGES LOG ---
# Batch 1: Retail demo, MediaTek demo, TCL Logkit
adb -s "$DEV" shell pm enable fusion.android.tv.demo
adb -s "$DEV" shell pm enable com.mediatek.MtkDemo
adb -s "$DEV" shell pm enable com.tcl.logkit

# Batch 2: TCL MessageBox, TCL Browser, Google Feedback, Google Play Games
adb -s "$DEV" shell pm enable com.tcl.messagebox
adb -s "$DEV" shell pm enable com.tcl.browser
adb -s "$DEV" shell pm enable com.google.android.feedback
adb -s "$DEV" shell pm enable com.google.android.play.games

# Batch 3: 6 user-approved third-party apps uninstalled (reinstall from Play Store if needed):
#   com.community.mbox.tv, com.iqiyi.i18n.tv, com.dramarush.shortin,
#   com.adguard.android, com.tcl.waterfall.overseas, com.booking.okrtravel

# Batch 4: Private DNS (was unset before project)
adb -s "$DEV" shell settings delete global private_dns_mode
adb -s "$DEV" shell settings delete global private_dns_specifier

# Phase 7: Restore Google TV stock launcher (idle picture slideshow com.google.android.apps.tv.dreamx was NEVER touched)
adb -s "$DEV" shell pm enable com.google.android.apps.tv.launcherx
adb -s "$DEV" shell pm enable com.google.android.tungsten.setupwraith
adb -s "$DEV" shell cmd package set-home-activity com.google.android.apps.tv.launcherx/.home.HomeActivity

# Disable Aura Remote Keys AccessibilityService if enabled
adb -s "$DEV" shell settings delete secure enabled_accessibility_services
adb -s "$DEV" shell settings put secure accessibility_enabled 0

# Revoke Aura Now Playing NotificationListenerService if granted
adb -s "$DEV" shell cmd notification disallow_listener com.infinix.auralauncher/com.infinix.auralauncher.AuraMediaListenerService || true
