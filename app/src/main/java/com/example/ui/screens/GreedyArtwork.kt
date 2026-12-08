package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class JackpotStyle {
    COSMIC_PURPLE,
    ESPRESSO_GOLD,
    CRIMSON_CASINO,
    VOLCANIC_DRAGON
}

@Composable
fun JackpotBanner(
    amount: Long,
    style: JackpotStyle,
    modifier: Modifier = Modifier
) {
    val formatted = remember(amount) {
        NumberFormat.getNumberInstance(Locale.US).format(amount)
    }
    val barBrush = when (style) {
        JackpotStyle.COSMIC_PURPLE -> Brush.verticalGradient(listOf(Color(0xFF6B28B8), Color(0xFF3A1078)))
        JackpotStyle.ESPRESSO_GOLD -> Brush.verticalGradient(listOf(Color(0xFF7D4912), Color(0xFF3E2005)))
        JackpotStyle.CRIMSON_CASINO -> Brush.verticalGradient(listOf(Color(0xFFC21818), Color(0xFF680707)))
        JackpotStyle.VOLCANIC_DRAGON -> Brush.verticalGradient(listOf(Color(0xFF8B1A14), Color(0xFF430805)))
    }

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        // Side Coin Stacks + Pill Bar
        Box(
            modifier = Modifier
                .padding(top = 18.dp)
                .fillMaxWidth(0.86f)
                .height(38.dp),
            contentAlignment = Alignment.Center
        ) {
            // Left and right gold coin piles
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCoinPile(Offset(14.dp.toPx(), size.height * 0.72f), 11.dp.toPx())
                drawCoinPile(Offset(28.dp.toPx(), size.height * 0.80f), 9.dp.toPx())
                drawCoinPile(Offset(size.width - 14.dp.toPx(), size.height * 0.72f), 11.dp.toPx())
                drawCoinPile(Offset(size.width - 28.dp.toPx(), size.height * 0.80f), 9.dp.toPx())
            }

            Surface(
                shape = RoundedCornerShape(50),
                border = BorderStroke(
                    2.5.dp,
                    Brush.verticalGradient(listOf(Color(0xFFFFF199), Color(0xFFD98A16), Color(0xFFFFD54F)))
                ),
                shadowElevation = 6.dp,
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .height(34.dp)
                    .clip(RoundedCornerShape(50))
                    .background(barBrush)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = formatted,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp,
                            fontSize = 18.sp
                        ),
                        color = Color(0xFFFFEA70)
                    )
                }
            }
        }

        // Top 3D Gold "JACKPOT" Header
        Box(
            modifier = Modifier.align(Alignment.TopCenter),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "JACKPOT",
                style = TextStyle(
                    fontWeight = FontWeight.Black,
                    fontSize = 21.sp,
                    letterSpacing = 1.6.sp
                ),
                color = Color(0xFF5A2500),
                modifier = Modifier.offset(x = 1.5.dp, y = 2.dp)
            )
            Text(
                text = "JACKPOT",
                style = TextStyle(
                    fontWeight = FontWeight.Black,
                    fontSize = 21.sp,
                    letterSpacing = 1.6.sp,
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFFFFFCE0), Color(0xFFFFD53D), Color(0xFFE68A00))
                    )
                )
            )
        }
    }
}

private fun DrawScope.drawCoinPile(center: Offset, radius: Float) {
    for (stack in 0..2) {
        val cy = center.y - stack * (radius * 0.36f)
        drawCircle(color = Color(0xFFB36B00), radius = radius, center = Offset(center.x, cy + 2f))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF59D), Color(0xFFFFC107), Color(0xFFD48100)),
                center = Offset(center.x - radius * 0.25f, cy - radius * 0.25f),
                radius = radius * 1.2f
            ),
            radius = radius,
            center = Offset(center.x, cy)
        )
        drawCircle(
            color = Color(0xFFFFF59D).copy(alpha = 0.6f),
            radius = radius * 0.72f,
            center = Offset(center.x, cy),
            style = Stroke(width = 1.2.dp.toPx())
        )
    }
}

@Composable
fun ArcadeGoldCoinIcon(modifier: Modifier = Modifier, size: Dp = 18.dp) {
    Canvas(modifier = modifier.size(size)) {
        val r = this.size.minDimension / 2f
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        drawCircle(color = Color(0xFF9E5A00), radius = r, center = Offset(c.x, c.y + 1f))
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFFF6A8), Color(0xFFFFC412), Color(0xFFD97D00))
            ),
            radius = r * 0.94f,
            center = c
        )
        drawCircle(
            color = Color(0xFFB96800),
            radius = r * 0.68f,
            center = c,
            style = Stroke(width = 1.2.dp.toPx())
        )
        drawStarShape(c, r * 0.42f, Color(0xFFFFF5B8))
    }
}

