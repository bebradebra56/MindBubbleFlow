package com.mindbf.bubblesflow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "activity_logs")
data class ActivityLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val action: String,
    val taskName: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
