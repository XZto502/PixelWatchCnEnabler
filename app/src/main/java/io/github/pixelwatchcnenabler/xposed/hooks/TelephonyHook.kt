package io.github.pixelwatchcnenabler.xposed.hooks

import android.telephony.TelephonyManager
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam
import io.github.pixelwatchcnenabler.policy.TelephonySpoofPolicy
import io.github.pixelwatchcnenabler.xposed.HookConfigLoader
import io.github.pixelwatchcnenabler.xposed.HookLogger

object TelephonyHook {
    fun install(lpparam: LoadPackageParam) {
        val tmClass = TelephonyManager::class.java
        val hostPkg = lpparam.packageName

        hookStringMethod(tmClass, "getSimCountryIso", hostPkg) { orig, config ->
            TelephonySpoofPolicy.overrideCountryIso(orig, config)
        }
        hookStringMethod(tmClass, "getNetworkCountryIso", hostPkg) { orig, config ->
            TelephonySpoofPolicy.overrideCountryIso(orig, config)
        }
        hookStringMethod(tmClass, "getSimOperator", hostPkg) { orig, config ->
            TelephonySpoofPolicy.overrideOperatorNumeric(orig, config)
        }
        hookStringMethod(tmClass, "getNetworkOperator", hostPkg) { orig, config ->
            TelephonySpoofPolicy.overrideOperatorNumeric(orig, config)
        }
        hookStringMethod(tmClass, "getSimOperatorName", hostPkg) { orig, config ->
            TelephonySpoofPolicy.overrideOperatorName(orig, config)
        }
        hookStringMethod(tmClass, "getNetworkOperatorName", hostPkg) { orig, config ->
            TelephonySpoofPolicy.overrideOperatorName(orig, config)
        }
    }

    private inline fun hookStringMethod(
        clazz: Class<*>,
        methodName: String,
        hostPkg: String,
        crossinline transform: (String?, io.github.pixelwatchcnenabler.config.HookConfig) -> String?,
    ) {
        runCatching {
            XposedBridge.hookAllMethods(
                clazz,
                methodName,
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        val original = param.result as? String
                        val config = HookConfigLoader.get()
                        val override = transform(original, config) ?: return
                        param.result = override
                        HookLogger.verbose(
                            config.verboseLogging,
                            "telephony_${hostPkg}_$methodName",
                            "[$hostPkg] TelephonyManager.$methodName(): '$original' -> '$override'",
                        )
                    }
                },
            )
        }.onFailure {
            HookLogger.error("Failed to hook TelephonyManager.$methodName in $hostPkg", it)
        }
    }
}
