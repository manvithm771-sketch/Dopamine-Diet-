package com.manvith.dopaminediet.data.local.datastore

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.manvith.dopaminediet.domain.shortform.model.ReelPlatform

/**
 * Central registry for keys stored in [UserPreferencesDataStore].
 */
object PreferencesKeys {
    val BLOCKED_PACKAGE_NAMES = stringSetPreferencesKey("blocked_package_names")
    val APP_BLOCK_RULES = stringSetPreferencesKey("app_block_rules")
    val BLOCKED_WEBSITE_DOMAINS = stringSetPreferencesKey("blocked_website_domains")
    val KEEP_APP_BLOCKING_ACTIVE_SETUP_COMPLETED = booleanPreferencesKey("keep_app_blocking_active_setup_completed")
    val WEBSITE_PROTECTION_ACTIVE = booleanPreferencesKey("website_protection_active")
    val APP_LIMITS = stringSetPreferencesKey("app_limits")
    val REELS_BLOCKING_ENABLED = booleanPreferencesKey("reels_blocking_enabled")
    val REELS_BLOCKING_PLATFORMS = stringSetPreferencesKey("reels_blocking_platforms")
    val SHORTS_BLOCKING_ENABLED = booleanPreferencesKey("shorts_blocking_enabled")

    fun reelCount(date: String, platform: ReelPlatform) =
        intPreferencesKey("$date:${platform.name}")
}
