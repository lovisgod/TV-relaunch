# Build and Install Guide — TCL Google TV (`Aura Home`)

## Environment
- **JDK**: OpenJDK 21 (Android Studio JBR)
- **Gradle**: 8.13 · **AGP**: `8.7.3` · **Kotlin**: `2.0.21`
- **Android SDK**: `$HOME/Library/Android/sdk` (`compileSdk = 34`, `minSdk = 26`, `targetSdk = 30`)

## Build
Create `launcher/local.properties` (`sdk.dir=$HOME/Library/Android/sdk`), then run:
```bash
./scripts/build-launcher.sh
```
Output: `launcher/app/build/outputs/apk/release/app-release.apk` (**806 KB**).

## Install on Android 14 Google TV
Android 14 Play Protect may reject locally debug-signed ADB sideloads with `INSTALL_FAILED_VERIFICATION_FAILURE`. Temporarily toggle `verifier_verify_adb_installs`, install, and restore immediately:
```bash
DEV=<TV_IP>:5555
adb -s "$DEV" shell settings put global verifier_verify_adb_installs 0
./scripts/install-launcher.sh "$DEV"
adb -s "$DEV" shell settings put global verifier_verify_adb_installs 1
```

## Activate as Default HOME (Google TV 14)
Google TV 14 assigns `priority=2` to `com.google.android.apps.tv.launcherx` and `priority=1` to `com.google.android.tungsten.setupwraith/.RecoveryActivity`. After verifying Aura Home works side-by-side:
```bash
DEV=<TV_IP>:5555
adb -s "$DEV" shell pm disable-user --user 0 com.google.android.apps.tv.launcherx
adb -s "$DEV" shell pm disable-user --user 0 com.google.android.tungsten.setupwraith
adb -s "$DEV" shell cmd package set-home-activity com.infinix.auralauncher/.MainActivity
```
*(Do **not** disable `com.google.android.apps.tv.dreamx` so the TV's idle picture slideshow continues working.)*
