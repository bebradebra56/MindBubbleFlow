package com.mindbf.bubblesflow.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mindbf.bubblesflow.ui.components.GlowingBubbleCanvas
import com.mindbf.bubblesflow.ui.theme.BubbleColors
import com.mindbf.bubblesflow.ui.theme.DeepViolet
import com.mindbf.bubblesflow.ui.theme.NeonCyan
import com.mindbf.bubblesflow.ui.theme.NeonMagenta
import com.mindbf.bubblesflow.ui.theme.TextSecondary
import com.mindbf.bubblesflow.ui.viewmodel.BubbleBoardViewModel
import kotlinx.coroutines.delay
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun FocusModeScreen(onBack: () -> Unit) {
    val viewModel: BubbleBoardViewModel = koinViewModel()
    val bubbles by viewModel.bubbles.collectAsStateWithLifecycle()
    val focusMode by viewModel.focusMode.collectAsStateWithLifecycle()

    var elapsedSeconds by remember { mutableLongStateOf(0L) }

    LaunchedEffect(Unit) {
        if (!focusMode) {
            viewModel.toggleFocusMode()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.toggleFocusMode()
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            elapsedSeconds++
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "focusGlow")
    val breathAlpha by infiniteTransition.animateFloat(
        initialValue = 0.05f,
        targetValue = 0.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepViolet)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            NeonMagenta.copy(alpha = breathAlpha),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.3f, size.height * 0.4f),
                        radius = size.width * 0.6f
                    ),
                    radius = size.width * 0.6f,
                    center = Offset(size.width * 0.3f, size.height * 0.4f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            NeonCyan.copy(alpha = breathAlpha * 0.7f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.7f, size.height * 0.6f),
                        radius = size.width * 0.5f
                    ),
                    radius = size.width * 0.5f,
                    center = Offset(size.width * 0.7f, size.height * 0.6f)
                )
            }
            .systemBarsPadding()
    ) {
        var draggedBubbleId: Long? = remember { null }

        GlowingBubbleCanvas(
            bubbles = bubbles,
            bubbleColors = BubbleColors,
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { size ->
                    viewModel.updateBoardSize(size.width.toFloat(), size.height.toFloat())
                }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val bubble = viewModel.findBubbleAt(offset)
                        if (bubble != null) {
                            viewModel.popBubble(bubble.id)
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            val bubble = viewModel.findBubbleAt(offset)
                            draggedBubbleId = bubble?.id
                            bubble?.id?.let { viewModel.onDragStart(it) }
                        },
                        onDrag = { _, dragAmount ->
                            draggedBubbleId?.let {
                                viewModel.onDrag(it, Offset(dragAmount.x, dragAmount.y))
                            }
                        },
                        onDragEnd = {
                            draggedBubbleId?.let { viewModel.onDragEnd(it) }
                            draggedBubbleId = null
                        },
                        onDragCancel = {
                            draggedBubbleId?.let { viewModel.onDragEnd(it) }
                            draggedBubbleId = null
                        }
                    )
                }
        )

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "FOCUS MODE",
                style = MaterialTheme.typography.labelLarge,
                color = NeonCyan.copy(alpha = 0.7f),
                letterSpacing = 4.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = formatElapsedTime(elapsedSeconds),
                style = MaterialTheme.typography.displayMedium,
                color = Color.White,
                fontWeight = FontWeight.Light
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${bubbles.size} high priority bubble${if (bubbles.size != 1) "s" else ""}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }

        Button(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
                .fillMaxWidth(0.6f)
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = NeonMagenta.copy(alpha = 0.2f),
                contentColor = NeonMagenta
            ),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, NeonMagenta.copy(alpha = 0.4f))
        ) {
            Text(
                "Exit Focus",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private fun formatElapsedTime(totalSeconds: Long): String {
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        String.format("%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%02d:%02d", minutes, seconds)
    }
}
