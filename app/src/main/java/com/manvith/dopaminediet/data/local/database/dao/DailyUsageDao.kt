package com.manvith.dopaminediet.data.local.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.manvith.dopaminediet.data.local.database.entity.DailyUsageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyUsageDao {
    @Upsert
    suspend fun upsert(summary: DailyUsageEntity)

    @Query("SELECT * FROM daily_usage WHERE dateStartMillis = :dateStartMillis LIMIT 1")
    fun observeForDay(dateStartMillis: Long): Flow<DailyUsageEntity?>

    @Query("SELECT * FROM daily_usage WHERE dateStartMillis BETWEEN :startMillis AND :endMillis ORDER BY dateStartMillis DESC")
    fun observeRange(startMillis: Long, endMillis: Long): Flow<List<DailyUsageEntity>>

    @Query("SELECT * FROM daily_usage WHERE dateStartMillis BETWEEN :startMillis AND :endMillis ORDER BY dateStartMillis DESC")
    suspend fun getRange(startMillis: Long, endMillis: Long): List<DailyUsageEntity>

    @Query("DELETE FROM daily_usage WHERE dateStartMillis = :dateStartMillis")
    suspend fun deleteForDay(dateStartMillis: Long)
}
