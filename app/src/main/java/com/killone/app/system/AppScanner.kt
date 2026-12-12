package com.killone.app.system

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.killone.app.data.InstalledAppItem

object AppScanner {

    /**
     * Paket sistem vital yang tidak boleh pernah ditutup paksa agar perangkat tidak crash / freeze.
     */
    private val CORE_PROTECTED_PREFIXES = listOf(
        "com.android.systemui",
        "com.android.settings",
        "com.android.phone",
        "com.android.providers.",
        "com.android.inputmethod.",
        "com.google.android.inputmethod.",
        "com.google.android.gms",
        "com.google.android.gsf",
        "com.oplus.settings",
        "com.coloros.settings",
        "com.oplus.launcher",
        "com.oppo.launcher",
        "com.android.launcher",
        "com.miui.home",
        "com.sec.android.app.launcher"
    )

    private val CORE_PROTECTED_EXACT = setOf(
        "android",
        "com.android.shell",
        "com.android.keychain",
        "com.android.bluetooth",
        "com.android.nfc",
        "com.android.server.telecom",
        "com.android.vending"
    )

    fun getDefaultLauncherPackage(context: Context): String? {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        val resolveInfo = context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        return resolveInfo?.activityInfo?.packageName
    }

    fun isCoreProtected(packageName: String, selfPackage: String, launcherPackage: String?): Boolean {
        if (packageName == selfPackage) return true
        if (launcherPackage != null && packageName == launcherPackage) return true
        if (CORE_PROTECTED_EXACT.contains(packageName)) return true
        return CORE_PROTECTED_PREFIXES.any { packageName.startsWith(it) }
    }

    fun scanInstalledApps(
        context: Context,
        whitelist: Set<String>,
        includeIcons: Boolean = true
    ): List<InstalledAppItem> {
        val pm = context.packageManager
        val selfPackage = context.packageName
        val launcherPackage = getDefaultLauncherPackage(context)

        val packages = pm.getInstalledApplications(PackageManager.GET_META_DATA)
        val result = ArrayList<InstalledAppItem>(packages.size)

        for (appInfo in packages) {
            val pkg = appInfo.packageName
            if (pkg == selfPackage) continue

            val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0 ||
                (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0

            val hasLaunchIntent = pm.getLaunchIntentForPackage(pkg) != null
            if (isSystem && !hasLaunchIntent) continue

            // FLAG_STOPPED bernilai 0 berarti aplikasi pernah dijalankan & belum di-Force Stop
            val isRunning = (appInfo.flags and ApplicationInfo.FLAG_STOPPED) == 0
            val isProtected = isCoreProtected(pkg, selfPackage, launcherPackage)

            val label = try {
                pm.getApplicationLabel(appInfo).toString()
            } catch (_: Exception) {
                pkg
            }

            val icon = if (includeIcons) {
                try {
                    pm.getApplicationIcon(appInfo)
                } catch (_: Exception) {
                    null
                }
            } else {
                null
            }

            result.add(
                InstalledAppItem(
                    packageName = pkg,
                    appName = label,
                    isSystemApp = isSystem,
                    isRunning = isRunning,
                    isWhitelisted = whitelist.contains(pkg),
                    isProtectedCore = isProtected,
                    icon = icon
                )
            )
        }

        return result.sortedWith(
            compareByDescending<InstalledAppItem> { it.isRunning }
                .thenBy { it.isSystemApp }
                .thenBy { it.appName.lowercase() }
        )
    }

    fun getKillableTargets(
        context: Context,
        whitelist: Set<String>,
        includeSystemApps: Boolean
    ): List<InstalledAppItem> {
        return scanInstalledApps(context, whitelist, includeIcons = false).filter { app ->
            app.isRunning &&
                !app.isWhitelisted &&
                !app.isProtectedCore &&
                (includeSystemApps || !app.isSystemApp)
        }
    }
}
