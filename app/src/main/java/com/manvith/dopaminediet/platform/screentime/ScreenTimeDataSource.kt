package com.manvith.dopaminediet.platform.screentime

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Process
import android.provider.Settings
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

data class PlatformAppUsage(
    val packageName: String,
    val foregroundTimeMillis: Long
)

@Singleton
class ScreenTimeDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
    private val appOpsManager: AppOpsManager,
    private val usageStatsManager: UsageStatsManager,
    private val packageManager: PackageManager
) {
    fun hasUsageAccess(): Boolean {
        @Suppress("DEPRECATION")
        return appOpsManager.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        ) == AppOpsManager.MODE_ALLOWED
    }

    fun openUsageAccessSettings() {
        context.startActivity(
            Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    fun queryUsage(startMillis: Long, endMillis: Long): List<PlatformAppUsage> =
        usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            startMillis,
            endMillis
        ).orEmpty()
            .asSequence()
            .filter { it.totalTimeInForeground > 0L }
            .groupBy { it.packageName }
            .map { (packageName, entries) ->
                PlatformAppUsage(
                    packageName = packageName,
                    foregroundTimeMillis = entries.sumOf { it.totalTimeInForeground }
                )
            }
            .sortedByDescending { it.foregroundTimeMillis }

    fun resolveAppName(packageName: String): String = try {
        val info = packageManager.getApplicationInfo(packageName, 0)
        packageManager.getApplicationLabel(info).toString()
    } catch (_: Exception) {
        packageName
    }
}
