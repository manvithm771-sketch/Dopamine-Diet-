package com.manvith.dopaminediet.data.appblocking

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.manvith.dopaminediet.domain.appblocking.repository.AppBlockingRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.appBlockingDataStore by preferencesDataStore(name = "app_blocking_preferences")

@Singleton
class AppBlockingRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : AppBlockingRepository {

    private val dataStore: DataStore<Preferences> = context.appBlockingDataStore
    private val blockedPackagesKey = stringSetPreferencesKey("blocked_package_names")

    override fun observeBlockedPackages(): Flow<Set<String>> =
        dataStore.data.map { preferences -> preferences[blockedPackagesKey] ?: emptySet() }

    override suspend fun setAppBlocked(packageName: String, isBlocked: Boolean) {
        dataStore.edit { preferences ->
            val updated = (preferences[blockedPackagesKey] ?: emptySet()).toMutableSet()
            if (isBlocked) updated.add(packageName) else updated.remove(packageName)
            preferences[blockedPackagesKey] = updated
        }
    }
}