private fun DrawScope.drawStarShape(center: Offset, outerR: Float, color: Color) {
    val innerR = outerR * 0.45f
    val path = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerR else innerR
        val angle = (-90.0 + i * 36.0) * PI / 180.0
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = color)
}

@Composable
fun GreedyItemArtwork(
    itemId: String,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        when (itemId) {
            "tomato" -> drawTomato()
            "cabbage" -> drawCabbage()
            "corn" -> drawCorn()
            "carrot" -> drawCarrot()
            "hotdog" -> drawHotdog()
            "skewers" -> drawSkewers()
            "ham" -> drawHam()
            "steak" -> drawSteak()
            "pizza" -> drawPizza()
            "salad" -> drawSalad()
            "chef" -> drawChefPortrait()
            "orange" -> drawOrange()
            "lemon" -> drawLemon()
            "grapes" -> drawGrapes()
            "cherry" -> drawCherry()
            "apple" -> drawApple()
            "watermelon" -> drawWatermelon()
            "mango" -> drawMango()
            "strawberry" -> drawStrawberry()
            "chest_green" -> drawTreasureChest(Color(0xFF2EBE4A), Color(0xFF156E25), Color(0xFFFFD53D), crest = 0)
            "chest_red_dragon" -> drawTreasureChest(Color(0xFFC61A1A), Color(0xFF6B0909), Color(0xFFFFC926), crest = 1)
            "chest_flame_horned" -> drawTreasureChest(Color(0xFFE63918), Color(0xFF7A0C04), Color(0xFFFFB703), crest = 2)
            "chest_blue" -> drawTreasureChest(Color(0xFF1E7BFF), Color(0xFF0B3F99), Color(0xFFFFD53D), crest = 0)
            "chest_jade_dragon" -> drawTreasureChest(Color(0xFF16B88D), Color(0xFF0A5E46), Color(0xFFFFE066), crest = 1)
            "chest_purple" -> drawTreasureChest(Color(0xFFA020F0), Color(0xFF4B097A), Color(0xFFFFD53D), crest = 0)
            "chest_magenta_gold" -> drawTreasureChest(Color(0xFFD62898), Color(0xFF6D0B4A), Color(0xFFFFDE59), crest = 3)
            "chest_royal_crown" -> drawTreasureChest(Color(0xFFD91E2A), Color(0xFF6B0810), Color(0xFFFFD740), crest = 4)
            "warrior" -> drawWarriorGuardian()
            else -> drawOrange()
        }
    }
}

