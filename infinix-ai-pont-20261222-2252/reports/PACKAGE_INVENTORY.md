# Package Inventory — Infinix AI PONT (`ikebukuro`)

**Device**: Infinix `AI PONT` (`DVB91IX`), Changhong, MediaTek `m5621`, Android 11 (SDK 30)  
**Baseline Count**: 132 packages (118 system, 14 third-party, 130 enabled, 2 pre-existing disabled)

---

## Pre-Existing Disabled Packages (Untouched by Project)
These packages were already disabled before the project began and are **not** re-enabled by `scripts/restore.sh`:
- `com.google.android.marvin.talkback` — Android Accessibility Suite (TalkBack)
- `com.cltv.fast` — FAST free ad-supported TV app

---

## Category A — Essential Android System Packages (61 packages — Kept Enabled)
Core Android 11 OS, SystemUI, TV Settings, PackageInstaller, PermissionController, Bluetooth, Wi-Fi, NetworkStack, Tethering, WebView, Gboard, Media/TV/Settings/Downloads/Contacts/Calendar providers, KeyChain, InputDevices, RRO overlays, APEX modules:
- `android`, `android.auto_generated_rro_product__`, `android.auto_generated_rro_vendor__`
- `com.android.systemui`, `com.android.tv.settings`, `com.android.shell`
- `com.google.android.packageinstaller`, `com.google.android.permissioncontroller`
- `com.android.bluetooth`, `com.android.bluetooth.auto_generated_rro_product__`, `com.android.bluetooth.auto_generated_rro_vendor__`
- `com.android.wifi.resources`, `com.android.wifi.resources.rro`, `com.android.hotspot2.osulogin`, `com.android.captiveportallogin`
- `com.android.networkstack.inprocess`, `com.android.networkstack.permissionconfig`, `com.android.networkstack.tethering.inprocess`, `com.android.networkstack.tethering.inprocess.rro`, `com.android.networkstack.tethering.rro`
- `com.android.providers.tv`, `com.android.providers.settings`, `com.android.providers.settings.auto_generated_rro_product__`, `com.android.providers.settings.auto_generated_rro_vendor__`
- `com.android.providers.media`, `com.android.providers.media.module`, `com.android.providers.downloads`, `com.android.providers.contacts`, `com.android.providers.contacts.auto_generated_rro_product__`, `com.android.providers.calendar`, `com.android.providers.userdictionary`
- `com.android.documentsui`, `com.android.externalstorage`, `com.android.htmlviewer`, `com.android.companiondevicemanager`, `com.android.certinstaller`, `com.android.keychain`, `com.android.pacprocessor`, `com.android.proxyhandler`, `com.android.se`, `com.android.inputdevices`, `com.android.vpndialogs`, `com.android.location.fused`, `com.android.localtransport`, `com.android.backupconfirm`, `com.android.sharedstoragebackup`, `com.android.wallpaperbackup`, `com.android.dynsystem`, `com.android.statementservice`, `com.android.settings.intelligence`, `com.android.printspooler`, `com.android.dreams.basic`, `com.android.soundpicker`, `com.android.deskclock`, `com.android.cts.ctsshim`, `com.android.cts.priv.ctsshim`, `com.android.tv.overlay.lowram`
- `com.google.android.webview`, `com.google.android.inputmethod.latin`, `com.google.android.boot.appsplashscreen`
- `com.google.android.overlay.modules.ext.services`, `com.google.android.overlay.modules.modulemetadata.forframework`, `com.google.android.overlay.modules.permissioncontroller`, `com.google.android.overlay.modules.permissioncontroller.forframework`

## Category B — Essential TV Manufacturer Packages (12 packages — Kept Enabled)
- `com.mediatek.tvinput` — HDMI1, HDMI2, Composite/AV, Tuner input services (bound to `TvInputManagerService`)
- `com.mediatek.tv.service` — `TVRemoteServiceAgent`, `HotKeyService`, `GlobalKeyReceiver` (bound to `TvInputManagerService`)
- `com.mediatek.wwtv.tvcenter` — Live TV & hardware `InputsPanelActivity`
- `com.mediatek.autopair` — Bluetooth remote auto-pairing (`AutoPairService`, `BluetoothLeService`)
- `com.homwee.overlay.tvservice` — RRO overlay for `com.mediatek.tv.service`
- `com.mediatek.overlay.tvcenter`, `com.mediatek.overlay.tvsettings`, `com.mediatek.tv.oneworld.tvcenteroverlay` — Hardware/UI overlays
- `com.mediatek.network` — MediaTek network monitor
- `com.mediatek.testpq` — Picture quality boot initializer
- `com.mediatek.wwtv.setupwizard` — Remote/global key & Bluetooth setup components
- `com.homwee.dmt.upgrade` — Local/OTA firmware update service (preserved per Safety Rule 7)
- `com.homwee.synckey` — System-UID OEM key sync service (conservatively kept)
- `com.homwee.factory` — Factory/calibration service (`WhiteBalanceAjustService`, `KeyService`; never launched, conservatively kept)

