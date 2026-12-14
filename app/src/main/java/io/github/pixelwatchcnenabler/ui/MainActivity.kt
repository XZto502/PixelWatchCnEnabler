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
import androidx.core.content.ContextCompat
import com.google.android.material.color.DynamicColors
import io.github.pixelwatchcnenabler.R
import io.github.pixelwatchcnenabler.config.PrefsKeys
import io.github.pixelwatchcnenabler.config.RegionPreset
import io.github.pixelwatchcnenabler.databinding.ActivityMainBinding
import io.github.pixelwatchcnenabler.diagnostics.EnvironmentDiagnostics

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var prefs: SharedPreferences
    private var latestReportText: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        DynamicColors.applyToActivityIfAvailable(this)
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = openModulePrefs()
        bindConfigControls()
        bindDiagnosticActions()
        refreshDiagnostics()
    }

    override fun onResume() {
        super.onResume()
        refreshDiagnostics()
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

    private fun bindConfigControls() {
        binding.swHideCnFeatures.isChecked = prefs.getBoolean(PrefsKeys.KEY_HIDE_CN_FEATURES, true)
        binding.swHideWearCn.isChecked = prefs.getBoolean(PrefsKeys.KEY_HIDE_WEAR_CN_PACKAGE, true)
        binding.swHookDeviceProps.isChecked = prefs.getBoolean(PrefsKeys.KEY_HOOK_DEVICE_PROPERTIES, true)
        binding.swSpoofRegionProps.isChecked = prefs.getBoolean(PrefsKeys.KEY_SPOOF_REGION_PROPS, true)
        binding.swSpoofSimRegion.isChecked = prefs.getBoolean(PrefsKeys.KEY_SPOOF_SIM_REGION, true)
        binding.swUnlockBindingFeatures.isChecked = prefs.getBoolean(PrefsKeys.KEY_UNLOCK_BINDING_FEATURES, true)
        binding.swVerboseLogging.isChecked = prefs.getBoolean(PrefsKeys.KEY_VERBOSE_LOGGING, true)

        binding.swHideCnFeatures.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean(PrefsKeys.KEY_HIDE_CN_FEATURES, isChecked).apply()
        }
        binding.swHideWearCn.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean(PrefsKeys.KEY_HIDE_WEAR_CN_PACKAGE, isChecked).apply()
        }
        binding.swHookDeviceProps.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean(PrefsKeys.KEY_HOOK_DEVICE_PROPERTIES, isChecked).apply()
        }
        binding.swSpoofRegionProps.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean(PrefsKeys.KEY_SPOOF_REGION_PROPS, isChecked).apply()
        }
        binding.swSpoofSimRegion.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean(PrefsKeys.KEY_SPOOF_SIM_REGION, isChecked).apply()
        }
        binding.swUnlockBindingFeatures.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean(PrefsKeys.KEY_UNLOCK_BINDING_FEATURES, isChecked).apply()
        }
        binding.swVerboseLogging.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean(PrefsKeys.KEY_VERBOSE_LOGGING, isChecked).apply()
        }

        val currentPreset = RegionPreset.fromCode(prefs.getString(PrefsKeys.KEY_REGION_PRESET, RegionPreset.US.isoUpper))
        val initialChipId = when (currentPreset) {
            RegionPreset.US -> R.id.chipUs
            RegionPreset.GB -> R.id.chipGb
            RegionPreset.JP -> R.id.chipJp
            RegionPreset.TW -> R.id.chipTw
            RegionPreset.SG -> R.id.chipSg
        }
        binding.chipGroupRegion.check(initialChipId)
        binding.chipGroupRegion.setOnCheckedStateChangeListener { _, checkedIds ->
            val preset = when (checkedIds.firstOrNull()) {
                R.id.chipGb -> RegionPreset.GB
                R.id.chipJp -> RegionPreset.JP
                R.id.chipTw -> RegionPreset.TW
                R.id.chipSg -> RegionPreset.SG
                else -> RegionPreset.US
            }
            prefs.edit().putString(PrefsKeys.KEY_REGION_PRESET, preset.isoUpper).apply()
        }
    }

    private fun bindDiagnosticActions() {
        binding.btnRefreshDiag.setOnClickListener { refreshDiagnostics() }
        binding.btnCopyReport.setOnClickListener {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("PixelWatchCnEnabler Diagnostics", latestReportText))
            Toast.makeText(this, R.string.report_copied, Toast.LENGTH_SHORT).show()
        }
    }

    private fun refreshDiagnostics() {
        val report = EnvironmentDiagnostics.collect(this)
        latestReportText = report.plainTextReport

        if (report.moduleActive) {
            binding.tvStatusTitle.setText(R.string.status_active_title)
            binding.tvStatusSubtitle.text = getString(R.string.status_active_subtitle, report.xposedVersion)
            binding.cardStatus.setCardBackgroundColor(ContextCompat.getColor(this, R.color.status_ok_bg))
            binding.cardStatus.strokeColor = ContextCompat.getColor(this, R.color.status_ok_fg)
            binding.tvStatusTitle.setTextColor(ContextCompat.getColor(this, R.color.status_ok_fg))
        } else {
            binding.tvStatusTitle.setText(R.string.status_inactive_title)
            binding.tvStatusSubtitle.setText(R.string.status_inactive_subtitle)
            binding.cardStatus.setCardBackgroundColor(ContextCompat.getColor(this, R.color.status_err_bg))
            binding.cardStatus.strokeColor = ContextCompat.getColor(this, R.color.status_err_fg)
            binding.tvStatusTitle.setTextColor(ContextCompat.getColor(this, R.color.status_err_fg))
        }

        binding.diagnosticsContainer.removeAllViews()
        val inflater = LayoutInflater.from(this)
        for (item in report.items) {
            val row = inflater.inflate(R.layout.item_diagnostic_row, binding.diagnosticsContainer, false)
            row.findViewById<TextView>(R.id.tvDiagLabel).text = item.label
            row.findViewById<TextView>(R.id.tvDiagDetail).text = item.detail
            val badge = row.findViewById<TextView>(R.id.tvDiagBadge)

            val (labelRes, bgRes, fgRes) = when (item.severity) {
                EnvironmentDiagnostics.Severity.OK -> Triple(R.string.diag_ok, R.color.status_ok_bg, R.color.status_ok_fg)
                EnvironmentDiagnostics.Severity.WARN -> Triple(R.string.diag_warn, R.color.status_warn_bg, R.color.status_warn_fg)
                EnvironmentDiagnostics.Severity.ERROR -> Triple(R.string.diag_err, R.color.status_err_bg, R.color.status_err_fg)
                EnvironmentDiagnostics.Severity.INFO -> Triple(R.string.diag_info, R.color.md_theme_primaryContainer, R.color.md_theme_onPrimaryContainer)
            }
            badge.setText(labelRes)
            badge.setTextColor(ContextCompat.getColor(this, fgRes))
            val bgDrawable = badge.background?.mutate() as? GradientDrawable
            bgDrawable?.setColor(ContextCompat.getColor(this, bgRes))

            binding.diagnosticsContainer.addView(row)
        }
    }
}
