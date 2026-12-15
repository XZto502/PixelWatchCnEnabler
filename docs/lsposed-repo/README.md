# Pixel Watch CN Enabler

Standalone, pure-runtime **LSPosed module** (no system partition mounting and no pre-flashed GMS unlock modules required) that resolves **Google Pixel Watch** & global Wear OS pairing restrictions on Chinese Android ROMs (HyperOS / MIUI, ColorOS, OriginOS, MagicOS, etc., with Magisk / KernelSU / APatch), including the `Requires package com.google.android.wearable.app.cn to be at least...` error.

独立运行的纯内存 **LSPosed 模块**（无需修改/挂载系统分区，也无需预先刷入其他 GMS 解锁模块），用于解决各类国行安卓 ROM 配对 Google Pixel Watch 与国际版 Wear OS 手表时的不兼容提示与区域限制。

- Source & Issue Tracker: <https://github.com/XZto502/PixelWatchCnEnabler>
- Package ID: `io.github.xzto502.pixelwatchcnenabler`
- License: MIT

## Recommended Scopes / 推荐作用域

- `android` (System Framework / 系统框架)
- `com.google.android.apps.wear.companion` (Google Pixel Watch)
- `com.google.android.gms` (Google Play services / Google Play 服务)
- `com.google.android.gsf` (Google Services Framework / Google 服务框架)
- `com.android.vending` (Google Play Store / Google Play 商店)
- `com.fitbit.FitbitMobile` (Fitbit / Google Health, optional / 可选)

## Usage Notes / 使用说明

1. Enable this module in LSPosed Manager, select the recommended scopes, and reboot.
2. Clear storage of **Google Pixel Watch** before pairing, and factory-reset the watch if a previous pairing failed.
3. Keep a Google-accessible VPN active (ensure Google Play services, Pixel Watch, and Fitbit are not bypassed; disable unproxied watch Wi-Fi if needed so watch traffic routes via phone Bluetooth), and disable battery optimization for these apps.
