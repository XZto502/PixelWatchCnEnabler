package io.github.pixelwatchcnenabler.xposed.hooks

import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam
import io.github.pixelwatchcnenabler.xposed.HookConfigLoader
import io.github.pixelwatchcnenabler.xposed.HookLogger

object DevicePropertiesHook {
    private const val DEVICE_PROPERTIES_CLASS = "com.google.android.gms.common.util.DeviceProperties"
    private val TARGET_METHODS = listOf(
        "isLatchsky",
        "isSidewinder",
        "isWearableWithoutPlayStore",
    )

    fun install(lpparam: LoadPackageParam) {
        val clazz = XposedHelpers.findClassIfExists(DEVICE_PROPERTIES_CLASS, lpparam.classLoader) ?: return
        val hostPkg = lpparam.packageName
        for (methodName in TARGET_METHODS) {
            runCatching {
                XposedBridge.hookAllMethods(
                    clazz,
                    methodName,
                    object : XC_MethodHook() {
                        override fun afterHookedMethod(param: MethodHookParam) {
                            val config = HookConfigLoader.get()
                            if (!config.hookDeviceProperties) return
                            if (param.result == true) {
                                param.result = false
                                HookLogger.verbose(
                                    config.verboseLogging,
                                    "devprops_${hostPkg}_$methodName",
                                    "[$hostPkg] DeviceProperties.$methodName() -> false",
                                )
                            }
                        }
                    },
                )
            }.onFailure {
                HookLogger.error("Failed to hook DeviceProperties.$methodName in $hostPkg", it)
            }
        }
    }
}
