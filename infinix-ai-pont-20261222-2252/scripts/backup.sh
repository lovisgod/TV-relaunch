#!/usr/bin/env bash
# Read-only configuration & package inventory backup for Infinix AI PONT
# Note: This is a configuration/package inventory backup, NOT a full firmware backup.
set -euo pipefail

DEV="${1:?Usage: $0 <TV_IP>:5555}"
STAMP="$(date +%Y%m%d-%H%M%S)"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
OUT_DIR="$(dirname "$SCRIPT_DIR")/backups/snapshot-$STAMP"

mkdir -p "$OUT_DIR"
echo "Connecting to $DEV..."
adb -s "$DEV" get-state >/dev/null

adb -s "$DEV" shell getprop > "$OUT_DIR/getprop.txt"
adb -s "$DEV" shell cat /proc/meminfo > "$OUT_DIR/meminfo.txt"
adb -s "$DEV" shell df -h > "$OUT_DIR/df.txt"
adb -s "$DEV" shell pm list packages -f > "$OUT_DIR/packages_all_files.txt"
adb -s "$DEV" shell pm list packages -3 > "$OUT_DIR/packages_third_party.txt"
adb -s "$DEV" shell pm list packages -d > "$OUT_DIR/packages_disabled.txt"
adb -s "$DEV" shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME > "$OUT_DIR/home_resolved.txt"
adb -s "$DEV" shell settings list global > "$OUT_DIR/settings_global.txt"
adb -s "$DEV" shell settings list secure > "$OUT_DIR/settings_secure.txt"
adb -s "$DEV" shell settings list system > "$OUT_DIR/settings_system.txt"

echo "Backup snapshot saved to: $OUT_DIR"
ls -la "$OUT_DIR"