private fun DrawScope.drawTomato() {
    val c = Offset(size.width / 2f, size.height * 0.56f)
    val r = size.minDimension * 0.34f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFF7A66), Color(0xFFE51919), Color(0xFF9E0B0B)),
            center = Offset(c.x - r * 0.3f, c.y - r * 0.3f),
            radius = r * 1.3f
        ),
        radius = r,
        center = c
    )
    drawCircle(Color.White.copy(alpha = 0.45f), radius = r * 0.2f, center = Offset(c.x - r * 0.35f, c.y - r * 0.32f))
    // Green stem leaves
    for (deg in listOf(-50.0, -15.0, 20.0, 55.0)) {
        val rad = (deg - 90.0) * PI / 180.0
        drawLine(
            color = Color(0xFF36B336),
            start = Offset(c.x, c.y - r * 0.85f),
            end = Offset(c.x + (r * 0.48f * cos(rad)).toFloat(), c.y - r * 0.85f + (r * 0.35f * sin(rad)).toFloat()),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawCabbage() {
    val c = Offset(size.width / 2f, size.height * 0.54f)
    val r = size.minDimension * 0.35f
    drawCircle(Color(0xFF288E24), radius = r, center = c)
    drawCircle(Color(0xFF4CD944), radius = r * 0.85f, center = Offset(c.x - r * 0.08f, c.y - r * 0.06f))
    drawCircle(Color(0xFF7BF26B), radius = r * 0.60f, center = Offset(c.x + r * 0.06f, c.y - r * 0.08f))
    drawArc(
        color = Color(0xFF1F6E1C),
        startAngle = 15f,
        sweepAngle = 160f,
        useCenter = false,
        topLeft = Offset(c.x - r * 0.72f, c.y - r * 0.5f),
        size = Size(r * 1.44f, r * 1.1f),
        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawCorn() {
    val w = size.width
    val h = size.height
    drawOval(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFEE58), Color(0xFFFFB300))),
        topLeft = Offset(w * 0.30f, h * 0.14f),
        size = Size(w * 0.40f, h * 0.66f)
    )
    // Kernels texture dots
    for (row in 0..3) {
        for (col in 0..2) {
            drawCircle(
                color = Color(0xFFE08800).copy(alpha = 0.45f),
                radius = 1.6.dp.toPx(),
                center = Offset(w * (0.39f + col * 0.11f), h * (0.24f + row * 0.11f))
            )
        }
    }
    // Left and right husks
    val leftHusk = Path().apply {
        moveTo(w * 0.5f, h * 0.88f)
        quadraticTo(w * 0.14f, h * 0.68f, w * 0.24f, h * 0.38f)
        quadraticTo(w * 0.36f, h * 0.64f, w * 0.5f, h * 0.78f)
        close()
    }
    val rightHusk = Path().apply {
        moveTo(w * 0.5f, h * 0.88f)
        quadraticTo(w * 0.86f, h * 0.68f, w * 0.76f, h * 0.38f)
        quadraticTo(w * 0.64f, h * 0.64f, w * 0.5f, h * 0.78f)
        close()
    }
    drawPath(leftHusk, Color(0xFF2EAD3B))
    drawPath(rightHusk, Color(0xFF47D152))
}

private fun DrawScope.drawCarrot() {
    val w = size.width
    val h = size.height
    val body = Path().apply {
        moveTo(w * 0.68f, h * 0.26f)
        quadraticTo(w * 0.78f, h * 0.42f, w * 0.24f, h * 0.84f)
        quadraticTo(w * 0.38f, h * 0.26f, w * 0.68f, h * 0.26f)
        close()
    }
    drawPath(
        body,
        brush = Brush.linearGradient(listOf(Color(0xFFFF9E1B), Color(0xFFFF5700)))
    )
    // Leaves
    drawLine(Color(0xFF39C442), Offset(w * 0.68f, h * 0.28f), Offset(w * 0.80f, h * 0.12f), 3.dp.toPx(), StrokeCap.Round)
    drawLine(Color(0xFF28962F), Offset(w * 0.68f, h * 0.28f), Offset(w * 0.86f, h * 0.24f), 3.dp.toPx(), StrokeCap.Round)
    drawLine(Color(0xFF4CE055), Offset(w * 0.68f, h * 0.28f), Offset(w * 0.66f, h * 0.11f), 3.dp.toPx(), StrokeCap.Round)
}

private fun DrawScope.drawHotdog() {
    val w = size.width
    val h = size.height
    drawRoundRect(
        color = Color(0xFFE59D3B),
        topLeft = Offset(w * 0.14f, h * 0.34f),
        size = Size(w * 0.72f, h * 0.34f),
        cornerRadius = CornerRadius(14.dp.toPx())
    )
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFF5C40), Color(0xFFB71C1C))),
        topLeft = Offset(w * 0.10f, h * 0.42f),
        size = Size(w * 0.80f, h * 0.18f),
        cornerRadius = CornerRadius(10.dp.toPx())
    )
    // Mustard zigzag
    val mustard = Path().apply {
        moveTo(w * 0.18f, h * 0.51f)
        quadraticTo(w * 0.32f, h * 0.43f, w * 0.46f, h * 0.51f)
        quadraticTo(w * 0.60f, h * 0.58f, w * 0.80f, h * 0.48f)
    }
    drawPath(mustard, Color(0xFFFFE53B), style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round))
}

private fun DrawScope.drawSkewers() {
    val w = size.width
    val h = size.height
    drawLine(Color(0xFFFFD580), Offset(w * 0.22f, h * 0.82f), Offset(w * 0.74f, h * 0.20f), 2.4.dp.toPx(), StrokeCap.Round)
    drawLine(Color(0xFFFFD580), Offset(w * 0.42f, h * 0.84f), Offset(w * 0.84f, h * 0.28f), 2.4.dp.toPx(), StrokeCap.Round)
    val meatColors = listOf(Color(0xFFE65100), Color(0xFFB71C1C), Color(0xFFFF8F00))
    for (i in 0..2) {
        val t = 0.32f + i * 0.17f
        drawRoundRect(
            color = meatColors[i],
            topLeft = Offset(w * (0.22f + t * 0.46f) - 5.dp.toPx(), h * (0.80f - t * 0.58f) - 4.dp.toPx()),
            size = Size(10.dp.toPx(), 8.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx())
        )
        drawRoundRect(
            color = meatColors[(i + 1) % 3],
            topLeft = Offset(w * (0.42f + t * 0.38f) - 5.dp.toPx(), h * (0.82f - t * 0.52f) - 4.dp.toPx()),
            size = Size(10.dp.toPx(), 8.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx())
        )
    }
}

