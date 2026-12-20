package com.manvith.dopaminediet.platform.appblocking

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

data class PlatformInstalledApp(val packageName: String, val appName: String)

@Singleton
class InstalledAppsDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
    private val packageManager: PackageManager
) {
    @Suppress("DEPRECATION")
    fun getInstalledApps(): List<PlatformInstalledApp> {
        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val defaultLauncher = runCatching {
            packageManager.resolveActivity(homeIntent, 0)?.activityInfo?.packageName
        }.getOrNull()

        val excludedPackages = setOf(
            context.packageName,
            defaultLauncher,
            "com.android.settings",
            "com.google.android.dialer",
            "com.android.dialer",
            "com.samsung.android.dialer",
            "com.samsung.android.app.telephonyui"
        )

        val excludedLabels = setOf("settings", "phone", "dialer")
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(launcherIntent, 0)
            .asSequence()
            .mapNotNull { result ->
                val info = result.activityInfo ?: return@mapNotNull null
                val packageName = info.packageName
                if (packageName in excludedPackages) return@mapNotNull null
                val label = runCatching { result.loadLabel(packageManager).toString() }
                    .getOrNull()
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() }
                    ?: return@mapNotNull null
                if (label.lowercase() in excludedLabels) return@mapNotNull null
                PlatformInstalledApp(packageName = packageName, appName = label)
            }
            .distinctBy { it.packageName }
            .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.appName })
            .toList()
    }
}
