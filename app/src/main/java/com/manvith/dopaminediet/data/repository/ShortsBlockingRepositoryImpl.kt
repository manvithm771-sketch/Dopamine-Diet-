package com.manvith.dopaminediet.data.repository

import androidx.datastore.preferences.core.edit
import com.manvith.dopaminediet.data.local.datastore.PreferencesKeys
import com.manvith.dopaminediet.data.local.datastore.UserPreferencesDataStore
import com.manvith.dopaminediet.domain.shortformblocking.shorts.model.ShortsBlockingSettings
import com.manvith.dopaminediet.domain.shortformblocking.shorts.repository.ShortsBlockingRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

@Singleton
class ShortsBlockingRepositoryImpl @Inject constructor(
    private val dataStore: UserPreferencesDataStore
) : ShortsBlockingRepository {
    override fun observeSettings(): Flow<ShortsBlockingSettings> =
        dataStore.appBlocking.data.map { preferences ->
            ShortsBlockingSettings(
                isEnabled = preferences[PreferencesKeys.SHORTS_BLOCKING_ENABLED] ?: false
            )
        }

    override suspend fun getSettings(): ShortsBlockingSettings =
        observeSettings().first()

    override suspend fun updateSettings(settings: ShortsBlockingSettings) {
        dataStore.appBlocking.edit { preferences ->
            preferences[PreferencesKeys.SHORTS_BLOCKING_ENABLED] = settings.isEnabled
        }
    }
}
