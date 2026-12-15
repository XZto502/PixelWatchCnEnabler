# PixelWatchCnEnabler

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

English | [简体中文](README.md)

A pure runtime **LSPosed module** (no `/system`, `/product`, or `/mi_ext` partition mounting required) that fixes Google Pixel Watch 3 pairing on Chinese Android ROMs (Xiaomi HyperOS / MIUI, ColorOS, OriginOS, etc. with SukiSU Ultra / KernelSU / Magisk), specifically resolving:

> `Requires package com.google.android.wearable.app.cn to be at least ...`

even after flashing `unlock-cn-gms`.

## How It Works

1. **SystemServerFeatureHook**: Strips `cn.google`, `cn.google.*`, `com.google.android.feature.services_updater`, `com.google.android.feature.cn`, and `com.google.android.feature.CN_GOOGLE_SERVICES` from `SystemConfig`, `ComputerEngine`, `IPackageManagerBase`, and `PackageManagerService` in `system_server`, while ensuring `android.software.companion_device_setup` is available.
2. **AppPackageManagerHook**: Filters those CN GMS features in `ApplicationPackageManager`, unlocks Pixel Watch binding features (`android.software.companion_device_setup`, `GOOGLE_BUILD`, `GOOGLE_EXPERIENCE`, `EXCHANGE_6_2`, `TURBO_PRELOAD`), and hides `com.google.android.wearable.app.cn` from `getPackageInfo`, `getApplicationInfo`, `getInstalledPackages`, `queryIntentServices`, and `resolveService` so `play-services-wearable` (`zzjo.zzb()`) and the Pixel Watch app route through `com.google.android.gms`.
3. **DevicePropertiesHook**: Forces `com.google.android.gms.common.util.DeviceProperties.isLatchsky`, `isSidewinder`, and `isWearableWithoutPlayStore` to return `false`.
4. **SystemPropertiesHook & TelephonyHook**: Spoofs HyperOS/CN region properties (`ro.miui.region`, `ro.boot.hwc`, `persist.sys.country`, etc.) and Chinese SIM/network operator signals (`cn` / `460xx`) to the selected region preset (`US`, `GB`, `JP`, `TW`, `SG`) inside Google/Wear apps.
5. **Built-in Diagnostics UI**: Checks LSPosed activation, CN system features, Wear OS China package visibility, `com.google.android.gms.wearable.BIND` service resolution, and lets you copy a full diagnostic report.

## Setup

1. Install **PixelWatchCnEnabler** on a rooted device with **LSPosed** (API >= 93).
2. Enable the module in LSPosed Manager and select these scopes:
   - `android` (System Framework)
   - `com.google.android.apps.wear.companion` (Google Pixel Watch)
   - `com.google.android.gms` (Google Play services)
   - `com.google.android.gsf` (Google Services Framework)
   - `com.android.vending` (Google Play Store)
   - `com.fitbit.FitbitMobile` (optional)
3. Reboot your device.
4. Clear storage of **Google Pixel Watch**, keep a Google-accessible VPN/proxy active, factory-reset the Pixel Watch 3 if a previous pairing failed, and start pairing.

## Build

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
./gradlew assembleRelease
```

## Repository & License

- GitHub: <https://github.com/XZto502/PixelWatchCnEnabler>
- Package ID: `io.github.xzto502.pixelwatchcnenabler`
- License: [MIT](LICENSE)
