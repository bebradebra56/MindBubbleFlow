package com.mindbf.bubblesflow.data.repository

import com.mindbf.bubblesflow.data.local.dao.ProjectDao
import com.mindbf.bubblesflow.data.local.entity.ProjectEntity
import kotlinx.coroutines.flow.Flow

class ProjectRepository(private val projectDao: ProjectDao) {
    fun getAllProjects(): Flow<List<ProjectEntity>> = projectDao.getAllProjects()
    fun getProjectById(id: Long): Flow<ProjectEntity?> = projectDao.getProjectById(id)
    suspend fun insert(project: ProjectEntity): Long = projectDao.insert(project)
    suspend fun update(project: ProjectEntity) = projectDao.update(project)
    suspend fun delete(project: ProjectEntity) = projectDao.delete(project)
}
