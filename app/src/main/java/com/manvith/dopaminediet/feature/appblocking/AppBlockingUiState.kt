package com.manvith.dopaminediet.feature.appblocking

import com.manvith.dopaminediet.domain.appblocking.model.InstalledApp

data class AppBlockingUiState(
    val isLoading: Boolean = true,
    val installedApps: List<InstalledApp> = emptyList(),
    val blockedPackageNames: Set<String> = emptySet(),
    val searchQuery: String = "",
    val isAccessibilityServiceEnabled: Boolean = false,
    val errorMessage: String? = null,
    val keepBlockingSetupCompleted: Boolean = false
)