private fun DrawScope.drawHam() {
    val w = size.width
    val h = size.height
    // Bone handle
    drawLine(Color(0xFFFFF8E1), Offset(w * 0.62f, h * 0.42f), Offset(w * 0.84f, h * 0.26f), 6.dp.toPx(), StrokeCap.Round)
    drawCircle(Color(0xFFFFF8E1), radius = 3.5.dp.toPx(), center = Offset(w * 0.84f, h * 0.23f))
    drawCircle(Color(0xFFFFF8E1), radius = 3.5.dp.toPx(), center = Offset(w * 0.86f, h * 0.29f))
    // Glazed meat leg
    drawOval(
        brush = Brush.radialGradient(listOf(Color(0xFFFF8A65), Color(0xFFC62828), Color(0xFF7B1111))),
        topLeft = Offset(w * 0.14f, h * 0.30f),
        size = Size(w * 0.56f, h * 0.46f)
    )
    drawCircle(Color(0xFFFFCDD2), radius = w * 0.10f, center = Offset(w * 0.30f, h * 0.54f))
    drawCircle(Color(0xFFD84315), radius = w * 0.04f, center = Offset(w * 0.30f, h * 0.54f))
}

private fun DrawScope.drawSteak() {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(w * 0.18f, h * 0.48f)
        quadraticTo(w * 0.20f, h * 0.22f, w * 0.56f, h * 0.28f)
        quadraticTo(w * 0.88f, h * 0.32f, w * 0.82f, h * 0.60f)
        quadraticTo(w * 0.72f, h * 0.82f, w * 0.36f, h * 0.76f)
        quadraticTo(w * 0.14f, h * 0.72f, w * 0.18f, h * 0.48f)
        close()
    }
    drawPath(path, Color(0xFF5D1B12))
    drawPath(path, brush = Brush.radialGradient(listOf(Color(0xFFE53935), Color(0xFF8E1414))), style = Stroke(width = 3.dp.toPx()))
    // White marbling
    drawLine(Color(0xFFFFEBEE).copy(alpha = 0.8f), Offset(w * 0.32f, h * 0.44f), Offset(w * 0.64f, h * 0.40f), 2.dp.toPx(), StrokeCap.Round)
    drawLine(Color(0xFFFFEBEE).copy(alpha = 0.7f), Offset(w * 0.36f, h * 0.60f), Offset(w * 0.68f, h * 0.54f), 2.dp.toPx(), StrokeCap.Round)
}

private fun DrawScope.drawPizza() {
    val w = size.width
    val h = size.height
    val slice = Path().apply {
        moveTo(w * 0.20f, h * 0.24f)
        lineTo(w * 0.82f, h * 0.42f)
        lineTo(w * 0.36f, h * 0.84f)
        close()
    }
    drawPath(slice, Color(0xFFFFCA28))
    drawLine(Color(0xFFD9822B), Offset(w * 0.20f, h * 0.24f), Offset(w * 0.82f, h * 0.42f), 5.dp.toPx(), StrokeCap.Round)
    drawCircle(Color(0xFFD32F2F), radius = w * 0.08f, center = Offset(w * 0.44f, h * 0.46f))
    drawCircle(Color(0xFFD32F2F), radius = w * 0.07f, center = Offset(w * 0.60f, h * 0.48f))
    drawCircle(Color(0xFFD32F2F), radius = w * 0.065f, center = Offset(w * 0.42f, h * 0.66f))
}

private fun DrawScope.drawSalad() {
    val w = size.width
    val h = size.height
    drawCircle(Color(0xFF43A047), radius = w * 0.26f, center = Offset(w * 0.40f, h * 0.44f))
    drawCircle(Color(0xFF7CB342), radius = w * 0.24f, center = Offset(w * 0.60f, h * 0.42f))
    drawCircle(Color(0xFFE53935), radius = w * 0.09f, center = Offset(w * 0.44f, h * 0.38f))
    drawCircle(Color(0xFFFFD54F), radius = w * 0.08f, center = Offset(w * 0.60f, h * 0.40f))
    // White bowl
    drawArc(
        color = Color(0xFFF5F5F5),
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(w * 0.18f, h * 0.38f),
        size = Size(w * 0.64f, h * 0.46f)
    )
}

