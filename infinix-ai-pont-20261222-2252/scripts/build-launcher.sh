#!/usr/bin/env bash
# Build script for Aura Home (Apple TV-inspired native Android TV launcher)
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"
LAUNCHER_DIR="$PROJECT_DIR/launcher"

export JAVA_HOME="${JAVA_HOME:-/Applications/Android Studio.app/Contents/jbr/Contents/Home}"
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Library/Android/sdk}"

GRADLE_BIN="${GRADLE_BIN:-$(find "$HOME/.gradle/wrapper/dists/gradle-8.13-all" -name "gradle" -path "*/bin/gradle" 2>/dev/null | head -n 1)}"
if [ -z "$GRADLE_BIN" ]; then
  GRADLE_BIN="$(command -v gradle || true)"
fi
if [ -z "$GRADLE_BIN" ]; then
  echo "ERROR: Could not locate Gradle 8.13 binary." >&2
  exit 1
fi

echo "Building Aura Home release APK..."
cd "$LAUNCHER_DIR"
"$GRADLE_BIN" assembleRelease --no-daemon

APK="$LAUNCHER_DIR/app/build/outputs/apk/release/app-release.apk"
ls -lh "$APK"
echo "Build complete: $APK"
