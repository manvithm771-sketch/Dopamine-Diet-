package com.manvith.dopaminediet.domain.shortformblocking.shorts.repository

import com.manvith.dopaminediet.domain.shortformblocking.shorts.model.ShortsBlockingSettings
import kotlinx.coroutines.flow.Flow

interface ShortsBlockingRepository {
    fun observeSettings(): Flow<ShortsBlockingSettings>
    suspend fun getSettings(): ShortsBlockingSettings
    suspend fun updateSettings(settings: ShortsBlockingSettings)
}
