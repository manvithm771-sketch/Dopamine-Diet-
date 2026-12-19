package com.manvith.screentime.data.local.preferences
import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
val Context.screenTimeDataStore by preferencesDataStore(name = "screen_time_preferences")
