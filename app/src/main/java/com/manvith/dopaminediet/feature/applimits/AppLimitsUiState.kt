package com.manvith.dopaminediet.feature.applimits
import com.manvith.dopaminediet.domain.appblocking.model.InstalledApp
import com.manvith.dopaminediet.domain.applimits.model.AppLimit
data class AppLimitsUiState(val installedApps: List<InstalledApp> = emptyList(), val limits: List<AppLimit> = emptyList(), val isLoading: Boolean = true, val errorMessage: String? = null)
