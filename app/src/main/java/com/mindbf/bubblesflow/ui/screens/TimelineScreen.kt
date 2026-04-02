package com.mindbf.bubblesflow.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mindbf.bubblesflow.data.local.entity.TaskEntity
import com.mindbf.bubblesflow.ui.components.BubbleTopBar
import com.mindbf.bubblesflow.ui.components.GlassCard
import com.mindbf.bubblesflow.ui.components.GradientBackground
import com.mindbf.bubblesflow.ui.components.PriorityIndicator
import com.mindbf.bubblesflow.ui.components.SmallBubblePreview
import com.mindbf.bubblesflow.ui.theme.BubbleColors
import com.mindbf.bubblesflow.ui.theme.NeonCyan
import com.mindbf.bubblesflow.ui.theme.TextSecondary
import com.mindbf.bubblesflow.ui.viewmodel.TaskViewModel
import org.koin.compose.viewmodel.koinViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun TimelineScreen(onBack: () -> Unit, onTaskClick: (Long) -> Unit) {
    val taskViewModel: TaskViewModel = koinViewModel()
    val activeTasks by taskViewModel.activeTasks.collectAsStateWithLifecycle()

    val groupedTasks = remember(activeTasks) {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
        activeTasks
            .sortedBy { it.deadline ?: it.createdAt }
            .groupBy { task ->
                val millis = task.deadline ?: task.createdAt
                dateFormat.format(Date(millis))
            }
    }

    GradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                BubbleTopBar(title = "Timeline", onBackClick = onBack)
            }
        ) { padding ->
            if (activeTasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        SmallBubblePreview(color = NeonCyan.copy(alpha = 0.3f), size = 64)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No tasks on the timeline",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp)
                ) {
                    groupedTasks.entries.forEachIndexed { groupIndex, (dateKey, tasks) ->
                        item(key = "header_$dateKey") {
                            TimelineDateHeader(
                                dateKey = dateKey,
                                isFirst = groupIndex == 0
                            )
                        }

                        items(
                            items = tasks,
                            key = { "task_${it.id}" }
                        ) { task ->
                            TimelineTaskItem(
                                task = task,
                                isLast = groupIndex == groupedTasks.size - 1 &&
                                        task == tasks.last(),
                                onTaskClick = { onTaskClick(task.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelineDateHeader(dateKey: String, isFirst: Boolean) {
    val displayDate = remember(dateKey) {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
        val outputFormat = SimpleDateFormat("EEEE, MMM dd", Locale.ENGLISH)
        try {
            val date = inputFormat.parse(dateKey)
            val cal = Calendar.getInstance()
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(cal.time)
            cal.add(Calendar.DAY_OF_YEAR, -1)
            val yesterday = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(cal.time)
            cal.add(Calendar.DAY_OF_YEAR, 2)
            val tomorrow = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(cal.time)

            when (dateKey) {
                today -> "Today"
                yesterday -> "Yesterday"
                tomorrow -> "Tomorrow"
                else -> date?.let { outputFormat.format(it) } ?: dateKey
            }
        } catch (_: Exception) {
            dateKey
        }
    }

    Column {
        if (!isFirst) {
            Spacer(modifier = Modifier.height(8.dp))
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = NeonCyan,
                modifier = Modifier.size(12.dp)
            ) {}
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = displayDate,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = NeonCyan
            )
        }
    }
}

@Composable
private fun TimelineTaskItem(
    task: TaskEntity,
    isLast: Boolean,
    onTaskClick: () -> Unit
) {
    val bubbleColor = BubbleColors[(task.id % BubbleColors.size).toInt()]
    val timeText = remember(task) {
        val format = SimpleDateFormat("h:mm a", Locale.ENGLISH)
        val millis = task.deadline ?: task.createdAt
        format.format(Date(millis))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
    ) {
        Box(
            modifier = Modifier
                .width(12.dp)
                .fillMaxHeight(),
            contentAlignment = Alignment.TopCenter
        ) {
            if (!isLast) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawLine(
                        color = NeonCyan.copy(alpha = 0.3f),
                        start = Offset(size.width / 2, 0f),
                        end = Offset(size.width / 2, size.height),
                        strokeWidth = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(8.dp.toPx(), 4.dp.toPx())
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        GlassCard(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 8.dp),
            onClick = onTaskClick
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SmallBubblePreview(color = bubbleColor, size = 40)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = task.name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = timeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        PriorityIndicator(priority = task.priority)
                    }
                }
            }
        }
    }
}
