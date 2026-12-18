# 配电房巡检助手

[English](README.md) | [简体中文](README_zh.md)

配电房巡检助手是 PICO Space Program 2026 参赛作品，基于 PICO OS 6 与 PICO Spatial SDK：多窗口配电房巡检工作台 + 3D 配电房场景。

## 概览

本应用是配电房巡检助手。主窗口为设备台账（4 台示例设备），两侧子窗口分别是巡检清单（12 项隐患 + AI 识别）与隐患登记及报告生成；主窗口的“3D 配电房”入口打开 SpatialView，加载真实配电房场景（6 个设备模型，两排摆位）。

![Screenshot](.github/screenshot.jpeg)

## 功能特性

- **巡检工作台**：设备台账、12 项隐患清单、隐患登记与一键生成巡检报告
- **3D 配电房**：真实配电房场景（开关柜、变压器、补偿柜等），由 SpatialView 加载展示
- **AI 识别**：照片隐患识别（Agnes 模型，Key 由使用者在设备上现填，失败回落人工勾选）
- **多窗口布局**：主窗口 + 左右子窗口，基于 Spatial SDK 设计库

## 环境要求

构建和运行本项目前，请参照 PICO Spatial SDK 官方文档完成开发环境配置：

- [PICO Spatial SDK 环境配置指南（中国大陆）](https://developer-cn.picoxr.com/document/spatial-sdk/set-up-development-environment/)
- [PICO Spatial SDK 环境配置指南（非中国大陆）](https://developer.picoxr.com/document/spatial-sdk/set-up-development-environment/)

## 快速开始

### 1. 克隆项目

```bash
git clone <repository-url>
cd pico-spatial-app-clean
```

### 2. 在 Android Studio 中打开项目

启动 Android Studio，选择 **Open an Existing Project**，然后选择 `Physics` 目录。

### 3. 运行项目

#### 在模拟器上运行

1. 打开 **Device Manager**（可通过工具栏或 **Tools > Device Manager** 进入）
2. 点击 **Add a new device** > **Create a PICO Emulator**
3. 在 **Device Manager** 中启动模拟器
4. 点击 **Run 'app'** 启动应用

#### 在物理设备上运行

1. 将 PICO 设备连接至开发机
2. 在设备上启用 **USB 调试（USB Debugging）**
3. 点击 **Run 'app'** 将应用直接部署到设备

## 项目结构

本项目采用模块化架构，将应用逻辑与 3D 资源分离：

```txt
pico-spatial-app-clean/
├── app/                                  # 主应用模块
│   └── src/main/
│       ├── java/com/pico/spatial/sample/physics/ # Kotlin 源代码
│       │   ├── Main.kt                     # 应用入口：初始化 UI 容器并加载资源
│       │   ├── data/                       # 数据管理
│       │   │   ├── AssetBundle.kt          # 异步加载 3D 场景包
│       │   │   ├── InspectionData.kt       # 巡检目录：设备、隐患、建议
│       │   │   ├── AiRecognition.kt        # AI 照片识别接线
│       │   │   └── SamplePhoto.kt          # 打包的演示照片
│       │   ├── platform/                   # 平台相关实现
│       │   └── ui/                         # UI 组件与 ViewModel
│       │       ├── MainScreen.kt           # 巡检工作台 + 3D 配电房入口
│       │       ├── DistributionRoomView.kt # 加载配电房场景的 SpatialView
│       │       └── InspectionViewModel.kt  # 巡检状态管理与 AI 协调
│       ├── assets/                         # 应用资源
│       ├── res/                            # Android 资源
│       └── AndroidManifest.xml             # 包含 Spatial 组件声明的应用清单
├── editor-asset/                         # 3D 资源与物理场景定义
│   └── src/main/res3d/Sample_physics/    # Spatial Editor 物理项目
├── gradle/                               # Gradle 依赖与构建脚本
├── build.gradle.kts                      # 根构建配置
└── settings.gradle.kts                   # 项目设置与 SDK 配置
```

## 编辑 3D 资源

如需修改或扩展本项目的 3D 资源，请按以下步骤操作：

1. 在 Android Studio 中展开 **editor-asset** 模块
2. 导航至 **res3d/Sample_physics/ModelView**
3. 点击右上角的 **Open in Editor** 启动 PICO Spatial Editor
4. 在编辑器中调整配电房场景布局或添加新的设备模型

![Spatial Editor](.github/editor.png)

## 学习资源

深入了解空间应用开发，欢迎访问官方开发者网站获取完整资源：

- [PICO 开发者网站（中国大陆）](https://developer-cn.picoxr.com/)
- [PICO 开发者网站（非中国大陆）](https://developer.picoxr.com/)

## 许可证

© 2026 PICO。本项目的源代码依据 [Apache 2.0 License](LICENSE.txt) 协议开源。本项目的美术资产（包括但不限于纹理、3D 模型和音频）基于 [Creative Commons BY 4.0](https://creativecommons.org/licenses/by/4.0/) 授权。

## 支持

如有任何问题、疑惑或功能建议，欢迎通过 [PICO 开发者支持门户](https://picodevsupport.freshdesk.com/support/home) 提交工单与我们联系。

---

为 PICO Space Program 2026 比赛开发


## 最终完美版（V1.0.1 备用分支 perfect/final-v1）

![Poster](docs/assets/poster.jpg)

- 完成进度条与百分比、2560x1440 海报/截图、1024x1024 图标（docs/assets/）。
- 预打包 bundle（约 11 MB），无编辑器依赖，克隆即可构建；CI 构建前校验 bundle 且确认无 editor-asset。
- 方案与重交记录见 [docs/PERFECT_PLAN.md](docs/PERFECT_PLAN.md)。
