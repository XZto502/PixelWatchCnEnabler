package io.github.pixelwatchcnenabler.policy

import io.github.pixelwatchcnenabler.config.HookConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FeatureFilterPolicyTest {
    @Test
    fun blocksAllCnFeaturesIncludingWildcardCnGooglePrefix() {
        val cfg = HookConfig.DEFAULT
        assertEquals(false, FeatureFilterPolicy.evaluateHasSystemFeature("cn.google.services", cfg))
        assertEquals(false, FeatureFilterPolicy.evaluateHasSystemFeature("cn.google", cfg))
        assertEquals(false, FeatureFilterPolicy.evaluateHasSystemFeature("cn.google.custom_oem", cfg))
        assertEquals(false, FeatureFilterPolicy.evaluateHasSystemFeature("com.google.android.feature.services_updater", cfg))
        assertEquals(false, FeatureFilterPolicy.evaluateHasSystemFeature("com.google.android.feature.cn", cfg))
        assertEquals(false, FeatureFilterPolicy.evaluateHasSystemFeature("com.google.android.feature.CN_GOOGLE_SERVICES", cfg))
        assertTrue(FeatureFilterPolicy.shouldStripFeature("cn.google.services", cfg))
        assertTrue(FeatureFilterPolicy.shouldStripFeature("cn.google.anything", cfg))
    }

    @Test
    fun unlocksPixelWatchAndGmsBindingFeaturesInTargetAppsByDefault() {
        val cfg = HookConfig.DEFAULT
        assertEquals(true, FeatureFilterPolicy.evaluateHasSystemFeature(FeatureFilterPolicy.COMPANION_DEVICE_SETUP_FEATURE, cfg))
        assertEquals(true, FeatureFilterPolicy.evaluateHasSystemFeature(FeatureFilterPolicy.FEATURE_GOOGLE_BUILD, cfg))
        assertEquals(true, FeatureFilterPolicy.evaluateHasSystemFeature(FeatureFilterPolicy.FEATURE_GOOGLE_EXPERIENCE, cfg))
        assertEquals(true, FeatureFilterPolicy.evaluateHasSystemFeature(FeatureFilterPolicy.FEATURE_EXCHANGE_6_2, cfg))
        assertEquals(true, FeatureFilterPolicy.evaluateHasSystemFeature(FeatureFilterPolicy.FEATURE_TURBO_PRELOAD, cfg))
        assertEquals(FeatureFilterPolicy.GMS_BINDING_FEATURES, FeatureFilterPolicy.featuresToInject(cfg, isSystemServer = false))
    }

    @Test
    fun systemServerOnlyUnlocksCompanionDeviceSetup() {
        val cfg = HookConfig.DEFAULT
        assertEquals(
            true,
            FeatureFilterPolicy.evaluateHasSystemFeature(
                FeatureFilterPolicy.COMPANION_DEVICE_SETUP_FEATURE,
                cfg,
                isSystemServer = true,
            ),
        )
        assertNull(
            FeatureFilterPolicy.evaluateHasSystemFeature(
                FeatureFilterPolicy.FEATURE_GOOGLE_BUILD,
                cfg,
                isSystemServer = true,
            ),
        )
        assertEquals(
            setOf(FeatureFilterPolicy.COMPANION_DEVICE_SETUP_FEATURE),
            FeatureFilterPolicy.featuresToInject(cfg, isSystemServer = true),
        )
    }

    @Test
    fun neverFakesHardwareUwbOrArbitraryFeatures() {
        val cfg = HookConfig.DEFAULT
        assertNull(FeatureFilterPolicy.evaluateHasSystemFeature("android.hardware.uwb", cfg))
        assertNull(FeatureFilterPolicy.evaluateHasSystemFeature("android.hardware.bluetooth_le", cfg))
        assertFalse(FeatureFilterPolicy.shouldStripFeature("android.hardware.bluetooth_le", cfg))
    }

    @Test
    fun respectsDisabledToggles() {
        val cfg = HookConfig(hideCnFeatures = false, unlockBindingFeatures = false)
        assertNull(FeatureFilterPolicy.evaluateHasSystemFeature("cn.google.services", cfg))
        assertNull(FeatureFilterPolicy.evaluateHasSystemFeature(FeatureFilterPolicy.FEATURE_GOOGLE_EXPERIENCE, cfg))
        assertNull(FeatureFilterPolicy.evaluateHasSystemFeature(FeatureFilterPolicy.COMPANION_DEVICE_SETUP_FEATURE, cfg))
        assertFalse(FeatureFilterPolicy.shouldStripFeature("cn.google.services", cfg))
        assertTrue(FeatureFilterPolicy.featuresToInject(cfg).isEmpty())
    }
}
