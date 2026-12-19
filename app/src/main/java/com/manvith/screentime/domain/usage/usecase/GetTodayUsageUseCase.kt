package com.manvith.screentime.domain.usage.usecase

import com.manvith.screentime.domain.usage.repository.UsageRepository
import javax.inject.Inject

class GetTodayUsageUseCase @Inject constructor(
    private val repository: UsageRepository
) {
    suspend operator fun invoke() = repository.getTodayUsage()
}
