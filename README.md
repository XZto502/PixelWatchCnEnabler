# PixelWatchCnEnabler

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

[English](README_EN.md) | 简体中文

一个纯运行时 **LSPosed 模块**（无需挂载或修改任何系统分区，也**无需预先刷入其他 GMS 解锁模块**），用于解决各类**国行安卓 ROM**（如 HyperOS / MIUI、ColorOS、OriginOS、MagicOS 等，配合 Magisk / KernelSU / APatch 等任意 Root + LSPosed 环境）配对 **Google Pixel Watch 系列**及国际版 Wear OS 手表时遇到的兼容性与连接拦截问题。

---

## 解决什么问题？

在国行安卓系统上安装并打开 Google Pixel Watch App 或配对国际版 Wear OS 手表时，常会遇到以下问题：

- 提示不兼容或报错：`Requires package com.google.android.wearable.app.cn to be at least ...`
- 系统内存在 `cn.google`、`cn.google.services`、`com.google.android.feature.services_updater` 等国行 GMS 特征声明，导致 Google Play 服务（`DeviceProperties.isLatchsky` / `isSidewinder`）与 `play-services-wearable` 自动切换至中国版穿戴路由或限制后台能力。
- 系统缺少 `GOOGLE_BUILD`、`GOOGLE_EXPERIENCE`、`EXCHANGE_6_2`、`TURBO_PRELOAD` 等全局 GMS 特性，或因国行区域属性 / 国内运营商标识（`cn` / `460xx`）触发客户端限制。

**PixelWatchCnEnabler** 独立工作在 LSPosed 运行时内存中，不依赖额外系统级挂载模块，也不改写 `/system`、`/product`、`/vendor` 或 OEM 扩展分区。

---

## 功能特性

| Hook 模块 | 作用 |
| :--- | :--- |
| **SystemServerFeatureHook** | 在 `system_server`（`SystemConfig`、`ComputerEngine`、`IPackageManagerBase`、`PackageManagerService`）中屏蔽 `cn.google`、`cn.google.*`、`com.google.android.feature.services_updater`、`com.google.android.feature.CN_GOOGLE_SERVICES` 等国行特性，并确保存在 `android.software.companion_device_setup`。 |
| **AppPackageManagerHook** | 拦截目标应用的 `hasSystemFeature` / `getSystemAvailableFeatures`，屏蔽国行特性并按需解锁 `companion_device_setup`、`GOOGLE_BUILD`、`GOOGLE_EXPERIENCE`、`EXCHANGE_6_2`、`TURBO_PRELOAD`，同时隐藏 `com.google.android.wearable.app.cn`。 |
| **DevicePropertiesHook** | 强制 `com.google.android.gms.common.util.DeviceProperties` 中的 `isLatchsky`、`isSidewinder`、`isWearableWithoutPlayStore` 返回 `false`。 |
| **SystemPropertiesHook** | 在目标谷歌/手表进程内覆写常见国行区域属性（如 `persist.sys.country`、`ro.product.locale.region`、`ro.miui.region`、`ro.boot.hwc` 等）。 |
| **TelephonyHook** | 将国内 SIM / 网络国家码（`cn`）与运营商号段（`460xx`）伪装为所选目标区域预设（`US` / `GB` / `JP` / `TW` / `SG`）。 |
| **内置环境诊断面板** | 无需额外工具，实时检测模块激活状态、国行特征、绑定特性、Wear OS 中国版包状态以及 GMS `Wearable BIND` 服务可达性，并支持一键复制诊断报告。 |

---

## 安装与使用

1. **前置条件**：设备已 Root 并安装正常工作的 **LSPosed**（支持新 XSharedPreferences，API >= 93），且已安装 Google Play 服务与 Google Pixel Watch App。
2. **安装本模块**并在 **LSPosed 管理器** 中启用，勾选以下作用域：
   - **系统框架 (`android`)**
   - **Google Pixel Watch (`com.google.android.apps.wear.companion`)**
   - **Google Play 服务 (`com.google.android.gms`)**
   - **Google 服务框架 (`com.google.android.gsf`)**
   - **Google Play 商店 (`com.android.vending`)**
   - **Fitbit / Google Health (`com.fitbit.FitbitMobile`)**（可选，用于健康同步）
3. **重启手机**，使 `system_server` 作用域生效。
4. 打开本应用，确认首页显示 **「模块已激活」**。
5. 配对前清除 **Google Pixel Watch App** 的全部存储数据（若曾安装过 `com.google.android.wearable.app.cn`，建议卸载；若手表此前配对失败过，请先恢复出厂设置）。
6. 开启可稳定访问 Google 的代理（若通过手机蓝牙代理联网，请确保代理未绕过 `Google Play 服务`、`Google Pixel Watch` 与 `Fitbit`，并按需关闭手表直连未代理的 Wi-Fi）。
7. 在系统设置中为 `Google Play 服务`、`Google Pixel Watch` 与 `Fitbit` 开启自启动并关闭电池优化，确保所需的蓝牙、附近设备、定位与运动健康权限已授予。

---

## 从源码构建

```bash
# 运行单元测试
./gradlew testDebugUnitTest

# 构建 Debug APK
./gradlew assembleDebug

# 构建 Release APK
./gradlew assembleRelease
```

---

## 开源仓库与协议

- GitHub 源码仓库：<https://github.com/XZto502/PixelWatchCnEnabler>
- 模块包名：`io.github.xzto502.pixelwatchcnenabler`
- 开源协议：[MIT License](LICENSE)
