package com.manvith.dopaminediet.domain.appblocking.repository

import kotlinx.coroutines.flow.Flow

interface AppBlockingRepository {
    fun observeBlockedPackages(): Flow<Set<String>>
    suspend fun getBlockedPackages(): Set<String>
    suspend fun setAppBlocked(packageName: String, isBlocked: Boolean)
}
