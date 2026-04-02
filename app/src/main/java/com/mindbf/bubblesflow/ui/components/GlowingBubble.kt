package com.mindbf.bubblesflow.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GlowingBubbleCanvas(
    bubbles: List<BubbleState>,
    bubbleColors: List<Color>,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    val textMeasurer = rememberTextMeasurer()

    Canvas(modifier = modifier) {
        for (bubble in bubbles) {
            val color = bubbleColors.getOrElse(bubble.colorIndex) { bubbleColors.first() }
            drawBubble(bubble, color, glowAlpha, textMeasurer)
        }
    }
}

private fun DrawScope.drawBubble(
    bubble: BubbleState,
    color: Color,
    glowAlpha: Float,
    textMeasurer: androidx.compose.ui.text.TextMeasurer
) {
    val center = Offset(bubble.x, bubble.y)
    val radius = bubble.radius

    drawCircle(
        color = color.copy(alpha = glowAlpha * 0.4f),
        radius = radius * 1.6f,
        center = center
    )
    drawCircle(
        color = color.copy(alpha = glowAlpha * 0.6f),
        radius = radius * 1.3f,
        center = center
    )

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                color.copy(alpha = 0.9f),
                color.copy(alpha = 0.7f),
                color.copy(alpha = 0.4f)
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
            radius = radius * 0.5f
        ),
        radius = radius * 0.5f,
        center = Offset(center.x - radius * 0.3f, center.y - radius * 0.35f)
    )

    if (bubble.name.isNotEmpty() && radius > 25f) {
        val maxWidth = (radius * 1.4f).toInt().coerceAtLeast(1)
        val fontSize = (radius * 0.28f).coerceIn(8f, 16f).sp
        val textLayout = textMeasurer.measure(
            text = bubble.name,
            style = TextStyle(
                color = Color.White,
                fontSize = fontSize
            ),
            overflow = TextOverflow.Ellipsis,
            maxLines = 2,
            constraints = Constraints(maxWidth = maxWidth)
        )
        drawText(
            textLayoutResult = textLayout,
            topLeft = Offset(
                center.x - textLayout.size.width / 2f,
                center.y - textLayout.size.height / 2f
            )
        )
    }
}

@Composable
fun SmallBubblePreview(
    color: Color,
    size: Int = 40,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size.dp)) {
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val radius = this.size.minDimension / 2f

        drawCircle(
            color = color.copy(alpha = 0.3f),
            radius = radius * 1.2f,
            center = center
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    color.copy(alpha = 0.9f),
                    color.copy(alpha = 0.5f)
                ),
                center = center,
                radius = radius
            ),
            radius = radius * 0.85f,
            center = center
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.5f),
                    Color.White.copy(alpha = 0.0f)
                ),
                center = Offset(center.x - radius * 0.25f, center.y - radius * 0.3f),
                radius = radius * 0.4f
            ),
            radius = radius * 0.4f,
            center = Offset(center.x - radius * 0.25f, center.y - radius * 0.3f)
        )
    }
}
