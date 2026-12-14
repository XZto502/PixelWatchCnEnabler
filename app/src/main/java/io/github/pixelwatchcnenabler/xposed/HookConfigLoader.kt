package io.github.pixelwatchcnenabler.xposed

import de.robv.android.xposed.XSharedPreferences
import io.github.pixelwatchcnenabler.BuildConfig
import io.github.pixelwatchcnenabler.config.HookConfig
import io.github.pixelwatchcnenabler.config.PrefsKeys
import io.github.pixelwatchcnenabler.config.RegionPreset

object HookConfigLoader {
    private const val RELOAD_COOLDOWN_MS = 1_500L

    @Volatile
    private var prefs: XSharedPreferences? = null

    @Volatile
    private var cachedConfig: HookConfig = HookConfig.DEFAULT

    @Volatile
    private var lastReloadMs: Long = 0L

    fun get(): HookConfig {
        val now = System.currentTimeMillis()
        if (prefs != null && now - lastReloadMs < RELOAD_COOLDOWN_MS) {
            return cachedConfig
        }
        return reloadLocked(now)
    }

    @Synchronized
    private fun reloadLocked(now: Long): HookConfig {
        if (prefs != null && now - lastReloadMs < RELOAD_COOLDOWN_MS) {
            return cachedConfig
        }
        lastReloadMs = now
        return runCatching {
            val sp = prefs ?: XSharedPreferences(BuildConfig.APPLICATION_ID, PrefsKeys.PREFS_NAME).also {
                prefs = it
            }
            sp.reload()
            if (!sp.file.canRead()) {
                return@runCatching HookConfig.DEFAULT
            }
            HookConfig(
                hideCnFeatures = sp.getBoolean(PrefsKeys.KEY_HIDE_CN_FEATURES, true),
                hideWearCnPackage = sp.getBoolean(PrefsKeys.KEY_HIDE_WEAR_CN_PACKAGE, true),
                hookDeviceProperties = sp.getBoolean(PrefsKeys.KEY_HOOK_DEVICE_PROPERTIES, true),
                spoofRegionProps = sp.getBoolean(PrefsKeys.KEY_SPOOF_REGION_PROPS, true),
                spoofSimRegion = sp.getBoolean(PrefsKeys.KEY_SPOOF_SIM_REGION, true),
                spoofGoogleExperience = sp.getBoolean(PrefsKeys.KEY_SPOOF_GOOGLE_EXPERIENCE, false),
                verboseLogging = sp.getBoolean(PrefsKeys.KEY_VERBOSE_LOGGING, true),
                regionPreset = RegionPreset.fromCode(sp.getString(PrefsKeys.KEY_REGION_PRESET, RegionPreset.US.isoUpper)),
            )
        }.getOrElse {
            HookConfig.DEFAULT
        }.also {
            cachedConfig = it
        }
    }
}
