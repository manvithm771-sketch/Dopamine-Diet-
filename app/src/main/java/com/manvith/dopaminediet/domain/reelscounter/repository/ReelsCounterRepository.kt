package com.manvith.dopaminediet.domain.reelscounter.repository

import com.manvith.dopaminediet.domain.reelscounter.model.ReelCountSummary
import com.manvith.dopaminediet.domain.reelscounter.model.ReelPlatform
import kotlinx.coroutines.flow.Flow

interface ReelsCounterRepository {
    fun observeTodayCount(): Flow<ReelCountSummary>
    suspend fun getTodayCount(): ReelCountSummary
    suspend fun recordInteraction(platform: ReelPlatform)
    suspend fun resetTodayCount()
}
