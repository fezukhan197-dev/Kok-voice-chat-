package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.GreedyBetHistoryEntity
import com.example.data.repository.GreedyRoundOutcome
import com.example.data.repository.KokRepository

@Composable
fun LuckyProArcadeBoard(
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
    onLuckyCombo: () -> Unit,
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
                    listOf(Color(0xFF4D0808), Color(0xFF2D0404), Color(0xFF1A0303))
                )
            )
            .border(1.5.dp, Color(0xFFFFD54F).copy(alpha = 0.72f), RoundedCornerShape(26.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Emblem: Fruit-topped Lucky Pro + Switcher + Music/History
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
                            tint = if (isGameMusicEnabled) Color(0xFFFFE066) else Color(0xFFE5A0A0),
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
                            tint = Color(0xFFFFCCBC),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.align(Alignment.TopCenter),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GreedyItemArtwork("grapes", Modifier.size(18.dp))
                        GreedyItemArtwork("strawberry", Modifier.size(20.dp))
                        GreedyItemArtwork("cherry", Modifier.size(18.dp))
                    }
                    Text(
                        text = "Lucky Pro",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 21.sp
                        ),
                        color = Color(0xFFFFF59D)
                    )
                }

                Surface(
                    onClick = onOpenSwitcher,
                    shape = CircleShape,
                    color = Color(0xFF5D1313),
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

            // JACKPOT Crimson Banner + time-limited pill + Round Pill
            Box(modifier = Modifier.fillMaxWidth()) {
                JackpotBanner(
                    amount = jackpotValue,
                    style = JackpotStyle.CRIMSON_CASINO
                )
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFFFEB8A),
                    border = BorderStroke(1.dp, Color(0xFFE69A00)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "time-limited",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.sp),
                            color = Color(0xFF7A2800)
                        )
                        Icon(Icons.Filled.Timer, contentDescription = null, tint = Color(0xFFD84315), modifier = Modifier.size(12.dp))
                    }
                }
            }

            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF3E0A0A),
                    border = BorderStroke(1.dp, Color(0xFFAA4A24))
                ) {
                    Text(
                        text = "Round $roundDisplay of today",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color(0xFFFFE0B2),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 3.dp)
                    )
                }
            }

            // Crimson Gold Cabinet with 4x3 Grid
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF6B140C),
                border = BorderStroke(2.dp, Color(0xFFFFD54F)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF280505))
                            .border(1.5.dp, Color(0xFFFFC107), RoundedCornerShape(14.dp))
                            .padding(6.dp)
                            .testTag("greedy_8_options_grid")
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            // Top Row (4 items: Orange, Lemon, Grapes, Cherry)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                listOf(0, 1, 2, 3).forEach { idx ->
                                    LuckyProFruitCell(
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

                            // Middle Row: Lucky | 2-Wide Red Bulb 7-Segment LED Countdown | Lucky
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LuckyRainbowTile(
                                    colors = listOf(Color(0xFF00E5FF), Color(0xFF6200EA)),
                                    enabled = phase == GreedyPhase.BETTING,
                                    onClick = onLuckyCombo,
                                    modifier = Modifier.weight(1f)
                                )

                                // Center 2-column LED Display Box with Red Marquee Bulbs
                                Box(
                                    modifier = Modifier
                                        .weight(2.05f)
                                        .height(82.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFF3E0505))
                                        .border(2.5.dp, Color(0xFFD50000), RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val cols = 8
                                        for (i in 0..cols) {
                                            val bx = 4.dp.toPx() + (size.width - 8.dp.toPx()) * (i / cols.toFloat())
                                            drawCircle(Color(0xFFFFD180), 2.3.dp.toPx(), Offset(bx, 4.dp.toPx()))
                                            drawCircle(Color(0xFFFFD180), 2.3.dp.toPx(), Offset(bx, size.height - 4.dp.toPx()))
                                        }
                                        for (j in 1..2) {
                                            val by = size.height * (j / 3f)
                                            drawCircle(Color(0xFFFFD180), 2.3.dp.toPx(), Offset(4.dp.toPx(), by))
                                            drawCircle(Color(0xFFFFD180), 2.3.dp.toPx(), Offset(size.width - 4.dp.toPx(), by))
                                        }
                                    }
                                    when (phase) {
                                        GreedyPhase.BETTING -> {
                                            DigitalLedCountdown(
                                                secondsRemaining = secondsRemaining,
                                                modifier = Modifier.testTag("greedy_timer_text")
                                            )
                                        }
                                        GreedyPhase.SPINNING -> {
                                            Text(
                                                text = "SPIN",
                                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                                                color = Color(0xFFFFF176),
                                                modifier = Modifier.testTag("greedy_timer_text")
                                            )
                                        }
                                        GreedyPhase.RESULT_REVEALED -> {
                                            val winMult = activeGame.options.getOrNull(winningOptionIndex)?.multiplier ?: 0
                                            Text(
                                                text = "${winMult}X",
                                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                                                color = Color(0xFF80FFAC),
                                                modifier = Modifier.testTag("greedy_timer_text")
                                            )
                                        }
                                    }
                                }

                                LuckyRainbowTile(
                                    colors = listOf(Color(0xFF00E676), Color(0xFFD500F9)),
                                    enabled = phase == GreedyPhase.BETTING,
                                    onClick = onLuckyCombo,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            // Bottom Row (4 items: Apple, Watermelon, Mango, Strawberry)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                listOf(4, 5, 6, 7).forEach { idx ->
                                    LuckyProFruitCell(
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

                    // Gold Coin Pill Chips + >> toggle
                    GoldCoinStakePillRow(
                        currentUserCoins = currentUserCoins,
                        remainingCoins = remainingCoins,
                        selectedStakeCoins = selectedStakeCoins,
                        onSelectStakeCoins = onSelectStakeCoins,
                        onToggleFullBar = { showFullStakeBar = !showFullStakeBar }
                    )

                    // 4 Tactile 3D Arcade Push Buttons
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

            BalanceAndTodayRow(
                remainingCoins = remainingCoins,
                todayWinnings = todayWinnings,
                cardBg = Color(0xFF34160A),
                borderColor = Color(0xFFAD7428),
                onTapBalance = { showFullStakeBar = !showFullStakeBar }
            )

            GreedyResultsStrip(
                label = "Results:",
                containerColor = Color(0xFF3A1A0C),
                tileBgColor = Color.Transparent,
                activeGame = activeGame,
                betHistory = betHistory,
                defaultSeedIds = listOf("orange", "grapes", "lemon", "mango", "cherry", "strawberry", "orange", "watermelon")
            )
        }
    }
}

