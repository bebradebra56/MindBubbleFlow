package com.mindbf.bubblesflow.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mindbf.bubblesflow.data.local.entity.ProjectEntity
import com.mindbf.bubblesflow.data.local.entity.TaskEntity
import com.mindbf.bubblesflow.data.repository.ActivityLogRepository
import com.mindbf.bubblesflow.data.repository.ProjectRepository
import com.mindbf.bubblesflow.data.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProjectViewModel(
    private val projectRepository: ProjectRepository,
    private val taskRepository: TaskRepository,
    private val activityLogRepository: ActivityLogRepository
) : ViewModel() {

    val projects = projectRepository.getAllProjects()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedProject = MutableStateFlow<ProjectEntity?>(null)
    val selectedProject: StateFlow<ProjectEntity?> = _selectedProject.asStateFlow()

    fun loadProject(projectId: Long) {
        viewModelScope.launch {
            projectRepository.getProjectById(projectId).collect { _selectedProject.value = it }
        }
    }

    fun getProjectTasks(projectId: Long): Flow<List<TaskEntity>> {
        return taskRepository.getTasksByProject(projectId)
    }

    fun createProject(name: String, description: String = "") {
        viewModelScope.launch {
            projectRepository.insert(ProjectEntity(name = name, description = description))
            activityLogRepository.log("Project created", name)
        }
    }

    fun updateProject(project: ProjectEntity) {
        viewModelScope.launch {
            projectRepository.update(project)
        }
    }

    fun deleteProject(project: ProjectEntity) {
        viewModelScope.launch {
            projectRepository.delete(project)
            activityLogRepository.log("Project deleted", project.name)
        }
    }
}