## Category C — Google TV & Google Services (19 packages)
- **Kept Enabled**: `com.google.android.gms`, `com.google.android.gsf`, `com.android.vending`, `com.google.android.ext.services`, `com.google.android.ext.shared`, `com.google.android.onetimeinitializer`, `com.google.android.partnersetup`, `com.google.android.sss.authbridge`, `com.google.android.modulemetadata`, `com.google.android.tv.frameworkpackagestubs`, `com.google.android.syncadapters.calendar`, `com.google.android.tv.remote.service`, `com.google.android.tungsten.setupwraith`, `com.google.android.katniss` (Google Assistant — user requested keep), `com.google.android.apps.mediashell` (Chromecast built-in — user requested keep), `com.google.android.tts` (kept for Assistant voice output).
- **Disabled by Project**:
  - `com.google.android.feedback` — Google Feedback bug reporter (Batch 3)
  - `com.google.android.backdrop` — Google Ambient Mode screensaver (to be disabled in Phase 7 once `AuraDreamService` is active)
  - `com.google.android.tvlauncher` — Stock launcher (kept enabled until Phase 7 takeover checks pass)

## Category D — Manufacturer Telemetry & Analytics (1 package)
- `tv.anoki.acr.controller` — **Disabled by Project (Batch 1)**: Anoki ACR content recognition & FAST ad-tracking controller.

## Category E — Advertisements & Recommendations (3 packages)
- `com.google.android.tvrecommendations` — **Disabled by Project (Batch 3)**: Stock home-screen ad & recommendation rows.
- `android.autoinstalls.config.homwee` — **Disabled by Project (Batch 2a)**: Play Auto Installs OEM preload stub.
- `com.google.android.leanbacklauncher.partnercustomizer` — Kept enabled until Phase 7 launcher takeover.

## Category F — Manufacturer Content, Demo & Promotional Services (6 packages)
- `com.homwee.aipont` — **Disabled by Project (Batch 2a)**: AI PONT promotional hub/channel publisher.
- `com.homwee.store` — **Disabled by Project (Batch 2a)**: Changhong retail store-demo (E-POP) mode.
- `com.homwee.help` — **Disabled by Project (Batch 2a)**: Built-in Help manual.
- `com.homwee.chtvmanager` — **Disabled by Project (Batch 2b)**: Changhong TV Manager cleaner.
- `com.homwee.chinstallapk` — **Disabled by Project (Batch 2b)**: Companion APK installer for `CHTvManager`.
- `com.mstar.android.tv.disclaimercustomization` — Kept enabled (inert legal disclaimer).

## Category G — Preinstalled Third-Party / Google Entertainment (3 packages)
- `com.amazon.amazonvideo.livingroom` — **Kept Enabled** (user requested keep).
- `com.google.android.play.games` — **Disabled by Project (Batch 3)** (user approved).
- `com.google.android.youtube.tvmusic` — **Kept Enabled** (not requested for removal).

## Category H — Streaming & Entertainment Applications
- **Kept Enabled (Mandatory)**: `com.netflix.ninja`, `com.google.android.youtube.tv`, `com.spotify.tv.android`
- **Kept Enabled (User Retained)**: `com.cricfytv.sports`, `com.booking.okrtravel`, `com.hitv.explore`
- **Uninstalled (User Approved, Batch 4)**: `com.player.bear`, `com.boostvision.player.iptv`, `app.aksports.live`, `com.dstvmobile.android`, `com.zdf.android.mediathek`, `com.dazn`

## Category I — Utilities, File Sharing & Screen Sharing
- **Kept Enabled**: `com.internet.tvbrowser`, `com.yablio.sendfilestotv`, `com.google.android.apps.nbu.smartconnect.tv`, `com.homwee.multiscreenshare`, `com.homwee.mmp.fileexplorer`, `com.homwee.mmp.imageplayer`
- **Disabled by Project (Batch 2b)**: `com.homwee.mmp.screenshare` (duplicate `CHAirPlay` / HPPlay sink; Chromecast + MultiScreenShare retained).
- **Uninstalled (User Approved, Batch 4)**: `com.adguard.android` (267.4 MB; replaced by zero-overhead Private DNS `dns.adguard-dns.com`).

## Custom Applications Added by Project (Phase 5)
- `com.infinix.auralauncher` — **Aura Home** (Apple TV-inspired native Android TV launcher + `AuraDreamService` minimalist OLED clock screensaver).
