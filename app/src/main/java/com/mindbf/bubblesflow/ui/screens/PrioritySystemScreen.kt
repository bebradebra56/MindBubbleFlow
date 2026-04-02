package com.mindbf.bubblesflow.ui.screens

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mindbf.bubblesflow.ui.components.BubbleTopBar
import com.mindbf.bubblesflow.ui.components.GlassCard
import com.mindbf.bubblesflow.ui.components.GradientBackground
import com.mindbf.bubblesflow.ui.components.SmallBubblePreview
import com.mindbf.bubblesflow.ui.theme.NeonGreen
import com.mindbf.bubblesflow.ui.theme.NeonRed
import com.mindbf.bubblesflow.ui.theme.NeonYellow
import com.mindbf.bubblesflow.ui.theme.TextSecondary

private data class PriorityLevel(
    val level: Int,
    val label: String,
    val sizeLabel: String,
    val color: Color,
    val bubbleSize: Int,
    val description: String
)

private val priorityLevels = listOf(
    PriorityLevel(
        level = 1,
        label = "Low Priority",
        sizeLabel = "Small",
        color = NeonGreen,
        bubbleSize = 36,
        description = "Smaller bubbles for tasks that can wait. They float gently in the background."
    ),
    PriorityLevel(
        level = 2,
        label = "Normal Priority",
        sizeLabel = "Medium",
        color = NeonYellow,
        bubbleSize = 52,
        description = "Standard-sized bubbles for everyday tasks. Balanced presence on screen."
    ),
    PriorityLevel(
        level = 3,
        label = "High Priority",
        sizeLabel = "Big",
        color = NeonRed,
        bubbleSize = 72,
        description = "Large, attention-grabbing bubbles for urgent tasks. Impossible to miss."
    )
)

@Composable
fun PrioritySystemScreen(onBack: () -> Unit) {
    GradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                BubbleTopBar(title = "Priority System", onBackClick = onBack)
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Bubble size reflects task importance",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                GlassCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        priorityLevels.forEach { level ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier.size(80.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    SmallBubblePreview(
                                        color = level.color,
                                        size = level.bubbleSize
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = level.sizeLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = level.color
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                priorityLevels.forEach { level ->
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SmallBubblePreview(
                                color = level.color,
                                size = level.bubbleSize.coerceAtMost(56)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = level.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = level.color
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = level.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
