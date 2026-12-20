package com.manvith.dopaminediet.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Application-wide Preferences DataStore.
 *
 * Feature repositories share this instance so preferences are stored in one
 * consistent file and are not backed by competing DataStore delegates.
 */
val Context.userPreferencesDataStore: DataStore<Preferences> by
    preferencesDataStore(name = "dopamine_diet_preferences")

@Singleton
class UserPreferencesDataStore @Inject constructor(
    @ApplicationContext context: Context
) {
    val dataStore: DataStore<Preferences> = context.userPreferencesDataStore
}
