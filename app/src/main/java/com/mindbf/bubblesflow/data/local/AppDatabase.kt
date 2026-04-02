package com.mindbf.bubblesflow.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.mindbf.bubblesflow.data.local.dao.ActivityLogDao
import com.mindbf.bubblesflow.data.local.dao.CategoryDao
import com.mindbf.bubblesflow.data.local.dao.ProjectDao
import com.mindbf.bubblesflow.data.local.dao.TaskDao
import com.mindbf.bubblesflow.data.local.entity.ActivityLogEntity
import com.mindbf.bubblesflow.data.local.entity.CategoryEntity
import com.mindbf.bubblesflow.data.local.entity.ProjectEntity
import com.mindbf.bubblesflow.data.local.entity.TaskEntity

@Database(
    entities = [
        TaskEntity::class,
        CategoryEntity::class,
        ProjectEntity::class,
        ActivityLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun categoryDao(): CategoryDao
    abstract fun projectDao(): ProjectDao
    abstract fun activityLogDao(): ActivityLogDao
}
