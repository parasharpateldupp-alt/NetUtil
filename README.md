# NetUtil 🌐

<p align="center">
  <img src="fastlane/metadata/android/en-US/images/icon.png" width="128" height="128" alt="NetUtil Logo" style="border-radius: 28px;" />
</p>

<p align="center">
  <b>A lightweight Android utility for quickly accessing preferred mobile network settings, including 5G NR and 4G LTE.</b>
</p>

<p align="center">
  <a href="https://github.com/parasharpateldupp-alt/NetUtil/releases"><img src="https://img.shields.io/github/v/release/parasharpateldupp-alt/NetUtil?color=00D2FF&label=Latest%20Release" alt="Latest Release" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-00E599.svg" alt="License: MIT" /></a>
  <a href="https://developer.android.com/about/versions/oreo"><img src="https://img.shields.io/badge/Android-8.0%2B%20(API%2026%2B)-7C3AED.svg" alt="Android 8.0+" /></a>
  <a href="https://f-droid.org"><img src="https://img.shields.io/badge/F--Droid-Pending%20Submission-blue.svg" alt="F-Droid" /></a>
  <a href="https://t.me/Parashar_Patel"><img src="https://img.shields.io/badge/Telegram-Developer%20Support-229ED9.svg?logo=telegram" alt="Telegram Support" /></a>
</p>

---

## 📱 Overview

Modern Android smartphones feature powerful modems supporting 5G NR (New Radio) and 4G LTE. However, many smartphone OEMs and carriers intentionally bury or restrict access to network selection menus inside deep settings or carrier-locked preference screens.

**NetUtil** provides direct, one-tap shortcuts to Android's native internal network configuration pages:
- Lock your device onto **5G NR Only** for uninterrupted high-speed data.
- Switch back to **4G LTE** for maximum battery efficiency, reliable voice calls, or when 5G reception is unstable.

NetUtil is completely offline, privacy-first, contains **zero ads**, and requires **no root access** and **no dangerous permissions**.

---

## 📸 Screenshots

<p align="center">
  <img src="docs/screenshots/01_home_dark.png" width="22%" alt="Home Dark Theme" />
  &nbsp;&nbsp;
  <img src="docs/screenshots/02_home_light.png" width="22%" alt="Home Light Theme" />
  &nbsp;&nbsp;
  <img src="docs/screenshots/03_instructions_expanded.png" width="22%" alt="Instructions Expanded" />
  &nbsp;&nbsp;
  <img src="docs/screenshots/04_fallback_dialog.png" width="22%" alt="Secret Code Fallback" />
</p>

---

## ✨ Features

### 1. 📶 NR Only (5G Only)
- **Direct Target:** Android Phone Information (`RadioInfo`) page (`com.android.phone.settings.RadioInfo`).
- **Use Case:** Force your device modem to utilize 5G Standalone (SA) or Non-Standalone (NSA) NR mode without automatically downgrading to LTE in weak-signal areas.
- **In-App Guide:** Includes step-by-step instructions showing exactly where to find *Set Preferred Network Type* and choose *NR Only*.

### 2. ⚡ Switch to 4G
- **OPPO / OnePlus / Realme (ColorOS / OxygenOS / Realme UI):** Directly opens `com.android.phone.simsettings.OplusSimSettingsImpl` to reach SIM & Preferred Network settings without dropping onto a generic SIM overview screen.
- **Xiaomi / Redmi / POCO (HyperOS / MIUI):** Directly launches the native **Preferred Network Type selector** (`com.android.phone.settings.PreferredNetworkTypeListPreference`).
- **Other Android Builds:** Dynamically scans exported preferred-network selector activities with a clean fallback to Mobile Network Settings.
- **ROM-Tailored Instructions:** Automatically shows matching step-by-step instructions for ColorOS / OxygenOS / Realme UI vs HyperOS / MIUI.

