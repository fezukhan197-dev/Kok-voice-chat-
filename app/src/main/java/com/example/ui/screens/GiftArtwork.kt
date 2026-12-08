package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

enum class GiftCategoryTab(val label: String) {
    GIFT("Gift"),
    LUCKY("Lucky"),
    LUCKY_FRUIT("Lucky firut"),
    RELATIONSHIP("Relationship"),
    NATION("Nation"),
    ARISTOCRACY("Aristocracy")
}

enum class GiftCornerBadge {
    NONE,
    NEW_TAG,
    HEART,
    CROWN,
    DIAMOND,
    JACKPOT
}

@Composable
fun GiftArtworkThumbnail(
    giftId: String,
    fallbackIcon: ImageVector,
    accent: Color,
    category: GiftCategoryTab,
    modifier: Modifier = Modifier
) {
    val bgBrush = when (category) {
        GiftCategoryTab.GIFT -> Brush.radialGradient(listOf(accent.copy(alpha = 0.38f), Color(0xFF14161E)))
        GiftCategoryTab.LUCKY -> Brush.radialGradient(listOf(Color(0xFF28587B), Color(0xFF0E1B2B)))
        GiftCategoryTab.LUCKY_FRUIT -> Brush.radialGradient(listOf(Color(0xFF2C5A1E), Color(0xFF111C10)))
        GiftCategoryTab.RELATIONSHIP -> Brush.radialGradient(listOf(Color(0xFF5D2143), Color(0xFF1A0F18)))
        GiftCategoryTab.NATION -> Brush.radialGradient(listOf(Color(0xFF1C4E5A), Color(0xFF0E1820)))
        GiftCategoryTab.ARISTOCRACY -> Brush.radialGradient(listOf(Color(0xFF6B470C), Color(0xFF1A140B)))
    }

    Box(
        modifier = modifier
            .size(58.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bgBrush),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            when {
                giftId.contains("recharge") || giftId.contains("coin") -> {
                    // Stacked glowing gold coins
                    listOf(Offset(0.38f, 0.60f), Offset(0.58f, 0.56f), Offset(0.48f, 0.42f)).forEach { p ->
                        drawCircle(Color(0xFFFFA000), radius = w * 0.20f, center = Offset(w * p.x, h * p.y))
                        drawCircle(Color(0xFFFFE57F), radius = w * 0.14f, center = Offset(w * p.x, h * p.y))
                    }
                }
                giftId.contains("fireworks") -> {
                    val center = Offset(w * 0.5f, h * 0.46f)
                    val rays = listOf(Color(0xFFFF4081), Color(0xFFFFD740), Color(0xFF40C4FF), Color(0xFFE040FB))
                    for (i in 0 until 12) {
                        val angle = (i * 30f) * (Math.PI / 180.0)
                        val len = if (i % 2 == 0) w * 0.36f else w * 0.24f
                        drawLine(
                            color = rays[i % rays.size],
                            start = center,
                            end = Offset(
                                center.x + (kotlin.math.cos(angle) * len).toFloat(),
                                center.y + (kotlin.math.sin(angle) * len).toFloat()
                            ),
                            strokeWidth = 3f,
                            cap = StrokeCap.Round
                        )
                    }
                }
                giftId.contains("rose") || giftId.contains("bloom") -> {
                    // Glowing bouquet / rose petals
                    drawCircle(Color(0xFFFF4081), radius = w * 0.22f, center = Offset(w * 0.50f, h * 0.42f))
                    drawCircle(Color(0xFFFF80AB), radius = w * 0.14f, center = Offset(w * 0.40f, h * 0.48f))
                    drawCircle(Color(0xFFFFB2DD), radius = w * 0.13f, center = Offset(w * 0.60f, h * 0.48f))
                    drawLine(
                        color = Color(0xFF4CAF50),
                        start = Offset(w * 0.50f, h * 0.58f),
                        end = Offset(w * 0.50f, h * 0.85f),
                        strokeWidth = 5f,
                        cap = StrokeCap.Round
                    )
                }
                giftId.contains("castle") || giftId.contains("swan") -> {
                    // Fairy castle silhouette with glowing spires
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFFFFCDD2), Color(0xFFAB47BC))),
                        topLeft = Offset(w * 0.24f, h * 0.44f),
                        size = Size(w * 0.52f, h * 0.40f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    val spireLeft = Path().apply {
                        moveTo(w * 0.24f, h * 0.44f)
                        lineTo(w * 0.32f, h * 0.20f)
                        lineTo(w * 0.40f, h * 0.44f)
                        close()
                    }
                    val spireMid = Path().apply {
                        moveTo(w * 0.42f, h * 0.44f)
                        lineTo(w * 0.50f, h * 0.12f)
                        lineTo(w * 0.58f, h * 0.44f)
                        close()
                    }
                    val spireRight = Path().apply {
                        moveTo(w * 0.60f, h * 0.44f)
                        lineTo(w * 0.68f, h * 0.20f)
                        lineTo(w * 0.76f, h * 0.44f)
                        close()
                    }
                    drawPath(spireLeft, Color(0xFFFF80AB))
                    drawPath(spireMid, Color(0xFFFFD54F))
                    drawPath(spireRight, Color(0xFFFF80AB))
                }
                giftId.contains("trophy") || giftId.contains("chalice") || giftId.contains("scepter") -> {
                    // Golden royal chalice / trophy
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFFFFF176), Color(0xFFE65100))),
                        topLeft = Offset(w * 0.26f, h * 0.18f),
                        size = Size(w * 0.48f, h * 0.40f),
                        cornerRadius = CornerRadius(14f, 14f)
                    )
                    drawRect(
                        color = Color(0xFFFFB300),
                        topLeft = Offset(w * 0.44f, h * 0.56f),
                        size = Size(w * 0.12f, h * 0.20f)
                    )
                    drawRoundRect(
                        color = Color(0xFFD84315),
                        topLeft = Offset(w * 0.28f, h * 0.74f),
                        size = Size(w * 0.44f, h * 0.12f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
                giftId.contains("chest") || giftId.contains("box") -> {
                    // Pirate / Treasure chest
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFFFFD54F), Color(0xFF8D4E07))),
                        topLeft = Offset(w * 0.18f, h * 0.30f),
                        size = Size(w * 0.64f, h * 0.50f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    drawRect(
                        color = Color(0xFFFFECB3),
                        topLeft = Offset(w * 0.18f, h * 0.48f),
                        size = Size(w * 0.64f, h * 0.08f)
                    )
                    drawCircle(Color(0xFF00E5FF), radius = 6f, center = Offset(w * 0.5f, h * 0.52f))
                }
                else -> {
                    // Subtle radial halo behind crisp tinted icon
                    drawCircle(
                        color = accent.copy(alpha = 0.22f),
                        radius = w * 0.36f,
                        center = Offset(w * 0.5f, h * 0.5f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.25f),
                        radius = w * 0.36f,
                        center = Offset(w * 0.5f, h * 0.5f),
                        style = Stroke(width = 1.5f)
                    )
                }
            }
        }

        if (!giftId.contains("recharge") &&
            !giftId.contains("coin") &&
            !giftId.contains("fireworks") &&
            !giftId.contains("rose") &&
            !giftId.contains("bloom") &&
            !giftId.contains("castle") &&
            !giftId.contains("swan") &&
            !giftId.contains("trophy") &&
            !giftId.contains("chalice") &&
            !giftId.contains("scepter") &&
            !giftId.contains("chest") &&
            !giftId.contains("box")
        ) {
            Icon(
                imageVector = fallbackIcon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier
                    .padding(6.dp)
                    .size(30.dp)
            )
        }
    }
}
