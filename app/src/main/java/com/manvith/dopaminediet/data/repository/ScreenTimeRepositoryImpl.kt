package com.manvith.dopaminediet.data.repository

import com.manvith.dopaminediet.data.local.database.dao.AppUsageDao
import com.manvith.dopaminediet.data.local.database.dao.DailyUsageDao
import com.manvith.dopaminediet.data.local.database.entity.AppUsageEntity
import com.manvith.dopaminediet.data.local.database.entity.DailyUsageEntity
import com.manvith.dopaminediet.data.mapper.toDomain
import com.manvith.dopaminediet.domain.screentime.model.AppUsage
import com.manvith.dopaminediet.domain.screentime.model.ScreenTimeSummary
import com.manvith.dopaminediet.domain.screentime.repository.ScreenTimeRepository
import com.manvith.dopaminediet.platform.screentime.ScreenTimeDataSource
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScreenTimeRepositoryImpl @Inject constructor(
    private val dataSource: ScreenTimeDataSource,
    private val appUsageDao: AppUsageDao,
    private val dailyUsageDao: DailyUsageDao
) : ScreenTimeRepository {
    override fun hasUsageAccess(): Boolean = dataSource.hasUsageAccess()
    override fun openUsageAccessSettings() = dataSource.openUsageAccessSettings()

    override suspend fun getUsageForDay(
        startMillis: Long,
        endMillis: Long
    ): ScreenTimeSummary {
        require(endMillis >= startMillis) {
            "End time must not be earlier than start time."
        }

        // Completed days are immutable for normal usage reporting. Reuse their
        // stored per-app snapshot instead of repeatedly querying Android.
        if (isCompletedDay(endMillis)) {
            val cachedDay = dailyUsageDao.getRange(startMillis, endMillis)
                .firstOrNull { it.dateStartMillis == startMillis }

            if (cachedDay != null) {
                val cachedApps = appUsageDao.getForDay(startMillis).map { entity ->
                    AppUsage(
                        packageName = entity.packageName,
                        appName = entity.appName,
                        foregroundTimeMillis = entity.foregroundTimeMillis
                    )
                }
                return ScreenTimeSummary(
                    dateStartMillis = startMillis,
                    totalForegroundTimeMillis = cachedDay.totalForegroundTimeMillis,
                    apps = cachedApps
                )
            }
        }

        // Today is always recalculated from fresh UsageEvents. Completed days
        // without a cache are populated from Android's daily usage aggregates.
        val apps = dataSource.queryUsage(startMillis, endMillis).map { usage ->
            usage.toDomain(dataSource.resolveAppName(usage.packageName))
        }
        val total = apps.sumOf { it.foregroundTimeMillis }

        // Replace the date's snapshot so apps that no longer have usage cannot
        // survive as stale rows from an earlier refresh.
        appUsageDao.replaceForDay(
            dateStartMillis = startMillis,
            usages = apps.map { app ->
                AppUsageEntity(
                    dateStartMillis = startMillis,
                    packageName = app.packageName,
                    appName = app.appName,
                    foregroundTimeMillis = app.foregroundTimeMillis
                )
            }
        )
        dailyUsageDao.upsert(
            DailyUsageEntity(
                dateStartMillis = startMillis,
                totalForegroundTimeMillis = total,
                recordedAtMillis = System.currentTimeMillis()
            )
        )

        return ScreenTimeSummary(
            dateStartMillis = startMillis,
            totalForegroundTimeMillis = total,
            apps = apps
        )
    }

    private fun isCompletedDay(endMillis: Long): Boolean {
        val todayStart = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        return endMillis <= todayStart
    }
}