### 3. 🛡️ Compatibility & Fallback Support
- **ROM-Aware Routing:** Detects HyperOS/MIUI, ColorOS/OxygenOS/Realme UI, and AOSP/other OEM environments automatically using system properties and device vendor metadata.
- **Universal Dialer Fallback:** If device firmware strictly restricts third-party apps from launching hidden engineering screens, NetUtil displays a clean dialog with one-tap clipboard copy and dialer launcher for Android's universal code:
  ```
  *#*#4636#*#*
  ```

### 4. 🎨 Modern Jetpack Compose UI
- Authentic Material 3 interface with frosted glass accents.
- Seamless Dark Mode (`#0B0F19`) and Light Mode (`#F8FAFC`).
- Accessible, high-contrast typography and clear plain text network badges.

### 5. 🔒 Absolute Privacy
- **0** Internet permissions requested.
- **0** Advertisements, analytics, or tracking libraries.
- **100% Free and Open Source Software (FOSS)** under the permissive MIT License.

---

## ⚠️ Device Limitations & Known Issues

Please note that Android cellular behavior is governed by hardware, vendor firmware, and carrier provisioning:

1. **Carrier Provisioning (VoNR):** If your mobile carrier does not support Voice over NR (VoNR) in your coverage area, locking your phone to *NR Only* may temporarily disable incoming and outgoing voice calls. Switch back to 4G/LTE or 5G Auto to resume standard calling.
2. **OEM Restrictions:** Certain manufacturers (e.g., customized Samsung One UI or carrier-locked US carrier devices) deliberately restrict third-party apps from invoking `RadioInfo`. For these devices, use the built-in `*#*#4636#*#*` dialer shortcut provided by NetUtil.
3. **Dual SIM Devices:** Selecting network preferences in `RadioInfo` applies to the active data SIM phone index (Phone 0 or Phone 1).

---

## 📥 Installation

### Method 1: GitHub Releases (Recommended)
Download the latest APK (`NetUtil-v1.0.11.apk`) directly from the [GitHub Releases page](https://github.com/parasharpateldupp-alt/NetUtil/releases).

### Method 2: Install via ADB
```bash
# Install the downloaded release APK
adb install -r NetUtil-v1.0.11.apk
```

### Method 3: F-Droid (Inclusion Pending)
Submission to official F-Droid (`fdroiddata`) is prepared with Fastlane metadata and reproducible Gradle settings (`dependenciesInfo` disabled). Once merged, NetUtil will be available directly in the F-Droid store client.

---

## 🛠️ Building from Source

NetUtil is built with standard Android tools without proprietary build dependencies.

### Prerequisites
- JDK 17 or higher
- Android SDK with Platform API 34 and Build-Tools 34.0.0
- Minimum supported Android version: Android 8.0 Oreo (API 26)

### Build Commands
```bash
# Build Debug APK
./gradlew assembleDebug

# Build Unsigned Release APK
./gradlew assembleRelease

# Run Unit Tests
./gradlew test
```

The resulting APK will be generated at:
- `app/build/outputs/apk/debug/app-debug.apk`
- `app/build/outputs/apk/release/app-release-unsigned.apk`

---

## 🤝 Contributing

Contributions, bug reports, and suggestions are welcome!
1. Fork the repository on GitHub.
2. Create a feature branch (`git checkout -b feature/improvement`).
3. Commit your changes with descriptive commit messages.
4. Push to your branch (`git push origin feature/improvement`).
5. Open a Pull Request.

---

## 💬 Developer & Support

- **Developer:** Parashar Patel
- **Telegram Support:** [@Parashar_Patel](https://t.me/Parashar_Patel)
- **Issue Tracker:** [GitHub Issues](https://github.com/parasharpateldupp-alt/NetUtil/issues)

---

## 📄 License

This project is licensed under the **MIT License** - see the [LICENSE](LICENSE) file for details.

```
Copyright (c) 2026 Parashar Patel
```
