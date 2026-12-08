package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import kotlin.math.sin

@Composable
fun CampfireNightBackdrop(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "campfire_glow")
    val flicker by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(720, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flame_flicker"
    )
    val twinkle by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_twinkle"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Deep starry night sky gradient
        drawRect(
            brush = Brush.verticalGradient(
                listOf(
                    Color(0xFF0A1B2A),
                    Color(0xFF0D283B),
                    Color(0xFF0A1D2D),
                    Color(0xFF060E17)
                )
            )
        )

        // Scattered night stars
        val stars = listOf(
            Offset(0.12f, 0.14f), Offset(0.28f, 0.09f), Offset(0.45f, 0.17f),
            Offset(0.71f, 0.11f), Offset(0.86f, 0.19f), Offset(0.19f, 0.31f),
            Offset(0.62f, 0.28f), Offset(0.82f, 0.36f), Offset(0.37f, 0.42f),
            Offset(0.55f, 0.48f), Offset(0.10f, 0.52f), Offset(0x90 / 255f, 0.44f)
        )
        stars.forEachIndexed { idx, s ->
            val alpha = if (idx % 2 == 0) twinkle else 1.15f - twinkle
            drawCircle(
                color = Color.White.copy(alpha = alpha.coerceIn(0.15f, 0.85f)),
                radius = if (idx % 3 == 0) 2.5f else 1.6f,
                center = Offset(w * s.x, h * s.y)
            )
        }

        // Far desert sand dune silhouette
        val farDune = Path().apply {
            moveTo(0f, h * 0.72f)
            cubicTo(w * 0.25f, h * 0.63f, w * 0.48f, h * 0.69f, w * 0.72f, h * 0.61f)
            cubicTo(w * 0.86f, h * 0.56f, w * 0.95f, h * 0.62f, w, h * 0.60f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = farDune,
            brush = Brush.verticalGradient(
                listOf(Color(0xFF10273B), Color(0xFF091623)),
                startY = h * 0.58f,
                endY = h
            )
        )

        // Foreground dune ridge
        val nearDune = Path().apply {
            moveTo(0f, h * 0.78f)
            cubicTo(w * 0.28f, h * 0.73f, w * 0.62f, h * 0.83f, w, h * 0.74f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = nearDune,
            brush = Brush.verticalGradient(
                listOf(Color(0xFF0C1C2B), Color(0xFF060C13)),
                startY = h * 0.74f,
                endY = h
            )
        )

        // Warm campfire radial glow on the desert sand
        val fireCenter = Offset(w * 0.55f, h * 0.865f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0x99FF9100),
                    Color(0x44FF5722),
                    Color.Transparent
                ),
                center = fireCenter,
                radius = w * 0.36f * flicker
            ),
            center = fireCenter,
            radius = w * 0.36f * flicker
        )

        // Wooden logs
        drawLine(
            color = Color(0xFF3E2212),
            start = Offset(fireCenter.x - 42f, fireCenter.y + 18f),
            end = Offset(fireCenter.x + 36f, fireCenter.y + 32f),
            strokeWidth = 14f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFF4E2A16),
            start = Offset(fireCenter.x - 32f, fireCenter.y + 32f),
            end = Offset(fireCenter.x + 42f, fireCenter.y + 16f),
            strokeWidth = 13f,
            cap = StrokeCap.Round
        )

        // Outer orange flame
        val sway = sin(flicker * 4f) * 6f
        val outerFlame = Path().apply {
            moveTo(fireCenter.x - 28f, fireCenter.y + 16f)
            cubicTo(
                fireCenter.x - 36f, fireCenter.y - 24f,
                fireCenter.x - 6f + sway, fireCenter.y - 68f * flicker,
                fireCenter.x + sway, fireCenter.y - 84f * flicker
            )
            cubicTo(
                fireCenter.x + 16f + sway, fireCenter.y - 52f * flicker,
                fireCenter.x + 34f, fireCenter.y - 16f,
                fireCenter.x + 26f, fireCenter.y + 16f
            )
            close()
        }
        drawPath(
            path = outerFlame,
            brush = Brush.verticalGradient(
                listOf(Color(0xFFFFD54F), Color(0xFFFF6D00), Color(0xFFD84315)),
                startY = fireCenter.y - 84f,
                endY = fireCenter.y + 16f
            )
        )

        // Inner bright golden core flame
        val innerFlame = Path().apply {
            moveTo(fireCenter.x - 14f, fireCenter.y + 14f)
            cubicTo(
                fireCenter.x - 16f, fireCenter.y - 10f,
                fireCenter.x - 2f, fireCenter.y - 42f * flicker,
                fireCenter.x + sway * 0.5f, fireCenter.y - 48f * flicker
            )
            cubicTo(
                fireCenter.x + 12f, fireCenter.y - 26f,
                fireCenter.x + 16f, fireCenter.y - 4f,
                fireCenter.x + 14f, fireCenter.y + 14f
            )
            close()
        }
        drawPath(
            path = innerFlame,
            color = Color(0xFFFFF59D)
        )
    }
}
