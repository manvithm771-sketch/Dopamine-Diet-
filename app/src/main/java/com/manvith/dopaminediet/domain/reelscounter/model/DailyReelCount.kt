package com.manvith.dopaminediet.domain.reelscounter.model

data class DailyReelCount(val dateKey: String, val counts: Map<ReelPlatform, Int>) {
    val totalCount: Int get() = counts.values.sum()
}
