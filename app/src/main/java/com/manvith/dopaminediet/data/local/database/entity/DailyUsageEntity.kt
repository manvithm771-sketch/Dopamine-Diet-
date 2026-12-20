package com.manvith.dopaminediet.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_usage")
data class DailyUsageEntity(
    @PrimaryKey val dateStartMillis: Long,
    val totalForegroundTimeMillis: Long,
    val recordedAtMillis: Long
)
