# Changelog

All notable changes to **NetUtil** are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.11] - 2026-12-30

### Added
- **ColorOS / OxygenOS / Realme UI (OPPO, OnePlus, Realme) routing:** Launches `com.android.phone.simsettings.OplusSimSettingsImpl` for **Switch to 4G**.
- **HyperOS / MIUI (Xiaomi, Redmi, POCO) routing:** Directly launches `com.android.phone.settings.PreferredNetworkTypeListPreference` for **Switch to 4G**, with exported-activity discovery fallback on other ROMs.
- **ROM-specific step-by-step instructions:** **Switch to 4G** dynamically adapts its instructions for ColorOS / OxygenOS / Realme UI vs HyperOS / MIUI vs generic Android devices.
- **Fastlane release changelogs:** Added `fastlane/metadata/android/en-US/changelogs/` (`1.txt`, `10.txt`, `11.txt`) for F-Droid.

### Fixed
- **Borderless launcher icons:** Regenerated adaptive (`ic_launcher_foreground`, `ic_launcher_background`) and legacy (`ic_launcher`, `ic_launcher_round`) mipmap assets cleanly from the `2048×2048` master logo with no dark outer borders.
- **Button text wrapping:** Updated **Contact Developer on Telegram** and **Donate with UPI** buttons to use responsive `heightIn(min = 48.dp)` and vertical padding so wrapped multi-line labels are never clipped.

### Changed
- Reduced release APK size by replacing `material-icons-extended` with local vector drawables and enabling R8 code/resource shrinking.
- Disabled AGP encrypted `dependenciesInfo` metadata in APKs/bundles for F-Droid reproducible builds.

## [1.0.10] - 2026-11-13

### Added
- In-app **Donation & Support** panel to help keep NetUtil 100% free and ad-free.
- Direct UPI payment integration (`parasharpateldupp-1@oksbi`) supporting Google Pay, PhonePe, Paytm, BHIM, and all UPI apps.
- Quick tip selection presets (₹30, ₹50, ₹100, ₹200) as well as flexible custom amounts.
- One-tap UPI ID copy with haptic feedback and toast confirmation.
- `<queries>` declaration for UPI scheme in AndroidManifest for Android 11+ compatibility.

## [1.0.0] - 2026-11-06

### Added
- **NR Only (5G Only)** direct shortcut targeting Android Phone Information (`RadioInfo`) settings.
- **Switch to 4G (LTE)** direct shortcut targeting the native Preferred Network Type selector (`com.android.phone.settings.PreferredNetworkTypeListPreference`).
- Device compatibility fallback handling:
  - Graceful transition to Phone Information when native selector is restricted by OEM.
  - Secret dialer code dialog (`*#*#4636#*#*`) with one-tap clipboard copy and dialer launcher for locked carrier devices.
- High-fidelity launcher icons with adaptive icon support across all density buckets (`mdpi` to `xxxhdpi`).
- Full dark and light theme support using modern Jetpack Compose Material 3.
- In-app step-by-step instructions for selecting network modes.
- Direct developer feedback and support button for Telegram.
- F-Droid and Fastlane publishing metadata.

### Security & Privacy
- Completely offline utility requiring zero internet, tracking, or analytics permissions.
- Zero advertisements or third-party proprietary telemetry SDKs.
- 100% Free and Open Source Software (FOSS) under the MIT License.
