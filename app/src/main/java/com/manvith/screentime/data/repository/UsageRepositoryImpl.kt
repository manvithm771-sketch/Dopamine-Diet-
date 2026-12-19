package com.manvith.screentime.data.repository
import com.manvith.screentime.domain.model.AppUsageSummary
import com.manvith.screentime.domain.repository.UsageRepository
import javax.inject.Inject
class UsageRepositoryImpl @Inject constructor() : UsageRepository {
    override suspend fun getUsageSummary(startEpochMillis: Long, endEpochMillis: Long): List<AppUsageSummary> = emptyList()
}
