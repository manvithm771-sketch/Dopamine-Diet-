package com.manvith.screentime.domain.repository
import com.manvith.screentime.domain.model.AppUsageSummary
interface UsageRepository {
    suspend fun getUsageSummary(startEpochMillis: Long, endEpochMillis: Long): List<AppUsageSummary>
}
