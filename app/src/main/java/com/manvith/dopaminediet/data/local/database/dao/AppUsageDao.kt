package com.manvith.dopaminediet.data.local.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.manvith.dopaminediet.data.local.database.entity.AppUsageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AppUsageDao {
    @Upsert
    suspend fun upsertAll(usages: List<AppUsageEntity>)

    @Query("SELECT * FROM app_usage WHERE dateStartMillis = :dateStartMillis ORDER BY foregroundTimeMillis DESC")
    fun observeForDay(dateStartMillis: Long): Flow<List<AppUsageEntity>>

    @Query("SELECT * FROM app_usage WHERE dateStartMillis = :dateStartMillis ORDER BY foregroundTimeMillis DESC")
    suspend fun getForDay(dateStartMillis: Long): List<AppUsageEntity>

    @Query("DELETE FROM app_usage WHERE dateStartMillis = :dateStartMillis")
    suspend fun deleteForDay(dateStartMillis: Long)

    @Transaction
    suspend fun replaceForDay(dateStartMillis: Long, usages: List<AppUsageEntity>) {
        deleteForDay(dateStartMillis)
        if (usages.isNotEmpty()) upsertAll(usages)
    }
}
