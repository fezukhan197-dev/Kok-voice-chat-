package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardDoubleArrowRight
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.GreedyBetHistoryEntity
import com.example.data.repository.GreedyRoundOutcome
import com.example.data.repository.KokRepository
import com.example.ui.theme.KokNeonCyan
import com.example.ui.theme.KokSuccessEmerald
import com.example.ui.theme.KokWarningAmber
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun GreedyProWheelBoard(
    activeGame: GreedyGameDefinition,
    roundDisplay: Int,
    jackpotValue: Long,
    currentUserCoins: Long,
    todayWinnings: Long,
    betHistory: List<GreedyBetHistoryEntity>,
    selectedStakeCoins: Long,
    onSelectStakeCoins: (Long) -> Unit,
    currentBets: SnapshotStateMap<String, Long>,
    phase: GreedyPhase,
    secondsRemaining: Int,
    highlightedOptionIndex: Int,
    winningOptionIndex: Int,
    lastOutcome: GreedyRoundOutcome?,
    betFeedback: String?,
    isGameMusicEnabled: Boolean,
    onToggleGameMusic: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSwitcher: () -> Unit,
    onStakeOption: (GreedyOption) -> Unit,
    onStakeCombo: (List<GreedyOption>, String) -> Unit,
    onAdvanceNextRound: () -> Unit
) {
    var showFullStakeBar by remember { mutableStateOf(false) }
    val totalStaked = safeSumBets(currentBets)
    val remainingCoins = (currentUserCoins - totalStaked).coerceAtLeast(0L)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF190A40), Color(0xFF331475), Color(0xFF210B4F))
                )
            )
            .border(1.5.dp, Color(0xFF8C56FF).copy(alpha = 0.65f), RoundedCornerShape(26.dp))
    ) {
        // Cosmic Starfield & Glow Backdrop
        Canvas(modifier = Modifier.matchParentSize()) {
            for (i in 0 until 26) {
                val sx = ((i * 53 + 17) % 100) / 100f * size.width
                val sy = ((i * 37 + 11) % 65) / 100f * size.height
                drawCircle(
                    color = Color.White.copy(alpha = if (i % 3 == 0) 0.55f else 0.25f),
                    radius = if (i % 4 == 0) 2.2.dp.toPx() else 1.2.dp.toPx(),
                    center = Offset(sx, sy)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Utility Icons + JACKPOT Banner + Gold Switcher Button
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.align(Alignment.TopStart),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = onToggleGameMusic,
                        modifier = Modifier.size(40.dp).testTag("game_music_toggle")
                    ) {
                        Icon(
                            imageVector = if (isGameMusicEnabled) Icons.Filled.MusicNote else Icons.Filled.MusicOff,
                            contentDescription = "Music",
                            tint = if (isGameMusicEnabled) Color(0xFFFFD54F) else Color(0xFFB39DDB),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onOpenHistory,
                        modifier = Modifier.size(40.dp).testTag("greedy_history_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = "History",
                            tint = Color(0xFFE1BEE7),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                JackpotBanner(
                    amount = jackpotValue,
                    style = JackpotStyle.COSMIC_PURPLE,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Surface(
                    onClick = onOpenSwitcher,
                    shape = CircleShape,
                    color = Color(0xFF45198A),
                    border = BorderStroke(1.5.dp, Color(0xFFFFD54F)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(42.dp)
                        .testTag("greedy_open_switcher")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.GridView,
                            contentDescription = "Switch Game",
                            tint = Color(0xFFFFD54F),
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }

            // Circular Cosmic Wheel (8 Orbs + Center Chef Hub + Pizza/Salad Side Orbs)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("greedy_8_options_grid"),
                contentAlignment = Alignment.Center
            ) {
                val wheelSize = minOf(maxWidth, 326.dp)
                val orbSize = if (wheelSize >= 310.dp) 70.dp else 62.dp
                val centerSize = if (wheelSize >= 310.dp) 114.dp else 102.dp
                val density = LocalDensity.current
                val wheelPx = with(density) { wheelSize.toPx() }
                val orbPx = with(density) { orbSize.toPx() }
                val ringRadiusPx = (wheelPx - orbPx) / 2f - with(density) { 4.dp.toPx() }

                Box(
                    modifier = Modifier.size(wheelSize),
                    contentAlignment = Alignment.Center
                ) {
                    // Glowing Lavender Ring & Spokes
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color(0xFF6A2FE8).copy(alpha = 0.25f), Color.Transparent)
                            ),
                            radius = size.minDimension / 2f,
                            center = c
                        )
                        drawCircle(
                            color = Color(0xFFA778FF).copy(alpha = 0.65f),
                            radius = ringRadiusPx,
                            center = c,
                            style = Stroke(width = 6.dp.toPx())
                        )
                        for (i in 0 until 8) {
                            val rad = ((-90.0 + i * 45.0) * PI / 180.0)
                            val ex = c.x + (ringRadiusPx * cos(rad)).toFloat()
                            val ey = c.y + (ringRadiusPx * sin(rad)).toFloat()
                            val lit = highlightedOptionIndex == i ||
                                (phase == GreedyPhase.RESULT_REVEALED && winningOptionIndex == i)
                            drawLine(
                                color = if (lit) Color(0xFFFFEA00) else Color(0xFF9F7BFF).copy(alpha = 0.72f),
                                start = c,
                                end = Offset(ex, ey),
                                strokeWidth = if (lit) 5.dp.toPx() else 4.dp.toPx()
                            )
                        }
                    }

                    // 8 Food Glass Orbs
                    activeGame.options.forEachIndexed { idx, option ->
                        val angleRad = ((-90.0 + idx * 45.0) * PI / 180.0)
                        val ox = (ringRadiusPx * cos(angleRad)).roundToInt()
                        val oy = (ringRadiusPx * sin(angleRad)).roundToInt()
                        val betAmt = currentBets[option.label] ?: 0L
                        val isLit = highlightedOptionIndex == idx
                        val isWinner = phase == GreedyPhase.RESULT_REVEALED && winningOptionIndex == idx
                        val scale by animateFloatAsState(
                            targetValue = if (isLit || isWinner) 1.12f else 1f,
                            animationSpec = tween(140),
                            label = "gp_orb_$idx"
                        )

                        Box(
                            modifier = Modifier
                                .offset { IntOffset(ox, oy) }
                                .scale(scale),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF201654),
                                border = BorderStroke(
                                    width = if (isWinner || isLit || betAmt > 0L) 2.5.dp else 1.5.dp,
                                    color = when {
                                        isWinner -> Color(0xFF00E676)
                                        isLit -> Color(0xFFFFEA00)
                                        betAmt > 0L -> Color(0xFF00E5FF)
                                        else -> Color(0xFFB39DFF)
                                    }
                                ),
                                shadowElevation = if (isLit || isWinner) 8.dp else 2.dp,
                                modifier = Modifier
                                    .size(orbSize)
                                    .clip(CircleShape)
                                    .clickable(enabled = phase == GreedyPhase.BETTING) {
                                        onStakeOption(option)
                                    }
                                    .testTag("greedy_option_${idx + 1}")
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    // Light Blue Lower Hemisphere
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(orbSize * 0.34f)
                                            .align(Alignment.BottomCenter)
                                            .background(
                                                if (isWinner) Color(0xFF00C853)
                                                else Color(0xFF3FA2F6).copy(alpha = 0.85f)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "x${option.multiplier}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 11.sp
                                            ),
                                            color = Color(0xFF0A1438)
                                        )
                                    }
                                    // Food Canvas Illustration
                                    GreedyItemArtwork(
                                        itemId = option.id,
                                        modifier = Modifier
                                            .size(orbSize * 0.56f)
                                            .align(Alignment.TopCenter)
                                            .padding(top = 5.dp)
                                    )
                                }
                            }

                            if (betAmt > 0L) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFFFFD54F),
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .offset(y = (-6).dp)
                                ) {
                                    Text(
                                        text = KokRepository.formatMillions(betAmt),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 9.sp
                                        ),
                                        color = Color(0xFF1E0A48),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Center Chef Hub + Greedy Pro Ribbon + Result Time
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF28125E),
                        border = BorderStroke(3.dp, Color(0xFFE0C3FF)),
                        shadowElevation = 8.dp,
                        modifier = Modifier.size(centerSize)
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                GreedyItemArtwork(
                                    itemId = "chef",
                                    modifier = Modifier
                                        .size(centerSize * 0.48f)
                                        .padding(top = 3.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFF4A148C))
                                        .padding(vertical = 1.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Greedy Pro",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 11.sp
                                        ),
                                        color = Color(0xFFFFD54F)
                                    )
                                }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFEDE7F6))
                                        .padding(bottom = 5.dp, top = 1.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = when (phase) {
                                            GreedyPhase.BETTING -> "Result Time"
                                            GreedyPhase.SPINNING -> "Spinning"
                                            GreedyPhase.RESULT_REVEALED -> "Winner!"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = Color(0xFF4A148C)
                                    )
                                    Text(
                                        text = when (phase) {
                                            GreedyPhase.BETTING -> "${secondsRemaining}s"
                                            GreedyPhase.SPINNING -> "..."
                                            GreedyPhase.RESULT_REVEALED -> "x${activeGame.options.getOrNull(winningOptionIndex)?.multiplier ?: 0}"
                                        },
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp
                                        ),
                                        color = Color(0xFF1A0942),
                                        modifier = Modifier.testTag("greedy_timer_text")
                                    )
                                }
                            }
                        }
                    }

                    // Bottom-Left Bonus Orb: Pizza (All 4 Meats)
                    SideFoodComboOrb(
                        itemId = "pizza",
                        label = "Pizza",
                        enabled = phase == GreedyPhase.BETTING,
                        onClick = {
                            val meats = activeGame.options.filter { it.multiplier >= 10 }
                            onStakeCombo(meats, "Pizza (All 4 Meats)")
                        },
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 2.dp, bottom = 2.dp)
                    )

                    // Bottom-Right Bonus Orb: Salad (All 4 Veggies)
                    SideFoodComboOrb(
                        itemId = "salad",
                        label = "Salad",
                        enabled = phase == GreedyPhase.BETTING,
                        onClick = {
                            val veggies = activeGame.options.filter { it.multiplier == 5 }
                            onStakeCombo(veggies, "Salad (All 4 Veggies)")
                        },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 2.dp, bottom = 2.dp)
                    )
                }
            }

            // Prompt Pill: "Choose the amount -> Choose food"
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFF1C0C45),
                border = BorderStroke(1.dp, Color(0xFF8B62E8)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Choose the amount -> Choose food",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color(0xFFE9DDFF)
                    )
                    Text(
                        text = if (showFullStakeBar) "Hide Bar" else "All Coins ▾",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFFFFD54F),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { showFullStakeBar = !showFullStakeBar }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Poker Chips Row
            val chipRow = remember(currentUserCoins, remainingCoins) {
                buildChipChoices(currentUserCoins, remainingCoins)
            }
            val chipColors = listOf(
                Color(0xFFD81B60), Color(0xFFD32F2F), Color(0xFF00897B),
                Color(0xFF1E88E5), Color(0xFF43A047), Color(0xFF6A1B9A),
                Color(0xFFF57C00), Color(0xFF00ACC1), Color(0xFFE65100)
            )
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF16083B),
                border = BorderStroke(1.dp, Color(0xFF5D3AA8)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    chipRow.forEachIndexed { idx, (amt, lbl) ->
                        PokerChipGraphic(
                            label = lbl,
                            accentColor = chipColors[idx % chipColors.size],
                            selected = selectedStakeCoins == amt,
                            onClick = { onSelectStakeCoins(amt) }
                        )
                    }
                }
            }

            AnimatedVisibility(visible = showFullStakeBar) {
                LongCoinStakeBar(
                    selectedStakeCoins = selectedStakeCoins,
                    currentUserCoins = currentUserCoins,
                    totalStaked = totalStaked,
                    availableCoinsForNewBet = remainingCoins,
                    canModifyBets = phase == GreedyPhase.BETTING,
                    onSelectStakeCoins = onSelectStakeCoins,
                    onClearBets = { currentBets.clear() }
                )
            }

            RoundFeedbackAndOutcomeRow(
                activeGame = activeGame,
                phase = phase,
                winningOptionIndex = winningOptionIndex,
                lastOutcome = lastOutcome,
                betFeedback = betFeedback,
                onAdvanceNextRound = onAdvanceNextRound
            )

            // Remaining Coins & I Won Today Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = { showFullStakeBar = !showFullStakeBar },
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF28125C),
                    border = BorderStroke(1.dp, Color(0xFF7B4DFF)),
                    modifier = Modifier.weight(1.25f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Remaining coins", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = Color(0xFFD1C4E9))
                            Text(
                                text = KokRepository.formatMillions(remainingCoins),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White
                            )
                        }
                        Surface(shape = CircleShape, color = Color(0xFFFFD54F), modifier = Modifier.size(26.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Add, contentDescription = "More Coins", tint = Color(0xFF3E1800), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF28125C),
                    border = BorderStroke(1.dp, Color(0xFF7B4DFF)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("I won today", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = Color(0xFFD1C4E9))
                        Text(
                            text = KokRepository.formatMillions(todayWinnings),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color(0xFFFFEA70)
                        )
                    }
                }
            }

            // Bottom Result Strip
            GreedyResultsStrip(
                label = "Result",
                containerColor = Color(0xFF441888),
                tileBgColor = Color(0xFFD1C4E9),
                activeGame = activeGame,
                betHistory = betHistory,
                defaultSeedIds = listOf("tomato", "skewers", "cabbage", "corn", "carrot", "carrot")
            )
        }
    }
}