private fun DrawScope.drawChefPortrait() {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    // Shoulders / jacket
    drawArc(
        brush = Brush.verticalGradient(listOf(Color(0xFFF06292), Color(0xFF880E4F))),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(w * 0.16f, h * 0.62f),
        size = Size(w * 0.68f, h * 0.56f)
    )
    // Face
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFFFDCB8), Color(0xFFE5A478))),
        radius = w * 0.22f,
        center = Offset(cx, h * 0.48f)
    )
    // Mustache
    drawOval(Color(0xFFD7CCC8), topLeft = Offset(cx - w * 0.14f, h * 0.51f), size = Size(w * 0.14f, h * 0.07f))
    drawOval(Color(0xFFD7CCC8), topLeft = Offset(cx, h * 0.51f), size = Size(w * 0.14f, h * 0.07f))
    // Eyes
    drawCircle(Color(0xFF2D1E18), radius = 2.dp.toPx(), center = Offset(cx - w * 0.08f, h * 0.44f))
    drawCircle(Color(0xFF2D1E18), radius = 2.dp.toPx(), center = Offset(cx + w * 0.08f, h * 0.44f))
    // Chef toque hat
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(cx - w * 0.19f, h * 0.22f),
        size = Size(w * 0.38f, h * 0.16f),
        cornerRadius = CornerRadius(4.dp.toPx())
    )
    drawCircle(Color.White, radius = w * 0.13f, center = Offset(cx - w * 0.12f, h * 0.18f))
    drawCircle(Color.White, radius = w * 0.15f, center = Offset(cx, h * 0.14f))
    drawCircle(Color.White, radius = w * 0.13f, center = Offset(cx + w * 0.12f, h * 0.18f))
    // Golden Spoon & Fork on sides
    drawLine(Color(0xFFFFCA28), Offset(w * 0.12f, h * 0.42f), Offset(w * 0.16f, h * 0.72f), 3.dp.toPx(), StrokeCap.Round)
    drawOval(Color(0xFFFFD54F), topLeft = Offset(w * 0.07f, h * 0.28f), size = Size(w * 0.10f, h * 0.16f))
    drawLine(Color(0xFFFFCA28), Offset(w * 0.88f, h * 0.42f), Offset(w * 0.84f, h * 0.72f), 3.dp.toPx(), StrokeCap.Round)
    drawRect(Color(0xFFFFD54F), topLeft = Offset(w * 0.84f, h * 0.28f), size = Size(w * 0.08f, h * 0.14f))
}

private fun DrawScope.drawOrange() {
    val c = Offset(size.width / 2f, size.height * 0.56f)
    val r = size.minDimension * 0.34f
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFFFFD166), Color(0xFFFF8C00), Color(0xFFD65600)),
            center = Offset(c.x - r * 0.3f, c.y - r * 0.3f),
            radius = r * 1.3f
        ),
        radius = r,
        center = c
    )
    drawCircle(Color.White.copy(alpha = 0.4f), radius = r * 0.18f, center = Offset(c.x - r * 0.32f, c.y - r * 0.32f))
    drawOval(Color(0xFF4CAF50), topLeft = Offset(c.x, c.y - r * 1.15f), size = Size(r * 0.6f, r * 0.32f))
}

private fun DrawScope.drawLemon() {
    val w = size.width
    val h = size.height
    drawOval(
        brush = Brush.radialGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFD600), Color(0xFFE0A800))),
        topLeft = Offset(w * 0.22f, h * 0.24f),
        size = Size(w * 0.56f, h * 0.58f)
    )
    drawOval(Color(0xFF43A047), topLeft = Offset(w * 0.48f, h * 0.12f), size = Size(w * 0.24f, h * 0.16f))
}

private fun DrawScope.drawGrapes() {
    val w = size.width
    val h = size.height
    drawLine(Color(0xFF5D4037), Offset(w * 0.50f, h * 0.14f), Offset(w * 0.50f, h * 0.28f), 2.5.dp.toPx(), StrokeCap.Round)
    drawOval(Color(0xFF4CAF50), topLeft = Offset(w * 0.50f, h * 0.14f), size = Size(w * 0.22f, h * 0.13f))
    val pts = listOf(
        0.38f to 0.36f, 0.50f to 0.35f, 0.62f to 0.36f,
        0.42f to 0.50f, 0.56f to 0.50f, 0.49f to 0.64f, 0.49f to 0.76f
    )
    pts.forEach { (px, py) ->
        val r = w * 0.105f
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFCE6BFF), Color(0xFF7B1FA2), Color(0xFF4A0072))),
            radius = r,
            center = Offset(w * px, h * py)
        )
    }
}

