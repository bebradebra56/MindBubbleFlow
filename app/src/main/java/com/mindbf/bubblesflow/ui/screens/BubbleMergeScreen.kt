package com.mindbf.bubblesflow.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MergeType
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mindbf.bubblesflow.data.local.entity.TaskEntity
import com.mindbf.bubblesflow.ui.components.BubbleTopBar
import com.mindbf.bubblesflow.ui.components.GlassCard
import com.mindbf.bubblesflow.ui.components.GradientBackground
import com.mindbf.bubblesflow.ui.components.SmallBubblePreview
import com.mindbf.bubblesflow.ui.theme.BubbleColors
import com.mindbf.bubblesflow.ui.theme.NeonCyan
import com.mindbf.bubblesflow.ui.theme.NeonMagenta
import com.mindbf.bubblesflow.ui.theme.SurfaceCard
import com.mindbf.bubblesflow.ui.theme.TextSecondary
import com.mindbf.bubblesflow.ui.viewmodel.TaskViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun BubbleMergeScreen(onBack: () -> Unit) {
    val taskViewModel: TaskViewModel = koinViewModel()
    val activeTasks by taskViewModel.activeTasks.collectAsStateWithLifecycle()

    var selectedTask1 by remember { mutableStateOf<TaskEntity?>(null) }
    var selectedTask2 by remember { mutableStateOf<TaskEntity?>(null) }
    var mergedName by remember { mutableStateOf("") }

    val bothSelected = selectedTask1 != null && selectedTask2 != null

    if (bothSelected && mergedName.isEmpty()) {
        mergedName = "${selectedTask1!!.name} + ${selectedTask2!!.name}"
    }

    GradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                BubbleTopBar(title = "Merge Bubbles", onBackClick = onBack)
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    BubbleSelectionSection(
                        title = "Select first bubble",
                        tasks = activeTasks.filter { it.id != selectedTask2?.id },
                        selectedTask = selectedTask1,
                        accentColor = NeonCyan,
                        onTaskSelected = { task ->
                            selectedTask1 = if (selectedTask1?.id == task.id) null else task
                            if (selectedTask1 != null && selectedTask2 != null) {
                                mergedName = "${selectedTask1!!.name} + ${selectedTask2!!.name}"
                            }
                        }
                    )
                }

                item {
                    BubbleSelectionSection(
                        title = "Select second bubble",
                        tasks = activeTasks.filter { it.id != selectedTask1?.id },
                        selectedTask = selectedTask2,
                        accentColor = NeonMagenta,
                        onTaskSelected = { task ->
                            selectedTask2 = if (selectedTask2?.id == task.id) null else task
                            if (selectedTask1 != null && selectedTask2 != null) {
                                mergedName = "${selectedTask1!!.name} + ${selectedTask2!!.name}"
                            }
                        }
                    )
                }

                if (bothSelected) {
                    item {
                        MergePreviewSection(
                            task1 = selectedTask1!!,
                            task2 = selectedTask2!!,
                            mergedName = mergedName,
                            onNameChange = { mergedName = it },
                            onMerge = {
                                if (mergedName.isNotBlank()) {
                                    taskViewModel.mergeTasks(
                                        selectedTask1!!.id,
                                        selectedTask2!!.id,
                                        mergedName.trim()
                                    )
                                    onBack()
                                }
                            }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(32.dp)) }
            }
        }
    }
}

@Composable
private fun BubbleSelectionSection(
    title: String,
    tasks: List<TaskEntity>,
    selectedTask: TaskEntity?,
    accentColor: Color,
    onTaskSelected: (TaskEntity) -> Unit
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SmallBubblePreview(color = accentColor, size = 24)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (selectedTask != null) {
                SelectedBubbleCard(task = selectedTask, accentColor = accentColor) {
                    onTaskSelected(selectedTask)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Tap to deselect",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            } else {
                if (tasks.isEmpty()) {
                    Text(
                        text = "No tasks available",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        tasks.forEach { task ->
                            SelectableBubbleItem(
                                task = task,
                                accentColor = accentColor,
                                onClick = { onTaskSelected(task) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectableBubbleItem(
    task: TaskEntity,
    accentColor: Color,
    onClick: () -> Unit
) {
    val bubbleColor = BubbleColors[(task.id % BubbleColors.size).toInt()]

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SmallBubblePreview(color = bubbleColor, size = 32)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.name,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (task.notes.isNotBlank()) {
                    Text(
                        text = task.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectedBubbleCard(
    task: TaskEntity,
    accentColor: Color,
    onClick: () -> Unit
) {
    val bubbleColor = BubbleColors[(task.id % BubbleColors.size).toInt()]

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = accentColor.copy(alpha = 0.15f)),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SmallBubblePreview(color = bubbleColor, size = 40)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                if (task.notes.isNotBlank()) {
                    Text(
                        text = task.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Selected",
                tint = accentColor,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun MergePreviewSection(
    task1: TaskEntity,
    task2: TaskEntity,
    mergedName: String,
    onNameChange: (String) -> Unit,
    onMerge: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(500),
        label = "mergeScale"
    )
    val bubbleColor1 = BubbleColors[(task1.id % BubbleColors.size).toInt()]
    val bubbleColor2 = BubbleColors[(task2.id % BubbleColors.size).toInt()]

    AnimatedVisibility(
        visible = true,
        enter = fadeIn(tween(400)) + scaleIn(tween(400))
    ) {
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Merge Preview",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        SmallBubblePreview(color = bubbleColor1, size = 48)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = task1.name,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.MergeType,
                        contentDescription = "Merge",
                        tint = NeonCyan,
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .size(32.dp)
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        SmallBubblePreview(color = bubbleColor2, size = 48)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = task2.name,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Icon(
                    imageVector = Icons.Default.MergeType,
                    contentDescription = null,
                    tint = NeonMagenta,
                    modifier = Modifier.size(24.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Box(modifier = Modifier.scale(scale)) {
                    SmallBubblePreview(color = NeonMagenta, size = 64)
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = mergedName,
                    onValueChange = onNameChange,
                    label = { Text("Merged task name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = TextSecondary.copy(alpha = 0.3f),
                        focusedLabelColor = NeonCyan,
                        unfocusedLabelColor = TextSecondary,
                        cursorColor = NeonCyan,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onMerge,
                    enabled = mergedName.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonMagenta,
                        contentColor = Color.White,
                        disabledContainerColor = NeonMagenta.copy(alpha = 0.3f),
                        disabledContentColor = Color.White.copy(alpha = 0.5f)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.MergeType,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Merge Bubbles",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
