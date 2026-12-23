package com.manvith.dopaminediet.feature.shortformblocking

import com.manvith.dopaminediet.domain.shortformblocking.shorts.model.ShortsBlockingSettings

data class ShortsBlockingUiState(
    val settings: ShortsBlockingSettings = ShortsBlockingSettings(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)
