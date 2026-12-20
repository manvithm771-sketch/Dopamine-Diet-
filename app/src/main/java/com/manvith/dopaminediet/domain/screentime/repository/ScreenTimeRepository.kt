package com.manvith.dopaminediet.domain.screentime.repository

import com.manvith.dopaminediet.domain.screentime.model.ScreenTimeSummary

interface ScreenTimeRepository {
    fun hasUsageAccess(): Boolean
    fun openUsageAccessSettings()
    suspend fun getUsageForDay(startMillis: Long, endMillis: Long): ScreenTimeSummary
}
