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

-   **📱 Multi-Page App Dashboard & In-App Auto-Updater**:
    -   Clean category Dashboard showing real app icons, target scopes, and live enabled feature counters (`X/Y`) with dedicated per-app pages.
    -   Built-in GitHub Release update checker (toggleable in Settings, ON by default) with in-app APK download progress, automatic **Root silent install** (`pm install -r`), or one-tap **PackageInstaller** fallback.
-   **🎮 Game Helper (`cn.nubia.gameassist`)**:
    -   No Kill, Global Game Mode, Hide Energy Cube, Superior Pic Quality / Super Resolution, Diablo/Balance + Super Resolution, Small Window, All Plugins, Hidden Device Features, Custom Performance Mode UI Fix, and Extra `ZteFeature` Plugins (Data Panel, Host Monitor/Freeform, Random Record, Audio Vibrate, Bypass Charge Separation, Liquid Cooling & AI).
-   **🕹️ Game Space (`cn.nubia.gamelauncher`)**:
    -   Gyroscope Sensitivity & Shoulder Trigger unlocks with configurable **1.0x–5.0x** Gyro & Rapid Fire multipliers, X-Gravity & Peripherals, Touch AI / Sharpen / DTS:X, Watermark Length, 64 Custom Profiles, Safe Mode Auto-Backup & Restore, Portrait Shoulder Triggers, Auto Highlight/Death Replay, Resource Pre-Download, Overclock UI & High Touch Rate.
-   **⚙️ System Framework (`android`), SystemUI (`com.android.systemui`) & Settings (`com.android.settings`)**:
    -   Free Screen Fullscreen Stretch, Split-Screen for All Apps, **120Hz Split-Screen & Multi-Resume**, **System-Level 4D Vibrate / Hunting / Trigger Vision**, **Disable `FLAG_SECURE`**, **Bypass ADB Anti-Brushing & Low-Battery Nags**, and **Volume Lock (Max/Mute)**.
    -   **24 GB Extended RAM (ZRAM) Slider** (`1–24 GB`), SystemUI Hz Toggle, Resolution Changer, VoNR & 5G Debug, Side Key Extra Actions & Region Unmasks.
-   **📷 Camera (`com.android.camera`) & Face Unlock (`com.zte.faceverify`)**:
    -   100x Zoom, 1920fps Slow-Motion, Live Photo & RGB Selfie Flash, **Thermal & Low-Battery Bypass**, and **Pro/Street/RAW/Astro/AI Moon/Hitchcock/Multi-Record/4K120/8K/Shutter Mute/Debug** modes.
    -   Face Unlock Max Brightness, Low-Light Screen Fill-Light & Hide Under-Display Camera Ring Animation.
-   **⌨️ KeyMap/PluginTrigger, Dual Apps, Screenshot/Recorder & RGB Light**:
    -   KeyMapCenter **1.0x–5.0x** Mouse Sensitivity, Unlimited Macro Steps, Local KeyMouse, 64 Key Slots & Continuous Click.
    -   **Dual Apps (`com.zte.cn.doubleapp`)**: Clone any installed app with no count limit or blacklists.
    -   **Screenshot & Recorder (`com.android.ztescreenshot`)**: Boost built-in screen recorder to **60 FPS / 48 Mbps** and expand scroll screenshot height.
    -   **RGB Colorful Light (`cn.nubia.colorfullight`)**: Unlock hidden lighting types, brightness slider & night mode.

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
    -   Select the scopes for the features you want (`cn.nubia.gameassist`, `cn.nubia.gamelauncher`, `android`, `com.android.systemui`, `com.android.settings`, `com.android.camera`, `com.zte.faceverify`, `cn.nubia.keymapcenter`, `com.zte.game.plugintrigger`, `cn.nubia.gamehelpmodule`, `com.zte.cn.doubleapp`, `com.android.ztescreenshot`, `cn.nubia.colorfullight`).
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

## 🙏 Credits & Third-Party Licenses

Several hook modules in Nubia Toolkit are derived from MIT-licensed open-source projects by **Clenix/Kahraman ([@KahramanEdit](https://github.com/KahramanEdit))** (`Copyright (c) 2026 Clenix/Kahraman`). Huge thanks for his reverse-engineering work for the RedMagic/Nubia community:

- [VolumeLock](https://github.com/KahramanEdit/VolumeLock) — `VolumeLockHook`
- [LivePhotoUnlock](https://github.com/KahramanEdit/LivePhotoUnlock) — `CameraLivePhotoHook`
- [CameraZoomSlowmotionUnlock](https://github.com/KahramanEdit/CameraZoomSlowmotionUnlock) — `CameraZoomSlomoHook`
- [DiabloSuperUnlock](https://github.com/KahramanEdit/DiabloSuperUnlock) — `DiabloSuperResHook`
- [GameStretchUnlock](https://github.com/KahramanEdit/GameStretchUnlock) — `GameStretchHook`, `SplitScreenUnlockHook`
- [GameSpace-Auto-Sync](https://github.com/KahramanEdit/GameSpace-Auto-Sync) — `GameSpaceAutoSyncHook`
- [RedMagic-11-Pro-ZRAM-16GB-RamSlider](https://github.com/KahramanEdit/RedMagic-11-Pro-ZRAM-16GB-RamSlider) — `ZramSliderHook`
- [RedMagic-FaceBrightness](https://github.com/KahramanEdit/RedMagic-FaceBrightness) — `FaceBrightnessHook`
- [RedMagic-Trigger-Unlocker](https://github.com/KahramanEdit/RedMagic-Trigger-Unlocker) — `ShoulderTriggerHook`, `RapidFireHook`, `MacroMouseHook`, `GyroscopeSensitivityHook`
- [RedMagic-GameSpace-CustomMode](https://github.com/KahramanEdit/RedMagic-GameSpace-CustomMode) — `GameSpaceLimitsHook`, `CustomModeFixHook`

See [NOTICE](NOTICE) for full third-party MIT license notices and file mappings.

## ✍️ Author

**Nguyễn Văn Khánh** (KhanhNguyen9872)

-   GitHub: [@KhanhNguyen9872](https://github.com/KhanhNguyen9872)

## 📄 License

This project is licensed under the Apache License 2.0 - see the [LICENSE](LICENSE) and [NOTICE](NOTICE) files for details.