private fun DrawScope.drawCherry() {
    val w = size.width
    val h = size.height
    drawLine(Color(0xFF66BB6A), Offset(w * 0.52f, h * 0.18f), Offset(w * 0.34f, h * 0.58f), 2.2.dp.toPx(), StrokeCap.Round)
    drawLine(Color(0xFF66BB6A), Offset(w * 0.52f, h * 0.18f), Offset(w * 0.68f, h * 0.62f), 2.2.dp.toPx(), StrokeCap.Round)
    drawOval(Color(0xFF43A047), topLeft = Offset(w * 0.50f, h * 0.14f), size = Size(w * 0.20f, h * 0.12f))
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFFF708D), Color(0xFFD50032))),
        radius = w * 0.15f,
        center = Offset(w * 0.34f, h * 0.66f)
    )
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFFF708D), Color(0xFFC50028))),
        radius = w * 0.15f,
        center = Offset(w * 0.66f, h * 0.68f)
    )
}

private fun DrawScope.drawApple() {
    val c = Offset(size.width / 2f, size.height * 0.57f)
    val r = size.minDimension * 0.33f
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFFB9F6CA), Color(0xFF2EBD38), Color(0xFF1B5E20)),
            center = Offset(c.x - r * 0.3f, c.y - r * 0.3f),
            radius = r * 1.3f
        ),
        radius = r,
        center = c
    )
    drawLine(Color(0xFF6D4C41), Offset(c.x, c.y - r * 0.85f), Offset(c.x + r * 0.1f, c.y - r * 1.25f), 2.5.dp.toPx())
    drawOval(Color(0xFF66BB6A), topLeft = Offset(c.x + r * 0.06f, c.y - r * 1.2f), size = Size(r * 0.62f, r * 0.30f))
}

private fun DrawScope.drawWatermelon() {
    val w = size.width
    val h = size.height
    drawArc(
        color = Color(0xFF2E7D32),
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = true,
        topLeft = Offset(w * 0.12f, h * 0.08f),
        size = Size(w * 0.76f, h * 0.78f)
    )
    drawArc(
        color = Color(0xFFE53935),
        startAngle = 20f,
        sweepAngle = 140f,
        useCenter = true,
        topLeft = Offset(w * 0.18f, h * 0.14f),
        size = Size(w * 0.64f, h * 0.66f)
    )
    for (pt in listOf(0.42f to 0.56f, 0.50f to 0.64f, 0.58f to 0.56f)) {
        drawCircle(Color(0xFF212121), radius = 1.6.dp.toPx(), center = Offset(w * pt.first, h * pt.second))
    }
}

private fun DrawScope.drawMango() {
    val w = size.width
    val h = size.height
    drawOval(
        brush = Brush.linearGradient(listOf(Color(0xFFFF5252), Color(0xFFFFB300), Color(0xFF7CB342))),
        topLeft = Offset(w * 0.24f, h * 0.22f),
        size = Size(w * 0.52f, h * 0.62f)
    )
    drawOval(Color(0xFF4CAF50), topLeft = Offset(w * 0.48f, h * 0.12f), size = Size(w * 0.22f, h * 0.14f))
}

private fun DrawScope.drawStrawberry() {
    val w = size.width
    val h = size.height
    val berry = Path().apply {
        moveTo(w * 0.50f, h * 0.86f)
        quadraticTo(w * 0.16f, h * 0.56f, w * 0.26f, h * 0.30f)
        quadraticTo(w * 0.50f, h * 0.22f, w * 0.74f, h * 0.30f)
        quadraticTo(w * 0.84f, h * 0.56f, w * 0.50f, h * 0.86f)
        close()
    }
    drawPath(berry, brush = Brush.radialGradient(listOf(Color(0xFFFF6E8D), Color(0xFFE5193C), Color(0xFF9C0A24))))
    // Seeds
    for (pt in listOf(0.40f to 0.44f, 0.58f to 0.44f, 0.48f to 0.56f, 0.38f to 0.62f, 0.60f to 0.62f, 0.50f to 0.72f)) {
        drawCircle(Color(0xFFFFEB80), radius = 1.4.dp.toPx(), center = Offset(w * pt.first, h * pt.second))
    }
    // Leaf cap
    drawOval(Color(0xFF43A047), topLeft = Offset(w * 0.32f, h * 0.18f), size = Size(w * 0.36f, h * 0.14f))
}

