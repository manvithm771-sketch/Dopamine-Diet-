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
    private val sessionCalculator = UsageSessionCalculator()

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

    /**
     * Reads timestamped usage events instead of daily aggregate buckets.
     * A one-day lookback establishes sessions already active at interval start;
     * the calculator clips all resulting durations to the requested interval.
     */
    fun queryUsage(startMillis: Long, endMillis: Long): List<PlatformAppUsage> {
        if (endMillis <= startMillis) return emptyList()

        val lookbackStart = (startMillis - LOOKBACK_MILLIS).coerceAtLeast(0L)
        val events = usageStatsManager.queryEvents(lookbackStart, endMillis)
        val totals = sessionCalculator.calculate(events, startMillis, endMillis)

        return totals.entries
            .asSequence()
            .filter { it.value > 0L }
            .map { (packageName, duration) ->
                PlatformAppUsage(
                    packageName = packageName,
                    foregroundTimeMillis = duration
                )
            }
            .sortedByDescending { it.foregroundTimeMillis }
            .toList()
    }

    fun resolveAppName(packageName: String): String = try {
        val info = packageManager.getApplicationInfo(packageName, 0)
        packageManager.getApplicationLabel(info).toString()
    } catch (_: Exception) {
        packageName
    }

    private companion object {
        const val LOOKBACK_MILLIS = 24L * 60L * 60L * 1000L
    }
}
