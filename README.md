<div align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" alt="NubiaToolkit Logo" width="120" />
  <h1>Nubia Toolkit</h1>
  <p><strong>Advanced Customization for RedMagic</strong> <br /> Unlock hidden features and enhance your Nubia RedMagic experience.</p>
</div>

<div align="center">

[![Status](https://img.shields.io/badge/status-active-success.svg)]()
[![Platform](https://img.shields.io/badge/platform-Android-green.svg)]()
[![Root](https://img.shields.io/badge/root-required-red.svg)]()
[![Xposed](https://img.shields.io/badge/framework-LSPosed-blue.svg)]()
[![License](https://img.shields.io/badge/license-Apache%202.0-blue.svg)]()

</div>

## 🌟 Introduction

**Nubia Toolkit** is a powerful Xposed/LSPosed module designed specifically for **Nubia RedMagic** devices. It dives deep into the system framework to unlock hidden capabilities, bypass restrictions, and optimize the gaming experience by modifying system apps like Game Space and Game Assist.

## ✨ Key Features

-   **🎮 Game Helper (`cn.nubia.gameassist`)**:
    -   **Prevent Automatic Cleaning (No Kill)**: Stops aggressive background app killing when launching games.
    -   **Global Game Mode**: Forces all apps to be recognized as games.
    -   **Hide Energy Cube Overlay**: Hides the launch overlay animation.
    -   **Superior Pic Quality / Super Resolution** & **Diablo / Balance + Super Resolution** coexistence.
    -   **Unlock Small Window**, **All GameAssist Plugins** (Hunting Mode, 4D Vibrate, AI Trigger, Range Line, Aim Helper, etc.), **Hidden Device Features** (Diablo plugin, Display Filter, Sound Probe, Custom Mode, Mipmap LOD, GPU Update UI), and **Custom Performance Mode UI Fix**.
-   **🕹️ Game Space (`cn.nubia.gamelauncher`)**:
    -   **Unlock Gyroscope Sensitivity** & **Shoulder Triggers** on all games (including configurable **1.0x–5.0x Gyro & Rapid Fire multipliers**).
    -   **Unlock X-Gravity & Peripherals**, **Touch Partition AI / Sharpen Display / DTS:X Ultra**, **Watermark Length (up to 1000)**, **64 Custom Performance Profiles**, and **Auto-Backup & Restore** against Safe Mode wipes.
-   **⚙️ System Framework (`android`), SystemUI (`com.android.systemui`) & Settings (`com.android.settings`)**:
    -   **Free Screen Fullscreen Stretch** & **Unlock Split-Screen for All Apps**.
    -   **Volume Lock (Max or Mute)** for non-media streams (Ring, Notification, System, Alarm).
    -   **Unlock 24 GB Extended RAM (ZRAM) Slider** in Android Settings (`1–24 GB`).
-   **📷 Camera (`com.android.camera`), Face Unlock (`com.zte.faceverify`) & KeyMap/PluginTrigger**:
    -   **Camera 100x Zoom & 1920fps Slow-Motion** + **Live Photo & RGB Selfie Screen Flash**.
    -   **Face Unlock Max Brightness** for faster low-light unlock.
    -   **KeyMapCenter & PluginTrigger**: configurable **1.0x–5.0x Mouse Sensitivity**, unlimited macro steps (removes 2-action limit), Stopwatch & blacklist unlocks.

## 📱 Screenshots

<div align="center">
    <img src="images/screenshot_01.png" width="200" style="margin: 5px;" alt="Screenshot 1" />
    <img src="images/screenshot_02.png" width="200" style="margin: 5px;" alt="Screenshot 2" />
    <img src="images/screenshot_03.png" width="200" style="margin: 5px;" alt="Screenshot 3" />
    <br/>
    <img src="images/screenshot_04.png" width="200" style="margin: 5px;" alt="Screenshot 4" />
    <img src="images/screenshot_05.png" width="200" style="margin: 5px;" alt="Screenshot 5" />
    <img src="images/screenshot_06.png" width="200" style="margin: 5px;" alt="Screenshot 6" />
</div>

## ⚙️ Requirements

-   **Rooted Nubia RedMagic Device**
-   **LSPosed Framework** (Zygisk or Riru) installed and active.
-   **Android 12+** (Targeting MyOS/RedMagic OS).

## 🚀 Installation

1.  **Download**: Get the latest APK from the [Releases](https://github.com/KhanhNguyen9872/NubiaToolkit/releases) page.
2.  **Install**: Install the APK on your device.
3.  **Activate**:
    -   Open **LSPosed Manager**.
    -   Enable **Nubia Toolkit** module.
    -   Select the scopes for the features you want (`cn.nubia.gameassist`, `cn.nubia.gamelauncher`, `android`, `com.android.systemui`, `com.android.settings`, `com.android.camera`, `com.zte.faceverify`, `cn.nubia.keymapcenter`, `com.zte.game.plugintrigger`, `cn.nubia.gamehelpmodule`).
4.  **Reboot**: Restart your device to apply hooks.

## 📖 Usage

1.  Open the **Nubia Toolkit** app.
2.  Toggle the features you want to enable.
3.  Grant Root permissions if requested (for "No Kill" or "Force Stop" features).
4.  Use "Force Stop on Apply" to restart target apps without a full reboot (if supported).

## ⚠️ Disclaimer

This software is provided "as is", without warranty of any kind. Modifying system behavior via Xposed carries inherent risks. The developer is **not responsible** for bootloops, data loss, or bricked devices. **Always backup your data** before installing system modules.

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## ✍️ Author

**Nguyễn Văn Khánh** (KhanhNguyen9872)

-   GitHub: [@KhanhNguyen9872](https://github.com/KhanhNguyen9872)

## 📄 License

This project is licensed under the Apache License 2.0 - see the [LICENSE](LICENSE) file for details.
