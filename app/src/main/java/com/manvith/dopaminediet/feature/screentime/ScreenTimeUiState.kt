package com.manvith.dopaminediet.feature.screentime

import com.manvith.dopaminediet.domain.screentime.model.AppUsage
import com.manvith.dopaminediet.domain.screentime.model.ScreenTimeSummary

data class ScreenTimeUiState(
    val isLoading: Boolean = true,
    val hasUsageAccess: Boolean = false,
    val totalUsageMillis: Long = 0L,
    val mostUsedApps: List<AppUsage> = emptyList(),
    val history: List<ScreenTimeSummary> = emptyList(),
    val errorMessage: String? = null
)
