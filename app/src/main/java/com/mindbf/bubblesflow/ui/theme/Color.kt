package com.mindbf.bubblesflow.ui.theme

import androidx.compose.ui.graphics.Color

val DeepViolet = Color(0xFF0D0221)
val DarkViolet = Color(0xFF1A0A3E)
val MediumViolet = Color(0xFF2D1B69)
val BrightViolet = Color(0xFF7B2FBE)
val LightViolet = Color(0xFFAB6CFF)

val SurfaceDark = Color(0xFF1E1040)
val SurfaceCard = Color(0xFF261552)
val SurfaceElevated = Color(0xFF321D6B)

val NeonCyan = Color(0xFF00E5FF)
val NeonMagenta = Color(0xFFFF00E5)
val NeonGreen = Color(0xFF39FF14)
val NeonOrange = Color(0xFFFF9100)
val NeonPink = Color(0xFFFF006E)
val NeonYellow = Color(0xFFFFE500)
val NeonBlue = Color(0xFF2979FF)
val NeonRed = Color(0xFFFF1744)

val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFFB8A9D4)
val TextTertiary = Color(0xFF7A6B9A)

val BubbleColors = listOf(NeonCyan, NeonMagenta, NeonGreen, NeonOrange, NeonPink, NeonYellow, NeonBlue)

fun getCategoryColor(colorHex: Long): Color = Color(colorHex)
