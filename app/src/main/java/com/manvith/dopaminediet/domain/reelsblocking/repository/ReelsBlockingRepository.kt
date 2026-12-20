package com.manvith.dopaminediet.domain.reelsblocking.repository

import com.manvith.dopaminediet.domain.reelsblocking.model.ReelsBlockingSettings
import kotlinx.coroutines.flow.Flow

interface ReelsBlockingRepository {
    fun observeSettings(): Flow<ReelsBlockingSettings>
    suspend fun getSettings(): ReelsBlockingSettings
    suspend fun updateSettings(settings: ReelsBlockingSettings)
}
