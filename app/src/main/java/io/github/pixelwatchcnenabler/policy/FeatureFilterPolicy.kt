package io.github.pixelwatchcnenabler.policy

import io.github.pixelwatchcnenabler.config.HookConfig

object FeatureFilterPolicy {
    const val COMPANION_DEVICE_SETUP_FEATURE = "android.software.companion_device_setup"
    const val FEATURE_GOOGLE_BUILD = "com.google.android.feature.GOOGLE_BUILD"
    const val FEATURE_GOOGLE_EXPERIENCE = "com.google.android.feature.GOOGLE_EXPERIENCE"
    const val FEATURE_EXCHANGE_6_2 = "com.google.android.feature.EXCHANGE_6_2"
    const val FEATURE_TURBO_PRELOAD = "com.google.android.feature.TURBO_PRELOAD"

    val BLOCKED_CN_EXACT_FEATURES: Set<String> = setOf(
        "cn.google",
        "cn.google.services",
        "com.google.android.feature.services_updater",
        "com.google.android.feature.cn",
        "com.google.android.feature.CN_GOOGLE_SERVICES",
    )

    val GMS_BINDING_FEATURES: Set<String> = setOf(
        COMPANION_DEVICE_SETUP_FEATURE,
        FEATURE_GOOGLE_BUILD,
        FEATURE_GOOGLE_EXPERIENCE,
        FEATURE_EXCHANGE_6_2,
        FEATURE_TURBO_PRELOAD,
    )

    val SYSTEM_SERVER_UNLOCK_FEATURES: Set<String> = setOf(
        COMPANION_DEVICE_SETUP_FEATURE,
    )

    fun isBlockedCnFeature(featureName: String?): Boolean {
        if (featureName.isNullOrEmpty()) return false
        return featureName in BLOCKED_CN_EXACT_FEATURES || featureName.startsWith("cn.google.")
    }

    fun evaluateHasSystemFeature(
        featureName: String?,
        config: HookConfig,
        isSystemServer: Boolean = false,
    ): Boolean? {
        if (featureName.isNullOrEmpty()) return null
        if (config.hideCnFeatures && isBlockedCnFeature(featureName)) {
            return false
        }
        if (config.unlockBindingFeatures) {
            val targetSet = if (isSystemServer) SYSTEM_SERVER_UNLOCK_FEATURES else GMS_BINDING_FEATURES
            if (featureName in targetSet) {
                return true
            }
        }
        return null
    }

    fun shouldStripFeature(featureName: String?, config: HookConfig): Boolean =
        config.hideCnFeatures && isBlockedCnFeature(featureName)

    fun featuresToInject(config: HookConfig, isSystemServer: Boolean = false): Set<String> {
        if (!config.unlockBindingFeatures) return emptySet()
        return if (isSystemServer) SYSTEM_SERVER_UNLOCK_FEATURES else GMS_BINDING_FEATURES
    }
}
