package com.manvith.dopaminediet.data.repository

import androidx.datastore.preferences.core.edit
import com.manvith.dopaminediet.data.local.datastore.PreferencesKeys
import com.manvith.dopaminediet.data.local.datastore.UserPreferencesDataStore
import com.manvith.dopaminediet.domain.applimits.model.AppLimit
import com.manvith.dopaminediet.domain.applimits.repository.AppLimitRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

@Singleton
class AppLimitRepositoryImpl @Inject constructor(
    private val preferences: UserPreferencesDataStore
) : AppLimitRepository {
    override fun observeLimits(): Flow<List<AppLimit>> =
        preferences.appBlocking.data.map { values -> decode(values[PreferencesKeys.APP_LIMITS].orEmpty()) }

    override suspend fun getLimits(): List<AppLimit> =
        decode(preferences.appBlocking.data.first()[PreferencesKeys.APP_LIMITS].orEmpty())

    override suspend fun setLimit(packageName: String, limitSeconds: Long) {
        require(packageName.isNotBlank() && limitSeconds > 0L)
        preferences.appBlocking.edit { values ->
            val updated = decode(values[PreferencesKeys.APP_LIMITS].orEmpty())
                .associate { it.packageName to it.limitSeconds }.toMutableMap()
            updated[packageName] = limitSeconds
            values[PreferencesKeys.APP_LIMITS] = updated.map { (pkg, seconds) -> "$pkg|$seconds" }.toSet()
        }
    }

    override suspend fun removeLimit(packageName: String) {
        preferences.appBlocking.edit { values ->
            val updated = decode(values[PreferencesKeys.APP_LIMITS].orEmpty())
                .filterNot { it.packageName == packageName }
            values[PreferencesKeys.APP_LIMITS] =
                updated.map { "${it.packageName}|${it.limitSeconds}" }.toSet()
        }
    }

    private fun decode(entries: Set<String>): List<AppLimit> = entries.mapNotNull { entry ->
        val separator = entry.lastIndexOf('|')
        if (separator <= 0) return@mapNotNull null
        val seconds = entry.substring(separator + 1).toLongOrNull() ?: return@mapNotNull null
        if (seconds <= 0L) return@mapNotNull null
        AppLimit(entry.substring(0, separator), seconds)
    }.sortedBy { it.packageName }
}
