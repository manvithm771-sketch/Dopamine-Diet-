package com.manvith.dopaminediet.data.repository

import androidx.datastore.preferences.core.edit
import com.manvith.dopaminediet.data.local.datastore.PreferencesKeys
import com.manvith.dopaminediet.data.local.datastore.UserPreferencesDataStore
import com.manvith.dopaminediet.domain.appblocking.repository.AppBlockingRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

@Singleton
class AppBlockingRepositoryImpl @Inject constructor(
    private val preferences: UserPreferencesDataStore
) : AppBlockingRepository {
    override fun observeBlockedPackages(): Flow<Set<String>> =
        preferences.appBlocking.data.map { values ->
            values[PreferencesKeys.BLOCKED_PACKAGE_NAMES] ?: emptySet()
        }

    override suspend fun getBlockedPackages(): Set<String> =
        preferences.appBlocking.data.first()[PreferencesKeys.BLOCKED_PACKAGE_NAMES] ?: emptySet()

    override suspend fun setAppBlocked(packageName: String, isBlocked: Boolean) {
        preferences.appBlocking.edit { values ->
            val updated = (values[PreferencesKeys.BLOCKED_PACKAGE_NAMES] ?: emptySet()).toMutableSet()
            if (isBlocked) updated.add(packageName) else updated.remove(packageName)
            values[PreferencesKeys.BLOCKED_PACKAGE_NAMES] = updated
        }
    }
}
