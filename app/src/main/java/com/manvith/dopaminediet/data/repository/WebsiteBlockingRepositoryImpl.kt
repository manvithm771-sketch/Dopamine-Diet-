package com.manvith.dopaminediet.data.repository

import androidx.datastore.preferences.core.edit
import com.manvith.dopaminediet.data.local.datastore.PreferencesKeys
import com.manvith.dopaminediet.data.local.datastore.UserPreferencesDataStore
import com.manvith.dopaminediet.data.mapper.toBlockedWebsites
import com.manvith.dopaminediet.data.mapper.toStorageDomain
import com.manvith.dopaminediet.domain.websiteblocking.model.BlockedWebsite
import com.manvith.dopaminediet.domain.websiteblocking.repository.WebsiteBlockingRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class WebsiteBlockingRepositoryImpl @Inject constructor(
    private val preferences: UserPreferencesDataStore
) : WebsiteBlockingRepository {
    override fun observeBlockedWebsites(): Flow<List<BlockedWebsite>> =
        preferences.websiteBlocking.data.map { values ->
            (values[PreferencesKeys.BLOCKED_WEBSITE_DOMAINS] ?: emptySet())
                .toBlockedWebsites()
        }

    override fun observeProtectionActive(): Flow<Boolean> =
        preferences.websiteBlocking.data.map { values ->
            values[PreferencesKeys.WEBSITE_PROTECTION_ACTIVE] ?: false
        }

    override suspend fun addWebsite(website: BlockedWebsite) {
        preferences.websiteBlocking.edit { values ->
            val domains = (values[PreferencesKeys.BLOCKED_WEBSITE_DOMAINS] ?: emptySet()).toMutableSet()
            domains.add(website.toStorageDomain())
            values[PreferencesKeys.BLOCKED_WEBSITE_DOMAINS] = domains
        }
    }

    override suspend fun removeWebsite(domain: String) {
        preferences.websiteBlocking.edit { values ->
            val domains = (values[PreferencesKeys.BLOCKED_WEBSITE_DOMAINS] ?: emptySet()).toMutableSet()
            domains.remove(domain)
            values[PreferencesKeys.BLOCKED_WEBSITE_DOMAINS] = domains
        }
    }

    override suspend fun setProtectionActive(active: Boolean) {
        preferences.websiteBlocking.edit { values ->
            values[PreferencesKeys.WEBSITE_PROTECTION_ACTIVE] = active
        }
    }
}
