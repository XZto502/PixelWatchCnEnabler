# Contributing to PixelWatchCnEnabler

Contributions, bug reports, and pull requests are welcome under the [MIT License](LICENSE).

## Reporting Issues

When opening an issue for a pairing failure or ROM compatibility problem, please include:

1. **In-App Diagnostic Report**: Open **PixelWatchCnEnabler**, tap **Copy Report**, and paste it into the issue.
2. **LSPosed / Logcat Logs**: Enable **Verbose Hook Logging** in the app, reproduce the issue, and attach logs filtered by `PixelWatchCN`.
3. **Device & ROM Info**: Phone model, HyperOS / ROM version, root solution (SukiSU Ultra / KernelSU / Magisk), and LSPosed variant/version.

## Development & Testing

- Keep pure decision logic in `policy/` and `config/` free of Android framework dependencies so it stays covered by fast JUnit 4 tests (`./gradlew testDebugUnitTest`).
- Never add `SystemProperties`, `TelephonyManager`, or `getPackageInfo` spoofing hooks into `system_server` (`android`) to avoid bootloops.
- Run `./gradlew testDebugUnitTest assembleDebug assembleRelease` before submitting a PR.
