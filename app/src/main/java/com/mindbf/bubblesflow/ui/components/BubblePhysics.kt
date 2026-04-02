package com.mindbf.bubblesflow.ui.components

import androidx.compose.ui.geometry.Offset
import kotlin.math.sqrt
import kotlin.random.Random

data class BubbleState(
    val id: Long,
    var x: Float,
    var y: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    val radius: Float,
    val colorIndex: Int = 0,
    val name: String = "",
    val priority: Int = 2,
    var isDragging: Boolean = false
)

class BubblePhysicsEngine(
    private var width: Float = 1000f,
    private var height: Float = 1800f,
    private var speedMultiplier: Float = 1f
) {
    fun updateBounds(w: Float, h: Float) {
        width = w
        height = h
    }

    fun setSpeedMultiplier(multiplier: Float) {
        speedMultiplier = multiplier
    }

    fun step(bubbles: List<BubbleState>) {
        val sm = speedMultiplier

        for (bubble in bubbles) {
            if (bubble.isDragging) continue

            bubble.vx += (Random.nextFloat() - 0.5f) * 0.4f * sm
            bubble.vy += (Random.nextFloat() - 0.5f) * 0.4f * sm

            bubble.vy -= 0.02f * sm

            val centerX = width / 2f
            val centerY = height / 2f
            val dx = centerX - bubble.x
            val dy = centerY - bubble.y
            val dist = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
            val halfDiag = sqrt(width * width + height * height) * 0.4f
            val normalizedDist = (dist / halfDiag.coerceAtLeast(1f)).coerceIn(0f, 1f)
            val attractForce = 0.06f * sm * normalizedDist
            bubble.vx += (dx / dist) * attractForce
            bubble.vy += (dy / dist) * attractForce
        }

        for (i in bubbles.indices) {
            if (bubbles[i].isDragging) continue
            for (j in i + 1 until bubbles.size) {
                if (bubbles[j].isDragging) continue
                resolveCollision(bubbles[i], bubbles[j])
            }
        }

        for (bubble in bubbles) {
            if (bubble.isDragging) continue

            bubble.vx *= 0.97f
            bubble.vy *= 0.97f

            val maxSpeed = 3.5f * sm
            val speed = sqrt(bubble.vx * bubble.vx + bubble.vy * bubble.vy)
            if (speed > maxSpeed) {
                bubble.vx = bubble.vx / speed * maxSpeed
                bubble.vy = bubble.vy / speed * maxSpeed
            }

            bubble.x += bubble.vx
            bubble.y += bubble.vy

            val padding = bubble.radius
            if (bubble.x - padding < 0f) {
                bubble.x = padding
                bubble.vx = -bubble.vx * 0.4f
            }
            if (bubble.x + padding > width) {
                bubble.x = width - padding
                bubble.vx = -bubble.vx * 0.4f
            }
            if (bubble.y - padding < 0f) {
                bubble.y = padding
                bubble.vy = -bubble.vy * 0.4f
            }
            if (bubble.y + padding > height) {
                bubble.y = height - padding
                bubble.vy = -bubble.vy * 0.4f
            }
        }
    }

    private fun resolveCollision(a: BubbleState, b: BubbleState) {
        val dx = b.x - a.x
        val dy = b.y - a.y
        val dist = sqrt(dx * dx + dy * dy).coerceAtLeast(0.1f)
        val minDist = a.radius + b.radius + 6f

        if (dist < minDist) {
            val overlap = minDist - dist
            val nx = dx / dist
            val ny = dy / dist
            val push = overlap * 0.5f

            a.x -= nx * push
            a.y -= ny * push
            b.x += nx * push
            b.y += ny * push

            val dvx = b.vx - a.vx
            val dvy = b.vy - a.vy
            val dvDotN = dvx * nx + dvy * ny

            if (dvDotN < 0) {
                val impulse = dvDotN * 0.4f
                a.vx += impulse * nx
                a.vy += impulse * ny
                b.vx -= impulse * nx
                b.vy -= impulse * ny
            }
        }
    }

    fun isBubbleAt(bubble: BubbleState, point: Offset): Boolean {
        val dx = bubble.x - point.x
        val dy = bubble.y - point.y
        return sqrt(dx * dx + dy * dy) <= bubble.radius
    }
}
