package io.github.pixelwatchcnenabler.policy

import io.github.pixelwatchcnenabler.config.HookConfig
import io.github.pixelwatchcnenabler.config.RegionPreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RegionPropertyPolicyTest {
    @Test
    fun overridesHyperOsAndCnCountryProperties() {
        val cfg = HookConfig(regionPreset = RegionPreset.JP)
        assertEquals("JP", RegionPropertyPolicy.resolveOverride("ro.miui.region", "CN", cfg))
        assertEquals("global", RegionPropertyPolicy.resolveOverride("ro.miui.build.region", "cn", cfg))
        assertEquals("GLOBAL", RegionPropertyPolicy.resolveOverride("ro.boot.hwc", "CN", cfg))
        assertEquals("JP", RegionPropertyPolicy.resolveOverride("persist.sys.country", "CN", cfg))
        assertNull(RegionPropertyPolicy.resolveOverride("persist.sys.country", "US", cfg))
    }

    @Test
    fun replacesDualSimCommaSeparatedChineseValues() {
        val cfg = HookConfig(regionPreset = RegionPreset.US)
        assertEquals("us,gb", RegionPropertyPolicy.resolveOverride("gsm.sim.operator.iso-country", "cn,gb", cfg))
        assertEquals("310260,23415", RegionPropertyPolicy.resolveOverride("gsm.sim.operator.numeric", "46000,23415", cfg))
        assertNull(RegionPropertyPolicy.resolveOverride("gsm.sim.operator.iso-country", "us,gb", cfg))
    }

    @Test
    fun respectsDisabledToggles() {
        val cfg = HookConfig(spoofRegionProps = false, spoofSimRegion = false)
        assertNull(RegionPropertyPolicy.resolveOverride("ro.miui.region", "CN", cfg))
        assertNull(RegionPropertyPolicy.resolveOverride("gsm.sim.operator.iso-country", "cn", cfg))
    }
}
