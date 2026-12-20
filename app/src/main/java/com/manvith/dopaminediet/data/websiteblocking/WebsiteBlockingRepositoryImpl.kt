package com.manvith.dopaminediet.data.websiteblocking

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.manvith.dopaminediet.domain.websiteblocking.model.BlockedWebsite
import com.manvith.dopaminediet.domain.websiteblocking.repository.WebsiteBlockingRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.websiteBlockingDataStore by preferencesDataStore(name = "website_blocking_preferences")
internal val blockedWebsiteDomainsKey = stringSetPreferencesKey("blocked_website_domains")
internal val websiteProtectionActiveKey = booleanPreferencesKey("website_protection_active")

@Singleton
class WebsiteBlockingRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : WebsiteBlockingRepository {
    override fun observeBlockedWebsites(): Flow<List<BlockedWebsite>> =
        context.websiteBlockingDataStore.data.map { preferences ->
            (preferences[blockedWebsiteDomainsKey] ?: emptySet()).sorted().map { BlockedWebsite(it) }
        }

    override fun observeProtectionActive(): Flow<Boolean> =
        context.websiteBlockingDataStore.data.map { it[websiteProtectionActiveKey] ?: false }

    override suspend fun addWebsite(website: BlockedWebsite) {
        context.websiteBlockingDataStore.edit { prefs ->
            val domains = (prefs[blockedWebsiteDomainsKey] ?: emptySet()).toMutableSet()
            domains.add(website.domain)
            prefs[blockedWebsiteDomainsKey] = domains
        }
    }

    override suspend fun removeWebsite(domain: String) {
        context.websiteBlockingDataStore.edit { prefs ->
            val domains = (prefs[blockedWebsiteDomainsKey] ?: emptySet()).toMutableSet()
            domains.remove(domain)
            prefs[blockedWebsiteDomainsKey] = domains
        }
    }

    override suspend fun setProtectionActive(active: Boolean) {
        context.websiteBlockingDataStore.edit { it[websiteProtectionActiveKey] = active }
    }
}