@Composable
private fun LuckyProFruitCell(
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
        shape = RoundedCornerShape(10.dp),
        color = when {
            isWinner -> Color(0xFF1B5E20)
            isHighlighted -> Color(0xFF7D2414)
            betCoins > 0L -> Color(0xFF4F1313)
            else -> Color(0xFF1E0404)
        },
        border = BorderStroke(
            width = if (activeGlow || betCoins > 0L) 2.dp else 1.dp,
            color = when {
                isWinner -> Color(0xFF00E676)
                isHighlighted -> Color(0xFFFFEA00)
                betCoins > 0L -> Color(0xFFFFC107)
                else -> Color(0xFF7D1B1B)
            }
        ),
        modifier = modifier
            .height(82.dp)
            .testTag("greedy_option_${idx + 1}")
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(3.dp)) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                GreedyItemArtwork(
                    itemId = option.id,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${option.multiplier} times",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp
                    ),
                    color = if (activeGlow) Color(0xFFFFF59D) else Color(0xFFFFE57F),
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
                            fontSize = 8.sp
                        ),
                        color = Color(0xFF3E0800),
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LuckyRainbowTile(
    colors: List<Color>,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(82.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.linearGradient(colors))
            .border(1.5.dp, Color(0xFFFFE066), RoundedCornerShape(10.dp))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = Color(0xFF3B0954).copy(alpha = 0.55f)
        ) {
            Text(
                text = "Lucky",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp
                ),
                color = Color(0xFFFFEA70),
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
            )
        }
    }
}

