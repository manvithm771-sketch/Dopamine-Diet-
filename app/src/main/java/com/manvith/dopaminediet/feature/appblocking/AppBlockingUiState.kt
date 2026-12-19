package com.manvith.dopaminediet.feature.appblocking

import com.manvith.dopaminediet.domain.appblocking.model.InstalledApp

data class AppBlockingUiState(
    val isLoading: Boolean = true,
    val installedApps: List<InstalledApp> = emptyList(),
    val selectedPackageNames: Set<String> = emptySet(),
    val errorMessage: String? = null
)
