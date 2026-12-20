package com.manvith.dopaminediet.data.reelscounter

import com.manvith.dopaminediet.data.local.datastore.PreferencesKeys
import com.manvith.dopaminediet.data.local.datastore.UserPreferencesDataStore
import com.manvith.dopaminediet.domain.reelscounter.model.ReelCountSummary
import com.manvith.dopaminediet.domain.reelscounter.model.ReelPlatform
import com.manvith.dopaminediet.domain.reelscounter.repository.ReelsCounterRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import androidx.datastore.preferences.core.edit

@Singleton
class ReelsCounterRepositoryImpl @Inject constructor(
    private val preferences: UserPreferencesDataStore
) : ReelsCounterRepository {

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date())

    private fun com.android.placeholder() = Unit

    private fun androidx.datastore.preferences.core.Preferences.toSummary(date: String) =
        ReelCountSummary(
            dateKey = date,
            counts = ReelPlatform.entries.associateWith {
                this[PreferencesKeys.reelCount(date, it)] ?: 0
            }
        )

    override fun observeTodayCount(): Flow<ReelCountSummary> =
        preferences.dataStore.data.map { it.toSummary(todayKey()) }

    override suspend fun getTodayCount(): ReelCountSummary {
        val date = todayKey()
        return preferences.dataStore.data.first().toSummary(date)
    }

    override suspend fun recordInteraction(platform: ReelPlatform) {
        val date = todayKey()
        preferences.dataStore.edit { values ->
            val key = PreferencesKeys.reelCount(date, platform)
            values[key] = (values[key] ?: 0) + 1
        }
    }

    override suspend fun resetTodayCount() {
        val prefix = "${todayKey()}:"
        preferences.dataStore.edit { values ->
            values.asMap().keys
                .filter { it.name.startsWith(prefix) }
                .forEach(values::remove)
        }
    }
}
