package io.github.pixelwatchcnenabler.policy

import io.github.pixelwatchcnenabler.config.HookConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FeatureFilterPolicyTest {
    @Test
    fun blocksAllCnFeaturesByDefault() {
        val cfg = HookConfig.DEFAULT
        assertEquals(false, FeatureFilterPolicy.evaluateHasSystemFeature("cn.google.services", cfg))
        assertEquals(false, FeatureFilterPolicy.evaluateHasSystemFeature("cn.google", cfg))
        assertEquals(false, FeatureFilterPolicy.evaluateHasSystemFeature("com.google.android.feature.services_updater", cfg))
        assertEquals(false, FeatureFilterPolicy.evaluateHasSystemFeature("com.google.android.feature.cn", cfg))
        assertTrue(FeatureFilterPolicy.shouldStripFeature("cn.google.services", cfg))
    }

    @Test
    fun leavesNormalFeaturesUntouched() {
        val cfg = HookConfig.DEFAULT
        assertNull(FeatureFilterPolicy.evaluateHasSystemFeature("android.hardware.bluetooth_le", cfg))
        assertNull(FeatureFilterPolicy.evaluateHasSystemFeature(FeatureFilterPolicy.FEATURE_GOOGLE_EXPERIENCE, cfg))
        assertFalse(FeatureFilterPolicy.shouldStripFeature("android.hardware.bluetooth_le", cfg))
    }

    @Test
    fun respectsDisabledToggleAndGoogleExperienceSpoof() {
        val cfg = HookConfig(hideCnFeatures = false, spoofGoogleExperience = true)
        assertNull(FeatureFilterPolicy.evaluateHasSystemFeature("cn.google.services", cfg))
        assertEquals(true, FeatureFilterPolicy.evaluateHasSystemFeature(FeatureFilterPolicy.FEATURE_GOOGLE_EXPERIENCE, cfg))
        assertFalse(FeatureFilterPolicy.shouldStripFeature("cn.google.services", cfg))
    }
}
