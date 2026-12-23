#!/usr/bin/env bash
# Device health & verification script for Infinix AI PONT
# Handles MediaTek m5621 screencap 65-byte leading debug header automatically.
set -euo pipefail

DEV="${1:?Usage: $0 <TV_IP>:5555}"
SHOT_OUT="${2:-}"

echo "=== ADB STATE ==="
adb -s "$DEV" get-state

echo "=== ACTIVE HOME HANDLER ==="
adb -s "$DEV" shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME

echo "=== FOREGROUND ACTIVITY ==="
adb -s "$DEV" shell dumpsys activity activities | grep -E "mResumedActivity|topResumedActivity" | head -n 4

echo "=== STORAGE (/data) ==="
adb -s "$DEV" shell df -h /data

echo "=== RAM (/proc/meminfo) ==="
adb -s "$DEV" shell head -n 5 /proc/meminfo

echo "=== DISABLED PACKAGES ==="
adb -s "$DEV" shell pm list packages -d

echo "=== PRIVATE DNS ==="
echo "mode=$(adb -s "$DEV" shell settings get global private_dns_mode)"
echo "specifier=$(adb -s "$DEV" shell settings get global private_dns_specifier)"

if [ -n "$SHOT_OUT" ]; then
  adb -s "$DEV" exec-out screencap -p > "$SHOT_OUT"
  python3 -c '
import sys
p = sys.argv[1]
d = open(p, "rb").read()
i = d.find(b"\x89PNG\r\n\x1a\n")
if i > 0:
    open(p, "wb").write(d[i:])
' "$SHOT_OUT"
  echo "Screenshot saved cleanly to $SHOT_OUT"
fi
