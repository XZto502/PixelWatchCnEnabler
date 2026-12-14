package io.github.pixelwatchcnenabler.config

enum class RegionPreset(
    val isoUpper: String,
    val isoLower: String,
    val mccMnc: String,
    val carrierName: String,
) {
    US("US", "us", "310260", "T-Mobile"),
    GB("GB", "gb", "23415", "Vodafone UK"),
    JP("JP", "jp", "44010", "NTT DOCOMO"),
    TW("TW", "tw", "46692", "Chunghwa Telecom"),
    SG("SG", "sg", "52501", "Singtel");

    companion object {
        fun fromCode(code: String?): RegionPreset {
            if (code.isNullOrBlank()) return US
            return entries.firstOrNull { it.isoUpper.equals(code.trim(), ignoreCase = true) } ?: US
        }
    }
}
