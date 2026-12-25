package com.manvith.dopaminediet.data.repository

import com.manvith.dopaminediet.core.common.dispatcher.DispatchersProvider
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
import kotlinx.coroutines.withContext

@Singleton
class ScreenTimeRepositoryImpl @Inject constructor(
    private val dataSource: ScreenTimeDataSource,
    private val appUsageDao: AppUsageDao,
    private val dailyUsageDao: DailyUsageDao,
    private val dispatchers: DispatchersProvider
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

        // Re-query every requested day. Historical snapshots can otherwise
        // preserve a bad first reading indefinitely and make the weekly chart
        // disagree with Android's current usage history.
        val apps = withContext(dispatchers.io) {
            dataSource.queryUsage(startMillis, endMillis).map { usage ->
                usage.toDomain(dataSource.resolveAppName(usage.packageName))
            }
        }
        val total = apps.sumOf { it.foregroundTimeMillis }

        // Replace the date's snapshot atomically so apps absent from the latest
        // Android result cannot remain as stale rows.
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
}
