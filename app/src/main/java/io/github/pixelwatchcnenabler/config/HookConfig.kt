package io.github.pixelwatchcnenabler.config

data class HookConfig(
    val hideCnFeatures: Boolean = true,
    val hideWearCnPackage: Boolean = true,
    val hookDeviceProperties: Boolean = true,
    val spoofRegionProps: Boolean = true,
    val spoofSimRegion: Boolean = true,
    val spoofGoogleExperience: Boolean = false,
    val verboseLogging: Boolean = true,
    val regionPreset: RegionPreset = RegionPreset.US,
) {
    companion object {
        val DEFAULT = HookConfig()
    }
}
