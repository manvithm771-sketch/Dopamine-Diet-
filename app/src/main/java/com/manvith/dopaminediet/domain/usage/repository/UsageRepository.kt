package com.manvith.dopaminediet.domain.usage.repository

import com.manvith.dopaminediet.domain.usage.model.UsageSummary

interface UsageRepository {
    fun hasUsageAccess(): Boolean
    suspend fun getTodayUsage(): UsageSummary
}
