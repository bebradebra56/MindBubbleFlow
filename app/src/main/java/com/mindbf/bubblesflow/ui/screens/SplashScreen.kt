package com.mindbf.bubblesflow.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindbf.bubblesflow.ui.theme.DeepViolet
import com.mindbf.bubblesflow.ui.theme.DarkViolet
import com.mindbf.bubblesflow.ui.theme.NeonCyan
import com.mindbf.bubblesflow.ui.theme.NeonMagenta
import com.mindbf.bubblesflow.ui.theme.NeonGreen
import com.mindbf.bubblesflow.ui.theme.NeonOrange
import com.mindbf.bubblesflow.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlin.math.sin
import kotlin.random.Random

private data class SplashBubble(
    val xFraction: Float,
    val startY: Float,
    val radius: Float,
    val color: Color,
    val speed: Float,
    val wobblePhase: Float
)

@Composable
fun SplashScreen(onNavigate: () -> Unit) {
    val subtitleAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        delay(600)
        subtitleAlpha.animateTo(1f, animationSpec = tween(1000))
    }

    LaunchedEffect(Unit) {
        delay(2500)
        onNavigate()
    }

    val bubbleColors = listOf(
        NeonCyan.copy(alpha = 0.25f),
        NeonMagenta.copy(alpha = 0.2f),
        NeonGreen.copy(alpha = 0.18f),
        NeonOrange.copy(alpha = 0.22f)
    )

    val bubbles = remember {
        List(14) { i ->
            SplashBubble(
                xFraction = Random.nextFloat(),
                startY = Random.nextFloat(),
                radius = 8f + Random.nextFloat() * 30f,
                color = bubbleColors[i % bubbleColors.size],
                speed = 0.03f + Random.nextFloat() * 0.05f,
                wobblePhase = Random.nextFloat() * 6.28f
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "splash_anim")
    val time by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "splash_time"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DeepViolet, DarkViolet)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            for (bubble in bubbles) {
                val yProgress = (bubble.startY + time * bubble.speed * 10f) % 1.3f
                val y = h * (1.1f - yProgress)
                val wobble = sin((time * 6.28f + bubble.wobblePhase).toDouble()).toFloat() * 15f
                val x = bubble.xFraction * w + wobble

                val fadeAlpha = when {
                    yProgress < 0.1f -> yProgress * 10f
                    yProgress > 1.0f -> (1.3f - yProgress) / 0.3f
                    else -> 1f
                }.coerceIn(0f, 1f)

                drawCircle(
                    color = bubble.color.copy(alpha = bubble.color.alpha * fadeAlpha * 0.5f),
                    radius = bubble.radius * 1.8f,
                    center = Offset(x, y)
                )
                drawCircle(
                    color = bubble.color.copy(alpha = bubble.color.alpha * fadeAlpha),
                    radius = bubble.radius,
                    center = Offset(x, y)
                )
            }
        }

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Mind Bubble Flow",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                ),
                color = Color.White
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Organize your tasks visually",
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary.copy(alpha = subtitleAlpha.value)
            )
        }
    }
}
