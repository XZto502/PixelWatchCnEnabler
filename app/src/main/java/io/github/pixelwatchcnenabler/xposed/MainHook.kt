package io.github.pixelwatchcnenabler.xposed

import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodReplacement
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam
import io.github.pixelwatchcnenabler.BuildConfig
import io.github.pixelwatchcnenabler.policy.ScopePolicy
import io.github.pixelwatchcnenabler.xposed.hooks.AppPackageManagerHook
import io.github.pixelwatchcnenabler.xposed.hooks.DevicePropertiesHook
import io.github.pixelwatchcnenabler.xposed.hooks.SystemPropertiesHook
import io.github.pixelwatchcnenabler.xposed.hooks.SystemServerFeatureHook
import io.github.pixelwatchcnenabler.xposed.hooks.TelephonyHook

class MainHook : IXposedHookLoadPackage {
    override fun handleLoadPackage(lpparam: LoadPackageParam) {
        val pkg = lpparam.packageName ?: return
        when (ScopePolicy.classify(pkg, BuildConfig.APPLICATION_ID)) {
            ScopePolicy.TargetKind.SELF -> installSelfStatusHook(lpparam)
            ScopePolicy.TargetKind.SYSTEM_SERVER -> {
                HookLogger.info("Initializing system_server feature hooks")
                SystemServerFeatureHook.install(lpparam)
            }
            ScopePolicy.TargetKind.GOOGLE_OR_WEAR_APP -> {
                HookLogger.info("Initializing hooks for $pkg (process=${lpparam.processName})")
                AppPackageManagerHook.install(lpparam)
                DevicePropertiesHook.install(lpparam)
                SystemPropertiesHook.install(lpparam)
                TelephonyHook.install(lpparam)
            }
        }
    }

    private fun installSelfStatusHook(lpparam: LoadPackageParam) {
        runCatching {
            val clazz = XposedHelpers.findClass(ModuleStatus::class.java.name, lpparam.classLoader)
            XposedHelpers.findAndHookMethod(
                clazz,
                "isModuleActive",
                XC_MethodReplacement.returnConstant(true),
            )
            XposedHelpers.findAndHookMethod(
                clazz,
                "getXposedVersion",
                XC_MethodReplacement.returnConstant(XposedBridge.getXposedVersion()),
            )
        }.onFailure {
            HookLogger.error("Failed to install self-status hook", it)
        }
    }
}
