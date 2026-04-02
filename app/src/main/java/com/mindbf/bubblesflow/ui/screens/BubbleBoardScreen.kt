package com.mindbf.bubblesflow.ui.screens

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FilterCenterFocus
import androidx.compose.material.icons.filled.MergeType
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mindbf.bubblesflow.ui.components.BubbleTopBar
import com.mindbf.bubblesflow.ui.components.GlowingBubbleCanvas
import com.mindbf.bubblesflow.ui.components.GradientBackground
import com.mindbf.bubblesflow.ui.theme.BubbleColors
import com.mindbf.bubblesflow.ui.theme.DeepViolet
import com.mindbf.bubblesflow.ui.theme.NeonCyan
import com.mindbf.bubblesflow.ui.theme.NeonMagenta
import com.mindbf.bubblesflow.ui.viewmodel.BubbleBoardViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun BubbleBoardScreen(
    onNavigateToAdd: () -> Unit,
    onNavigateToDetails: (Long) -> Unit,
    onNavigateToMerge: () -> Unit
) {
    val viewModel: BubbleBoardViewModel = koinViewModel()
    val bubbles by viewModel.bubbles.collectAsStateWithLifecycle()
    val focusMode by viewModel.focusMode.collectAsStateWithLifecycle()
    val interactionMode by viewModel.interactionMode.collectAsStateWithLifecycle()

    var draggedBubbleId by remember { mutableStateOf<Long?>(null) }

    GradientBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { size ->
                        viewModel.updateBoardSize(size.width.toFloat(), size.height.toFloat())
                    }
                    .pointerInput(interactionMode) {
                        if (interactionMode == "drag" || interactionMode == "hold") {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    val bubble = viewModel.findBubbleAt(offset)
                                    if (bubble != null) {
                                        draggedBubbleId = bubble.id
                                        viewModel.onDragStart(bubble.id)
                                    }
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    val id = draggedBubbleId
                                    if (id != null) {
                                        viewModel.onDrag(id, Offset(dragAmount.x, dragAmount.y))
                                    }
                                },
                                onDragEnd = {
                                    val id = draggedBubbleId
                                    if (id != null) {
                                        viewModel.onDragEnd(id)
                                        draggedBubbleId = null
                                    }
                                },
                                onDragCancel = {
                                    val id = draggedBubbleId
                                    if (id != null) {
                                        viewModel.onDragEnd(id)
                                        draggedBubbleId = null
                                    }
                                }
                            )
                        }
                    }
                    .pointerInput(interactionMode) {
                        detectTapGestures(
                            onTap = { offset ->
                                val bubble = viewModel.findBubbleAt(offset)
                                if (bubble != null) {
                                    when (interactionMode) {
                                        "tap" -> onNavigateToDetails(bubble.id)
                                        "drag" -> onNavigateToDetails(bubble.id)
                                        "hold" -> { /* hold mode: tap does nothing */ }
                                    }
                                }
                            },
                            onLongPress = { offset ->
                                val bubble = viewModel.findBubbleAt(offset)
                                if (bubble != null) {
                                    when (interactionMode) {
                                        "tap" -> viewModel.popBubble(bubble.id)
                                        "drag" -> viewModel.popBubble(bubble.id)
                                        "hold" -> onNavigateToDetails(bubble.id)
                                    }
                                }
                            },
                            onDoubleTap = { offset ->
                                if (interactionMode == "tap") {
                                    val bubble = viewModel.findBubbleAt(offset)
                                    if (bubble != null) {
                                        viewModel.popBubble(bubble.id)
                                    }
                                }
                            }
                        )
                    }
            ) {
                GlowingBubbleCanvas(
                    bubbles = bubbles,
                    bubbleColors = BubbleColors,
                    modifier = Modifier.fillMaxSize()
                )
            }

            BubbleTopBar(
                title = "Bubble Board",
                actions = {
                    IconButton(onClick = { onNavigateToMerge() }) {
                        Icon(
                            imageVector = Icons.Default.MergeType,
                            contentDescription = "Merge Bubbles",
                            tint = NeonCyan
                        )
                    }
                    IconButton(onClick = { viewModel.toggleFocusMode() }) {
                        Icon(
                            imageVector = Icons.Default.FilterCenterFocus,
                            contentDescription = "Focus Mode",
                            tint = if (focusMode) NeonMagenta else Color.White
                        )
                    }
                }
            )

            if (focusMode) {
                Text(
                    text = "FOCUS MODE",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = NeonMagenta,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 96.dp)
                )
            }

            FloatingActionButton(
                onClick = onNavigateToAdd,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(24.dp)
                    .size(64.dp),
                shape = CircleShape,
                containerColor = NeonCyan,
                contentColor = DeepViolet
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Bubble",
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}
