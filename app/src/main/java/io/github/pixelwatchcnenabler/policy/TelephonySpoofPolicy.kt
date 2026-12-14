package io.github.pixelwatchcnenabler.policy

import io.github.pixelwatchcnenabler.config.HookConfig

object TelephonySpoofPolicy {
    private val CHINESE_CARRIER_MARKERS = listOf(
        "china mobile",
        "china unicom",
        "china telecom",
        "cmcc",
        "cucc",
        "ctcc",
        "cbn",
        "中国移动",
        "中国联通",
        "中国电信",
        "中国广电",
    )

    fun overrideCountryIso(original: String?, config: HookConfig): String? {
        if (!config.spoofSimRegion) return null
        if (original.isNullOrBlank() || original.trim().equals("cn", ignoreCase = true)) {
            return config.regionPreset.isoLower
        }
        return null
    }

    fun overrideOperatorNumeric(original: String?, config: HookConfig): String? {
        if (!config.spoofSimRegion) return null
        val trimmed = original?.trim() ?: return null
        return if (trimmed.startsWith("460")) config.regionPreset.mccMnc else null
    }

    fun overrideOperatorName(original: String?, config: HookConfig): String? {
        if (!config.spoofSimRegion) return null
        return if (isChineseCarrierName(original)) config.regionPreset.carrierName else null
    }

    private fun isChineseCarrierName(name: String?): Boolean {
        if (name.isNullOrBlank()) return false
        val lower = name.trim().lowercase()
        return CHINESE_CARRIER_MARKERS.any { lower.contains(it) }
    }
}
