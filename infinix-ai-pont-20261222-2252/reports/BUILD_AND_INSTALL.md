# Build and Install Guide — Aura Home (`com.infinix.auralauncher`)

## 1. Development Environment
- **OS**: macOS
- **JDK**: OpenJDK 21.0.10 (Android Studio bundled JBR: `/Applications/Android Studio.app/Contents/jbr/Contents/Home`)
- **Gradle**: Gradle 8.13 (cached at `~/.gradle/wrapper/dists/gradle-8.13-all/`)
- **Android Gradle Plugin**: `8.7.3`
- **Kotlin**: `2.0.21`
- **Android SDK**: `$HOME/Library/Android/sdk` (`compileSdk = 34`, `minSdk = 26`, `targetSdk = 30`)
- **ADB**: `/usr/local/bin/adb` (version 33.0.3)

## 2. Dependencies (Minimal Native Footprint)
- `androidx.core:core-ktx:1.13.1`
- `androidx.appcompat:appcompat:1.7.0`
- `androidx.recyclerview:recyclerview:1.3.2`
- Bundled font: **Outfit** (Light 300, Regular 400, Medium 500, SemiBold 600 — SIL Open Font License 1.1)
- No Compose, no WebView, no heavy image libraries, no analytics/ad SDKs.

## 3. Build Commands
Use the provided build script:
```bash
./scripts/build-launcher.sh
```
Or manually:
```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
export ANDROID_HOME="$HOME/Library/Android/sdk"
cd launcher
gradle assembleRelease --no-daemon
```

## 4. APK Output Location
```
launcher/app/build/outputs/apk/release/app-release.apk
```
Release builds have R8 code shrinking (`isMinifyEnabled = true`) and resource shrinking (`isShrinkResources = true`) enabled.

## 5. Installation (Side-by-Side Safe Install)
```bash
./scripts/install-launcher.sh <TV_IP>:5555
```
Or manually:
```bash
adb -s <TV_IP>:5555 install -r launcher/app/build/outputs/apk/release/app-release.apk
```

## 6. Testing Before Takeover
Launch explicitly without modifying the stock launcher:
```bash
adb -s <TV_IP>:5555 shell am start -n com.infinix.auralauncher/.MainActivity
```
Test the minimalist OLED clock screensaver (`AuraDreamService`):
```bash
adb -s <TV_IP>:5555 shell settings put secure screensaver_components com.infinix.auralauncher/com.infinix.auralauncher.AuraDreamService
```

## 7. Launcher Activation (Default HOME)
Set Aura Home as the default HOME handler:
```bash
adb -s <TV_IP>:5555 shell cmd package set-home-activity com.infinix.auralauncher/.MainActivity
```
Verify:
```bash
adb -s <TV_IP>:5555 shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME
```

## 8. Reinstallation & Upgrading
After editing source files in `launcher/app/src/main/`:
1. Run `./scripts/build-launcher.sh`
2. Run `./scripts/install-launcher.sh <TV_IP>:5555` (the `-r` flag upgrades in place and preserves your saved dock preferences in `SharedPreferences`).
