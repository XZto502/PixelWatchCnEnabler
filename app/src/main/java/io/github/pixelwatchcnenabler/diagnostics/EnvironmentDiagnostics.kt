package io.github.pixelwatchcnenabler.diagnostics

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.TelephonyManager
import io.github.pixelwatchcnenabler.xposed.ModuleStatus
import java.util.Locale

object EnvironmentDiagnostics {
    enum class Severity {
        OK,
        WARN,
        ERROR,
        INFO,
    }

    data class DiagnosticItem(
        val label: String,
        val detail: String,
        val severity: Severity,
    )

    data class Report(
        val moduleActive: Boolean,
        val xposedVersion: Int,
        val items: List<DiagnosticItem>,
        val plainTextReport: String,
        val okCount: Int,
        val totalCount: Int,
        val wearableBindReady: Boolean,
        val cnFlagsCleared: Boolean,
        val gmsVersionSummary: String,
    )

    private const val PKG_GMS = "com.google.android.gms"
    private const val PKG_PIXEL_WATCH = "com.google.android.apps.wear.companion"
    private const val PKG_WEAR_CN = "com.google.android.wearable.app.cn"
    private const val ACTION_WEARABLE_BIND = "com.google.android.gms.wearable.BIND"

    fun collect(context: Context): Report {
        val pm = context.packageManager
        val active = ModuleStatus.isModuleActive()
        val xposedVer = ModuleStatus.getXposedVersion()
        val items = mutableListOf<DiagnosticItem>()

        items += if (active) {
            DiagnosticItem(
                label = "LSPosed Hook",
                detail = "Active (Xposed API v$xposedVer)",
                severity = Severity.OK,
            )
        } else {
            DiagnosticItem(
                label = "LSPosed Hook",
                detail = "Inactive — enable in LSPosed Manager & reboot",
                severity = Severity.ERROR,
            )
        }

        val cnServices = pm.hasSystemFeature("cn.google.services")
        val cnGoogle = pm.hasSystemFeature("cn.google")
        val servicesUpdater = pm.hasSystemFeature("com.google.android.feature.services_updater")
        val hasAnyCnFlag = cnServices || cnGoogle || servicesUpdater
        items += DiagnosticItem(
            label = "CN GMS System Features",
            detail = "cn.google.services=$cnServices, cn.google=$cnGoogle, services_updater=$servicesUpdater",
            severity = if (hasAnyCnFlag) Severity.WARN else Severity.OK,
        )

        val companionSetup = pm.hasSystemFeature("android.software.companion_device_setup")
        val ble = pm.hasSystemFeature("android.hardware.bluetooth_le")
        val googleBuild = pm.hasSystemFeature("com.google.android.feature.GOOGLE_BUILD")
        val googleExp = pm.hasSystemFeature("com.google.android.feature.GOOGLE_EXPERIENCE")
        val exchange62 = pm.hasSystemFeature("com.google.android.feature.EXCHANGE_6_2")
        val turboPreload = pm.hasSystemFeature("com.google.android.feature.TURBO_PRELOAD")
        val nfc = pm.hasSystemFeature("android.hardware.nfc")
        val uwb = pm.hasSystemFeature("android.hardware.uwb")
        val missingBinding = !companionSetup || !googleBuild || !googleExp || !exchange62 || !turboPreload
        items += DiagnosticItem(
            label = "Pixel Watch Binding Features",
            detail = "companion_device_setup=$companionSetup, bluetooth_le=$ble, GOOGLE_BUILD=$googleBuild, GOOGLE_EXPERIENCE=$googleExp, EXCHANGE_6_2=$exchange62, TURBO_PRELOAD=$turboPreload, nfc=$nfc, uwb=$uwb",
            severity = if (!ble) Severity.ERROR else if (missingBinding) Severity.WARN else Severity.OK,
        )

        val wearCnInfo = getPackageInfoOrNull(pm, PKG_WEAR_CN)
        items += if (wearCnInfo != null) {
            DiagnosticItem(
                label = "Wear OS China ($PKG_WEAR_CN)",
                detail = "Installed (${wearCnInfo.versionName ?: "?"} / ${getVersionCodeCompat(wearCnInfo)}) — hook will hide it from GMS & Pixel Watch App",
                severity = Severity.WARN,
            )
        } else {
            DiagnosticItem(
                label = "Wear OS China ($PKG_WEAR_CN)",
                detail = "Not installed",
                severity = Severity.OK,
            )
        }

        val gmsInfo = getPackageInfoOrNull(pm, PKG_GMS)
        val wearableBindResolved = resolveServiceCount(pm, Intent(ACTION_WEARABLE_BIND).setPackage(PKG_GMS))
        items += if (gmsInfo != null) {
            DiagnosticItem(
                label = "Google Play Services ($PKG_GMS)",
                detail = "v${gmsInfo.versionName ?: "?"} (${getVersionCodeCompat(gmsInfo)}), Wearable BIND services=$wearableBindResolved",
                severity = if (wearableBindResolved > 0) Severity.OK else Severity.WARN,
            )
        } else {
            DiagnosticItem(
                label = "Google Play Services ($PKG_GMS)",
                detail = "Not installed",
                severity = Severity.ERROR,
            )
        }

        val watchInfo = getPackageInfoOrNull(pm, PKG_PIXEL_WATCH)
        items += if (watchInfo != null) {
            DiagnosticItem(
                label = "Google Pixel Watch App",
                detail = "v${watchInfo.versionName ?: "?"} (${getVersionCodeCompat(watchInfo)})",
                severity = Severity.OK,
            )
        } else {
            DiagnosticItem(
                label = "Google Pixel Watch App",
                detail = "Not installed ($PKG_PIXEL_WATCH)",
                severity = Severity.WARN,
            )
        }

        val miuiRegion = readSystemProperty("ro.miui.region")
        val hwc = readSystemProperty("ro.boot.hwc")
        val sysCountry = readSystemProperty("persist.sys.country")
        items += DiagnosticItem(
            label = "Device & ROM Region",
            detail = "${Build.MANUFACTURER} ${Build.MODEL} | Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT}) | ro.miui.region=$miuiRegion, ro.boot.hwc=$hwc, persist.sys.country=$sysCountry",
            severity = Severity.INFO,
        )

        val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
        val simIso = runCatching { tm?.simCountryIso }.getOrNull().orEmpty()
        val netIso = runCatching { tm?.networkCountryIso }.getOrNull().orEmpty()
        val simOp = runCatching { tm?.simOperator }.getOrNull().orEmpty()
        val locale = Locale.getDefault().toLanguageTag()
        items += DiagnosticItem(
            label = "Telephony & Locale",
            detail = "SIM ISO='$simIso', Net ISO='$netIso', SIM Op='$simOp', Locale='$locale'",
            severity = Severity.INFO,
        )

        val text = buildString {
            appendLine("=== PixelWatchCnEnabler Diagnostic Report ===")
            for (item in items) {
                appendLine("[${item.severity.name}] ${item.label}: ${item.detail}")
            }
        }

        val okCount = items.count { it.severity == Severity.OK }
        val totalCount = items.count { it.severity != Severity.INFO }
        val gmsSummary = buildString {
            append(if (gmsInfo != null) "GMS v${gmsInfo.versionName ?: "?"}" else "GMS missing")
            append(" • ")
            append(if (watchInfo != null) "Watch v${watchInfo.versionName ?: "?"}" else "Watch app missing")
        }

        return Report(
            moduleActive = active,
            xposedVersion = xposedVer,
            items = items,
            plainTextReport = text,
            okCount = okCount,
            totalCount = totalCount,
            wearableBindReady = gmsInfo != null && wearableBindResolved > 0,
            cnFlagsCleared = !hasAnyCnFlag,
            gmsVersionSummary = gmsSummary,
        )
    }

    @Suppress("DEPRECATION")
    private fun getPackageInfoOrNull(pm: PackageManager, pkg: String): PackageInfo? =
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0))
            } else {
                pm.getPackageInfo(pkg, 0)
            }
        }.getOrNull()

    @Suppress("DEPRECATION")
    private fun getVersionCodeCompat(info: PackageInfo): Long =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) info.longVersionCode else info.versionCode.toLong()

    @Suppress("DEPRECATION")
    private fun resolveServiceCount(pm: PackageManager, intent: Intent): Int =
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentServices(intent, PackageManager.ResolveInfoFlags.of(0)).size
            } else {
                pm.queryIntentServices(intent, 0).size
            }
        }.getOrDefault(0)

    @SuppressLint("PrivateApi")
    private fun readSystemProperty(key: String): String =
        runCatching {
            val clazz = Class.forName("android.os.SystemProperties")
            val method = clazz.getMethod("get", String::class.java, String::class.java)
            (method.invoke(null, key, "") as? String).orEmpty().ifBlank { "<empty>" }
        }.getOrDefault("<unavailable>")
}
