package com.manvith.dopaminediet.domain.applimits.repository

import com.manvith.dopaminediet.domain.applimits.model.AppLimit
import kotlinx.coroutines.flow.Flow

interface AppLimitRepository {
    fun observeLimits(): Flow<List<AppLimit>>
    suspend fun getLimits(): List<AppLimit>
    suspend fun setLimit(packageName: String, limitSeconds: Long)
    suspend fun removeLimit(packageName: String)
}
