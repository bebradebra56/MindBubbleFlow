package com.mindbf.bubblesflow.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mindbf.bubblesflow.data.local.entity.TaskEntity
import com.mindbf.bubblesflow.data.repository.ActivityLogRepository
import com.mindbf.bubblesflow.data.repository.CategoryRepository
import com.mindbf.bubblesflow.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TaskViewModel(
    private val taskRepository: TaskRepository,
    private val categoryRepository: CategoryRepository,
    private val activityLogRepository: ActivityLogRepository
) : ViewModel() {

    val activeTasks = taskRepository.getActiveTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val completedTasks = taskRepository.getCompletedTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categories = categoryRepository.getAllCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedTask = MutableStateFlow<TaskEntity?>(null)
    val selectedTask: StateFlow<TaskEntity?> = _selectedTask.asStateFlow()

    fun loadTask(taskId: Long) {
        viewModelScope.launch {
            taskRepository.getTaskById(taskId).collect { _selectedTask.value = it }
        }
    }

    fun createTask(
        name: String,
        priority: Int = 2,
        categoryId: Long? = null,
        projectId: Long? = null,
        notes: String = "",
        deadline: Long? = null
    ) {
        viewModelScope.launch {
            taskRepository.insert(
                TaskEntity(
                    name = name,
                    priority = priority,
                    categoryId = categoryId,
                    projectId = projectId,
                    notes = notes,
                    deadline = deadline
                )
            )
            activityLogRepository.log("Created", name)
        }
    }

    fun updateTask(task: TaskEntity) {
        viewModelScope.launch {
            taskRepository.update(task)
            activityLogRepository.log("Updated", task.name)
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            taskRepository.delete(task)
            activityLogRepository.log("Deleted", task.name)
        }
    }

    fun completeTask(taskId: Long) {
        viewModelScope.launch {
            val task = taskRepository.getTaskById(taskId).first()
            taskRepository.markCompleted(taskId)
            activityLogRepository.log("Completed", task?.name ?: "")
        }
    }

    fun mergeTasks(task1Id: Long, task2Id: Long, newName: String) {
        viewModelScope.launch {
            val t1 = taskRepository.getTaskById(task1Id).first() ?: return@launch
            val t2 = taskRepository.getTaskById(task2Id).first() ?: return@launch
            val mergedNotes = listOfNotNull(
                t1.notes.takeIf { it.isNotBlank() },
                t2.notes.takeIf { it.isNotBlank() }
            ).joinToString("\n---\n")
            val mergedIds = listOfNotNull(
                t1.mergedFromIds.takeIf { it.isNotBlank() },
                t1.id.toString(),
                t2.mergedFromIds.takeIf { it.isNotBlank() },
                t2.id.toString()
            ).joinToString(",")

            taskRepository.insert(
                TaskEntity(
                    name = newName,
                    priority = maxOf(t1.priority, t2.priority),
                    categoryId = t1.categoryId ?: t2.categoryId,
                    projectId = t1.projectId ?: t2.projectId,
                    notes = mergedNotes,
                    deadline = listOfNotNull(t1.deadline, t2.deadline).minOrNull(),
                    mergedFromIds = mergedIds
                )
            )
            taskRepository.deleteById(task1Id)
            taskRepository.deleteById(task2Id)
            activityLogRepository.log("Merged", "${t1.name} + ${t2.name}")
        }
    }

    fun splitTask(taskId: Long, name1: String, name2: String) {
        viewModelScope.launch {
            val original = taskRepository.getTaskById(taskId).first() ?: return@launch
            taskRepository.insert(
                TaskEntity(
                    name = name1,
                    priority = original.priority,
                    categoryId = original.categoryId,
                    projectId = original.projectId
                )
            )
            taskRepository.insert(
                TaskEntity(
                    name = name2,
                    priority = original.priority,
                    categoryId = original.categoryId,
                    projectId = original.projectId
                )
            )
            taskRepository.deleteById(taskId)
            activityLogRepository.log("Split", original.name)
        }
    }
}