@Composable
fun DragonChestTreasuryBoard(
    activeGame: GreedyGameDefinition,
    playerName: String,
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
    onCloseToHub: () -> Unit,
    onStakeOption: (GreedyOption) -> Unit,
    onAdvanceNextRound: () -> Unit
) {
    var showFullStakeBar by remember { mutableStateOf(false) }
    var showHelpTip by remember { mutableStateOf(false) }
    val totalStaked = safeSumBets(currentBets)
    val remainingCoins = (currentUserCoins - totalStaked).coerceAtLeast(0L)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF3E0B06), Color(0xFF230604), Color(0xFF140302))
                )
            )
            .border(1.8.dp, Color(0xFFD99B26), RoundedCornerShape(26.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Ornate Top Bar: [Music] [History] | [Nameplate Pill] | [?] [X]
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    DragonCircleIconBtn(
                        icon = if (isGameMusicEnabled) Icons.Filled.MusicNote else Icons.Filled.MusicOff,
                        contentDescription = "Music",
                        onClick = onToggleGameMusic,
                        modifier = Modifier.testTag("game_music_toggle")
                    )
                    DragonCircleIconBtn(
                        icon = Icons.Filled.History,
                        contentDescription = "History",
                        onClick = onOpenHistory,
                        modifier = Modifier.testTag("greedy_history_toggle")
                    )
                }

                // Player Ornate Crimson-Gold Nameplate
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF5A160B),
                    border = BorderStroke(1.5.dp, Color(0xFFD99B26)),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF2B0B06),
                            border = BorderStroke(1.dp, Color(0xFFFFD54F)),
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = playerName.take(1).uppercase(),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                    color = Color(0xFFFFD54F)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = Color(0xFFFFD54F), modifier = Modifier.size(12.dp))
                                Text(
                                    text = playerName,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                ArcadeGoldCoinIcon(size = 11.dp)
                                Text(
                                    text = KokRepository.formatMillions(currentUserCoins),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                    color = Color(0xFFFFEA70)
                                )
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    DragonCircleIconBtn(
                        icon = Icons.Filled.HelpOutline,
                        contentDescription = "Help & Games",
                        onClick = { showHelpTip = !showHelpTip }
                    )
                    DragonCircleIconBtn(
                        icon = Icons.Filled.Close,
                        contentDescription = "All Games",
                        onClick = onCloseToHub
                    )
                }
            }

            AnimatedVisibility(visible = showHelpTip) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF330C06),
                    border = BorderStroke(1.dp, Color(0xFFD99B26)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Tap a Key (10K–5M) then tap any Treasure Chest!",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFFE082),
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            onClick = onOpenSwitcher,
                            shape = CircleShape,
                            color = Color(0xFFD99B26)
                        ) {
                            Text(
                                text = "Switch Game",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF280802),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            // JACKPOT Header + Round:XXX + Switcher pill
            Box(modifier = Modifier.fillMaxWidth()) {
                JackpotBanner(
                    amount = jackpotValue,
                    style = JackpotStyle.VOLCANIC_DRAGON
                )
                Column(
                    modifier = Modifier.align(Alignment.BottomEnd),
                    horizontalAlignment = Alignment.End
                ) {
                    Surface(
                        onClick = onOpenSwitcher,
                        shape = CircleShape,
                        color = Color(0xFF5D1313),
                        border = BorderStroke(1.dp, Color(0xFFFFD54F)),
                        modifier = Modifier.size(30.dp).testTag("greedy_open_switcher")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.GridView, contentDescription = "Switch Game", tint = Color(0xFFFFD54F), modifier = Modifier.size(16.dp))
                        }
                    }
                    Text(
                        text = "Round:$roundDisplay",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                        color = Color(0xFFFFE0B2)
                    )
                }
            }

            // Center "Select Time 28s" Ribbon
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF5A150E),
                    border = BorderStroke(1.2.dp, Color(0xFFD99B26))
                ) {
                    Text(
                        text = when (phase) {
                            GreedyPhase.BETTING -> "Select Time ${secondsRemaining}s"
                            GreedyPhase.SPINNING -> "Opening Chests..."
                            GreedyPhase.RESULT_REVEALED -> "Chest Revealed!"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color(0xFFFFF59D),
                        modifier = Modifier
                            .padding(horizontal = 20.dp, vertical = 4.dp)
                            .testTag("greedy_timer_text")
                    )
                }
            }

            // 3x3 Ornate Golden Treasury Grid (8 Chests + Center Warrior Guardian)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF280B07))
                    .border(2.5.dp, Color(0xFFD99B26), RoundedCornerShape(14.dp))
                    .padding(6.dp)
                    .testTag("greedy_8_options_grid")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    // Row 1: Green x5, Red Dragon x35, Flame Horned x25
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf(0, 1, 2).forEach { idx ->
                            DragonChestCell(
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
                    // Row 2: Blue x5, CENTER WARRIOR, Jade Dragon x15
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        DragonChestCell(
                            idx = 3,
                            option = activeGame.options[3],
                            betCoins = currentBets[activeGame.options[3].label] ?: 0L,
                            isHighlighted = highlightedOptionIndex == 3,
                            isWinner = phase == GreedyPhase.RESULT_REVEALED && winningOptionIndex == 3,
                            enabled = phase == GreedyPhase.BETTING,
                            onClick = { onStakeOption(activeGame.options[3]) },
                            modifier = Modifier.weight(1f)
                        )
                        // Center Warrior Portrait Tile
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF1D0D08),
                            border = BorderStroke(1.5.dp, Color(0xFFD99B26)),
                            modifier = Modifier
                                .weight(1f)
                                .height(86.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                GreedyItemArtwork("warrior", modifier = Modifier.size(72.dp))
                            }
                        }
                        DragonChestCell(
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
                    // Row 3: Purple x5, Magenta x5, Crown Royal x10
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf(5, 6, 7).forEach { idx ->
                            DragonChestCell(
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

            // 7 Ornate Keys (10K, 50K, 100K, 200K, 500K, 1M, 5M) + Full Stake Bar Toggle
            val keyDefs = listOf(
                Triple(10_000L, "10K", Color(0xFFE0E0E0)),
                Triple(50_000L, "50K", Color(0xFFFF8A65)),
                Triple(100_000L, "100K", Color(0xFFB2DFDB)),
                Triple(200_000L, "200K", Color(0xFF90CAF9)),
                Triple(500_000L, "500K", Color(0xFFFFD54F)),
                Triple(1_000_000L, "1M", Color(0xFFFFB300)),
                Triple(5_000_000L, "5M", Color(0xFFFF5252))
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    keyDefs.forEach { (amt, lbl, kColor) ->
                        OrnateKeyChip(
                            label = lbl,
                            keyColor = kColor,
                            selected = selectedStakeCoins == amt,
                            onClick = { onSelectStakeCoins(amt) }
                        )
                    }
                    Surface(
                        onClick = { showFullStakeBar = !showFullStakeBar },
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF5A180D),
                        border = BorderStroke(1.dp, Color(0xFFFFD54F))
                    ) {
                        Text(
                            text = if (showFullStakeBar) "Hide" else "1T–ALL",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFFFF59D),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 14.dp)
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

            // Footer: Avatar + Balance | Red "Today Win" Pill + Coin
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = { showFullStakeBar = !showFullStakeBar },
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF280A06),
                    border = BorderStroke(1.dp, Color(0xFF9C5420)),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF5A160B),
                            border = BorderStroke(1.dp, Color(0xFFFFD54F)),
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = playerName.take(1).uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                    color = Color(0xFFFFD54F)
                                )
                            }
                        }
                        ArcadeGoldCoinIcon(size = 15.dp)
                        Text(
                            text = KokRepository.formatMillions(remainingCoins),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF280A06),
                    border = BorderStroke(1.dp, Color(0xFF9C5420)),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(end = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFC62828)
                        ) {
                            Text(
                                text = "Today\nWin",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp,
                                    lineHeight = 10.sp
                                ),
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ArcadeGoldCoinIcon(size = 15.dp)
                            Text(
                                text = KokRepository.formatMillions(todayWinnings),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color(0xFFFFEA70)
                            )
                        }
                    }
                }
            }

            // Bottom Results Strip
            GreedyResultsStrip(
                label = "Results:",
                containerColor = Color(0xFF280A06),
                tileBgColor = Color.Transparent,
                activeGame = activeGame,
                betHistory = betHistory,
                defaultSeedIds = listOf(
                    "warrior", "chest_royal_crown", "chest_magenta_gold",
                    "chest_blue", "chest_purple", "chest_blue", "chest_jade_dragon"
                )
            )
        }
    }
}

