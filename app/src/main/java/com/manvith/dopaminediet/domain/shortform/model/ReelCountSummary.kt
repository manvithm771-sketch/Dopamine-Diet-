package com.manvith.dopaminediet.domain.shortform.model

data class ReelCountSummary(val dateKey: String, val counts: Map<ReelPlatform, Int>) {
    val totalCount: Int get() = counts.values.sum()
}