@Composable
private fun SideFoodComboOrb(
    itemId: String,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = CircleShape,
            color = Color(0xFF2D1666),
            border = BorderStroke(1.5.dp, Color(0xFFD1B3FF)),
            modifier = Modifier.size(46.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                GreedyItemArtwork(itemId = itemId, modifier = Modifier.size(34.dp))
            }
        }
        Surface(
            shape = RoundedCornerShape(50),
            color = Color(0xFFEDE7F6),
            modifier = Modifier.offset(y = (-6).dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.sp),
                color = Color(0xFF3E1878),
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
            )
        }
    }
}

@Composable
fun LuckyFruitArcadeBoard(
    activeGame: GreedyGameDefinition,
    roundDisplay: Int,
    jackpotValue: Long,
    currentUserCoins: Long,
    todayWinnings: Long,
    betHistory: List<GreedyBetHistoryEntity>,
    selectedStakeCoins: Long,
    onSelectStakeCoins: (Long) -> Unit,
    currentBets: SnapshotStateMap<String, Long>,
    phase: GreedyPhase,
    secondsRemaining: Int,
    highlightedOptionIndex: Int,
    winningOptionIndex: Int,
    lastOutcome: GreedyRoundOutcome?,
    betFeedback: String?,
    isGameMusicEnabled: Boolean,
    onToggleGameMusic: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSwitcher: () -> Unit,
    onStakeOption: (GreedyOption) -> Unit,
    onDoubleBets: () -> Unit,
    onStakeFiveXCombo: () -> Unit,
    onMaxBetFavorite: () -> Unit,
    onAdvanceNextRound: () -> Unit
) {
    var showFullStakeBar by remember { mutableStateOf(false) }
    val totalStaked = safeSumBets(currentBets)
    val remainingCoins = (currentUserCoins - totalStaked).coerceAtLeast(0L)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF6B4822), Color(0xFF3B2410), Color(0xFF231408))
                )
            )
            .border(1.5.dp, Color(0xFFE0B45A).copy(alpha = 0.7f), RoundedCornerShape(26.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header: Music/History | ✨ Lucky fruit ✨ + Round | Switcher
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.align(Alignment.TopStart),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = onToggleGameMusic,
                        modifier = Modifier.size(40.dp).testTag("game_music_toggle")
                    ) {
                        Icon(
                            imageVector = if (isGameMusicEnabled) Icons.Filled.MusicNote else Icons.Filled.MusicOff,
                            contentDescription = "Music",
                            tint = if (isGameMusicEnabled) Color(0xFFFFE066) else Color(0xFFBFA888),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onOpenHistory,
                        modifier = Modifier.size(40.dp).testTag("greedy_history_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = "History",
                            tint = Color(0xFFFFE0B2),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.align(Alignment.TopCenter),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "✨ Lucky fruit ✨",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        ),
                        color = Color(0xFFFFF5DB)
                    )
                    Text(
                        text = "Round $roundDisplay of today",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFEAD1AE)
                    )
                }

                Surface(
                    onClick = onOpenSwitcher,
                    shape = CircleShape,
                    color = Color(0xFF4D3112),
                    border = BorderStroke(1.5.dp, Color(0xFFFFD54F)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(42.dp)
                        .testTag("greedy_open_switcher")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.GridView,
                            contentDescription = "Switch Game",
                            tint = Color(0xFFFFD54F),
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }

            // JACKPOT + time-limited badge
            Box(modifier = Modifier.fillMaxWidth()) {
                JackpotBanner(
                    amount = jackpotValue,
                    style = JackpotStyle.ESPRESSO_GOLD
                )
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFFFF0A8),
                    border = BorderStroke(1.dp, Color(0xFFE69A00)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "time-limited",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.sp),
                            color = Color(0xFF7A3800)
                        )
                        Icon(Icons.Filled.Timer, contentDescription = null, tint = Color(0xFFE67E00), modifier = Modifier.size(12.dp))
                    }
                }
            }

            // Dark Cabinet Container + Marquee + 3x3 Dot-Bulb Matrix
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF1D130A),
                border = BorderStroke(2.dp, Color(0xFF9C723C)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val latestWinText = betHistory.firstOrNull { it.payoutCoins > 0L }?.let {
                        "Won ${KokRepository.formatMillions(it.payoutCoins)} on ${it.winningOption}!"
                    } ?: "200000 gold coins! Congratulations to winners"
                    Text(
                        text = latestWinText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFFFFD740),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // 3x3 Golden Dotted Grid Frame
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFCFA76E))
                            .padding(8.dp)
                            .testTag("greedy_8_options_grid")
                    ) {
                        // Perimeter Arcade Bulbs
                        Canvas(modifier = Modifier.matchParentSize()) {
                            val dots = 12
                            for (i in 0..dots) {
                                val fx = size.width * (i / dots.toFloat())
                                drawCircle(Color(0xFFFFF8DC), radius = 2.2.dp.toPx(), center = Offset(fx, 1.dp.toPx()))
                                drawCircle(Color(0xFFFFF8DC), radius = 2.2.dp.toPx(), center = Offset(fx, size.height - 1.dp.toPx()))
                            }
                            for (j in 1 until 10) {
                                val fy = size.height * (j / 10f)
                                drawCircle(Color(0xFFFFF8DC), radius = 2.2.dp.toPx(), center = Offset(1.dp.toPx(), fy))
                                drawCircle(Color(0xFFFFF8DC), radius = 2.2.dp.toPx(), center = Offset(size.width - 1.dp.toPx(), fy))
                            }
                        }

                        // 3 Rows: [0,1,2], [3, CENTER_TIMER, 4], [5,6,7]
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(0, 1, 2).forEach { idx ->
                                    LuckyFruitCell(
                                        idx = idx,
                                        option = activeGame.options[idx],
                                        betCoins = currentBets[activeGame.options[idx].label] ?: 0L,
                                        isHighlighted = highlightedOptionIndex == idx,
                                        isWinner = phase == GreedyPhase.RESULT_REVEALED && winningOptionIndex == idx,
                                        enabled = phase == GreedyPhase.BETTING,
                                        onClick = { onStakeOption(activeGame.options[idx]) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                LuckyFruitCell(
                                    idx = 3,
                                    option = activeGame.options[3],
                                    betCoins = currentBets[activeGame.options[3].label] ?: 0L,
                                    isHighlighted = highlightedOptionIndex == 3,
                                    isWinner = phase == GreedyPhase.RESULT_REVEALED && winningOptionIndex == 3,
                                    enabled = phase == GreedyPhase.BETTING,
                                    onClick = { onStakeOption(activeGame.options[3]) },
                                    modifier = Modifier.weight(1f)
                                )
                                // Center Checkered Timer Box
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFF3A240E),
                                    border = BorderStroke(2.dp, Color(0xFFFFD54F)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(82.dp)
                                ) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            val cols = 5
                                            val rows = 5
                                            val cw = size.width / cols
                                            val ch = size.height / rows
                                            for (r in 0 until rows) {
                                                for (c in 0 until cols) {
                                                    if ((r + c) % 2 == 0) {
                                                        drawRect(
                                                            color = Color(0xFF523415),
                                                            topLeft = Offset(c * cw, r * ch),
                                                            size = androidx.compose.ui.geometry.Size(cw, ch)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        Text(
                                            text = when (phase) {
                                                GreedyPhase.BETTING -> "$secondsRemaining"
                                                GreedyPhase.SPINNING -> "••"
                                                GreedyPhase.RESULT_REVEALED -> "${activeGame.options.getOrNull(winningOptionIndex)?.multiplier ?: 0}x"
                                            },
                                            style = MaterialTheme.typography.headlineLarge.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 36.sp
                                            ),
                                            color = Color(0xFFFFEB7A),
                                            modifier = Modifier.testTag("greedy_timer_text")
                                        )
                                    }
                                }
                                LuckyFruitCell(
                                    idx = 4,
                                    option = activeGame.options[4],
                                    betCoins = currentBets[activeGame.options[4].label] ?: 0L,
                                    isHighlighted = highlightedOptionIndex == 4,
                                    isWinner = phase == GreedyPhase.RESULT_REVEALED && winningOptionIndex == 4,
                                    enabled = phase == GreedyPhase.BETTING,
                                    onClick = { onStakeOption(activeGame.options[4]) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(5, 6, 7).forEach { idx ->
                                    LuckyFruitCell(
                                        idx = idx,
                                        option = activeGame.options[idx],
                                        betCoins = currentBets[activeGame.options[idx].label] ?: 0L,
                                        isHighlighted = highlightedOptionIndex == idx,
                                        isWinner = phase == GreedyPhase.RESULT_REVEALED && winningOptionIndex == idx,
                                        enabled = phase == GreedyPhase.BETTING,
                                        onClick = { onStakeOption(activeGame.options[idx]) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "Select the quantity of golds",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFD7CCC8),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Gold Coin Pill Chips + >> toggle
                    GoldCoinStakePillRow(
                        currentUserCoins = currentUserCoins,
                        remainingCoins = remainingCoins,
                        selectedStakeCoins = selectedStakeCoins,
                        onSelectStakeCoins = onSelectStakeCoins,
                        onToggleFullBar = { showFullStakeBar = !showFullStakeBar }
                    )

                    // 4 Tactile 3D Arcade Push-Buttons (Purple + 3 Gold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Arcade3DPushButton(
                            capColor = Color(0xFF7B4DFF),
                            rimColor = Color(0xFF3E1FA8),
                            label = "CLR",
                            onClick = { if (phase == GreedyPhase.BETTING) currentBets.clear() }
                        )
                        Arcade3DPushButton(
                            capColor = Color(0xFFFFC107),
                            rimColor = Color(0xFF9C6900),
                            label = "5x ALL",
                            onClick = { if (phase == GreedyPhase.BETTING) onStakeFiveXCombo() }
                        )
                        Arcade3DPushButton(
                            capColor = Color(0xFFFFC107),
                            rimColor = Color(0xFF9C6900),
                            label = "2X",
                            onClick = { if (phase == GreedyPhase.BETTING) onDoubleBets() }
                        )
                        Arcade3DPushButton(
                            capColor = Color(0xFFFFC107),
                            rimColor = Color(0xFF9C6900),
                            label = "MAX",
                            onClick = { if (phase == GreedyPhase.BETTING) onMaxBetFavorite() }
                        )
                    }
                }
            }

            AnimatedVisibility(visible = showFullStakeBar) {
                LongCoinStakeBar(
                    selectedStakeCoins = selectedStakeCoins,
                    currentUserCoins = currentUserCoins,
                    totalStaked = totalStaked,
                    availableCoinsForNewBet = remainingCoins,
                    canModifyBets = phase == GreedyPhase.BETTING,
                    onSelectStakeCoins = onSelectStakeCoins,
                    onClearBets = { currentBets.clear() }
                )
            }

            RoundFeedbackAndOutcomeRow(
                activeGame = activeGame,
                phase = phase,
                winningOptionIndex = winningOptionIndex,
                lastOutcome = lastOutcome,
                betFeedback = betFeedback,
                onAdvanceNextRound = onAdvanceNextRound
            )

            // Balance & Today's Winnings Pills
            BalanceAndTodayRow(
                remainingCoins = remainingCoins,
                todayWinnings = todayWinnings,
                cardBg = Color(0xFF281B0F),
                borderColor = Color(0xFF8C6839),
                onTapBalance = { showFullStakeBar = !showFullStakeBar }
            )

            // Bottom Results Strip
            GreedyResultsStrip(
                label = "Results:",
                containerColor = Color(0xFF23160A),
                tileBgColor = Color.Transparent,
                activeGame = activeGame,
                betHistory = betHistory,
                defaultSeedIds = listOf("cherry", "grapes", "lemon", "orange", "lemon", "apple", "watermelon")
            )
        }
    }
}

@Composable
private fun LuckyFruitCell(
    idx: Int,
    option: GreedyOption,
    betCoins: Long,
    isHighlighted: Boolean,
    isWinner: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeGlow = isHighlighted || isWinner
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        color = when {
            isWinner -> Color(0xFF2E7D32)
            isHighlighted -> Color(0xFF7B5016)
            betCoins > 0L -> Color(0xFF4E3314)
            else -> Color(0xFF2B1C0E)
        },
        border = BorderStroke(
            width = if (activeGlow || betCoins > 0L) 2.2.dp else 1.dp,
            color = when {
                isWinner -> Color(0xFF00E676)
                isHighlighted -> Color(0xFFFFF59D)
                betCoins > 0L -> Color(0xFFFFC107)
                else -> Color(0xFF7D5A2C)
            }
        ),
        modifier = modifier
            .height(82.dp)
            .testTag("greedy_option_${idx + 1}")
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(4.dp)) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                GreedyItemArtwork(
                    itemId = option.id,
                    modifier = Modifier.size(38.dp)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Win ${option.multiplier} times",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp
                    ),
                    color = if (activeGlow) Color(0xFFFFF59D) else Color(0xFFD7BA93),
                    maxLines = 1
                )
            }
            if (betCoins > 0L) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFFFD54F),
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        text = KokRepository.formatMillions(betCoins),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 8.5.sp
                        ),
                        color = Color(0xFF2C1500),
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun GoldCoinStakePillRow(
    currentUserCoins: Long,
    remainingCoins: Long,
    selectedStakeCoins: Long,
    onSelectStakeCoins: (Long) -> Unit,
    onToggleFullBar: () -> Unit
) {
    val chips = remember(currentUserCoins, remainingCoins) {
        buildChipChoices(currentUserCoins, remainingCoins)
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            chips.forEach { (amount, label) ->
                val selected = selectedStakeCoins == amount
                Surface(
                    onClick = { onSelectStakeCoins(amount) },
                    shape = RoundedCornerShape(50),
                    color = if (selected) Color(0xFF6246EA) else Color(0xFF2C1D11),
                    border = BorderStroke(
                        1.2.dp,
                        if (selected) Color(0xFF9E8CFF) else Color(0xFF9C723C)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ArcadeGoldCoinIcon(size = 16.dp)
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }
        }
        Surface(
            onClick = onToggleFullBar,
            shape = CircleShape,
            color = Color(0xFF3E2610),
            border = BorderStroke(1.2.dp, Color(0xFFFFD54F)),
            modifier = Modifier.size(32.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.KeyboardDoubleArrowRight,
                    contentDescription = "Expand stake bar",
                    tint = Color(0xFFFFD54F),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun BalanceAndTodayRow(
    remainingCoins: Long,
    todayWinnings: Long,
    cardBg: Color,
    borderColor: Color,
    onTapBalance: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            onClick = onTapBalance,
            shape = RoundedCornerShape(50),
            color = cardBg,
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier.weight(1f)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Balance", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = Color(0xFFE0C8A8))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ArcadeGoldCoinIcon(size = 15.dp)
                    Text(
                        text = "${KokRepository.formatMillions(remainingCoins)} >",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(50),
            color = cardBg,
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier.weight(1f)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Today's Winnings", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = Color(0xFFE0C8A8))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ArcadeGoldCoinIcon(size = 15.dp)
                    Text(
                        text = KokRepository.formatMillions(todayWinnings),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color(0xFFFFE066)
                    )
                }
            }
        }
    }
}

@Composable
fun GreedyResultsStrip(
    label: String,
    containerColor: Color,
    tileBgColor: Color,
    activeGame: GreedyGameDefinition,
    betHistory: List<GreedyBetHistoryEntity>,
    defaultSeedIds: List<String>
) {
    val labelToId = remember(activeGame.id) {
        activeGame.options.associate { it.label to it.id }
    }
    val items = remember(betHistory, activeGame.id) {
        val fromDb = betHistory.filter { it.gameName == activeGame.title }
            .take(8)
            .mapNotNull { labelToId[it.winningOption] }
        if (fromDb.isNotEmpty()) fromDb else defaultSeedIds
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFFFFD54F)
            )
            items.forEachIndexed { idx, itemId ->
                Box(contentAlignment = Alignment.BottomCenter) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = tileBgColor,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(3.dp)) {
                            GreedyItemArtwork(itemId = itemId, modifier = Modifier.fillMaxSize())
                        }
                    }
                    if (idx == 0) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Color(0xFFFF5722),
                            modifier = Modifier.offset(y = 4.dp)
                        ) {
                            Text(
                                text = "new",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 8.sp
                                ),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 0.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RoundFeedbackAndOutcomeRow(
    activeGame: GreedyGameDefinition,
    phase: GreedyPhase,
    winningOptionIndex: Int,
    lastOutcome: GreedyRoundOutcome?,
    betFeedback: String?,
    onAdvanceNextRound: () -> Unit
) {
    AnimatedVisibility(visible = !betFeedback.isNullOrBlank()) {
        Surface(
            shape = CircleShape,
            color = KokWarningAmber.copy(alpha = 0.18f),
            border = BorderStroke(1.dp, KokWarningAmber.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = betFeedback.orEmpty(),
                style = MaterialTheme.typography.labelMedium,
                color = KokWarningAmber,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }

    AnimatedVisibility(visible = phase == GreedyPhase.RESULT_REVEALED) {
        val outcome = lastOutcome
        val winnerOpt = activeGame.options.getOrNull(winningOptionIndex)
        val won = (outcome?.payoutCoins ?: 0L) > 0L
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (won) KokSuccessEmerald.copy(alpha = 0.24f) else Color(0xFF221436),
            border = BorderStroke(1.2.dp, if (won) KokSuccessEmerald else KokWarningAmber),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("greedy_result_banner")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Winner: ${winnerOpt?.label.orEmpty()} (x${winnerOpt?.multiplier ?: 0})",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )
                    val detail = when {
                        outcome == null || outcome.totalBetCoins == 0L -> "Round complete • Place bet next round!"
                        won -> "Bet ${KokRepository.formatMillions(outcome.totalBetCoins)} → Won ${KokRepository.formatMillions(outcome.payoutCoins)}!"
                        else -> "Bet ${KokRepository.formatMillions(outcome.totalBetCoins)} • Better luck next round!"
                    }
                    Text(
                        text = detail,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (won) Color(0xFF80FFAC) else Color(0xFFE0D4F7)
                    )
                }
                TextButton(onClick = onAdvanceNextRound) {
                    Text("Next", color = KokNeonCyan)
                }
            }
        }
    }
}

fun buildChipChoices(currentUserCoins: Long, remainingCoins: Long): List<Pair<Long, String>> {
    val base = listOf(
        10_000L to "10K",
        50_000L to "50K",
        100_000L to "100K",
        200_000L to "200K",
        500_000L to "500K",
        1_000_000L to "1M",
        5_000_000L to "5M",
        1_000_000_000_000L to "1T",
        100_000_000_000_000_000L to "100Q"
    ).filter { (amt, _) -> amt <= 5_000_000L || currentUserCoins >= amt }
    val allAmt = maxOf(GreedyBetHistoryEntity.MIN_BET_COINS, remainingCoins)
    return base + (allAmt to "ALL")
}

fun safeSumBets(bets: Map<String, Long>): Long =
    bets.values.fold(0L) { acc, v ->
        if (Long.MAX_VALUE - acc < v) Long.MAX_VALUE else acc + v
    }
