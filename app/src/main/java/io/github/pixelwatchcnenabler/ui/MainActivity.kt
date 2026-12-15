package io.github.pixelwatchcnenabler.ui

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.SharedPreferences
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import com.google.android.material.color.DynamicColors
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import io.github.pixelwatchcnenabler.BuildConfig
import io.github.pixelwatchcnenabler.R
import io.github.pixelwatchcnenabler.config.PrefsKeys
import io.github.pixelwatchcnenabler.config.RegionPreset
import io.github.pixelwatchcnenabler.databinding.ActivityMainBinding
import io.github.pixelwatchcnenabler.diagnostics.EnvironmentDiagnostics

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var modulePrefs: SharedPreferences
    private lateinit var uiPrefs: SharedPreferences
    private var latestReportText: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        uiPrefs = getSharedPreferences(UI_PREFS_NAME, Context.MODE_PRIVATE)
        AppCompatDelegate.setDefaultNightMode(
            uiPrefs.getInt(KEY_THEME_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM),
        )
        DynamicColors.applyToActivityIfAvailable(this)
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        modulePrefs = openModulePrefs()
        bindBottomNav()
        bindConfigControls()
        bindActions()
        refreshAll()
    }

    override fun onResume() {
        super.onResume()
        refreshAll()
    }

    @Suppress("DEPRECATION")
    @SuppressLint("WorldReadableFiles")
    private fun openModulePrefs(): SharedPreferences {
        return try {
            binding.tvPrefsWarning.visibility = View.GONE
            getSharedPreferences(PrefsKeys.PREFS_NAME, Context.MODE_WORLD_READABLE)
        } catch (_: SecurityException) {
            binding.tvPrefsWarning.visibility = View.VISIBLE
            getSharedPreferences(PrefsKeys.PREFS_NAME, Context.MODE_PRIVATE)
        }
    }

    private fun bindBottomNav() {
        binding.bottomNav.setOnItemSelectedListener { item ->
            binding.pageHome.visibility = if (item.itemId == R.id.nav_home) View.VISIBLE else View.GONE
            binding.pageDiagnostics.visibility = if (item.itemId == R.id.nav_diagnostics) View.VISIBLE else View.GONE
            binding.pageSettings.visibility = if (item.itemId == R.id.nav_settings) View.VISIBLE else View.GONE
            true
        }
    }

    private fun bindConfigControls() {
        binding.swHideCnFeatures.isChecked = modulePrefs.getBoolean(PrefsKeys.KEY_HIDE_CN_FEATURES, true)
        binding.swHideWearCn.isChecked = modulePrefs.getBoolean(PrefsKeys.KEY_HIDE_WEAR_CN_PACKAGE, true)
        binding.swHookDeviceProps.isChecked = modulePrefs.getBoolean(PrefsKeys.KEY_HOOK_DEVICE_PROPERTIES, true)
        binding.swSpoofRegionProps.isChecked = modulePrefs.getBoolean(PrefsKeys.KEY_SPOOF_REGION_PROPS, true)
        binding.swSpoofSimRegion.isChecked = modulePrefs.getBoolean(PrefsKeys.KEY_SPOOF_SIM_REGION, true)
        binding.swUnlockBindingFeatures.isChecked = modulePrefs.getBoolean(PrefsKeys.KEY_UNLOCK_BINDING_FEATURES, true)
        binding.swVerboseLogging.isChecked = modulePrefs.getBoolean(PrefsKeys.KEY_VERBOSE_LOGGING, true)

        val switches = listOf(
            binding.swHideCnFeatures to PrefsKeys.KEY_HIDE_CN_FEATURES,
            binding.swHideWearCn to PrefsKeys.KEY_HIDE_WEAR_CN_PACKAGE,
            binding.swHookDeviceProps to PrefsKeys.KEY_HOOK_DEVICE_PROPERTIES,
            binding.swSpoofRegionProps to PrefsKeys.KEY_SPOOF_REGION_PROPS,
            binding.swSpoofSimRegion to PrefsKeys.KEY_SPOOF_SIM_REGION,
            binding.swUnlockBindingFeatures to PrefsKeys.KEY_UNLOCK_BINDING_FEATURES,
            binding.swVerboseLogging to PrefsKeys.KEY_VERBOSE_LOGGING,
        )
        for ((sw, key) in switches) {
            sw.setOnCheckedChangeListener { _, isChecked ->
                modulePrefs.edit().putBoolean(key, isChecked).apply()
                updateRuleStatsAndRegionUi()
            }
        }
    }

    private fun bindActions() {
        binding.btnHomeTopRefresh.setOnClickListener { refreshAll() }
        binding.btnCardRefresh.setOnClickListener { refreshAll() }
        binding.btnDiagTopRefresh.setOnClickListener { refreshAll() }

        val copyListener = View.OnClickListener {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("PixelWatchCnEnabler Diagnostics", latestReportText))
            Toast.makeText(this, R.string.report_copied, Toast.LENGTH_SHORT).show()
        }
        binding.btnHomeCopyReport.setOnClickListener(copyListener)
        binding.btnDiagCopyReport.setOnClickListener(copyListener)

        binding.cardStatRules.setOnClickListener {
            binding.bottomNav.selectedItemId = R.id.nav_settings
        }
        binding.cardStatChecks.setOnClickListener {
            binding.bottomNav.selectedItemId = R.id.nav_diagnostics
        }

        binding.cardHomeRegion.setOnClickListener { showRegionPresetDialog() }
        binding.rowSettingsRegion.setOnClickListener { showRegionPresetDialog() }
        binding.rowThemeMode.setOnClickListener { showThemeModeDialog() }
        binding.rowPairingGuide.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.pref_pairing_guide_title)
                .setMessage(R.string.checklist_body)
                .setPositiveButton(android.R.string.ok, null)
                .show()
        }
        binding.rowAbout.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.pref_about_title)
                .setMessage(R.string.about_body)
                .setPositiveButton(android.R.string.ok, null)
                .show()
        }
    }

    private fun refreshAll() {
        updateRuleStatsAndRegionUi()
        updateThemeModeUi()
        binding.tvAboutSummary.text = getString(R.string.pref_about_summary, BuildConfig.VERSION_NAME)

        val report = EnvironmentDiagnostics.collect(this)
        latestReportText = report.plainTextReport

        if (report.moduleActive) {
            binding.tvStatusTitle.setText(R.string.status_active_title)
            binding.tvStatusSubtitle.text = getString(R.string.status_active_subtitle, report.xposedVersion)
            binding.cardStatus.setCardBackgroundColor(ContextCompat.getColor(this, R.color.hero_ok_bg))
            val fg = ContextCompat.getColor(this, R.color.hero_ok_fg)
            binding.tvStatusTitle.setTextColor(fg)
            binding.tvStatusSubtitle.setTextColor(fg)
            binding.ivHeroWatermark.setImageResource(R.drawable.ic_hero_check)
            binding.ivHeroWatermark.setColorFilter(ContextCompat.getColor(this, R.color.hero_ok_watermark))
        } else {
            binding.tvStatusTitle.setText(R.string.status_inactive_title)
            binding.tvStatusSubtitle.setText(R.string.status_inactive_subtitle)
            binding.cardStatus.setCardBackgroundColor(ContextCompat.getColor(this, R.color.hero_err_bg))
            val fg = ContextCompat.getColor(this, R.color.hero_err_fg)
            binding.tvStatusTitle.setTextColor(fg)
            binding.tvStatusSubtitle.setTextColor(fg)
            binding.ivHeroWatermark.setImageResource(R.drawable.ic_hero_error)
            binding.ivHeroWatermark.setColorFilter(ContextCompat.getColor(this, R.color.hero_err_watermark))
        }

        binding.tvStatChecksCount.text = "${report.okCount} / ${report.totalCount}"
        binding.tvChannelStatus.setText(
            if (report.wearableBindReady) R.string.channel_ready_title else R.string.channel_not_ready_title,
        )
        binding.tvChannelDetail.text = report.gmsVersionSummary

        val pillRes = if (report.cnFlagsCleared) R.string.pill_cn_cleared else R.string.pill_cn_present
        val pillBg = if (report.cnFlagsCleared) R.color.pill_ok_bg else R.color.pill_warn_bg
        val pillFg = if (report.cnFlagsCleared) R.color.pill_ok_fg else R.color.pill_warn_fg
        binding.tvCnStatusPill.setText(pillRes)
        binding.tvCnStatusPill.setTextColor(ContextCompat.getColor(this, pillFg))
        (binding.tvCnStatusPill.background?.mutate() as? GradientDrawable)?.setColor(
            ContextCompat.getColor(this, pillBg),
        )

        renderDiagnosticRows(report.items)
    }

    private fun renderDiagnosticRows(items: List<EnvironmentDiagnostics.DiagnosticItem>) {
        binding.diagnosticsContainer.removeAllViews()
        val inflater = LayoutInflater.from(this)
        for (item in items) {
            val row = inflater.inflate(R.layout.item_diagnostic_row, binding.diagnosticsContainer, false)
            row.findViewById<TextView>(R.id.tvDiagLabel).text = item.label
            row.findViewById<TextView>(R.id.tvDiagDetail).text = item.detail
            val badge = row.findViewById<TextView>(R.id.tvDiagBadge)

            val (labelRes, bgRes, fgRes) = when (item.severity) {
                EnvironmentDiagnostics.Severity.OK -> Triple(R.string.diag_ok, R.color.pill_ok_bg, R.color.pill_ok_fg)
                EnvironmentDiagnostics.Severity.WARN -> Triple(R.string.diag_warn, R.color.pill_warn_bg, R.color.pill_warn_fg)
                EnvironmentDiagnostics.Severity.ERROR -> Triple(R.string.diag_err, R.color.pill_err_bg, R.color.pill_err_fg)
                EnvironmentDiagnostics.Severity.INFO -> Triple(R.string.diag_info, R.color.pill_info_bg, R.color.pill_info_fg)
            }
            badge.setText(labelRes)
            badge.setTextColor(ContextCompat.getColor(this, fgRes))
            (badge.background?.mutate() as? GradientDrawable)?.setColor(ContextCompat.getColor(this, bgRes))

            binding.diagnosticsContainer.addView(row)
        }
    }

    private fun updateRuleStatsAndRegionUi() {
        val activeRules = listOf(
            binding.swHideCnFeatures.isChecked,
            binding.swHideWearCn.isChecked,
            binding.swHookDeviceProps.isChecked,
            binding.swUnlockBindingFeatures.isChecked,
            binding.swSpoofRegionProps.isChecked,
            binding.swSpoofSimRegion.isChecked,
            binding.swVerboseLogging.isChecked,
        ).count { it }
        binding.tvStatRulesCount.text = "$activeRules / 7"

        val preset = RegionPreset.fromCode(
            modulePrefs.getString(PrefsKeys.KEY_REGION_PRESET, RegionPreset.US.isoUpper),
        )
        val flag = when (preset) {
            RegionPreset.US -> "\uD83C\uDDFA\uD83C\uDDF8"
            RegionPreset.GB -> "\uD83C\uDDEC\uD83C\uDDE7"
            RegionPreset.JP -> "\uD83C\uDDEF\uD83C\uDDF5"
            RegionPreset.TW -> "\uD83C\uDDF9\uD83C\uDDFC"
            RegionPreset.SG -> "\uD83C\uDDF8\uD83C\uDDEC"
        }
        binding.tvHomeRegionTitle.text = "$flag  ${preset.isoUpper} · ${preset.carrierName}"
        binding.tvHomeRegionSubtitle.text = "ISO=${preset.isoLower} · MCC/MNC=${preset.mccMnc}"
        binding.tvSettingsRegionValue.text = "${preset.isoUpper} (${preset.carrierName})"
    }

    private fun updateThemeModeUi() {
        val labelRes = when (uiPrefs.getInt(KEY_THEME_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)) {
            AppCompatDelegate.MODE_NIGHT_NO -> R.string.theme_light
            AppCompatDelegate.MODE_NIGHT_YES -> R.string.theme_dark
            else -> R.string.theme_follow_system
        }
        binding.tvThemeModeValue.setText(labelRes)
    }

    private fun showRegionPresetDialog() {
        val presets = RegionPreset.entries
        val current = RegionPreset.fromCode(
            modulePrefs.getString(PrefsKeys.KEY_REGION_PRESET, RegionPreset.US.isoUpper),
        )
        val labels = presets.map { "${it.isoUpper} · ${it.carrierName} (${it.mccMnc})" }.toTypedArray()
        val checkedIdx = presets.indexOf(current).coerceAtLeast(0)

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.label_region_preset)
            .setSingleChoiceItems(labels, checkedIdx) { dialog, which ->
                modulePrefs.edit().putString(PrefsKeys.KEY_REGION_PRESET, presets[which].isoUpper).apply()
                updateRuleStatsAndRegionUi()
                dialog.dismiss()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun showThemeModeDialog() {
        val modes = listOf(
            AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM,
            AppCompatDelegate.MODE_NIGHT_NO,
            AppCompatDelegate.MODE_NIGHT_YES,
        )
        val labels = arrayOf(
            getString(R.string.theme_follow_system),
            getString(R.string.theme_light),
            getString(R.string.theme_dark),
        )
        val current = uiPrefs.getInt(KEY_THEME_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        val checkedIdx = modes.indexOf(current).coerceAtLeast(0)

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.pref_theme_mode_title)
            .setSingleChoiceItems(labels, checkedIdx) { dialog, which ->
                val selected = modes[which]
                uiPrefs.edit().putInt(KEY_THEME_MODE, selected).apply()
                AppCompatDelegate.setDefaultNightMode(selected)
                updateThemeModeUi()
                dialog.dismiss()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    companion object {
        private const val UI_PREFS_NAME = "ui_preferences"
        private const val KEY_THEME_MODE = "ui_theme_mode"
    }
}
