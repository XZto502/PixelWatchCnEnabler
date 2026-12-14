package io.github.pixelwatchcnenabler.xposed.hooks

import android.content.pm.FeatureInfo
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam
import io.github.pixelwatchcnenabler.policy.FeatureFilterPolicy
import io.github.pixelwatchcnenabler.xposed.HookConfigLoader
import io.github.pixelwatchcnenabler.xposed.HookLogger

object SystemServerFeatureHook {
    private val PM_CLASSES = listOf(
        "com.android.server.pm.ComputerEngine",
        "com.android.server.pm.IPackageManagerBase",
        "com.android.server.pm.PackageManagerService",
    )

    fun install(lpparam: LoadPackageParam) {
        hookSystemConfig(lpparam.classLoader)
        PM_CLASSES.forEach { className ->
            hookPackageManagerServerClass(lpparam.classLoader, className)
        }
    }

    private fun hookSystemConfig(classLoader: ClassLoader) {
        runCatching {
            val clazz = XposedHelpers.findClassIfExists("com.android.server.SystemConfig", classLoader) ?: return
            XposedBridge.hookAllMethods(
                clazz,
                "getAvailableFeatures",
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        val config = HookConfigLoader.get()
                        if (!config.hideCnFeatures) return
                        @Suppress("UNCHECKED_CAST")
                        val map = param.result as? MutableMap<String, FeatureInfo> ?: return
                        val toRemove = map.keys.filter { FeatureFilterPolicy.isBlockedCnFeature(it) }
                        if (toRemove.isNotEmpty()) {
                            for (feature in toRemove) {
                                map.remove(feature)
                            }
                            HookLogger.verbose(
                                config.verboseLogging,
                                "sysconfig_removed",
                                "SystemConfig.getAvailableFeatures stripped $toRemove",
                            )
                        }
                    }
                },
            )
        }.onFailure {
            HookLogger.error("Failed to hook SystemConfig.getAvailableFeatures", it)
        }
    }

    private fun hookPackageManagerServerClass(classLoader: ClassLoader, className: String) {
        runCatching {
            val clazz = XposedHelpers.findClassIfExists(className, classLoader) ?: return
            XposedBridge.hookAllMethods(
                clazz,
                "hasSystemFeature",
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        val featureName = param.args.firstOrNull() as? String ?: return
                        val config = HookConfigLoader.get()
                        val override = FeatureFilterPolicy.evaluateHasSystemFeature(
                            featureName,
                            config,
                            isSystemServer = true,
                        ) ?: return
                        param.result = override
                        HookLogger.verbose(
                            config.verboseLogging,
                            "sys_has_feature_$featureName",
                            "$className.hasSystemFeature($featureName) -> $override",
                        )
                    }
                },
            )

            XposedBridge.hookAllMethods(
                clazz,
                "getSystemAvailableFeatures",
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        val config = HookConfigLoader.get()
                        val toInject = FeatureFilterPolicy.featuresToInject(config, isSystemServer = true)
                        if (!config.hideCnFeatures && toInject.isEmpty()) return
                        val result = param.result ?: return
                        filterParceledListSlice(result, classLoader, config, toInject)?.let {
                            param.result = it
                        }
                    }
                },
            )
        }.onFailure {
            HookLogger.error("Failed to hook $className in system_server", it)
        }
    }

    private fun filterParceledListSlice(
        slice: Any,
        classLoader: ClassLoader,
        config: io.github.pixelwatchcnenabler.config.HookConfig,
        toInject: Set<String>,
    ): Any? =
        runCatching {
            @Suppress("UNCHECKED_CAST")
            val list = XposedHelpers.callMethod(slice, "getList") as? List<*> ?: return null
            var changed = false
            val filtered = ArrayList<Any?>(list.size + toInject.size)
            val existingNames = HashSet<String>(list.size)
            for (item in list) {
                val fi = item as? FeatureInfo
                if (fi != null && FeatureFilterPolicy.shouldStripFeature(fi.name, config)) {
                    changed = true
                    continue
                }
                if (fi != null && !fi.name.isNullOrEmpty()) {
                    existingNames.add(fi.name)
                }
                filtered.add(item)
            }
            for (missing in toInject) {
                if (missing !in existingNames) {
                    filtered.add(FeatureInfo().apply { name = missing })
                    changed = true
                }
            }
            if (!changed) return null
            val sliceClass = XposedHelpers.findClassIfExists("android.content.pm.ParceledListSlice", classLoader)
                ?: slice.javaClass
            val ctor = sliceClass.getConstructor(List::class.java)
            HookLogger.verbose(
                config.verboseLogging,
                "sys_get_features",
                "Updated system_server getSystemAvailableFeatures",
            )
            ctor.newInstance(filtered)
        }.getOrNull()
}