@Composable
private fun DragonChestCell(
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
        shape = RoundedCornerShape(10.dp),
        color = when {
            isWinner -> Color(0xFF1B5E20)
            isHighlighted -> Color(0xFF7D4E08)
            betCoins > 0L -> Color(0xFF4A2509)
            else -> Color(0xFF1E0D08)
        },
        border = BorderStroke(
            width = if (activeGlow || betCoins > 0L) 2.2.dp else 1.2.dp,
            color = when {
                isWinner -> Color(0xFF00E676)
                isHighlighted -> Color(0xFFFFF59D)
                betCoins > 0L -> Color(0xFFFFD54F)
                else -> Color(0xFF8C6226)
            }
        ),
        modifier = modifier
            .height(86.dp)
            .testTag("greedy_option_${idx + 1}")
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(3.dp)) {
            GreedyItemArtwork(
                itemId = option.id,
                modifier = Modifier
                    .size(56.dp)
                    .align(Alignment.Center)
            )
            // Live Staked Amount Pill at top
            if (betCoins > 0L) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF1A0703).copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, Color(0xFFFFD54F)),
                    modifier = Modifier.align(Alignment.TopCenter)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(Icons.Filled.Group, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(10.dp))
                        Text(
                            text = KokRepository.formatMillions(betCoins),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 9.sp
                            ),
                            color = Color(0xFFFFF59D)
                        )
                    }
                }
            }
            // Bold Gold xN Multiplier at Bottom-Right
            Text(
                text = "x${option.multiplier}",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp
                ),
                color = Color(0xFFFFD740),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 3.dp, bottom = 1.dp)
            )
        }
    }
}

@Composable
private fun DragonCircleIconBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color(0xFF5A160B),
        border = BorderStroke(1.5.dp, Color(0xFFD99B26)),
        modifier = modifier.size(34.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = Color(0xFFFFD54F),
                modifier = Modifier.size(17.dp)
            )
        }
    }
}
