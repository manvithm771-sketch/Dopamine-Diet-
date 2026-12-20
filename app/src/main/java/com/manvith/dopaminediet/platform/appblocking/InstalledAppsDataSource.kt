package com.manvith.dopaminediet.platform.appblocking

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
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
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(intent, 0)
            .asSequence()
            .mapNotNull { result ->
                val info = result.activityInfo ?: return@mapNotNull null
                if (info.packageName == context.packageName) return@mapNotNull null
                val appInfo = info.applicationInfo ?: return@mapNotNull null
                if ((appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0) return@mapNotNull null
                PlatformInstalledApp(
                    packageName = info.packageName,
                    appName = result.loadLabel(packageManager).toString()
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.appName.lowercase() }
            .toList()
    }
}
