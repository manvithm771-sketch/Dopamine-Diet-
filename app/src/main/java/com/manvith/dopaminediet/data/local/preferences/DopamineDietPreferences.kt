package com.manvith.dopaminediet.data.local.preferences
import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
val Context.screenTimeDataStore by preferencesDataStore(name = "dopamine_diet_preferences")
