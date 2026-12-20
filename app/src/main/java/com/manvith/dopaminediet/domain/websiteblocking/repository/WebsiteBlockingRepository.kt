package com.manvith.dopaminediet.domain.websiteblocking.repository

import com.manvith.dopaminediet.domain.websiteblocking.model.BlockedWebsite
import kotlinx.coroutines.flow.Flow

interface WebsiteBlockingRepository {
    fun observeBlockedWebsites(): Flow<List<BlockedWebsite>>
    fun observeProtectionActive(): Flow<Boolean>
    suspend fun addWebsite(website: BlockedWebsite)
    suspend fun removeWebsite(domain: String)
    suspend fun setProtectionActive(active: Boolean)
}
