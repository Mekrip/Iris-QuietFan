# Iris QuietFan

**English** | [Deutsch](docs/README.de.md) | [Français](docs/README.fr.md) | [Español](docs/README.es.md) | [Türkçe](docs/README.tr.md) | [中文](docs/README.zh.md)

An independent, open-source Android TV / Google TV utility that restores whisper-quiet, temperature-monitored fan control (`20% / 25%`) on the **JMGO Iris Ultra** after firmware `V1.1.51.4` raised the minimum idle fan floor to `30% / 35%` - **with no root, no unlocked bootloader, and no PC required after installation**.

> [!WARNING]
> **Disclaimer & Thermal Safety Notice**
> - This is an **unofficial, independent community project** and is **not** affiliated with, endorsed by, or supported by JMGO (Shenzhen Holatek Co., Ltd.).
> - Although this app does **not** root the projector or modify any firmware/system files, altering cooling fan behavior on a high-power laser projector carries inherent thermal risks and **may void your manufacturer warranty** if a hardware failure occurs.
> - **Use entirely at your own risk.** You can hand full control back to JMGO's native Auto/PID controller at any time with a single click or by uninstalling the app.

---

## Table of Contents

- [Why This App Exists](#why-this-app-exists)
- [Compatibility](#compatibility)
- [Quick Start (For Everyday Users)](#quick-start-for-everyday-users)
- [Thermal Safety Curve](#thermal-safety-curve)
- [Technical Deep Dive (For Experienced Users and Developers)](#technical-deep-dive-for-experienced-users-and-developers)
- [Building from Source](#building-from-source)
- [License](#license)

---

## Why This App Exists

With firmware update `V1.1.51.4`, the minimum idle fan speed on the JMGO Iris Ultra was increased from `20% / 25%` to `30% / 35%`, leaving the cooling fans audibly spinning even when the laser diodes are running cool (`~36-39 °C`, roughly 10 °C below the `48 °C` PID target).

**Iris QuietFan** runs directly on the projector as a lightweight Google TV app with a background thermal monitor:
- Restores the original quiet `20% / 25%` idle level while temperatures are cool.
- Steps fan speed up smoothly as temperatures rise (with `1.5 °C` hysteresis to avoid hunting).
- **Automatically hands full control back to JMGO's stock Auto/PID controller** whenever laser temperature reaches `≥ 49.0 °C`, DMD reaches `≥ 60.0 °C`, a sensor read fails, the projector enters standby, or you switch the app off.
- Leaves the projector's factory high-temperature protection (`52.5 °C → 45%`, up to `55.5 °C → 95%`, and `57 °C` laser / `71 °C` DMD emergency shutdown) completely untouched.

---

## Compatibility

| Model | Platform / Firmware | Status |
|---|---|---|
| **JMGO Iris Ultra** (`KD21AN`) | Android 14 / Google TV, `V1.1.51.4` | **Tested & Confirmed** |
| **JMGO Iris Ultra Max** (`KD11AX`) | Android 14 / Google TV, `V1.1.51.4` | **Likely Compatible** *(untested - shares the same `shillong` platform, `30/35%` PID floor, and middleware service; the app automatically monitors both 3-laser and 4-laser sensors)* |

> If you test **Iris QuietFan** on an **Iris Ultra Max** or another firmware version, please open an issue or discussion to report your results!

---

## Quick Start (For Everyday Users)

### 1. Download the APK
Download the latest `IrisQuietFan.apk` from the **Releases** page of this repository (or build it yourself using the developer guide below).

### 2. Install the APK on Your Projector

#### Option A: Via USB Flash Drive (Easiest - No Extra Apps Needed)
1. Copy `IrisQuietFan.apk` onto a USB flash drive and plug it into the projector's USB port.
2. On Google TV, open JMGO's pre-installed **File Management** app.
3. Navigate to your USB drive, select `IrisQuietFan.apk`, and confirm **Install**.

#### Option B: Wirelessly from Your Phone
1. Install **Send Files to TV** (from the Play Store) on both your smartphone and your projector.
2. Send `IrisQuietFan.apk` from your phone to the projector.
3. Open the received APK on the projector and confirm **Install**.

#### Option C: Via ADB from a Computer
```bash
adb connect <PROJECTOR_IP>:<PORT>
adb install -r IrisQuietFan.apk
# Optional: prevent Android Doze from pausing background monitoring
adb shell dumpsys deviceidle whitelist +org.irisquietfan.app
```

### 3. Using the App (with Your JMGO Remote)
1. Open **Iris QuietFan** from your Google TV app list. On first launch, read and confirm the **Important Notice / Disclaimer** (you can switch the language directly on that screen if needed).
2. Check the top-right status indicator: it should show **● Connected to system service**, and live temperatures (**Laser Max**, **DMD Chip**, **Fan 1 / 2**) should appear immediately.
3. Press **ENABLE Quiet Fan Control (20% / 25%)**:
   - Both fans drop smoothly to `20% / 25%` (when cool).
   - You can now press **Home** and watch movies, Netflix, YouTube, or HDMI normally - the thermal monitor stays active in the background.
4. **Additional Controls & Features:**
   - **Thermal Profiles & Expert Mode:** Choose between **Cool**, **Balanced (Default)**, **Extra Quiet**, or **Expert** (custom thresholds & fan speeds, including toggling the intermediate `25/30%` tier ON/OFF). All preset profiles start quietly at `20% / 25%`.
   - **Autostart on Power-On:** Choose **Off**, **Immediate**, **15s**, **30s**, or **60s delay** (during a delay, JMGO's stock Auto/PID stays active to clear initial startup heat).
   - **Fast Cooling & Individual Fan Test:** Run **Fast Cooling** (`90% / 90%` for **3 minutes**, cancellable anytime) for rapid cooldown after long sessions, or spin **Fan 1**, **Fan 2**, or **Both** to `75%` for 5 seconds to check fan acoustics/bearings.
   - **Language Menu (with Flags):** Defaults to your system language (`English`, `Deutsch`, `Français`, `Español`, `Türkçe`, `中文`; falls back to `English`) and can be switched anytime via the flag picker dialog.
   - **Check for updates (Direct In-App Updater):** Automatically checks GitHub Releases on startup or manually via the button. When a newer version is available, a blue banner appears allowing you to download and install the update APK directly on the projector (Android will prompt once for *"Install unknown apps"* permission).
5. **Switching Back to 100% Stock Control:**
   - Click **DISABLE & hand full control back to stock Auto/PID** at any time - the background service stops and JMGO's native fan control immediately takes over.
   - Uninstalling the app also leaves zero modifications on the projector.

---

## Thermal Safety Curve

The background service polls the projector's internal laser NTC sensors (`L1-L3`, plus `L4` if present) and DMD sensor every **3 seconds**. All presets start quietly at `20% / 25%` and differ in when they step up or hand off to JMGO Auto/PID:

| Profile | Quiet Tier | Middle / Standard Tier | Handoff to JMGO Stock Auto/PID |
|---|---|---|---|
| **Cool** | `< 43.0 °C` → `20% / 25%` | `43.0 - 45.9 °C` → `30% / 35%` | **Laser `≥ 46.0 °C` or DMD `≥ 58.0 °C`** |
| **Balanced** *(Default)* | `< 45.0 °C` → `20% / 25%` | `45.0 - 48.9 °C` → `30% / 35%` | **Laser `≥ 49.0 °C` or DMD `≥ 60.0 °C`** |
| **Extra Quiet** | `< 47.0 °C` → `20% / 25%` | `47.0 - 50.9 °C` → `25% / 30%` | **Laser `≥ 51.0 °C` or DMD `≥ 60.0 °C`** |
| **Expert** *(Custom)* | Custom (`≥ 20% / 25%`) | Optional Mid & Standard tiers (each toggleable ON/OFF) | **Custom (hard ceiling: `≤ 52.0 °C` Laser / `60 °C` DMD)** |
| **Sensor error / Standby / Shutdown / App OFF** | — | — | **Immediate handoff to JMGO Stock Auto/PID** |

- **Resonance Avoidance:** **Cool** and **Balanced** intentionally skip the `24% - 29%` range (which can excite slight chassis/optical vibration on some Iris Ultra units). Users who want an intermediate `25% / 30%` step can pick **Extra Quiet** or configure **Expert** mode.
- **Hysteresis (`1.5 °C` / `2.5 °C`):** Steps down only after cooling `1.5 °C` below a tier threshold (or `2.5 °C` below handoff) to prevent rapid fan oscillation.
- **Factory Protection Always Active:** Even in **Expert** mode, handoff is hard-clamped to `≤ 52.0 °C` laser (well before JMGO's `52.5 °C → 45%` up to `55.5 °C → 95%` high-temperature ramp), and the firmware's thermal watchdog (`57.0 °C` laser / `71.0 °C` DMD emergency cutoff) always remains active.

---

## Technical Deep Dive (For Experienced Users and Developers)

### How the Root Cause Was Identified
1. **Live Telemetry & Sysfs Observation:**
   - Via standard read-only ADB inspection on a stock, unrooted Iris Ultra (`ro.soc.model = MT9689`, Android 14 / Google TV, `V1.1.51.4`), `/sys/class/jmgo_fan/duty` reported `30 35` continuously even while all three laser diode NTCs sat at `36.3-38.1 °C` and the DMD at `38-39 °C`.
2. **Firmware PID Configuration Analysis:**
   - The projector's middleware service (`jmgomiddle-01`, hosted by `com.jmgo.hippo`) prints its active runtime configuration via `dumpsys jmgomiddle-01 --config`.
   - On `V1.1.51.4` for the Iris Ultra (`hw_version = 8`), `FAN_PID_CONTROL_CONFIG` is configured as `{48, 30, 35, 45}` (`[targetTemp, minFan, maxFan, switchTemp]`), clamping the minimum PID floor to level `30` (`30% / 35%` via `FAN_CURVE`).
   - By contrast, the `FAN_CURVE` table still defines the quieter `{20, 20, 25}` step, and sibling `shillong` hardware configs use `{46, 20, 35, 44.0}` (minimum floor `20` → `20% / 25%`).
   - Similarly, the Iris Ultra Max configuration (`hw_version = 7`, 4 laser sensors) also uses a raised minimum floor of `30` (`{50, 30, 35, 47.0}`), which is why this app supports 4 laser channels out of the box.

### How Iris QuietFan Works Under the Hood
- **No Root / No System Modifications:** `/system_ext` is protected by `dm-verity` (`enforcing`) and a locked bootloader (`oem.lock = 1`). This app never touches system partitions or bootloader state.
- **Standard Android Binder IPC:** The projector middleware exposes an exported service (`com.jmgo.hippo` / `action.jmgo.middleware.service`). `JmgoBridge.java` binds to it using standard `Context.bindService()` and obtains the DLP manager binder (`IJmGOSystemService` transaction `5` → `IJmGODlpManagerService`):
  - `getString(261)` - Reads live JSON sensor telemetry (`dmd_temperatures`, `laser1..4_temperatures`, `camera_temperatures`).
  - `getInt(112)` / `setInt(112, mode)` - Reads/sets fan control mode (`0` = native JMGO Auto/PID, `2` = pause PID loop for custom duty).
  - `getIntArray(167)` / `setIntArray(167, [fan1, fan2])` - Reads/writes the two fan PWM duty percentages (clamped in-app to safe minimums `20% / 25%`).
- **Lifecycle Safety:** `FanControlService` runs as a `specialUse` foreground service, listens for `ACTION_SCREEN_OFF` and `ACTION_SHUTDOWN`, and unconditionally calls `setInt(112, 0)` on standby, sensor error, over-threshold temperature, or `onDestroy()`.
- **Self-Update & Remote Announcements (`GitHubClient.java`):**
  - On launch (and on manual refresh), the app queries `https://api.github.com/repos/Mekrip/Iris-QuietFan/releases/latest` (HTTPS only, downloads restricted to GitHub hosts) and serves the downloaded APK via a minimal read-only `ContentProvider` (`ApkFileProvider.java`) directly to the Android package installer.
  - It also reads [`announcements.json`](announcements.json) from the repository's `main` branch. Maintainers can publish an in-app multilingual banner (`"type": "info"`, `"warning"`, or `"alert"`) simply by editing `announcements.json` on GitHub (`"active": true` and bumping `"id"`). Users can dismiss each notice permanently by its `"id"`.
  - No telemetry, analytics, or personal data is ever sent - only read-only GET requests to GitHub.

> **Note:** A future official JMGO firmware update could restore the `20% / 25%` quiet floor natively (making this app unnecessary) - or restrict access to `action.jmgo.middleware.service` (in which case the app would simply show "Not connected" and leave stock Auto/PID running normally).

---

## Building from Source

This project intentionally has **zero Gradle or third-party dependencies** and compiles in ~3 seconds using standard Android SDK tools.

### Prerequisites
- **JDK 11+** (`javac` and `keytool` - Android Studio's bundled JBR works automatically)
- **Android SDK** with:
  - `build-tools` (e.g., `34.0.0` - `36.1.0`)
  - `platforms/android-34` (or newer)

### Windows (PowerShell)
```powershell
.\build.ps1
```
Output: `.\build\IrisQuietFan-v<version>.apk`

### Linux / macOS
```bash
chmod +x build.sh
./build.sh
```
Output: `./build/IrisQuietFan-v<version>.apk`

### Optional: Custom Release Keystore
By default, the build scripts generate an anonymous local `debug.keystore` (gitignored). To sign with your own release keystore, set these environment variables before running the build script:
- `KEYSTORE_PATH`
- `KEYSTORE_PASS`
- `KEY_ALIAS`
- `KEY_PASS`

---

## License

Released under the [MIT License](LICENSE).