private fun DrawScope.drawTreasureChest(
    bodyLight: Color,
    bodyDark: Color,
    gold: Color,
    crest: Int
) {
    val w = size.width
    val h = size.height
    // Lid
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(bodyLight, bodyDark)),
        topLeft = Offset(w * 0.14f, h * 0.24f),
        size = Size(w * 0.72f, h * 0.30f),
        cornerRadius = CornerRadius(10.dp.toPx())
    )
    // Lower Box
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(bodyLight.copy(alpha = 0.9f), bodyDark)),
        topLeft = Offset(w * 0.16f, h * 0.46f),
        size = Size(w * 0.68f, h * 0.38f),
        cornerRadius = CornerRadius(6.dp.toPx())
    )
    // Gold Trim Bands
    drawRoundRect(
        color = gold,
        topLeft = Offset(w * 0.14f, h * 0.24f),
        size = Size(w * 0.72f, h * 0.60f),
        cornerRadius = CornerRadius(8.dp.toPx()),
        style = Stroke(width = 2.6.dp.toPx())
    )
    drawRect(color = gold, topLeft = Offset(w * 0.15f, h * 0.44f), size = Size(w * 0.70f, h * 0.06f))
    // Center Lock Gem
    drawCircle(color = gold, radius = w * 0.10f, center = Offset(w * 0.50f, h * 0.50f))
    drawCircle(color = Color(0xFFFF4081), radius = w * 0.05f, center = Offset(w * 0.50f, h * 0.50f))

    when (crest) {
        1 -> { // Dragon Wings/Crest
            drawStarShape(Offset(w * 0.50f, h * 0.22f), w * 0.12f, gold)
        }
        2 -> { // Flame Horns
            drawLine(gold, Offset(w * 0.20f, h * 0.26f), Offset(w * 0.08f, h * 0.12f), 3.dp.toPx(), StrokeCap.Round)
            drawLine(gold, Offset(w * 0.80f, h * 0.26f), Offset(w * 0.92f, h * 0.12f), 3.dp.toPx(), StrokeCap.Round)
        }
        4 -> { // Royal Crown
            drawStarShape(Offset(w * 0.50f, h * 0.16f), w * 0.14f, gold)
        }
    }
}

private fun DrawScope.drawWarriorGuardian() {
    val w = size.width
    val h = size.height
    // Armor shoulders
    drawArc(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFD54F), Color(0xFF8D5500))),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(w * 0.10f, h * 0.56f),
        size = Size(w * 0.80f, h * 0.56f)
    )
    // Beard & Face
    drawCircle(Color(0xFF2B2118), radius = w * 0.24f, center = Offset(w * 0.50f, h * 0.58f))
    drawCircle(Color(0xFFE0AC7E), radius = w * 0.18f, center = Offset(w * 0.50f, h * 0.44f))
    // Helmet & Crown
    val helmet = Path().apply {
        moveTo(w * 0.28f, h * 0.36f)
        lineTo(w * 0.50f, h * 0.12f)
        lineTo(w * 0.72f, h * 0.36f)
        close()
    }
    drawPath(helmet, brush = Brush.verticalGradient(listOf(Color(0xFFFFE57F), Color(0xFFB26A00))))
    drawCircle(Color(0xFF1DE9B6), radius = w * 0.05f, center = Offset(w * 0.50f, h * 0.28f))
}

@Composable
fun PokerChipGraphic(
    label: String,
    accentColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scaleModifier = if (selected) modifier.size(54.dp) else modifier.size(48.dp)
    Box(
        modifier = scaleModifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            val c = Offset(size.width / 2f, size.height / 2f)
            if (selected) {
                drawCircle(Color(0xFFFFE55C).copy(alpha = 0.42f), radius = r, center = c)
            }
            val chipR = r * (if (selected) 0.88f else 0.94f)
            drawCircle(
                brush = Brush.radialGradient(listOf(accentColor, accentColor.copy(alpha = 0.75f))),
                radius = chipR,
                center = c
            )
            // White dashed outer segments
            for (i in 0 until 8) {
                drawArc(
                    color = Color.White,
                    startAngle = i * 45f - 8f,
                    sweepAngle = 16f,
                    useCenter = false,
                    topLeft = Offset(c.x - chipR * 0.88f, c.y - chipR * 0.88f),
                    size = Size(chipR * 1.76f, chipR * 1.76f),
                    style = Stroke(width = 3.dp.toPx())
                )
            }
            drawCircle(
                color = Color.White.copy(alpha = 0.45f),
                radius = chipR * 0.68f,
                center = c,
                style = Stroke(width = 1.2.dp.toPx())
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (label.length >= 4) 9.sp else 10.sp
            ),
            color = Color.White
        )
    }
}

