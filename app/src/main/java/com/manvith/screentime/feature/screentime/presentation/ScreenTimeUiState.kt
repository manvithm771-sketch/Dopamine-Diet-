package com.manvith.screentime.feature.screentime.presentation

import com.manvith.screentime.domain.usage.model.AppUsage

data class ScreenTimeUiState(
    val isLoading: Boolean = true,
    val hasUsageAccess: Boolean = false,
    val totalUsageMillis: Long = 0L,
    val mostUsedApps: List<AppUsage> = emptyList(),
    val errorMessage: String? = null
)
