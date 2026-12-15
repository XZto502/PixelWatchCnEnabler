# Pixel Watch CN Enabler

Pure runtime **LSPosed module** (no `/system`, `/product`, or `/mi_ext` partition mounting required) that resolves Google Pixel Watch 3 pairing & GMS restrictions on Chinese Android ROMs (Xiaomi HyperOS / MIUI, ColorOS, OriginOS, etc. with SukiSU Ultra / KernelSU / Magisk), including the `Requires package com.google.android.wearable.app.cn to be at least...` error.

- Source & Issue Tracker: <https://github.com/XZto502/PixelWatchCnEnabler>
- Package ID: `io.github.xzto502.pixelwatchcnenabler`
- License: MIT

## Recommended Scopes

- `android` (System Framework)
- `com.google.android.apps.wear.companion` (Google Pixel Watch)
- `com.google.android.gms` (Google Play services)
- `com.google.android.gsf` (Google Services Framework)
- `com.android.vending` (Google Play Store)
- `com.fitbit.FitbitMobile` (Fitbit / Google Health, optional)

## Usage Notes

1. Enable this module in LSPosed Manager, select the recommended scopes, and reboot.
2. Clear storage of **Google Pixel Watch** before pairing, and factory-reset the watch if a previous pairing failed.
3. Keep a Google-accessible VPN active (Android `VpnService` mode or `TPROXY`; disable watch Wi-Fi if needed so watch traffic routes through phone Bluetooth).
