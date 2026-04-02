package com.mindbf.bubblesflow.data.repository

import com.mindbf.bubblesflow.data.local.dao.TaskDao
import com.mindbf.bubblesflow.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

class TaskRepository(private val taskDao: TaskDao) {
    fun getActiveTasks(): Flow<List<TaskEntity>> = taskDao.getActiveTasks()
    fun getCompletedTasks(): Flow<List<TaskEntity>> = taskDao.getCompletedTasks()
    fun getAllTasks(): Flow<List<TaskEntity>> = taskDao.getAllTasks()
    fun getTaskById(id: Long): Flow<TaskEntity?> = taskDao.getTaskById(id)
    fun getTasksByProject(projectId: Long): Flow<List<TaskEntity>> = taskDao.getTasksByProject(projectId)
    fun getTasksByCategory(categoryId: Long): Flow<List<TaskEntity>> = taskDao.getTasksByCategory(categoryId)
    fun getHighPriorityTasks(): Flow<List<TaskEntity>> = taskDao.getHighPriorityTasks()
    fun getTasksWithDeadline(): Flow<List<TaskEntity>> = taskDao.getTasksWithDeadline()
    fun getTasksByDateRange(start: Long, end: Long): Flow<List<TaskEntity>> = taskDao.getTasksByDateRange(start, end)
    fun getCompletedCount(): Flow<Int> = taskDao.getCompletedCount()
    fun getCompletedCountInRange(start: Long, end: Long): Flow<Int> = taskDao.getCompletedCountInRange(start, end)
    fun getActiveCount(): Flow<Int> = taskDao.getActiveCount()
    suspend fun insert(task: TaskEntity): Long = taskDao.insert(task)
    suspend fun update(task: TaskEntity) = taskDao.update(task)
    suspend fun delete(task: TaskEntity) = taskDao.delete(task)
    suspend fun deleteById(id: Long) = taskDao.deleteById(id)
    suspend fun markCompleted(id: Long) = taskDao.markCompleted(id)
    suspend fun updatePosition(id: Long, x: Float, y: Float) = taskDao.updatePosition(id, x, y)
}
