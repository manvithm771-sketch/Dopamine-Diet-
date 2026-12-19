package com.manvith.dopaminediet.data.usage

import com.manvith.dopaminediet.domain.usage.model.AppUsage
import com.manvith.dopaminediet.domain.usage.model.UsageSummary
import com.manvith.dopaminediet.domain.usage.repository.UsageRepository
import com.manvith.dopaminediet.platform.usage.UsageStatsDataSource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UsageRepositoryImpl @Inject constructor(
    private val dataSource: UsageStatsDataSource
) : UsageRepository {
    override fun hasUsageAccess(): Boolean = dataSource.hasUsageAccess()

    override suspend fun getTodayUsage(): UsageSummary {
        val apps = dataSource.queryTodayUsage().map { usage ->
            AppUsage(
                packageName = usage.packageName,
                appName = dataSource.resolveAppName(usage.packageName),
                foregroundTimeMillis = usage.foregroundTimeMillis
            )
        }
        return UsageSummary(
            totalForegroundTimeMillis = apps.sumOf { it.foregroundTimeMillis },
            apps = apps
        )
    }
}
