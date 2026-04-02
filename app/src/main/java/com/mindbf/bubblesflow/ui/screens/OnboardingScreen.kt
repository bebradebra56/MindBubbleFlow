package com.mindbf.bubblesflow.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mindbf.bubblesflow.ui.theme.DeepViolet
import com.mindbf.bubblesflow.ui.theme.DarkViolet
import com.mindbf.bubblesflow.ui.theme.NeonCyan
import com.mindbf.bubblesflow.ui.theme.NeonGreen
import com.mindbf.bubblesflow.ui.theme.NeonMagenta
import com.mindbf.bubblesflow.ui.theme.NeonOrange
import com.mindbf.bubblesflow.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

private data class OnboardingPage(
    val title: String,
    val description: String
)

private val pages = listOf(
    OnboardingPage(
        title = "Tasks as Bubbles",
        description = "Create tasks that float as beautiful neon bubbles. Each bubble represents something you need to do — tap to see details, drag to rearrange."
    ),
    OnboardingPage(
        title = "Organize by Size & Color",
        description = "High-priority tasks appear as larger bubbles. Categories give them distinct colors so you can visually identify what matters most at a glance."
    ),
    OnboardingPage(
        title = "Focus with Motion",
        description = "Bubbles interact with real physics — they drift, bounce, and collide. Enable Focus Mode to isolate high-priority tasks and stay in the zone."
    )
)

@Composable
fun OnboardingScreen(onComplete: () -> Unit) {
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DeepViolet, DarkViolet)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(64.dp))

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { page ->
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier.size(220.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        when (page) {
                            0 -> SingleBubbleIllustration()
                            1 -> MultiBubbleIllustration()
                            2 -> AnimatedBubblesIllustration()
                        }
                    }

                    Spacer(modifier = Modifier.height(40.dp))

                    Text(
                        text = pages[page].title,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = pages[page].description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Row(
                modifier = Modifier.padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(pages.size) { index ->
                    Box(
                        modifier = Modifier
                            .size(if (index == pagerState.currentPage) 10.dp else 8.dp)
                            .clip(CircleShape)
                            .background(
                                if (index == pagerState.currentPage) NeonCyan
                                else NeonCyan.copy(alpha = 0.3f)
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (pagerState.currentPage < pages.size - 1) {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    } else {
                        onComplete()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonCyan,
                    contentColor = DeepViolet
                )
            ) {
                Text(
                    text = if (pagerState.currentPage < pages.size - 1) "Next" else "Done",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@Composable
private fun SingleBubbleIllustration() {
    Canvas(modifier = Modifier.size(220.dp)) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension * 0.35f

        drawCircle(
            color = NeonCyan.copy(alpha = 0.15f),
            radius = radius * 1.6f,
            center = center
        )
        drawCircle(
            color = NeonCyan.copy(alpha = 0.25f),
            radius = radius * 1.3f,
            center = center
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    NeonCyan.copy(alpha = 0.9f),
                    NeonCyan.copy(alpha = 0.6f),
                    NeonCyan.copy(alpha = 0.3f)
                ),
                center = Offset(center.x - radius * 0.2f, center.y - radius * 0.2f),
                radius = radius
            ),
            radius = radius,
            center = center
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.6f),
                    Color.White.copy(alpha = 0.0f)
                ),
                center = Offset(center.x - radius * 0.3f, center.y - radius * 0.35f),
                radius = radius * 0.45f
            ),
            radius = radius * 0.45f,
            center = Offset(center.x - radius * 0.3f, center.y - radius * 0.35f)
        )
    }
}

@Composable
private fun MultiBubbleIllustration() {
    val bubbles = listOf(
        Triple(Offset(0.3f, 0.3f), 0.28f, NeonCyan),
        Triple(Offset(0.7f, 0.35f), 0.22f, NeonMagenta),
        Triple(Offset(0.45f, 0.65f), 0.18f, NeonGreen),
        Triple(Offset(0.75f, 0.7f), 0.12f, NeonOrange),
        Triple(Offset(0.2f, 0.72f), 0.1f, NeonCyan.copy(alpha = 0.7f))
    )

    Canvas(modifier = Modifier.size(220.dp)) {
        for ((pos, sizeFraction, color) in bubbles) {
            val cx = pos.x * size.width
            val cy = pos.y * size.height
            val r = sizeFraction * size.minDimension
            val bubbleCenter = Offset(cx, cy)

            drawCircle(
                color = color.copy(alpha = 0.15f),
                radius = r * 1.4f,
                center = bubbleCenter
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        color.copy(alpha = 0.85f),
                        color.copy(alpha = 0.5f),
                        color.copy(alpha = 0.2f)
                    ),
                    center = Offset(cx - r * 0.15f, cy - r * 0.15f),
                    radius = r
                ),
                radius = r,
                center = bubbleCenter
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.5f),
                        Color.White.copy(alpha = 0.0f)
                    ),
                    center = Offset(cx - r * 0.25f, cy - r * 0.3f),
                    radius = r * 0.35f
                ),
                radius = r * 0.35f,
                center = Offset(cx - r * 0.25f, cy - r * 0.3f)
            )
        }
    }
}

@Composable
private fun AnimatedBubblesIllustration() {
    val infiniteTransition = rememberInfiniteTransition(label = "onboard_anim")
    val time by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.2832f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "onboard_time"
    )

    Canvas(modifier = Modifier.size(220.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val orbitRadius = size.minDimension * 0.28f

        val colors = listOf(NeonCyan, NeonMagenta, NeonGreen)
        val radii = listOf(22f, 18f, 14f)

        for (i in colors.indices) {
            val angle = time + i * (6.2832f / 3f)
            val bx = cx + cos(angle.toDouble()).toFloat() * orbitRadius
            val by = cy + sin(angle.toDouble()).toFloat() * orbitRadius
            val center = Offset(bx, by)

            drawCircle(
                color = colors[i].copy(alpha = 0.2f),
                radius = radii[i] * 1.5f,
                center = center
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colors[i].copy(alpha = 0.9f),
                        colors[i].copy(alpha = 0.5f)
                    ),
                    center = center,
                    radius = radii[i].toFloat()
                ),
                radius = radii[i].toFloat(),
                center = center
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.5f),
                        Color.White.copy(alpha = 0.0f)
                    ),
                    center = Offset(bx - radii[i] * 0.25f, by - radii[i] * 0.3f),
                    radius = radii[i] * 0.35f
                ),
                radius = radii[i] * 0.35f,
                center = Offset(bx - radii[i] * 0.25f, by - radii[i] * 0.3f)
            )
        }
    }
}
