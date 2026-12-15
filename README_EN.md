# PixelWatchCnEnabler

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

English | [简体中文](README.md)

A standalone, pure-runtime **LSPosed module** (no system partition mounting and **no pre-flashed GMS unlock modules required**) that enables pairing and syncing **Google Pixel Watch** and global Wear OS watches on **Chinese Android ROMs** (HyperOS / MIUI, ColorOS, OriginOS, MagicOS, etc., with Magisk / KernelSU / APatch + LSPosed).

## What It Fixes

- Resolves `Requires package com.google.android.wearable.app.cn to be at least ...` and incompatible-device blocks when setting up Google Pixel Watch / global Wear OS companion apps on China-ROM devices.
- Intercepts regional GMS checks at runtime instead of modifying `/system`, `/product`, `/vendor`, or OEM partitions.

## How It Works

1. **SystemServerFeatureHook**: Strips `cn.google`, `cn.google.*`, `com.google.android.feature.services_updater`, `com.google.android.feature.cn`, and `com.google.android.feature.CN_GOOGLE_SERVICES` from `SystemConfig`, `ComputerEngine`, `IPackageManagerBase`, and `PackageManagerService` in `system_server`, while ensuring `android.software.companion_device_setup` is available.
2. **AppPackageManagerHook**: Filters CN GMS features in `ApplicationPackageManager`, unlocks binding features (`android.software.companion_device_setup`, `GOOGLE_BUILD`, `GOOGLE_EXPERIENCE`, `EXCHANGE_6_2`, `TURBO_PRELOAD`), and hides `com.google.android.wearable.app.cn` from `getPackageInfo`, `getApplicationInfo`, `getInstalledPackages`, `queryIntentServices`, and `resolveService` so `play-services-wearable` and companion apps route through `com.google.android.gms`.
3. **DevicePropertiesHook**: Forces `com.google.android.gms.common.util.DeviceProperties.isLatchsky`, `isSidewinder`, and `isWearableWithoutPlayStore` to return `false`.
4. **SystemPropertiesHook & TelephonyHook**: Spoofs China-ROM region properties (`persist.sys.country`, `ro.product.locale.region`, `ro.miui.region`, `ro.boot.hwc`, etc.) and Chinese SIM/network operator signals (`cn` / `460xx`) to the selected region preset (`US`, `GB`, `JP`, `TW`, `SG`) inside Google/Wear apps.
5. **Built-in Diagnostics UI**: Verifies LSPosed activation, system features, Wear OS China package visibility, and `com.google.android.gms.wearable.BIND` service availability, with one-tap diagnostic report export.

## Setup

1. Ensure the device is rooted with **LSPosed** (API >= 93) and has Google Play services + Google Pixel Watch installed.
2. Enable **PixelWatchCnEnabler** in LSPosed Manager and select these scopes:
   - `android` (System Framework)
   - `com.google.android.apps.wear.companion` (Google Pixel Watch)
   - `com.google.android.gms` (Google Play services)
   - `com.google.android.gsf` (Google Services Framework)
   - `com.android.vending` (Google Play Store)
   - `com.fitbit.FitbitMobile` (Fitbit / Google Health, optional)
3. Reboot your device.
4. Clear storage of **Google Pixel Watch** before pairing (and factory-reset the watch if a previous pairing failed).
5. Keep a Google-accessible VPN active (ensure `com.google.android.gms`, `com.google.android.apps.wear.companion`, and `com.fitbit.FitbitMobile` are not bypassed), and disable battery optimizations for those apps.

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
