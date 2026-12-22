#!/usr/bin/env bash
# Restore script for Infinix AI PONT (ikebukuro) Android TV Transformation
# Reverses ONLY changes made by this project. Does NOT indiscriminately
# re-enable packages that were already disabled before the project started
# (com.google.android.marvin.talkback, com.cltv.fast).

set -euo pipefail

DEV="${1:?Usage: $0 <TV_IP>:5555}"
echo "Target ADB device: $DEV"
adb -s "$DEV" get-state >/dev/null

# --- PROJECT CHANGES LOG (APPENDED AS CHANGES ARE APPLIED) ---

# Batch 1: Anoki ACR telemetry (was enabled before project)
adb -s "$DEV" shell pm enable tv.anoki.acr.controller

# Batch 2a: OEM promo, retail store-demo, help, PAI (were enabled before project)
adb -s "$DEV" shell pm enable com.homwee.aipont
adb -s "$DEV" shell pm enable com.homwee.store
adb -s "$DEV" shell pm enable com.homwee.help
adb -s "$DEV" shell pm enable android.autoinstalls.config.homwee

# Batch 2b: OEM TV Manager, companion installer, duplicate CHAirPlay (were enabled before project)
adb -s "$DEV" shell pm enable com.homwee.chtvmanager
adb -s "$DEV" shell pm enable com.homwee.chinstallapk
adb -s "$DEV" shell pm enable com.homwee.mmp.screenshare

# Batch 3: Google TV Recommendations, Google Feedback, Google Play Games (were enabled before project)
adb -s "$DEV" shell pm enable com.google.android.tvrecommendations
adb -s "$DEV" shell pm enable com.google.android.feedback
adb -s "$DEV" shell pm enable com.google.android.play.games

# Batch 4: 7 user-approved third-party apps uninstalled (reinstall from Google Play Store if ever needed):
#   com.adguard.android, com.player.bear, com.boostvision.player.iptv,
#   app.aksports.live, com.dstvmobile.android, com.zdf.android.mediathek, com.dazn

# Batch 5: Private DNS (was unset / off before project)
adb -s "$DEV" shell settings delete global private_dns_mode
adb -s "$DEV" shell settings delete global private_dns_specifier

# Phase 7: Restore Google Ambient Mode screensaver and stock Android TV Launcher
adb -s "$DEV" shell pm enable com.google.android.backdrop
adb -s "$DEV" shell settings put secure screensaver_components com.google.android.backdrop/com.google.android.backdrop.Backdrop
adb -s "$DEV" shell pm enable com.google.android.tvlauncher
adb -s "$DEV" shell pm enable com.google.android.leanbacklauncher.partnercustomizer
adb -s "$DEV" shell cmd package set-home-activity com.google.android.tvlauncher/.MainActivity
