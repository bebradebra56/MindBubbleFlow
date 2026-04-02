package com.mindbf.bubblesflow.data.repository

import com.mindbf.bubblesflow.data.local.dao.ActivityLogDao
import com.mindbf.bubblesflow.data.local.entity.ActivityLogEntity
import kotlinx.coroutines.flow.Flow

class ActivityLogRepository(private val activityLogDao: ActivityLogDao) {
    fun getAllLogs(): Flow<List<ActivityLogEntity>> = activityLogDao.getAllLogs()
    fun getRecentLogs(limit: Int = 50): Flow<List<ActivityLogEntity>> = activityLogDao.getRecentLogs(limit)
    suspend fun log(action: String, taskName: String = "") {
        activityLogDao.insert(ActivityLogEntity(action = action, taskName = taskName))
    }
    suspend fun clearAll() = activityLogDao.clearAll()
}
