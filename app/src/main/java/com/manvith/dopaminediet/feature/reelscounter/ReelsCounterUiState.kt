package com.manvith.dopaminediet.feature.reelscounter

import com.manvith.dopaminediet.domain.reelscounter.model.ReelCountSummary
import com.manvith.dopaminediet.domain.reelscounter.model.DailyReelCount

data class ReelsCounterUiState(
    val isLoading: Boolean = true,
    val isAccessibilityEnabled: Boolean = false,
    val summary: ReelCountSummary? = null,
    val weeklyHistory: List<DailyReelCount> = emptyList(),
    val errorMessage: String? = null
)
