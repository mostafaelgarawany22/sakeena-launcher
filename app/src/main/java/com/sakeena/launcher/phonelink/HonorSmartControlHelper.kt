package com.sakeena.launcher.phonelink

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings

data class HonorServiceEntry(
    val packageName: String,
    val label: String,
    val launchIntent: Intent
)

/**
 * Integrates with HONOR MagicOS built-in Smart Control / HONOR Connect / MagicRing /
 * Multi-Screen Collaboration system components on Honor Pad X9 & Honor tablets.
 * Respects Android security boundaries by invoking official installed Honor system activities
 * and settings intents rather than attempting to bypass private system permissions.
 */
object HonorSmartControlHelper {

    private val priorityPackages = listOf(
        "com.hihonor.controlcenter",
        "com.hihonor.magiclink",
        "com.hihonor.multiscreen",
        "com.hihonor.airlink",
        "com.hihonor.connect",
        "com.hihonor.deviceconnection",
        "com.hihonor.share",
        "com.hihonor.hilink",
        "com.hihonor.synergy",
        "com.huawei.controlcenter",
        "com.huawei.android.instantshare",
        "com.huawei.synergy"
    )

    private val knownActivities = listOf(
        "com.hihonor.controlcenter" to "com.hihonor.controlcenter.ui.ControlCenterActivity",
        "com.hihonor.controlcenter" to "com.hihonor.controlcenter.MainActivity",
        "com.android.settings" to "com.android.settings.Settings\$MoreAssistanceSettingsActivity",
        "com.android.settings" to "com.hihonor.settings.moreconnectivity.MoreConnectivitySettingsActivity"
    )

    fun discoverHonorServices(context: Context): List<HonorServiceEntry> {
        val pm = context.packageManager
        val found = mutableListOf<HonorServiceEntry>()
        val seen = mutableSetOf<String>()

        // 1. Check known Honor Connect / Smart Control packages
        for (pkg in priorityPackages) {
            val launch = pm.getLaunchIntentForPackage(pkg) ?: continue
            val label = runCatching {
                pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
            }.getOrDefault(pkg.substringAfterLast('.'))
            found.add(HonorServiceEntry(pkg, label, launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)))
            seen.add(pkg)
        }

        // 2. Scan installed packages for any other Honor Connect / MagicRing / Smart Control tools
        val keywords = listOf("connect", "controlcenter", "magic", "ring", "multiscreen", "airlink", "share", "synergy", "cast")
        runCatching {
            pm.getInstalledApplications(0).forEach { appInfo ->
                val pkg = appInfo.packageName
                if (pkg in seen) return@forEach
                val isHonorOrHuawei = pkg.startsWith("com.hihonor.") || pkg.startsWith("com.huawei.")
                if (isHonorOrHuawei && keywords.any { pkg.contains(it, ignoreCase = true) }) {
                    val launch = pm.getLaunchIntentForPackage(pkg) ?: return@forEach
                    val label = runCatching { pm.getApplicationLabel(appInfo).toString() }.getOrDefault(pkg)
                    found.add(HonorServiceEntry(pkg, label, launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)))
                    seen.add(pkg)
                }
            }
        }
        return found
    }

    /**
     * Launches HONOR Smart Control / HONOR Connect / Multi-Screen Collaboration directly
     * if available on the tablet, falling back gracefully to Wireless Projection / Settings.
     */
    fun launchHonorSmartControl(context: Context): Boolean {
        val pm = context.packageManager

        // Try discovered launchable Honor Connect / Control Center packages first
        discoverHonorServices(context).firstOrNull()?.let { service ->
            if (runCatching { context.startActivity(service.launchIntent) }.isSuccess) {
                return true
            }
        }

        // Try known Honor MagicOS system activities
        for ((pkg, cls) in knownActivities) {
            val intent = Intent().apply {
                component = ComponentName(pkg, cls)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (pm.resolveActivity(intent, 0) != null && runCatching { context.startActivity(intent) }.isSuccess) {
                return true
            }
        }

        // Try Wireless Projection / Cast settings (Honor Multi-Screen entry point on many builds)
        if (openWirelessProjection(context)) return true

        // Fallback to System Settings
        return runCatching {
            context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        }.getOrDefault(false)
    }

    fun openWirelessProjection(context: Context): Boolean {
        return runCatching {
            context.startActivity(Intent(Settings.ACTION_CAST_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        }.getOrDefault(false)
    }

    fun openBluetoothSettings(context: Context): Boolean {
        return runCatching {
            context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        }.getOrDefault(false)
    }
}
