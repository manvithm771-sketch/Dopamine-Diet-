package com.manvith.dopaminediet.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/*
 * Keep the existing on-disk names. This avoids silently losing preferences
 * already written by earlier versions of the app while giving repositories
 * one injectable access point.
 */
private val Context.appBlockingPreferences by
    preferencesDataStore(name = "app_blocking_preferences")

val Context.websiteBlockingPreferencesDataStore by
    preferencesDataStore(name = "website_blocking_preferences")

private val Context.reelsCounterPreferences by
    preferencesDataStore(name = "reels_counter")

@Singleton
class UserPreferencesDataStore @Inject constructor(
    @ApplicationContext context: Context
) {
    val appBlocking: DataStore<Preferences> = context.appBlockingPreferences
    val websiteBlocking: DataStore<Preferences> = context.websiteBlockingPreferencesDataStore
    val reelsCounter: DataStore<Preferences> = context.reelsCounterPreferences
}
