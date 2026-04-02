package com.mindbf.bubblesflow.ui.viewmodel

import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mindbf.bubblesflow.data.local.entity.TaskEntity
import com.mindbf.bubblesflow.data.repository.ActivityLogRepository
import com.mindbf.bubblesflow.data.repository.CategoryRepository
import com.mindbf.bubblesflow.data.repository.SettingsRepository
import com.mindbf.bubblesflow.data.repository.TaskRepository
import com.mindbf.bubblesflow.ui.components.BubblePhysicsEngine
import com.mindbf.bubblesflow.ui.components.BubbleState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

class BubbleBoardViewModel(
    private val taskRepository: TaskRepository,
    private val categoryRepository: CategoryRepository,
    private val settingsRepository: SettingsRepository,
    private val activityLogRepository: ActivityLogRepository
) : ViewModel() {

    private val physicsEngine = BubblePhysicsEngine()
    private val _bubbles = MutableStateFlow<List<BubbleState>>(emptyList())
    val bubbles: StateFlow<List<BubbleState>> = _bubbles.asStateFlow()

    private val _focusMode = MutableStateFlow(false)
    val focusMode: StateFlow<Boolean> = _focusMode.asStateFlow()

    val interactionMode = settingsRepository.interactionMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "drag")

    private var physicsJob: Job? = null
    private var boardWidth = 1000f
    private var boardHeight = 1800f

    val activeTasks = taskRepository.getActiveTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            settingsRepository.motionSpeed.collect { speed ->
                val multiplier = when (speed) {
                    "slow" -> 0.35f
                    "dynamic" -> 2.5f
                    else -> 1.0f
                }
                physicsEngine.setSpeedMultiplier(multiplier)
            }
        }

        viewModelScope.launch {
            taskRepository.getActiveTasks().collect { tasks ->
                syncBubbles(tasks)
            }
        }

        startPhysics()
    }

    fun updateBoardSize(width: Float, height: Float) {
        boardWidth = width
        boardHeight = height
        physicsEngine.updateBounds(width, height)
    }

    private fun syncBubbles(tasks: List<TaskEntity>) {
        val currentBubbles = _bubbles.value.associateBy { it.id }
        val newBubbles = tasks.map { task ->
            val existing = currentBubbles[task.id]
            val radius = when (task.priority) {
                1 -> 35f
                3 -> 65f
                else -> 48f
            }
            if (existing != null) {
                existing.copy(
                    radius = radius,
                    name = task.name,
                    priority = task.priority,
                    colorIndex = ((task.categoryId ?: task.id) % 7).toInt()
                )
            } else {
                BubbleState(
                    id = task.id,
                    x = if (task.posX >= 0) task.posX else Random.nextFloat() * boardWidth.coerceAtLeast(100f),
                    y = if (task.posY >= 0) task.posY else Random.nextFloat() * boardHeight.coerceAtLeast(100f),
                    radius = radius,
                    name = task.name,
                    priority = task.priority,
                    colorIndex = ((task.categoryId ?: task.id) % 7).toInt()
                )
            }
        }
        _bubbles.value = if (_focusMode.value) {
            newBubbles.filter { it.priority == 3 }
        } else {
            newBubbles
        }
    }

    private fun startPhysics() {
        physicsJob?.cancel()
        physicsJob = viewModelScope.launch {
            while (true) {
                val currentBubbles = _bubbles.value
                if (currentBubbles.isNotEmpty()) {
                    physicsEngine.step(currentBubbles)
                    _bubbles.value = currentBubbles.toList()
                }
                delay(16L)
            }
        }
    }

    fun onDragStart(bubbleId: Long) {
        _bubbles.value = _bubbles.value.map {
            if (it.id == bubbleId) it.copy(isDragging = true) else it
        }
    }

    fun onDrag(bubbleId: Long, offset: Offset) {
        _bubbles.value = _bubbles.value.map {
            if (it.id == bubbleId) {
                it.copy(x = it.x + offset.x, y = it.y + offset.y)
            } else it
        }
    }

    fun onDragEnd(bubbleId: Long) {
        val bubble = _bubbles.value.find { it.id == bubbleId } ?: return
        _bubbles.value = _bubbles.value.map {
            if (it.id == bubbleId) it.copy(isDragging = false) else it
        }
        viewModelScope.launch {
            taskRepository.updatePosition(bubbleId, bubble.x, bubble.y)
        }
    }

    fun popBubble(taskId: Long) {
        viewModelScope.launch {
            val task = taskRepository.getTaskById(taskId).first()
            taskRepository.markCompleted(taskId)
            activityLogRepository.log("Completed", task?.name ?: "")
        }
    }

    fun toggleFocusMode() {
        _focusMode.value = !_focusMode.value
        viewModelScope.launch {
            val tasks = taskRepository.getActiveTasks().first()
            syncBubbles(tasks)
        }
    }

    fun findBubbleAt(point: Offset): BubbleState? {
        return _bubbles.value.findLast { physicsEngine.isBubbleAt(it, point) }
    }
}
