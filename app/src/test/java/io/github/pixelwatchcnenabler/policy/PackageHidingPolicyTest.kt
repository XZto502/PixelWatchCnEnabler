package io.github.pixelwatchcnenabler.policy

import io.github.pixelwatchcnenabler.config.HookConfig
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PackageHidingPolicyTest {
    @Test
    fun hidesWearCnPackageWhenEnabled() {
        assertTrue(PackageHidingPolicy.shouldHidePackage("com.google.android.wearable.app.cn", HookConfig.DEFAULT))
        assertFalse(PackageHidingPolicy.shouldHidePackage("com.google.android.gms", HookConfig.DEFAULT))
        assertFalse(PackageHidingPolicy.shouldHidePackage("com.google.android.wearable.app", HookConfig.DEFAULT))
    }

    @Test
    fun doesNotHideWhenDisabled() {
        val cfg = HookConfig(hideWearCnPackage = false)
        assertFalse(PackageHidingPolicy.shouldHidePackage("com.google.android.wearable.app.cn", cfg))
    }
}
