# PixelWatchCnEnabler

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

[English](README_EN.md) | 简体中文

一个纯运行时 **LSPosed 模块**（无需修改或挂载系统分区），用于解决国行安卓手机（尤其是 **小米 / 红米 HyperOS**、MIUI、ColorOS、OriginOS 等，配合 SukiSU Ultra / KernelSU / Magisk）配对 **Google Pixel Watch 3** 时，即使刷了 `unlock-cn-gms` 仍提示：

> `Requires package com.google.android.wearable.app.cn to be at least ...`

导致无法连接手表的问题。

---

## 为什么刷了 `unlock-cn-gms` 还是报这个错？

1. **OEM 分区残留**：小米 HyperOS 等系统会把 `cn.google.services`、`cn.google`、`com.google.android.feature.services_updater` 声明放在 `/mi_ext/product/etc/permissions/` 或其他 OEM 分区中，部分系统级模块挂载（或 SukiSU Ultra metamodule 方案）无法完全覆盖这些路径。
2. **GMS 内部直接判定国行特征**：`play-services-basement` 中的 `DeviceProperties.isLatchsky()` 与 `isSidewinder()` 会直接查询上述系统特征；`play-services-wearable` 中的 `zzjo.zzb()` 会检测是否安装了 `com.google.android.wearable.app.cn`（Wear OS 中国版），一旦命中就会把 Wearable 服务绑定从 `com.google.android.gms` 切走。
3. **HyperOS 区域属性与国内运营商信号**：`ro.miui.region=CN`、`ro.boot.hwc=CN`、`persist.sys.country=CN` 以及国内 SIM 卡的 `cn` / `460xx` 信号也会触发谷歌手表 App 与 GMS 的国行分支逻辑。

**PixelWatchCnEnabler** 通过 LSPosed 在内存中直接拦截这些判定，无需改动 `/system`、`/product` 或 `/mi_ext` 分区。

---

## 功能特性

| Hook 模块 | 作用 |
| :--- | :--- |
| **SystemServerFeatureHook** | 在 `system_server`（`SystemConfig`、`ComputerEngine`、`IPackageManagerBase`、`PackageManagerService`）中屏蔽 `cn.google`、`cn.google.*`、`com.google.android.feature.services_updater`、`com.google.android.feature.CN_GOOGLE_SERVICES` 等国行特性，并确保存在 `android.software.companion_device_setup`。 |
| **AppPackageManagerHook** | 拦截目标应用的 `hasSystemFeature` / `getSystemAvailableFeatures`，屏蔽国行特性并解锁 Pixel Watch 绑定所需的 `companion_device_setup`、`GOOGLE_BUILD`、`GOOGLE_EXPERIENCE`、`EXCHANGE_6_2`、`TURBO_PRELOAD`，同时隐藏 `com.google.android.wearable.app.cn`。 |
| **DevicePropertiesHook** | 强制 `com.google.android.gms.common.util.DeviceProperties` 中的 `isLatchsky`、`isSidewinder`、`isWearableWithoutPlayStore` 返回 `false`。 |
| **SystemPropertiesHook** | 在目标谷歌/手表进程内覆写 `ro.miui.region`、`ro.miui.build.region`、`ro.boot.hwc`、`persist.sys.country` 等国行属性。 |
| **TelephonyHook** | 将国内 SIM / 网络国家码（`cn`）与运营商号段（`460xx`）伪装为所选目标区域预设（`US` / `GB` / `JP` / `TW` / `SG`）。 |
| **内置环境诊断面板** | 无需额外工具，实时检测模块激活状态、系统特征残留、Wear OS 中国版包状态、GMS Wearable BIND 服务是否可达，并支持一键复制诊断报告。 |

---

## 安装与配对步骤

1. 确保手机已 Root（SukiSU Ultra / KernelSU / Magisk）并已安装正常工作的 **LSPosed**（需支持新 XSharedPreferences，API >= 93）。
2. 安装 **PixelWatchCnEnabler** APK。
3. 打开 **LSPosed 管理器** -> **模块** -> 启用 **Pixel Watch 国行解锁**，勾选以下作用域：
   - **系统框架 (`android`)**
   - **Google Pixel Watch (`com.google.android.apps.wear.companion`)**
   - **Google Play 服务 (`com.google.android.gms`)**
   - **Google 服务框架 (`com.google.android.gsf`)**
   - **Google Play 商店 (`com.android.vending`)**
   - **Fitbit (`com.fitbit.FitbitMobile`)**（可选）
4. **重启手机**（或先强行停止 Google Play 服务与 Pixel Watch App，建议直接重启使 `system_server` 生效）。
5. 打开本应用，确认顶部显示 **「LSPosed 模块已激活」**。
6. 在系统设置中进入 **Google Pixel Watch** 应用 -> **清除全部数据**（如果之前安装过 `com.google.android.wearable.app.cn` 且不再需要，建议卸载）。
7. 开启可稳定访问 Google 的网络代理/VPN，确保蓝牙与定位已开启。
8. 若 Pixel Watch 3 之前曾配对失败过，请先将手表 **恢复出厂设置**，再打开 Google Pixel Watch App 开始配对。

### HyperOS 后台保活建议

配对成功后，建议在小米系统设置中为以下应用开启 **自启动** 并设为 **省电策略：无限制**，防止断连或收不到通知：
- `Google Play 服务`
- `Google Pixel Watch`
- `Fitbit`

---

## 从源码构建

```bash
# 运行单元测试
./gradlew testDebugUnitTest

# 构建 Debug APK
./gradlew assembleDebug

# 构建 Release APK（未签名）
./gradlew assembleRelease
```

---

## 常见问题

- **Q：我已经装过 `com.google.android.wearable.app.cn` 了怎么办？**  
  A：模块开启「隐藏 Wear OS 中国版包名」后会在运行时屏蔽它；但仍建议直接卸载 `com.google.android.wearable.app.cn` 并清除 Pixel Watch App 数据后再配对。
- **Q：会修改系统分区或导致无法开机吗？**  
  A：不会。本模块完全在 LSPosed 运行时内存中工作，且 `system_server` 仅安装轻量的特性过滤 Hook，不挂载也不改写任何系统文件。

## 开源仓库与协议

- GitHub 源码仓库：<https://github.com/XZto502/PixelWatchCnEnabler>
- 模块包名：`io.github.xzto502.pixelwatchcnenabler`
- 开源协议：[MIT License](LICENSE)
