package com.manvith.dopaminediet.domain.shortformblocking.reels.repository

import com.manvith.dopaminediet.domain.shortformblocking.reels.model.ReelsBlockingSettings
import kotlinx.coroutines.flow.Flow

interface ReelsBlockingRepository {
    fun observeSettings(): Flow<ReelsBlockingSettings>
    suspend fun getSettings(): ReelsBlockingSettings
    suspend fun updateSettings(settings: ReelsBlockingSettings)
}
