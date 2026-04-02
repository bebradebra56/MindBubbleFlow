package com.mindbf.bubblesflow.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallSplit
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mindbf.bubblesflow.ui.components.BubbleTopBar
import com.mindbf.bubblesflow.ui.components.GlassCard
import com.mindbf.bubblesflow.ui.components.GradientBackground
import com.mindbf.bubblesflow.ui.components.PriorityIndicator
import com.mindbf.bubblesflow.ui.components.SmallBubblePreview
import com.mindbf.bubblesflow.ui.theme.BubbleColors
import com.mindbf.bubblesflow.ui.theme.NeonCyan
import com.mindbf.bubblesflow.ui.theme.NeonGreen
import com.mindbf.bubblesflow.ui.theme.NeonMagenta
import com.mindbf.bubblesflow.ui.theme.NeonRed
import com.mindbf.bubblesflow.ui.theme.SurfaceCard
import com.mindbf.bubblesflow.ui.theme.TextSecondary
import com.mindbf.bubblesflow.ui.theme.getCategoryColor
import com.mindbf.bubblesflow.ui.viewmodel.CategoryViewModel
import com.mindbf.bubblesflow.ui.viewmodel.TaskViewModel
import org.koin.compose.viewmodel.koinViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BubbleDetailsScreen(
    taskId: Long,
    onBack: () -> Unit,
    onSplit: (Long) -> Unit
) {
    val taskViewModel: TaskViewModel = koinViewModel()
    val categoryViewModel: CategoryViewModel = koinViewModel()

    val task by taskViewModel.selectedTask.collectAsStateWithLifecycle()
    val categories by categoryViewModel.categories.collectAsStateWithLifecycle()

    var showDeleteDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }

    LaunchedEffect(taskId) {
        taskViewModel.loadTask(taskId)
    }

    val currentTask = task

    if (showDeleteDialog && currentTask != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Bubble?", color = Color.White) },
            text = {
                Text(
                    "\"${currentTask.name}\" will be permanently removed.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    taskViewModel.deleteTask(currentTask)
                    showDeleteDialog = false
                    onBack()
                }) {
                    Text("Delete", color = NeonRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = SurfaceCard
        )
    }

    if (showEditDialog && currentTask != null) {
        var editName by remember(currentTask) { mutableStateOf(currentTask.name) }
        var editNotes by remember(currentTask) { mutableStateOf(currentTask.notes) }
        val editFieldColors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = NeonCyan,
            unfocusedBorderColor = SurfaceCard,
            cursorColor = NeonCyan,
            focusedLabelColor = NeonCyan,
            unfocusedLabelColor = TextSecondary,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White
        )
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Bubble", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Task name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = editFieldColors
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = editNotes,
                        onValueChange = { editNotes = it },
                        label = { Text("Notes") },
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = editFieldColors
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (editName.isNotBlank()) {
                        taskViewModel.updateTask(currentTask.copy(name = editName.trim(), notes = editNotes.trim()))
                        showEditDialog = false
                    }
                }) {
                    Text("Save", color = NeonCyan, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = SurfaceCard
        )
    }

    GradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                BubbleTopBar(title = "Bubble Details", onBackClick = onBack)
            }
        ) { padding ->
            if (currentTask == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Loading...", color = TextSecondary)
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(16.dp))

                    AnimatedDetailBubble(
                        colorIndex = ((currentTask.categoryId ?: currentTask.id) % BubbleColors.size).toInt(),
                        priority = currentTask.priority
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = currentTask.name,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PriorityIndicator(priority = currentTask.priority)

                        val category = categories.find { it.id == currentTask.categoryId }
                        if (category != null) {
                            Spacer(modifier = Modifier.width(12.dp))
                            Row(
                                modifier = Modifier
                                    .background(
                                        getCategoryColor(category.colorHex).copy(alpha = 0.15f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SmallBubblePreview(
                                    color = getCategoryColor(category.colorHex),
                                    size = 16
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = category.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = getCategoryColor(category.colorHex)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    if (currentTask.deadline != null) {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Deadline",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextSecondary
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                Text(
                                    text = SimpleDateFormat(
                                        "MMM dd, yyyy",
                                        Locale.ENGLISH
                                    ).format(Date(currentTask.deadline!!)),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = NeonCyan,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    if (currentTask.notes.isNotBlank()) {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "Notes",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NeonCyan,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = currentTask.notes,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "Info",
                                style = MaterialTheme.typography.labelLarge,
                                color = NeonCyan,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            DetailRow(
                                label = "Created",
                                value = SimpleDateFormat(
                                    "MMM dd, yyyy HH:mm",
                                    Locale.ENGLISH
                                ).format(Date(currentTask.createdAt))
                            )
                            if (currentTask.isCompleted) {
                                Spacer(modifier = Modifier.height(4.dp))
                                DetailRow(label = "Status", value = "Completed")
                            }
                            if (currentTask.mergedFromIds.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                DetailRow(label = "Merged from", value = currentTask.mergedFromIds)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ActionButton(
                            label = "Complete",
                            icon = Icons.Default.CheckCircle,
                            color = NeonGreen,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                taskViewModel.completeTask(currentTask.id)
                                onBack()
                            }
                        )
                        ActionButton(
                            label = "Split",
                            icon = Icons.Default.CallSplit,
                            color = NeonCyan,
                            modifier = Modifier.weight(1f),
                            onClick = { onSplit(currentTask.id) }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ActionButton(
                            label = "Edit",
                            icon = Icons.Default.Edit,
                            color = NeonMagenta,
                            modifier = Modifier.weight(1f),
                            onClick = { showEditDialog = true }
                        )
                        ActionButton(
                            label = "Delete",
                            icon = Icons.Default.Delete,
                            color = NeonRed,
                            modifier = Modifier.weight(1f),
                            onClick = { showDeleteDialog = true }
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

@Composable
private fun AnimatedDetailBubble(colorIndex: Int, priority: Int) {
    val color = BubbleColors.getOrElse(colorIndex) { BubbleColors.first() }
    val bubbleSize = when (priority) {
        1 -> 100
        3 -> 160
        else -> 130
    }

    val infiniteTransition = rememberInfiniteTransition(label = "detailBubble")
    val glowScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowScale"
    )

    Box(
        modifier = Modifier
            .size(bubbleSize.dp)
            .drawBehind {
                val center = this.center
                val radius = size.minDimension / 2f

                drawCircle(
                    color = color.copy(alpha = 0.2f),
                    radius = radius * glowScale * 1.4f,
                    center = center
                )
                drawCircle(
                    color = color.copy(alpha = 0.3f),
                    radius = radius * glowScale * 1.15f,
                    center = center
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            color.copy(alpha = 0.95f),
                            color.copy(alpha = 0.7f),
                            color.copy(alpha = 0.4f)
                        ),
                        center = center,
                        radius = radius
                    ),
                    radius = radius,
                    center = center
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.5f),
                            Color.White.copy(alpha = 0f)
                        ),
                        center = androidx.compose.ui.geometry.Offset(
                            center.x - radius * 0.3f,
                            center.y - radius * 0.35f
                        ),
                        radius = radius * 0.45f
                    ),
                    radius = radius * 0.45f,
                    center = androidx.compose.ui.geometry.Offset(
                        center.x - radius * 0.3f,
                        center.y - radius * 0.35f
                    )
                )
            },
        contentAlignment = Alignment.Center
    ) {}
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Text(
            value,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.8f)
        )
    }
}

@Composable
private fun ActionButton(
    label: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color.copy(alpha = 0.15f),
            contentColor = color
        ),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelLarge)
    }
}
