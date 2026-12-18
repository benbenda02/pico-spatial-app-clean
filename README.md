# 配电房巡检助手

[English](README.md) | [简体中文](README_zh.md)

A PICO Space Program 2026 entry for PICO OS 6, built with the PICO Spatial SDK: a multi-window distribution-room inspection workbench plus a 3D distribution room scene.

## Overview

This app is a distribution-room inspection assistant. The main window is a device ledger (4 sample devices); side windows hold the inspection checklist (12 hazards + AI recognition) and hazard registration with report generation. A "3D 配电房" entry opens a SpatialView that loads the real distribution room scene (6 equipment models, two rows) built for the competition.

![Screenshot](.github/screenshot.jpeg)

## Features

- **Inspection Workbench**: device ledger, 12-item hazard checklist, hazard registration and one-tap report generation
- **3D Distribution Room**: a real distribution room scene (switchgear, transformer, cabinets) loaded in a SpatialView
- **AI Recognition**: photo-based hazard detection (Agnes model, API key entered on device, falls back to manual checking)
- **Multi-window Layout**: main window with left/right subwindows, built on the Spatial SDK design library

## Requirements

To build and run this project, configure your development environment by following the official PICO Spatial SDK setup guide:

- [PICO Spatial SDK Setup Guide (Outside Chinese Mainland)](https://developer.picoxr.com/document/spatial-sdk/set-up-development-environment/)
- [PICO Spatial SDK Setup Guide (Chinese Mainland)](https://developer-cn.picoxr.com/document/spatial-sdk/set-up-development-environment/)

## Getting Started

### 1. Clone the Repository

```bash
git clone <repository-url>
cd pico-spatial-app-clean
```

### 2. Open in Android Studio

Launch Android Studio, select **Open an Existing Project**, and choose the `Physics` directory.

### 3. Run the App

#### On Emulator

1. Open **Device Manager** (toolbar or **Tools > Device Manager**)
2. Click **Add a new device** > **Create a PICO Emulator**
3. Start the emulator from **Device Manager**
4. Click **Run 'app'** to launch the app

#### On Physical Device

1. Connect your PICO device to your development machine
2. Enable **USB Debugging** on the device
3. Click **Run 'app'** to deploy directly to your device

## Project Structure

This project follows a modular architecture to separate application logic from 3D resources:

```txt
pico-spatial-app-clean/
├── app/                                  # Main application module
│   └── src/main/
│       ├── java/com/pico/spatial/sample/physics/ # Kotlin source files
│       │   ├── Main.kt                     # App entry point: sets up the UI container and loads assets
│       │   ├── data/                       # Data management
│       │   │   ├── AssetBundle.kt          # Async loading of 3D scene bundles
│       │   │   ├── InspectionData.kt       # Inspection catalog: devices, hazards, advice
│       │   │   ├── AiRecognition.kt        # AI photo recognition wiring
│       │   │   └── SamplePhoto.kt          # Bundled demo photo
│       │   ├── platform/                   # Platform-specific implementations
│       │   └── ui/                         # UI components and ViewModel
│       │       ├── MainScreen.kt           # Inspection workbench + 3D room entry
│       │       ├── DistributionRoomView.kt # SpatialView loading the distribution room
│       │       └── InspectionViewModel.kt  # Inspection state and AI coordination
│       ├── assets/                         # App assets
│       ├── res/                            # Android resources
│       └── AndroidManifest.xml             # App manifest with Spatial component declarations
├── editor-asset/                         # 3D resources and physics scene definitions
│   └── src/main/res3d/Sample_physics/    # Spatial Editor physics project
├── gradle/                               # Gradle dependencies and scripts
├── build.gradle.kts                      # Root build configuration
└── settings.gradle.kts                   # Project settings and SDK configuration
```

## Prebuilt Spatial Bundle

The spatial scene ships prebuilt as `app/src/main/assets/editor-asset.bundle`. No Spatial Editor and no editor-asset module are required: clone, open in Android Studio (or run the Gradle wrapper / GitHub Actions), and build the `app` module directly.

## Learning Resources

To deepen your understanding of spatial app development, explore the resources on our official developer websites:

- [PICO Developer Website (Outside Chinese Mainland)](https://developer.picoxr.com/)
- [PICO Developer Website (Chinese Mainland)](https://developer-cn.picoxr.com/)

## License

© 2026 PICO. The project's source code is licensed under the [Apache 2.0 License](LICENSE.txt). All assets, including textures, 3D models, audio, and others, are licensed via [Creative Commons BY 4.0](https://creativecommons.org/licenses/by/4.0/).

## Support

For questions, issues, or feature requests, please contact us through the [PICO Developer Support Portal](https://picodevsupport.freshdesk.com/support/home) and submit a ticket.

---

Developed for the PICO Space Program 2026 competition


## 最终完美版（V1.0.1 备用分支 perfect/final-v1）

![Poster](docs/assets/poster.jpg)

- 完成进度条与百分比、2560x1440 海报/截图、1024x1024 图标（docs/assets/）。
- 预打包 bundle（约 11 MB），无编辑器依赖，克隆即可构建；CI 构建前校验 bundle 且确认无 editor-asset。
- 方案与重交记录见 [docs/PERFECT_PLAN.md](docs/PERFECT_PLAN.md)。