@Composable
fun OrnateKeyChip(
    label: String,
    keyColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) Color(0xFFFFC107).copy(alpha = 0.25f) else Color.Transparent,
        border = if (selected) BorderStroke(1.5.dp, Color(0xFFFFE066)) else null,
        modifier = modifier.height(54.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 3.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Canvas(modifier = Modifier.size(28.dp)) {
                val w = size.width
                val h = size.height
                // Diagonal key shaft
                drawLine(keyColor, Offset(w * 0.22f, h * 0.78f), Offset(w * 0.70f, h * 0.30f), 3.2.dp.toPx(), StrokeCap.Round)
                drawLine(keyColor, Offset(w * 0.26f, h * 0.74f), Offset(w * 0.36f, h * 0.84f), 2.5.dp.toPx(), StrokeCap.Round)
                drawLine(keyColor, Offset(w * 0.36f, h * 0.64f), Offset(w * 0.45f, h * 0.73f), 2.5.dp.toPx(), StrokeCap.Round)
                drawCircle(keyColor, radius = w * 0.22f, center = Offset(w * 0.72f, h * 0.28f))
                drawCircle(Color(0xFFFF4D6D), radius = w * 0.09f, center = Offset(w * 0.72f, h * 0.28f))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp
                ),
                color = if (selected) Color(0xFFFFF59D) else Color.White,
                maxLines = 1
            )
        }
    }
}

@Composable
fun Arcade3DPushButton(
    capColor: Color,
    rimColor: Color,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .width(56.dp)
                .height(34.dp),
            contentAlignment = Alignment.Center
        ) {
            // Base shadow rim
            Surface(
                shape = RoundedCornerShape(50),
                color = rimColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .align(Alignment.BottomCenter)
            ) {}
            // Raised colorful arcade cap
            Surface(
                shape = RoundedCornerShape(50),
                color = capColor,
                border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.55f)),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .height(23.dp)
                    .align(Alignment.TopCenter)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 9.sp
                        ),
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun DigitalLedCountdown(
    secondsRemaining: Int,
    modifier: Modifier = Modifier
) {
    val text = String.format(Locale.US, "%02d", secondsRemaining.coerceAtLeast(0))
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        text.forEach { ch ->
            SevenSegmentDigit(
                digit = ch.digitToIntOrNull() ?: 0,
                modifier = Modifier
                    .width(28.dp)
                    .height(48.dp)
            )
        }
    }
}

@Composable
private fun SevenSegmentDigit(digit: Int, modifier: Modifier = Modifier) {
    // Segments: a=0(top), b=1(topR), c=2(botR), d=3(bot), e=4(botL), f=5(topL), g=6(mid)
    val segments = when (digit) {
        0 -> setOf(0, 1, 2, 3, 4, 5)
        1 -> setOf(1, 2)
        2 -> setOf(0, 1, 6, 4, 3)
        3 -> setOf(0, 1, 6, 2, 3)
        4 -> setOf(5, 6, 1, 2)
        5 -> setOf(0, 5, 6, 2, 3)
        6 -> setOf(0, 5, 6, 4, 2, 3)
        7 -> setOf(0, 1, 2)
        8 -> setOf(0, 1, 2, 3, 4, 5, 6)
        9 -> setOf(0, 5, 1, 6, 2, 3)
        else -> setOf(6)
    }
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val t = 4.5.dp.toPx()
        val lit = Color(0xFFFFF176)
        val dim = Color(0xFF4F1313)

        fun segColor(idx: Int) = if (idx in segments) lit else dim

        // a (top)
        drawLine(segColor(0), Offset(t, t / 2), Offset(w - t, t / 2), t, StrokeCap.Round)
        // b (top-right)
        drawLine(segColor(1), Offset(w - t / 2, t), Offset(w - t / 2, h / 2 - t / 2), t, StrokeCap.Round)
        // c (bot-right)
        drawLine(segColor(2), Offset(w - t / 2, h / 2 + t / 2), Offset(w - t / 2, h - t), t, StrokeCap.Round)
        // d (bot)
        drawLine(segColor(3), Offset(t, h - t / 2), Offset(w - t, h - t / 2), t, StrokeCap.Round)
        // e (bot-left)
        drawLine(segColor(4), Offset(t / 2, h / 2 + t / 2), Offset(t / 2, h - t), t, StrokeCap.Round)
        // f (top-left)
        drawLine(segColor(5), Offset(t / 2, t), Offset(t / 2, h / 2 - t / 2), t, StrokeCap.Round)
        // g (mid)
        drawLine(segColor(6), Offset(t, h / 2), Offset(w - t, h / 2), t, StrokeCap.Round)
    }
}
