package com.manvith.dopaminediet.feature.reelscounter

import com.manvith.dopaminediet.domain.reelscounter.model.ReelCountSummary

data class ReelsCounterUiState(
    val isLoading: Boolean = true,
    val isAccessibilityEnabled: Boolean = false,
    val summary: ReelCountSummary? = null,
    val errorMessage: String? = null
)
