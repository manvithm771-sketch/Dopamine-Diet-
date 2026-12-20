package com.manvith.dopaminediet.data.local.datastore

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.manvith.dopaminediet.domain.reelscounter.model.ReelPlatform

/**
 * Central registry for keys stored in [UserPreferencesDataStore].
 */
object PreferencesKeys {
    val BLOCKED_PACKAGE_NAMES = stringSetPreferencesKey("blocked_package_names")
    val BLOCKED_WEBSITE_DOMAINS = stringSetPreferencesKey("blocked_website_domains")
    val WEBSITE_PROTECTION_ACTIVE = booleanPreferencesKey("website_protection_active")

    fun reelCount(date: String, platform: ReelPlatform) =
        intPreferencesKey("reels:$date:${platform.name}")
}
