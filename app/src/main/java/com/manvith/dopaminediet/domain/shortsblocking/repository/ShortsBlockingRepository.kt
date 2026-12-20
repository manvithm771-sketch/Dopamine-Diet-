package com.manvith.dopaminediet.domain.shortsblocking.repository

import com.manvith.dopaminediet.domain.shortsblocking.model.ShortsBlockingSettings
import kotlinx.coroutines.flow.Flow

interface ShortsBlockingRepository {
    fun observeSettings(): Flow<ShortsBlockingSettings>
    suspend fun getSettings(): ShortsBlockingSettings
    suspend fun updateSettings(settings: ShortsBlockingSettings)
}
