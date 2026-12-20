package com.manvith.dopaminediet.data.repository

import androidx.datastore.preferences.core.edit
import com.manvith.dopaminediet.data.local.datastore.PreferencesKeys
import com.manvith.dopaminediet.data.local.datastore.UserPreferencesDataStore
import com.manvith.dopaminediet.data.mapper.toReelCountSummary
import com.manvith.dopaminediet.data.mapper.toDailyReelCount
import com.manvith.dopaminediet.domain.reelscounter.model.ReelCountSummary
import com.manvith.dopaminediet.domain.reelscounter.model.DailyReelCount
import com.manvith.dopaminediet.domain.reelscounter.model.ReelPlatform
import com.manvith.dopaminediet.domain.reelscounter.repository.ReelsCounterRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

@Singleton
class ReelsCounterRepositoryImpl @Inject constructor(
    private val preferences: UserPreferencesDataStore
) : ReelsCounterRepository {
    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date())

    override fun observeTodayCount(): Flow<ReelCountSummary> =
        preferences.reelsCounter.data.map { it.toReelCountSummary(todayKey()) }

    override fun observeRecentDays(days: Int): Flow<List<DailyReelCount>> {
        val safeDays = days.coerceIn(1, 90)
        return preferences.reelsCounter.data.map { values ->
            (safeDays - 1 downTo 0).map { offset ->
                val date = LocalDate.now().minusDays(offset.toLong()).toString()
                values.toDailyReelCount(date)
            }
        }
    }

    override suspend fun getTodayCount(): ReelCountSummary {
        val date = todayKey()
        return preferences.reelsCounter.data.first().toReelCountSummary(date)
    }

    override suspend fun recordInteraction(platform: ReelPlatform) {
        val date = todayKey()
        preferences.reelsCounter.edit { values ->
            val key = PreferencesKeys.reelCount(date, platform)
            values[key] = (values[key] ?: 0) + 1
        }
    }

    override suspend fun resetTodayCount() {
        val prefix = "${todayKey()}:"
        preferences.reelsCounter.edit { values ->
            val keysToRemove = values.asMap().keys.filter { it.name.startsWith(prefix) }
            keysToRemove.forEach { key -> values.remove(key) }
        }
    }
}
