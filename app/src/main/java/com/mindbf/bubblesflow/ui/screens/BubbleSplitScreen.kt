package com.mindbf.bubblesflow.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallSplit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mindbf.bubblesflow.ui.components.BubbleTopBar
import com.mindbf.bubblesflow.ui.components.GlassCard
import com.mindbf.bubblesflow.ui.components.GradientBackground
import com.mindbf.bubblesflow.ui.components.SmallBubblePreview
import com.mindbf.bubblesflow.ui.theme.BubbleColors
import com.mindbf.bubblesflow.ui.theme.NeonCyan
import com.mindbf.bubblesflow.ui.theme.NeonMagenta
import com.mindbf.bubblesflow.ui.theme.TextSecondary
import com.mindbf.bubblesflow.ui.viewmodel.TaskViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun BubbleSplitScreen(taskId: Long, onBack: () -> Unit) {
    val taskViewModel: TaskViewModel = koinViewModel()
    val selectedTask by taskViewModel.selectedTask.collectAsStateWithLifecycle()

    var name1 by remember { mutableStateOf("") }
    var name2 by remember { mutableStateOf("") }
    var splitTriggered by remember { mutableStateOf(false) }

    val splitProgress by animateFloatAsState(
        targetValue = if (splitTriggered) 1f else 0f,
        animationSpec = tween(600),
        label = "splitAnim",
        finishedListener = {
            if (splitTriggered) {
                taskViewModel.splitTask(taskId, name1.trim(), name2.trim())
                onBack()
            }
        }
    )

    LaunchedEffect(taskId) {
        taskViewModel.loadTask(taskId)
    }

    LaunchedEffect(selectedTask) {
        selectedTask?.let { task ->
            if (name1.isEmpty() && name2.isEmpty()) {
                name1 = "${task.name} - Part 1"
                name2 = "${task.name} - Part 2"
            }
        }
    }

    GradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                BubbleTopBar(title = "Split Bubble", onBackClick = onBack)
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                selectedTask?.let { task ->
                    val bubbleColor = BubbleColors[(task.id % BubbleColors.size).toInt()]

                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Original Bubble",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                SmallBubblePreview(color = bubbleColor, size = 80)

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = task.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )

                                if (task.notes.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = task.notes,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    item {
                        SplitAnimation(
                            progress = splitProgress,
                            parentColor = bubbleColor,
                            child1Color = NeonCyan,
                            child2Color = NeonMagenta,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                        )
                    }

                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "New Bubbles",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    SmallBubblePreview(color = NeonCyan, size = 36)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    OutlinedTextField(
                                        value = name1,
                                        onValueChange = { name1 = it },
                                        label = { Text("First bubble name") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        shape = RoundedCornerShape(16.dp),
                                        colors = splitTextFieldColors()
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    SmallBubblePreview(color = NeonMagenta, size = 36)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    OutlinedTextField(
                                        value = name2,
                                        onValueChange = { name2 = it },
                                        label = { Text("Second bubble name") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        shape = RoundedCornerShape(16.dp),
                                        colors = splitTextFieldColors()
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = { splitTriggered = true },
                            enabled = name1.isNotBlank() && name2.isNotBlank() && !splitTriggered,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonCyan,
                                contentColor = Color.White,
                                disabledContainerColor = NeonCyan.copy(alpha = 0.3f),
                                disabledContentColor = Color.White.copy(alpha = 0.5f)
                            ),
                            contentPadding = PaddingValues(vertical = 14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CallSplit,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Split Bubble",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    item { Spacer(modifier = Modifier.height(32.dp)) }
                }
            }
        }
    }
}

@Composable
private fun SplitAnimation(
    progress: Float,
    parentColor: Color,
    child1Color: Color,
    child2Color: Color,
    modifier: Modifier = Modifier
) {
    val pulseAnim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        pulseAnim.animateTo(
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(2000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            )
        )
    }

    Canvas(modifier = modifier) {
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val baseRadius = 30.dp.toPx()
        val separationX = 60.dp.toPx() * progress

        val parentAlpha = 1f - progress
        if (parentAlpha > 0.01f) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        parentColor.copy(alpha = 0.8f * parentAlpha),
                        parentColor.copy(alpha = 0.2f * parentAlpha),
                        Color.Transparent
                    ),
                    center = Offset(centerX, centerY),
                    radius = baseRadius * (1f + pulseAnim.value * 0.15f)
                ),
                center = Offset(centerX, centerY),
                radius = baseRadius * (1f + pulseAnim.value * 0.15f)
            )
        }

        if (progress > 0.01f) {
            val childRadius = baseRadius * (0.5f + 0.5f * progress)
            val childAlpha = progress

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        child1Color.copy(alpha = 0.8f * childAlpha),
                        child1Color.copy(alpha = 0.2f * childAlpha),
                        Color.Transparent
                    ),
                    center = Offset(centerX - separationX, centerY),
                    radius = childRadius * (1f + pulseAnim.value * 0.1f)
                ),
                center = Offset(centerX - separationX, centerY),
                radius = childRadius * (1f + pulseAnim.value * 0.1f)
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        child2Color.copy(alpha = 0.8f * childAlpha),
                        child2Color.copy(alpha = 0.2f * childAlpha),
                        Color.Transparent
                    ),
                    center = Offset(centerX + separationX, centerY),
                    radius = childRadius * (1f + pulseAnim.value * 0.1f)
                ),
                center = Offset(centerX + separationX, centerY),
                radius = childRadius * (1f + pulseAnim.value * 0.1f)
            )
        }
    }
}

@Composable
private fun splitTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = NeonCyan,
    unfocusedBorderColor = TextSecondary.copy(alpha = 0.3f),
    focusedLabelColor = NeonCyan,
    unfocusedLabelColor = TextSecondary,
    cursorColor = NeonCyan,
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White
)
