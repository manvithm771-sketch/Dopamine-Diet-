package com.manvith.dopaminediet.platform.screentime

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Process
import android.provider.Settings
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Calendar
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
     * Uses event reconstruction for the requested interval first. If Android
     * no longer has usable event history for a completed day, falls back to
     * Android's daily aggregate statistics for that interval.
     */
    fun queryUsage(startMillis: Long, endMillis: Long): List<PlatformAppUsage> {
        if (endMillis <= startMillis) return emptyList()

        val todayStart = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        return if (endMillis <= todayStart) {
            queryCompletedDayUsage(startMillis, endMillis)
        } else {
            queryCurrentIntervalUsage(startMillis, endMillis)
        }
    }

    private fun queryCurrentIntervalUsage(
        startMillis: Long,
        endMillis: Long
    ): List<PlatformAppUsage> {
        val lookbackStart = (startMillis - LOOKBACK_MILLIS).coerceAtLeast(0L)
        val events = usageStatsManager.queryEvents(lookbackStart, endMillis)
        return sessionCalculator.calculate(events, startMillis, endMillis)
            .map { (packageName, duration) ->
                PlatformAppUsage(packageName, duration)
            }
            .sortedByDescending { it.foregroundTimeMillis }
    }

    private fun queryCompletedDayUsage(
        startMillis: Long,
        endMillis: Long
    ): List<PlatformAppUsage> {
        // Daily aggregates are the primary source for historical dates. Unlike
        // UsageEvents, they do not require reconstructing every foreground
        // transition and are the appropriate API for a 30-day history window.
        val aggregateUsage = runCatching {
            usageStatsManager.queryUsageStats(
                UsageStatsManager.INTERVAL_DAILY,
                startMillis,
                endMillis
            ).orEmpty()
                .asSequence()
                .filter { it.totalTimeInForeground > 0L }
                .groupBy { it.packageName }
                .mapValues { (_, entries) ->
                    entries.sumOf { it.totalTimeInForeground }
                }
        }.getOrDefault(emptyMap())

        // Some Android builds return no daily aggregate for an interval even
        // when event records exist. Use events only as a fallback, not as the
        // primary source for dates that may be outside event retention.
        val usage = if (aggregateUsage.isNotEmpty()) {
            aggregateUsage
        } else {
            val lookbackStart = (startMillis - LOOKBACK_MILLIS).coerceAtLeast(0L)
            runCatching {
                sessionCalculator.calculate(
                    usageStatsManager.queryEvents(lookbackStart, endMillis),
                    startMillis,
                    endMillis
                )
            }.getOrDefault(emptyMap())
        }

        return usage.entries
            .filter { it.value > 0L }
            .map { (packageName, duration) ->
                PlatformAppUsage(packageName, duration)
            }
            .sortedByDescending { it.foregroundTimeMillis }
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
