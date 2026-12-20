package com.manvith.dopaminediet.data.local.database.entity

import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "app_usage",
    primaryKeys = ["dateStartMillis", "packageName"],
    indices = [Index(value = ["packageName"]), Index(value = ["dateStartMillis"])]
)
data class AppUsageEntity(
    val dateStartMillis: Long,
    val packageName: String,
    val appName: String,
    val foregroundTimeMillis: Long
)
