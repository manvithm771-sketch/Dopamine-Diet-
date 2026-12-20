package com.manvith.dopaminediet.data.local.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "daily_activity",
    indices = [Index(value = ["dateKey"]), Index(value = ["occurredAtMillis"]), Index(value = ["activityType"])]
)
data class DailyActivityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val activityType: String,
    val occurredAtMillis: Long,
    val packageName: String? = null,
    val durationMillis: Long? = null,
    val value: Int? = null
)
