package io.github.pixelwatchcnenabler.xposed.hooks

import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam
import io.github.pixelwatchcnenabler.policy.RegionPropertyPolicy
import io.github.pixelwatchcnenabler.xposed.HookConfigLoader
import io.github.pixelwatchcnenabler.xposed.HookLogger

object SystemPropertiesHook {
    fun install(lpparam: LoadPackageParam) {
        val spClass = XposedHelpers.findClassIfExists("android.os.SystemProperties", lpparam.classLoader) ?: return
        val hostPkg = lpparam.packageName

        runCatching {
            XposedBridge.hookAllMethods(
                spClass,
                "get",
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        val key = param.args.firstOrNull() as? String ?: return
                        val current = param.result as? String
                        val config = HookConfigLoader.get()
                        val override = RegionPropertyPolicy.resolveOverride(key, current, config) ?: return
                        param.result = override
                        HookLogger.verbose(
                            config.verboseLogging,
                            "sysprop_${hostPkg}_$key",
                            "[$hostPkg] SystemProperties.get($key): '$current' -> '$override'",
                        )
                    }
                },
            )
        }.onFailure {
            HookLogger.error("Failed to hook SystemProperties.get in $hostPkg", it)
        }
    }
}
