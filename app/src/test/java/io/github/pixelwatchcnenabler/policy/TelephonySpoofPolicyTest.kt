package io.github.pixelwatchcnenabler.policy

import io.github.pixelwatchcnenabler.config.HookConfig
import io.github.pixelwatchcnenabler.config.RegionPreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TelephonySpoofPolicyTest {
    @Test
    fun spoofsChineseOrBlankCountryIso() {
        val cfg = HookConfig(regionPreset = RegionPreset.GB)
        assertEquals("gb", TelephonySpoofPolicy.overrideCountryIso("cn", cfg))
        assertEquals("gb", TelephonySpoofPolicy.overrideCountryIso("CN", cfg))
        assertEquals("gb", TelephonySpoofPolicy.overrideCountryIso("", cfg))
        assertNull(TelephonySpoofPolicy.overrideCountryIso("us", cfg))
    }

    @Test
    fun spoofsChineseMccMncAndCarrierNames() {
        val cfg = HookConfig(regionPreset = RegionPreset.US)
        assertEquals("310260", TelephonySpoofPolicy.overrideOperatorNumeric("46002", cfg))
        assertNull(TelephonySpoofPolicy.overrideOperatorNumeric("310260", cfg))
        assertEquals("T-Mobile", TelephonySpoofPolicy.overrideOperatorName("中国移动", cfg))
        assertEquals("T-Mobile", TelephonySpoofPolicy.overrideOperatorName("China Unicom", cfg))
        assertNull(TelephonySpoofPolicy.overrideOperatorName("Verizon", cfg))
    }
}
