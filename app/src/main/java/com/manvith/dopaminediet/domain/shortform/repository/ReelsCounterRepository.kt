package com.manvith.dopaminediet.domain.shortform.repository

import com.manvith.dopaminediet.domain.shortform.model.ReelCountSummary
import com.manvith.dopaminediet.domain.shortform.model.DailyReelCount
import com.manvith.dopaminediet.domain.shortform.model.ReelPlatform
import kotlinx.coroutines.flow.Flow

interface ReelsCounterRepository {
    fun observeTodayCount(): Flow<ReelCountSummary>
    fun observeRecentDays(days: Int = 7): Flow<List<DailyReelCount>>
    suspend fun getTodayCount(): ReelCountSummary
    suspend fun recordInteraction(platform: ReelPlatform)
    suspend fun resetTodayCount()
}
