package com.mindbf.bubblesflow.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mindbf.bubblesflow.data.local.entity.ActivityLogEntity
import com.mindbf.bubblesflow.data.repository.ActivityLogRepository
import com.mindbf.bubblesflow.data.repository.TaskRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class AnalyticsState(
    val totalCompleted: Int = 0,
    val totalActive: Int = 0,
    val completedThisWeek: Int = 0,
    val productivityScore: Int = 0,
    val recentActivity: List<ActivityLogEntity> = emptyList()
)

class AnalyticsViewModel(
    private val taskRepository: TaskRepository,
    private val activityLogRepository: ActivityLogRepository
) : ViewModel() {

    private val weekStart = System.currentTimeMillis() - 7 * 24 * 60 * 60 * 1000L

    val state: StateFlow<AnalyticsState> = combine(
        taskRepository.getCompletedCount(),
        taskRepository.getActiveCount(),
        taskRepository.getCompletedCountInRange(weekStart, System.currentTimeMillis()),
        activityLogRepository.getRecentLogs(20)
    ) { completed, active, weekCompleted, logs ->
        val total = completed + active
        val score = if (total > 0) ((completed.toFloat() / total) * 100).toInt() else 0
        AnalyticsState(
            totalCompleted = completed,
            totalActive = active,
            completedThisWeek = weekCompleted,
            productivityScore = score,
            recentActivity = logs
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AnalyticsState())
}
