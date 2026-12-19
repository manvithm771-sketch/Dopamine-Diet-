package com.manvith.dopaminediet.data.repository
import com.manvith.dopaminediet.domain.model.AppUsageSummary
import com.manvith.dopaminediet.domain.repository.UsageRepository
import javax.inject.Inject
class UsageRepositoryImpl @Inject constructor() : UsageRepository {
    override suspend fun getUsageSummary(startEpochMillis: Long, endEpochMillis: Long): List<AppUsageSummary> = emptyList()
}
