package com.mindbf.bubblesflow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val notes: String = "",
    val priority: Int = 2,
    val categoryId: Long? = null,
    val projectId: Long? = null,
    val deadline: Long? = null,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val posX: Float = -1f,
    val posY: Float = -1f,
    val mergedFromIds: String = ""
)
