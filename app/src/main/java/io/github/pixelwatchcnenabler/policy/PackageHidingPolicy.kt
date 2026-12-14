package io.github.pixelwatchcnenabler.policy

import io.github.pixelwatchcnenabler.config.HookConfig

object PackageHidingPolicy {
    const val WEAR_OS_CHINA_PACKAGE = "com.google.android.wearable.app.cn"

    fun shouldHidePackage(packageName: String?, config: HookConfig): Boolean =
        config.hideWearCnPackage && packageName == WEAR_OS_CHINA_PACKAGE
}
