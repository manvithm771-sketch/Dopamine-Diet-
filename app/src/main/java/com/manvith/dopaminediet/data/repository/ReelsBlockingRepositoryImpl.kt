package com.manvith.dopaminediet.data.repository

import androidx.datastore.preferences.core.edit
import com.manvith.dopaminediet.data.local.datastore.PreferencesKeys
import com.manvith.dopaminediet.data.local.datastore.UserPreferencesDataStore
import com.manvith.dopaminediet.domain.shortformblocking.reels.model.ReelsBlockingSettings
import com.manvith.dopaminediet.domain.shortformblocking.reels.repository.ReelsBlockingRepository
import com.manvith.dopaminediet.domain.shortform.model.ReelPlatform
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

@Singleton
class ReelsBlockingRepositoryImpl @Inject constructor(
    private val dataStore: UserPreferencesDataStore
) : ReelsBlockingRepository {
    override fun observeSettings(): Flow<ReelsBlockingSettings> =
        dataStore.appBlocking.data.map { preferences ->
            ReelsBlockingSettings(
                isEnabled = preferences[PreferencesKeys.REELS_BLOCKING_ENABLED] ?: false,
                protectedPlatforms = preferences[PreferencesKeys.REELS_BLOCKING_PLATFORMS]
                    .orEmpty().mapNotNull { runCatching { ReelPlatform.valueOf(it) }.getOrNull() }.toSet()
            )
        }

    override suspend fun getSettings(): ReelsBlockingSettings =
        observeSettings().first()

    override suspend fun updateSettings(settings: ReelsBlockingSettings) {
        dataStore.appBlocking.edit { preferences ->
            preferences[PreferencesKeys.REELS_BLOCKING_ENABLED] = settings.isEnabled
            preferences[PreferencesKeys.REELS_BLOCKING_PLATFORMS] = settings.protectedPlatforms.map { it.name }.toSet()
        }
    }
}
