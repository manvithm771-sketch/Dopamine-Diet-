package com.manvith.dopaminediet.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.manvith.dopaminediet.data.local.database.entity.DailyActivityEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyActivityDao {
    @Insert
    suspend fun insert(activity: DailyActivityEntity): Long

    @Query("SELECT * FROM daily_activity WHERE dateKey = :dateKey ORDER BY occurredAtMillis DESC")
    fun observeForDay(dateKey: String): Flow<List<DailyActivityEntity>>

    @Query("SELECT * FROM daily_activity WHERE dateKey = :dateKey ORDER BY occurredAtMillis DESC")
    suspend fun getForDay(dateKey: String): List<DailyActivityEntity>

    @Query("DELETE FROM daily_activity WHERE dateKey = :dateKey")
    suspend fun deleteForDay(dateKey: String)
}
