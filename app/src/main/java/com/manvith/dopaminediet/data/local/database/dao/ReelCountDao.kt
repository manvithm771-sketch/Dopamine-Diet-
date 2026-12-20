package com.manvith.dopaminediet.data.local.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.manvith.dopaminediet.data.local.database.entity.ReelCountEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReelCountDao {
    @Upsert
    suspend fun upsert(count: ReelCountEntity)

    @Query("SELECT * FROM reel_counts WHERE dateKey = :dateKey")
    fun observeForDay(dateKey: String): Flow<List<ReelCountEntity>>

    @Query("SELECT * FROM reel_counts WHERE dateKey = :dateKey")
    suspend fun getForDay(dateKey: String): List<ReelCountEntity>

    @Query("DELETE FROM reel_counts WHERE dateKey = :dateKey")
    suspend fun deleteForDay(dateKey: String)
}
