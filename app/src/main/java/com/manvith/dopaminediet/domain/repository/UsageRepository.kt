package com.manvith.dopaminediet.domain.repository
import com.manvith.dopaminediet.domain.model.AppUsageSummary
interface UsageRepository {
    suspend fun getUsageSummary(startEpochMillis: Long, endEpochMillis: Long): List<AppUsageSummary>
}
