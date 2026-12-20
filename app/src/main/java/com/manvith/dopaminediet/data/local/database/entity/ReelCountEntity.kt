package com.manvith.dopaminediet.data.local.database.entity

import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "reel_counts",
    primaryKeys = ["dateKey", "platform"],
    indices = [Index(value = ["dateKey"])]
)
data class ReelCountEntity(
    val dateKey: String,
    val platform: String,
    val count: Int
)
