package com.mindbf.bubblesflow.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mindbf.bubblesflow.data.local.entity.TaskEntity
import com.mindbf.bubblesflow.ui.components.BubbleTopBar
import com.mindbf.bubblesflow.ui.components.GlassCard
import com.mindbf.bubblesflow.ui.components.GradientBackground
import com.mindbf.bubblesflow.ui.components.PriorityIndicator
import com.mindbf.bubblesflow.ui.theme.NeonCyan
import com.mindbf.bubblesflow.ui.theme.NeonMagenta
import com.mindbf.bubblesflow.ui.theme.SurfaceCard
import com.mindbf.bubblesflow.ui.theme.SurfaceElevated
import com.mindbf.bubblesflow.ui.theme.TextSecondary
import com.mindbf.bubblesflow.ui.viewmodel.TaskViewModel
import org.koin.compose.viewmodel.koinViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private data class CalendarDay(
    val dayOfMonth: Int,
    val isCurrentMonth: Boolean,
    val isToday: Boolean,
    val tasks: List<TaskEntity>
)

@Composable
fun CalendarScreen(onBack: () -> Unit, onTaskClick: (Long) -> Unit) {
    val taskViewModel: TaskViewModel = koinViewModel()
    val activeTasks by taskViewModel.activeTasks.collectAsStateWithLifecycle()

    val today = remember { Calendar.getInstance() }
    var displayYear by remember { mutableIntStateOf(today.get(Calendar.YEAR)) }
    var displayMonth by remember { mutableIntStateOf(today.get(Calendar.MONTH)) }
    var selectedDay by remember { mutableStateOf<CalendarDay?>(null) }

    val monthTitle = remember(displayYear, displayMonth) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, displayYear)
            set(Calendar.MONTH, displayMonth)
        }
        SimpleDateFormat("MMMM yyyy", Locale.ENGLISH).format(cal.time)
    }

    val calendarDays = remember(displayYear, displayMonth, activeTasks) {
        buildCalendarDays(displayYear, displayMonth, activeTasks, today)
    }

    GradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                BubbleTopBar(title = "Calendar", onBackClick = onBack)
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = {
                                if (displayMonth == Calendar.JANUARY) {
                                    displayMonth = Calendar.DECEMBER
                                    displayYear--
                                } else {
                                    displayMonth--
                                }
                                selectedDay = null
                            }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = "Previous month",
                                    tint = NeonCyan
                                )
                            }

                            Text(
                                text = monthTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )

                            IconButton(onClick = {
                                if (displayMonth == Calendar.DECEMBER) {
                                    displayMonth = Calendar.JANUARY
                                    displayYear++
                                } else {
                                    displayMonth++
                                }
                                selectedDay = null
                            }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Next month",
                                    tint = NeonCyan
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        val dayLabels = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
                        Row(modifier = Modifier.fillMaxWidth()) {
                            dayLabels.forEach { label ->
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(7),
                            modifier = Modifier.height((48.dp * ((calendarDays.size + 6) / 7))),
                            userScrollEnabled = false
                        ) {
                            items(calendarDays) { day ->
                                CalendarDayCell(
                                    day = day,
                                    isSelected = selectedDay?.dayOfMonth == day.dayOfMonth
                                            && day.isCurrentMonth
                                            && selectedDay?.isCurrentMonth == true,
                                    onClick = {
                                        if (day.isCurrentMonth) {
                                            selectedDay = if (selectedDay?.dayOfMonth == day.dayOfMonth
                                                && selectedDay?.isCurrentMonth == true
                                            ) null else day
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                selectedDay?.let { day ->
                    if (day.tasks.isNotEmpty()) {
                        Text(
                            text = "Tasks for ${monthTitle.split(" ").first()} ${day.dayOfMonth}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 16.dp)
                        ) {
                            items(
                                items = day.tasks,
                                key = { it.id }
                            ) { task ->
                                CalendarTaskCard(
                                    task = task,
                                    onClick = { onTaskClick(task.id) }
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No tasks for this day",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                } ?: Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Tap a day to see tasks",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    day: CalendarDay,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgColor = when {
        isSelected -> NeonCyan.copy(alpha = 0.25f)
        day.isToday -> NeonMagenta.copy(alpha = 0.15f)
        else -> Color.Transparent
    }

    val textColor = when {
        !day.isCurrentMonth -> TextSecondary.copy(alpha = 0.3f)
        isSelected -> NeonCyan
        day.isToday -> NeonMagenta
        else -> Color.White
    }

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(CircleShape)
            .background(bgColor)
            .clickable(enabled = day.isCurrentMonth, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (day.dayOfMonth > 0) day.dayOfMonth.toString() else "",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (day.isToday || isSelected) FontWeight.Bold else FontWeight.Normal,
                color = textColor,
                fontSize = 13.sp
            )

            if (day.tasks.isNotEmpty() && day.isCurrentMonth) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    val dotCount = day.tasks.size.coerceAtMost(3)
                    repeat(dotCount) { i ->
                        val dotColor = if (i == 0) NeonCyan else NeonMagenta
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarTaskCard(task: TaskEntity, onClick: () -> Unit) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(4.dp, 36.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        when (task.priority) {
                            3 -> NeonMagenta
                            1 -> NeonCyan
                            else -> TextSecondary
                        }
                    )
            )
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
                if (task.deadline != null) {
                    val timeText = remember(task.deadline) {
                        SimpleDateFormat("h:mm a", Locale.ENGLISH)
                            .format(java.util.Date(task.deadline))
                    }
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
            PriorityIndicator(priority = task.priority)
        }
    }
}

private fun buildCalendarDays(
    year: Int,
    month: Int,
    tasks: List<TaskEntity>,
    today: Calendar
): List<CalendarDay> {
    val cal = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month)
        set(Calendar.DAY_OF_MONTH, 1)
    }

    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY

    val todayYear = today.get(Calendar.YEAR)
    val todayMonth = today.get(Calendar.MONTH)
    val todayDay = today.get(Calendar.DAY_OF_MONTH)

    val tasksByDay = mutableMapOf<Int, MutableList<TaskEntity>>()
    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
    tasks.forEach { task ->
        val deadline = task.deadline ?: return@forEach
        val deadlineCal = Calendar.getInstance().apply { timeInMillis = deadline }
        if (deadlineCal.get(Calendar.YEAR) == year && deadlineCal.get(Calendar.MONTH) == month) {
            val day = deadlineCal.get(Calendar.DAY_OF_MONTH)
            tasksByDay.getOrPut(day) { mutableListOf() }.add(task)
        }
    }

    val days = mutableListOf<CalendarDay>()

    repeat(firstDayOfWeek) {
        days.add(CalendarDay(dayOfMonth = 0, isCurrentMonth = false, isToday = false, tasks = emptyList()))
    }

    for (day in 1..daysInMonth) {
        days.add(
            CalendarDay(
                dayOfMonth = day,
                isCurrentMonth = true,
                isToday = year == todayYear && month == todayMonth && day == todayDay,
                tasks = tasksByDay[day] ?: emptyList()
            )
        )
    }

    val remaining = (7 - days.size % 7) % 7
    repeat(remaining) {
        days.add(CalendarDay(dayOfMonth = 0, isCurrentMonth = false, isToday = false, tasks = emptyList()))
    }

    return days
}
