package io.github.pixelwatchcnenabler.policy

import io.github.pixelwatchcnenabler.config.HookConfig

object RegionPropertyPolicy {
    private val CN_COUNTRY_PROPS = setOf(
        "persist.sys.country",
        "ro.product.locale.region",
        "ro.csc.countryiso_code",
        "ro.csc.country_code",
    )

    private val CN_MARKERS = setOf("cn", "china")

    fun resolveOverride(key: String?, currentValue: String?, config: HookConfig): String? {
        if (key.isNullOrEmpty()) return null

        if (config.spoofRegionProps) {
            when (key) {
                "ro.miui.region" -> return config.regionPreset.isoUpper
                "ro.miui.build.region" -> return "global"
                "ro.boot.hwc", "ro.boot.hwcountry" -> return "GLOBAL"
                in CN_COUNTRY_PROPS -> {
                    val trimmed = currentValue?.trim()?.lowercase()
                    if (trimmed in CN_MARKERS) {
                        return config.regionPreset.isoUpper
                    }
                }
            }
        }

        if (config.spoofSimRegion) {
            when (key) {
                "gsm.sim.operator.iso-country", "gsm.operator.iso-country" -> {
                    return replaceCommaSegments(currentValue) { segment ->
                        if (segment.equals("cn", ignoreCase = true)) config.regionPreset.isoLower else segment
                    }
                }
                "gsm.sim.operator.numeric", "gsm.operator.numeric" -> {
                    return replaceCommaSegments(currentValue) { segment ->
                        if (segment.startsWith("460")) config.regionPreset.mccMnc else segment
                    }
                }
            }
        }

        return null
    }

    private inline fun replaceCommaSegments(
        raw: String?,
        transform: (String) -> String,
    ): String? {
        if (raw.isNullOrBlank()) return null
        var changed = false
        val parts = raw.split(",").map { part ->
            val trimmed = part.trim()
            val mapped = transform(trimmed)
            if (mapped != trimmed) {
                changed = true
            }
            mapped
        }
        return if (changed) parts.joinToString(",") else null
    }
}
