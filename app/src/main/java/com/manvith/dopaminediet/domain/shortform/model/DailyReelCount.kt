package com.manvith.dopaminediet.domain.shortform.model

data class DailyReelCount(val dateKey: String, val counts: Map<ReelPlatform, Int>) {
    val totalCount: Int get() = counts.values.sum()
}
