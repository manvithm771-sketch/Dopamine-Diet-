package com.manvith.dopaminediet.data.repository

import androidx.datastore.preferences.core.edit
import com.manvith.dopaminediet.data.local.datastore.PreferencesKeys
import com.manvith.dopaminediet.data.local.datastore.UserPreferencesDataStore
import com.manvith.dopaminediet.domain.appblocking.repository.AppBlockingRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

@Singleton
class AppBlockingRepositoryImpl @Inject constructor(
    private val preferences: UserPreferencesDataStore
) : AppBlockingRepository {

    override fun observeBlockedPackages(): Flow<Set<String>> =
        combine(
            preferences.appBlocking.data,
            flow {
                while (true) {
                    emit(Unit)
                    delay(RULE_EXPIRY_CHECK_INTERVAL_MS)
                }
            }
        ) { values, _ ->
            activePackages(values)
        }.distinctUntilChanged()

    override suspend fun getBlockedPackages(): Set<String> =
        activePackages(preferences.appBlocking.data.first())

    private fun activePackages(values: androidx.datastore.preferences.core.Preferences): Set<String> {
        val now = System.currentTimeMillis()
        val legacyPermanentRules =
            values[PreferencesKeys.BLOCKED_PACKAGE_NAMES].orEmpty()
        val persistedRules = values[PreferencesKeys.APP_BLOCK_RULES].orEmpty()
            .mapNotNull(::decodeRule)
            .filter { (_, expiry) -> expiry == null || expiry > now }
            .map { (packageName, _) -> packageName }
            .toSet()
        return legacyPermanentRules + persistedRules
    }

    override suspend fun isKeepBlockingSetupCompleted(): Boolean =
        preferences.appBlocking.data.first()[PreferencesKeys.KEEP_APP_BLOCKING_ACTIVE_SETUP_COMPLETED] ?: false

    override suspend fun setKeepBlockingSetupCompleted(completed: Boolean) {
        preferences.appBlocking.edit { values ->
            values[PreferencesKeys.KEEP_APP_BLOCKING_ACTIVE_SETUP_COMPLETED] = completed
        }
    }

    override suspend fun setAppBlocked(
        packageName: String,
        isBlocked: Boolean,
        expiresAtMillis: Long?
    ) {
        require(packageName.isNotBlank()) { "Package name cannot be blank." }
        require(expiresAtMillis == null || expiresAtMillis > System.currentTimeMillis()) {
            "A timed block must expire in the future."
        }

        preferences.appBlocking.edit { values ->
            val legacy = values[PreferencesKeys.BLOCKED_PACKAGE_NAMES]
                .orEmpty().toMutableSet()
            val rules = values[PreferencesKeys.APP_BLOCK_RULES]
                .orEmpty().toMutableSet()

            // Remove any previous representation before writing the new rule.
            legacy.remove(packageName)
            rules.removeAll { decodeRule(it)?.first == packageName }
            val now = System.currentTimeMillis()
            rules.removeAll { encoded ->
                val expiry = decodeRule(encoded)?.second
                expiry != null && expiry <= now
            }

            if (isBlocked) {
                val expiryToken = expiresAtMillis?.toString() ?: PERMANENT_RULE_TOKEN
                rules.add("$packageName|$expiryToken")
            }

            values[PreferencesKeys.BLOCKED_PACKAGE_NAMES] = legacy
            values[PreferencesKeys.APP_BLOCK_RULES] = rules
        }
    }

    private fun decodeRule(encoded: String): Pair<String, Long?>? {
        val separator = encoded.lastIndexOf('|')
        if (separator <= 0 || separator == encoded.lastIndex) return null
        val packageName = encoded.substring(0, separator)
        val expiryToken = encoded.substring(separator + 1)
        val expiry = if (expiryToken == PERMANENT_RULE_TOKEN) {
            null
        } else {
            expiryToken.toLongOrNull() ?: return null
        }
        return packageName to expiry
    }

    private companion object {
        const val PERMANENT_RULE_TOKEN = "permanent"
        const val RULE_EXPIRY_CHECK_INTERVAL_MS = 1_000L
    }
}
