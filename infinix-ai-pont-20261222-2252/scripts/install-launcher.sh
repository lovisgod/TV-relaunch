#!/usr/bin/env bash
# Install Aura Home APK to Infinix AI PONT via ADB (keeps stock launcher intact)
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"
APK="$PROJECT_DIR/launcher/app/build/outputs/apk/release/app-release.apk"
DEV="${1:?Usage: $0 <TV_IP>:5555}"

if [ ! -f "$APK" ]; then
  echo "ERROR: APK not found at $APK. Run scripts/build-launcher.sh first." >&2
  exit 1
fi

echo "Checking ADB connection to $DEV..."
adb -s "$DEV" get-state >/dev/null

echo "Installing $APK..."
adb -s "$DEV" install -r "$APK"

echo "Enabling Now Playing media listener..."
adb -s "$DEV" shell cmd notification allow_listener com.infinix.auralauncher/com.infinix.auralauncher.AuraMediaListenerService || true

echo "Verifying HOME handlers..."
adb -s "$DEV" shell cmd package query-activities -a android.intent.action.MAIN -c android.intent.category.HOME | grep -E "name=|packageName="

echo "Done. Launch manually to test with:"
echo "  adb -s $DEV shell am start -n com.infinix.auralauncher/.MainActivity"
