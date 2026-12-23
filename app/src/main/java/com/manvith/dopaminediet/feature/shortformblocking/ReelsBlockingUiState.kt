package com.manvith.dopaminediet.feature.shortformblocking

import com.manvith.dopaminediet.domain.reelsblocking.model.ReelsBlockingSettings

data class ReelsBlockingUiState(
    val settings: ReelsBlockingSettings = ReelsBlockingSettings(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)
