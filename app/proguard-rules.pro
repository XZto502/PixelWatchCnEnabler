# Keep LSPosed / Xposed entry point and self-hook status class
-keep class io.github.pixelwatchcnenabler.xposed.MainHook { *; }
-keep class io.github.pixelwatchcnenabler.xposed.ModuleStatus { *; }
-keep class io.github.pixelwatchcnenabler.xposed.** { *; }

-dontwarn de.robv.android.xposed.**
