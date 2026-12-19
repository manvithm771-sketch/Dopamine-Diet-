package com.manvith.dopaminediet.feature.appblocking

data class AppBlockingUiState(
    val isLoading: Boolean = false,
    val selectedPackageNames: Set<String> = emptySet(),
    val errorMessage: String? = null
)
