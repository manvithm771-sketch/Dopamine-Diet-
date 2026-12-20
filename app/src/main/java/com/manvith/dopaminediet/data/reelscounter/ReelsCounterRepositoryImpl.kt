package com.manvith.dopaminediet.data.reelscounter

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.manvith.dopaminediet.domain.reelscounter.model.ReelCountSummary
import com.manvith.dopaminediet.domain.reelscounter.model.ReelPlatform
import com.manvith.dopaminediet.domain.reelscounter.repository.ReelsCounterRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.reelsCounterDataStore: DataStore<Preferences> by
    preferencesDataStore(name = "reels_counter")

@Singleton
class ReelsCounterRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : ReelsCounterRepository {
    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date())

    private fun preferenceKey(date: String, platform: ReelPlatform) =
        intPreferencesKey("$date:${platform.name}")

    private fun Preferences.toSummary(date: String) = ReelCountSummary(
        dateKey = date,
        counts = ReelPlatform.entries.associateWith { this[preferenceKey(date, it)] ?: 0 }
    )

    override fun observeTodayCount(): Flow<ReelCountSummary> =
        context.reelsCounterDataStore.data.map { it.toSummary(todayKey()) }

    override suspend fun getTodayCount(): ReelCountSummary {
        val date = todayKey()
        return context.reelsCounterDataStore.data.first().toSummary(date)
    }

    override suspend fun recordInteraction(platform: ReelPlatform) {
        val date = todayKey()
        context.reelsCounterDataStore.edit { preferences ->
            val key = preferenceKey(date, platform)
            preferences[key] = (preferences[key] ?: 0) + 1
        }
    }

    override suspend fun resetTodayCount() {
        val prefix = "${todayKey()}:"
        context.reelsCounterDataStore.edit { preferences ->
            preferences.asMap().keys.filter { it.name.startsWith(prefix) }
                .forEach { preferences.remove(it) }
        }
    }
}
