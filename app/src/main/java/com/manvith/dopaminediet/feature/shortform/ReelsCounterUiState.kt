package com.manvith.dopaminediet.feature.shortform

import com.manvith.dopaminediet.domain.shortform.model.ReelCountSummary
import com.manvith.dopaminediet.domain.shortform.model.DailyReelCount

data class ReelsCounterUiState(
    val isLoading: Boolean = true,
    val isAccessibilityEnabled: Boolean = false,
    val summary: ReelCountSummary? = null,
    val weeklyHistory: List<DailyReelCount> = emptyList(),
    val errorMessage: String? = null
)
