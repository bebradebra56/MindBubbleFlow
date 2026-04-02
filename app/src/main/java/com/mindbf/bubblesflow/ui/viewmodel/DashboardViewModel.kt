package com.mindbf.bubblesflow.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mindbf.bubblesflow.data.local.entity.TaskEntity
import com.mindbf.bubblesflow.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class DashboardState(
    val todayTasks: List<TaskEntity> = emptyList(),
    val highPriorityTasks: List<TaskEntity> = emptyList(),
    val activeCount: Int = 0,
    val completedCount: Int = 0,
    val focusScore: Int = 0
)

class DashboardViewModel(
    private val taskRepository: TaskRepository
) : ViewModel() {

    val state: StateFlow<DashboardState> = combine(
        taskRepository.getActiveTasks(),
        taskRepository.getHighPriorityTasks(),
        taskRepository.getActiveCount(),
        taskRepository.getCompletedCount()
    ) { active, highPriority, activeCount, completedCount ->
        val total = activeCount + completedCount
        val score = if (total > 0) ((completedCount.toFloat() / total) * 100).toInt() else 0
        DashboardState(
            todayTasks = active.take(5),
            highPriorityTasks = highPriority,
            activeCount = activeCount,
            completedCount = completedCount,
            focusScore = score
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardState())
}
