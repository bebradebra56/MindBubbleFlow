package com.mindbf.bubblesflow.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mindbf.bubblesflow.ui.components.BubbleTopBar
import com.mindbf.bubblesflow.ui.components.GlassCard
import com.mindbf.bubblesflow.ui.components.GradientBackground
import com.mindbf.bubblesflow.ui.components.PriorityIndicator
import com.mindbf.bubblesflow.ui.components.SmallBubblePreview
import com.mindbf.bubblesflow.ui.theme.BubbleColors
import com.mindbf.bubblesflow.ui.theme.NeonCyan
import com.mindbf.bubblesflow.ui.theme.SurfaceCard
import com.mindbf.bubblesflow.ui.theme.TextSecondary
import com.mindbf.bubblesflow.ui.viewmodel.TaskViewModel
import org.koin.compose.viewmodel.koinViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CompletedTasksScreen(onBack: () -> Unit) {
    val viewModel: TaskViewModel = koinViewModel()
    val completedTasks by viewModel.completedTasks.collectAsStateWithLifecycle()
    val dateFormat = SimpleDateFormat("MMM dd, yyyy 'at' HH:mm", Locale.ENGLISH)

    GradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                BubbleTopBar(title = "Popped Bubbles", onBackClick = onBack)
            }
        ) { padding ->
            if (completedTasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        SmallBubblePreview(
                            color = NeonCyan.copy(alpha = 0.3f),
                            size = 80
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No popped bubbles yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Complete tasks to see them here",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary.copy(alpha = 0.6f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item { Spacer(modifier = Modifier.height(4.dp)) }

                    itemsIndexed(
                        items = completedTasks,
                        key = { _, task -> task.id }
                    ) { index, task ->
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn() + slideInVertically { it / 2 }
                        ) {
                            GlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .alpha(0.6f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    SmallBubblePreview(
                                        color = BubbleColors[index % BubbleColors.size].copy(alpha = 0.4f),
                                        size = 44
                                    )

                                    Spacer(modifier = Modifier.width(14.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = task.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White.copy(alpha = 0.7f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        if (task.notes.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = task.notes,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary.copy(alpha = 0.5f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            PriorityIndicator(priority = task.priority)

                                            task.completedAt?.let { ts ->
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        Icons.Default.CheckCircle,
                                                        contentDescription = null,
                                                        tint = NeonCyan.copy(alpha = 0.5f),
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = dateFormat.format(Date(ts)),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = TextSecondary.copy(alpha = 0.5f)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }
}
