package com.manvith.screentime.domain.usage.repository

import com.manvith.screentime.domain.usage.model.UsageSummary

interface UsageRepository {
    fun hasUsageAccess(): Boolean
    suspend fun getTodayUsage(): UsageSummary
}
