package io.github.pixelwatchcnenabler.policy

import io.github.pixelwatchcnenabler.config.HookConfig

object FeatureFilterPolicy {
    val BLOCKED_CN_FEATURES: Set<String> = setOf(
        "cn.google.services",
        "cn.google",
        "com.google.android.feature.services_updater",
        "com.google.android.feature.cn",
    )

    const val FEATURE_GOOGLE_EXPERIENCE = "com.google.android.feature.GOOGLE_EXPERIENCE"

    fun evaluateHasSystemFeature(featureName: String?, config: HookConfig): Boolean? {
        if (featureName.isNullOrEmpty()) return null
        if (config.hideCnFeatures && featureName in BLOCKED_CN_FEATURES) {
            return false
        }
        if (config.spoofGoogleExperience && featureName == FEATURE_GOOGLE_EXPERIENCE) {
            return true
        }
        return null
    }

    fun shouldStripFeature(featureName: String?, config: HookConfig): Boolean {
        if (featureName.isNullOrEmpty()) return false
        return config.hideCnFeatures && featureName in BLOCKED_CN_FEATURES
    }
}
