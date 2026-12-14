package io.github.pixelwatchcnenabler.xposed.hooks

import android.content.pm.ApplicationInfo
import android.content.pm.FeatureInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.content.pm.VersionedPackage
import android.os.Build
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam
import io.github.pixelwatchcnenabler.config.HookConfig
import io.github.pixelwatchcnenabler.policy.FeatureFilterPolicy
import io.github.pixelwatchcnenabler.policy.PackageHidingPolicy
import io.github.pixelwatchcnenabler.xposed.HookConfigLoader
import io.github.pixelwatchcnenabler.xposed.HookLogger

object AppPackageManagerHook {
    fun install(lpparam: LoadPackageParam) {
        val apmClass = XposedHelpers.findClassIfExists(
            "android.app.ApplicationPackageManager",
            lpparam.classLoader,
        ) ?: return

        hookHasSystemFeature(apmClass, lpparam.packageName)
        hookGetSystemAvailableFeatures(apmClass, lpparam.packageName)
        hookPackageLookupThrows(apmClass, lpparam.packageName)
        hookInstalledPackageLists(apmClass, lpparam.packageName)
        hookIntentQueries(apmClass, lpparam.packageName)
    }

    private fun hookHasSystemFeature(apmClass: Class<*>, hostPkg: String) {
        runCatching {
            XposedBridge.hookAllMethods(
                apmClass,
                "hasSystemFeature",
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        val featureName = param.args.firstOrNull() as? String ?: return
                        val config = HookConfigLoader.get()
                        val override = FeatureFilterPolicy.evaluateHasSystemFeature(
                            featureName,
                            config,
                            isSystemServer = false,
                        ) ?: return
                        param.result = override
                        HookLogger.verbose(
                            config.verboseLogging,
                            "apm_feature_${hostPkg}_$featureName",
                            "[$hostPkg] hasSystemFeature($featureName) -> $override",
                        )
                    }
                },
            )
        }.onFailure {
            HookLogger.error("Failed to hook ApplicationPackageManager.hasSystemFeature in $hostPkg", it)
        }
    }

    private fun hookGetSystemAvailableFeatures(apmClass: Class<*>, hostPkg: String) {
        runCatching {
            XposedBridge.hookAllMethods(
                apmClass,
                "getSystemAvailableFeatures",
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        @Suppress("UNCHECKED_CAST")
                        val features = param.result as? Array<FeatureInfo> ?: return
                        val config = HookConfigLoader.get()
                        val toInject = FeatureFilterPolicy.featuresToInject(config, isSystemServer = false)
                        if (!config.hideCnFeatures && toInject.isEmpty()) return

                        val filtered = ArrayList<FeatureInfo>(features.size + toInject.size)
                        val existingNames = HashSet<String>(features.size)
                        var changed = false

                        for (fi in features) {
                            if (FeatureFilterPolicy.shouldStripFeature(fi.name, config)) {
                                changed = true
                                continue
                            }
                            if (!fi.name.isNullOrEmpty()) {
                                existingNames.add(fi.name)
                            }
                            filtered.add(fi)
                        }

                        for (missing in toInject) {
                            if (missing !in existingNames) {
                                filtered.add(FeatureInfo().apply { name = missing })
                                changed = true
                            }
                        }

                        if (changed) {
                            param.result = filtered.toTypedArray()
                            HookLogger.verbose(
                                config.verboseLogging,
                                "apm_get_features_$hostPkg",
                                "[$hostPkg] Updated getSystemAvailableFeatures (count=${filtered.size})",
                            )
                        }
                    }
                },
            )
        }.onFailure {
            HookLogger.error("Failed to hook ApplicationPackageManager.getSystemAvailableFeatures in $hostPkg", it)
        }
    }

    private fun hookPackageLookupThrows(apmClass: Class<*>, hostPkg: String) {
        val methods = listOf(
            "getPackageInfo",
            "getPackageInfoAsUser",
            "getApplicationInfo",
            "getApplicationInfoAsUser",
            "getPackageUid",
            "getPackageUidAsUser",
        )
        for (methodName in methods) {
            runCatching {
                XposedBridge.hookAllMethods(
                    apmClass,
                    methodName,
                    object : XC_MethodHook() {
                        override fun beforeHookedMethod(param: MethodHookParam) {
                            val targetPkg = extractPackageName(param.args.firstOrNull()) ?: return
                            val config = HookConfigLoader.get()
                            if (!PackageHidingPolicy.shouldHidePackage(targetPkg, config)) return
                            param.throwable = PackageManager.NameNotFoundException(targetPkg)
                            HookLogger.verbose(
                                config.verboseLogging,
                                "apm_hide_${hostPkg}_$methodName",
                                "[$hostPkg] $methodName($targetPkg) -> NameNotFoundException",
                            )
                        }
                    },
                )
            }.onFailure {
                HookLogger.error("Failed to hook $methodName in $hostPkg", it)
            }
        }
    }

    private fun hookInstalledPackageLists(apmClass: Class<*>, hostPkg: String) {
        for (methodName in listOf("getInstalledPackages", "getInstalledPackagesAsUser")) {
            runCatching {
                XposedBridge.hookAllMethods(
                    apmClass,
                    methodName,
                    object : XC_MethodHook() {
                        override fun afterHookedMethod(param: MethodHookParam) {
                            @Suppress("UNCHECKED_CAST")
                            val list = param.result as? List<PackageInfo> ?: return
                            val config = HookConfigLoader.get()
                            if (!config.hideWearCnPackage) return
                            val filtered = list.filterNot {
                                PackageHidingPolicy.shouldHidePackage(it.packageName, config)
                            }
                            if (filtered.size != list.size) {
                                param.result = ArrayList(filtered)
                                HookLogger.verbose(
                                    config.verboseLogging,
                                    "apm_list_${hostPkg}_$methodName",
                                    "[$hostPkg] Stripped CN Wear package from $methodName",
                                )
                            }
                        }
                    },
                )
            }.onFailure {
                HookLogger.error("Failed to hook $methodName in $hostPkg", it)
            }
        }

        for (methodName in listOf("getInstalledApplications", "getInstalledApplicationsAsUser")) {
            runCatching {
                XposedBridge.hookAllMethods(
                    apmClass,
                    methodName,
                    object : XC_MethodHook() {
                        override fun afterHookedMethod(param: MethodHookParam) {
                            @Suppress("UNCHECKED_CAST")
                            val list = param.result as? List<ApplicationInfo> ?: return
                            val config = HookConfigLoader.get()
                            if (!config.hideWearCnPackage) return
                            val filtered = list.filterNot {
                                PackageHidingPolicy.shouldHidePackage(it.packageName, config)
                            }
                            if (filtered.size != list.size) {
                                param.result = ArrayList(filtered)
                                HookLogger.verbose(
                                    config.verboseLogging,
                                    "apm_applist_${hostPkg}_$methodName",
                                    "[$hostPkg] Stripped CN Wear package from $methodName",
                                )
                            }
                        }
                    },
                )
            }.onFailure {
                HookLogger.error("Failed to hook $methodName in $hostPkg", it)
            }
        }
    }

    private fun hookIntentQueries(apmClass: Class<*>, hostPkg: String) {
        val queryMethods = listOf(
            "queryIntentServices",
            "queryIntentServicesAsUser",
            "queryIntentActivities",
            "queryIntentActivitiesAsUser",
        )
        for (methodName in queryMethods) {
            runCatching {
                XposedBridge.hookAllMethods(
                    apmClass,
                    methodName,
                    object : XC_MethodHook() {
                        override fun afterHookedMethod(param: MethodHookParam) {
                            @Suppress("UNCHECKED_CAST")
                            val list = param.result as? List<ResolveInfo> ?: return
                            val config = HookConfigLoader.get()
                            if (!config.hideWearCnPackage) return
                            val filtered = list.filterNot { isHiddenResolveInfo(it, config) }
                            if (filtered.size != list.size) {
                                param.result = ArrayList(filtered)
                                HookLogger.verbose(
                                    config.verboseLogging,
                                    "apm_query_${hostPkg}_$methodName",
                                    "[$hostPkg] Filtered CN Wear ResolveInfo from $methodName",
                                )
                            }
                        }
                    },
                )
            }.onFailure {
                HookLogger.error("Failed to hook $methodName in $hostPkg", it)
            }
        }

        for (methodName in listOf("resolveService", "resolveServiceAsUser")) {
            runCatching {
                XposedBridge.hookAllMethods(
                    apmClass,
                    methodName,
                    object : XC_MethodHook() {
                        override fun afterHookedMethod(param: MethodHookParam) {
                            val ri = param.result as? ResolveInfo ?: return
                            val config = HookConfigLoader.get()
                            if (isHiddenResolveInfo(ri, config)) {
                                param.result = null
                                HookLogger.verbose(
                                    config.verboseLogging,
                                    "apm_resolve_${hostPkg}_$methodName",
                                    "[$hostPkg] Nulled CN Wear ResolveInfo in $methodName",
                                )
                            }
                        }
                    },
                )
            }.onFailure {
                HookLogger.error("Failed to hook $methodName in $hostPkg", it)
            }
        }
    }

    private fun isHiddenResolveInfo(ri: ResolveInfo, config: HookConfig): Boolean {
        val pkg = ri.serviceInfo?.packageName ?: ri.activityInfo?.packageName ?: ri.providerInfo?.packageName
        return PackageHidingPolicy.shouldHidePackage(pkg, config)
    }

    private fun extractPackageName(arg: Any?): String? =
        when (arg) {
            is String -> arg
            else -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && arg is VersionedPackage) {
                arg.packageName
            } else {
                null
            }
        }
}
