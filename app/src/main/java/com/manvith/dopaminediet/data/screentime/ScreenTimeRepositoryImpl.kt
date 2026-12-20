package com.manvith.dopaminediet.data.screentime

import com.manvith.dopaminediet.domain.screentime.model.AppUsage
import com.manvith.dopaminediet.domain.screentime.model.ScreenTimeSummary
import com.manvith.dopaminediet.domain.screentime.repository.ScreenTimeRepository
import com.manvith.dopaminediet.platform.screentime.ScreenTimeDataSource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScreenTimeRepositoryImpl @Inject constructor(
    private val dataSource: ScreenTimeDataSource
) : ScreenTimeRepository {
    override fun hasUsageAccess(): Boolean = dataSource.hasUsageAccess()

    override fun openUsageAccessSettings() = dataSource.openUsageAccessSettings()

    override suspend fun getUsageForDay(
        startMillis: Long,
        endMillis: Long
    ): ScreenTimeSummary {
        require(endMillis >= startMillis) { "End time must not be earlier than start time." }
        val apps = dataSource.queryUsage(startMillis, endMillis).map { usage ->
            AppUsage(
                packageName = usage.packageName,
                appName = dataSource.resolveAppName(usage.packageName),
                foregroundTimeMillis = usage.foregroundTimeMillis
            )
        }
        return ScreenTimeSummary(
            dateStartMillis = startMillis,
            totalForegroundTimeMillis = apps.sumOf { it.foregroundTimeMillis },
            apps = apps
        )
    }
}
