package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.GreedyBetHistoryEntity
import com.example.data.repository.GreedyRoundOutcome
import com.example.data.repository.KokRepository
import com.example.ui.components.StatusPill
import com.example.ui.components.formatClockTime
import com.example.ui.theme.KokDeepNavy
import com.example.ui.theme.KokElectricViolet
import com.example.ui.theme.KokErrorCoral
import com.example.ui.theme.KokNeonCyan
import com.example.ui.theme.KokSuccessEmerald
import com.example.ui.theme.KokSurfaceBorder
import com.example.ui.theme.KokSurfaceCard
import com.example.ui.theme.KokSurfaceElevated
import com.example.ui.theme.KokTextMuted
import com.example.ui.theme.KokTextSecondary
import com.example.ui.theme.KokWarningAmber
import kotlinx.coroutines.delay
import java.math.BigInteger
import java.util.Calendar
import kotlin.random.Random

data class GreedyOption(
    val id: String,
    val label: String,
    val multiplier: Int,
    val weight: Int,
    val icon: ImageVector,
    val accent: Color
)

data class GreedyGameDefinition(
    val id: String,
    val title: String,
    val subtitle: String,
    val accent: Color,
    val icon: ImageVector,
    val options: List<GreedyOption>
)

val kokGreedyGames: List<GreedyGameDefinition> = listOf(
    GreedyGameDefinition(
        id = "greedy_pro",
        title = "Greedy Pro",
        subtitle = "Cosmic Purple Wheel • 8 Foods • x5 to x45",
        accent = Color(0xFF9C6BFF),
        icon = Icons.Filled.Fastfood,
        options = listOf(
            GreedyOption("tomato", "Tomato", 5, 22, Icons.Filled.LocalFlorist, Color(0xFFFF5252)),
            GreedyOption("cabbage", "Cabbage", 5, 22, Icons.Filled.Eco, Color(0xFF4CAF50)),
            GreedyOption("corn", "Corn", 5, 20, Icons.Filled.WbSunny, Color(0xFFFFCA28)),
            GreedyOption("carrot", "Carrot", 5, 18, Icons.Filled.Park, Color(0xFFFF9800)),
            GreedyOption("hotdog", "Hotdog", 10, 8, Icons.Filled.Fastfood, Color(0xFFFF7043)),
            GreedyOption("skewers", "Skewers", 15, 5, Icons.Filled.Whatshot, Color(0xFFE65100)),
            GreedyOption("ham", "Ham", 25, 3, Icons.Filled.WorkspacePremium, Color(0xFFE91E63)),
            GreedyOption("steak", "Steak", 45, 2, Icons.Filled.Star, Color(0xFFD32F2F))
        )
    ),
    GreedyGameDefinition(
        id = "lucky_fruit",
        title = "Lucky fruit",
        subtitle = "Golden 3×3 Arcade • 8 Fruits • x5 to x45",
        accent = Color(0xFFFFC107),
        icon = Icons.Filled.LocalFlorist,
        options = listOf(
            GreedyOption("orange", "Orange", 5, 22, Icons.Filled.LocalFlorist, Color(0xFFFF9800)),
            GreedyOption("lemon", "Lemon", 5, 22, Icons.Filled.WbSunny, Color(0xFFFFEB3B)),
            GreedyOption("grapes", "Grapes", 5, 20, Icons.Filled.AutoAwesome, Color(0xFF9C27B0)),
            GreedyOption("cherry", "Cherry", 5, 18, Icons.Filled.Favorite, Color(0xFFE91E63)),
            GreedyOption("apple", "Apple", 10, 8, Icons.Filled.Eco, Color(0xFF4CAF50)),
            GreedyOption("watermelon", "Watermelon", 15, 5, Icons.Filled.Public, Color(0xFF2E7D32)),
            GreedyOption("mango", "Mango", 25, 3, Icons.Filled.Whatshot, Color(0xFFFFB300)),
            GreedyOption("strawberry", "Strawberry", 45, 2, Icons.Filled.Star, Color(0xFFFF1744))
        )
    ),
    GreedyGameDefinition(
        id = "lucky_pro",
        title = "Lucky Pro",
        subtitle = "Crimson 4×3 Casino • LED Timer & Lucky • x5 to x45",
        accent = Color(0xFFE53935),
        icon = Icons.Filled.Casino,
        options = listOf(
            GreedyOption("orange", "Orange", 5, 22, Icons.Filled.LocalFlorist, Color(0xFFFF9800)),
            GreedyOption("lemon", "Lemon", 5, 22, Icons.Filled.WbSunny, Color(0xFFFFEB3B)),
            GreedyOption("grapes", "Grapes", 5, 20, Icons.Filled.AutoAwesome, Color(0xFF9C27B0)),
            GreedyOption("cherry", "Cherry", 5, 18, Icons.Filled.Favorite, Color(0xFFE91E63)),
            GreedyOption("apple", "Apple", 10, 8, Icons.Filled.Eco, Color(0xFF4CAF50)),
            GreedyOption("watermelon", "Watermelon", 15, 5, Icons.Filled.Public, Color(0xFF2E7D32)),
            GreedyOption("mango", "Mango", 25, 3, Icons.Filled.Whatshot, Color(0xFFFFB300)),
            GreedyOption("strawberry", "Strawberry", 45, 2, Icons.Filled.Star, Color(0xFFFF1744))
        )
    ),
    GreedyGameDefinition(
        id = "dragon_chest",
        title = "Dragon Chest",
        subtitle = "Royal 3×3 Treasury • Ornate Keys • x5 to x35",
        accent = Color(0xFFFFB300),
        icon = Icons.Filled.Diamond,
        options = listOf(
            GreedyOption("chest_green", "Green Chest", 5, 22, Icons.Filled.WorkspacePremium, Color(0xFF2EBE4A)),
            GreedyOption("chest_red_dragon", "Dragon Chest", 35, 3, Icons.Filled.Whatshot, Color(0xFFE53935)),
            GreedyOption("chest_flame_horned", "Flame Chest", 25, 4, Icons.Filled.Bolt, Color(0xFFFF6D00)),
            GreedyOption("chest_blue", "Blue Chest", 5, 20, Icons.Filled.Diamond, Color(0xFF1E88E5)),
            GreedyOption("chest_jade_dragon", "Jade Chest", 15, 6, Icons.Filled.AutoAwesome, Color(0xFF16B88D)),
            GreedyOption("chest_purple", "Purple Chest", 5, 20, Icons.Filled.Star, Color(0xFFA020F0)),
            GreedyOption("chest_magenta_gold", "Ruby Chest", 5, 17, Icons.Filled.Favorite, Color(0xFFD62898)),
            GreedyOption("chest_royal_crown", "Crown Chest", 10, 8, Icons.Filled.MilitaryTech, Color(0xFFFFD740))
        )
    )
)

enum class GreedyPhase {
    BETTING,
    SPINNING,
    RESULT_REVEALED
}

private enum class ActiveGameHubMode {
    LOBBY,
    GREEDY_WHEEL,
    ROCKET_CRASH
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GreedyGamesRoomSheet(
    roomId: String,
    currentUserCoins: Long,
    betHistory: List<GreedyBetHistoryEntity>,
    isGameMusicEnabled: Boolean,
    onToggleGameMusic: () -> Unit,
    onStartGameMusic: () -> Unit,
    onStopGameMusic: () -> Unit,
    onDismiss: () -> Unit,
    onResolveRound: (
        gameName: String,
        placedBets: Map<String, Long>,
        winningOption: String,
        winningMultiplier: Int,
        onOutcome: (GreedyRoundOutcome) -> Unit
    ) -> Unit,
    onResolveRocketCrash: (
        bet1Coins: Long,
        cashOut1Multiplier: Double?,
        bet2Coins: Long,
        cashOut2Multiplier: Double?,
        crashedAtMultiplier: Double,
        onOutcome: (GreedyRoundOutcome) -> Unit
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val latestOnResolveRound by rememberUpdatedState(onResolveRound)
    val latestOnStartMusic by rememberUpdatedState(onStartGameMusic)
    val latestOnStopMusic by rememberUpdatedState(onStopGameMusic)

    var hubMode by remember { mutableStateOf(ActiveGameHubMode.LOBBY) }
    var selectedGameIndex by remember { mutableIntStateOf(0) }
    var showHistoryTab by remember { mutableStateOf(false) }
    var showSwitcherDialog by remember { mutableStateOf(false) }

    var selectedStakeCoins by remember { mutableLongStateOf(10_000L) }
    val currentBets = remember { mutableStateMapOf<String, Long>() }
    var roundNumber by remember { mutableIntStateOf(1) }
    var phase by remember { mutableStateOf(GreedyPhase.BETTING) }
    var secondsRemaining by remember { mutableIntStateOf(20) }
    var highlightedOptionIndex by remember { mutableIntStateOf(-1) }
    var winningOptionIndex by remember { mutableIntStateOf(-1) }
    var lastOutcome by remember { mutableStateOf<GreedyRoundOutcome?>(null) }
    var betFeedback by remember { mutableStateOf<String?>(null) }
    var jackpotTickOffset by remember { mutableLongStateOf(0L) }

    val startOfTodayMillis = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    val todayWinnings = remember(betHistory, startOfTodayMillis) {
        betHistory.filter { it.timestamp >= startOfTodayMillis && it.payoutCoins > 0L }
            .fold(BigInteger.ZERO) { acc, item -> acc.add(BigInteger.valueOf(item.payoutCoins)) }
            .min(BigInteger.valueOf(Long.MAX_VALUE))
            .toLong()
    }

    LaunchedEffect(isGameMusicEnabled) {
        if (isGameMusicEnabled) {
            latestOnStartMusic()
        } else {
            latestOnStopMusic()
        }
    }

    DisposableEffect(Unit) {
        onDispose { latestOnStopMusic() }
    }

    LaunchedEffect(betFeedback) {
        if (betFeedback != null) {
            delay(2400L)
            betFeedback = null
        }
    }

    // Live jackpot counter incrementer while playing Greedy games
    LaunchedEffect(hubMode) {
        if (hubMode == ActiveGameHubMode.GREEDY_WHEEL) {
            while (true) {
                delay(2500L)
                jackpotTickOffset += Random.nextLong(75L, 280L)
            }
        }
    }

    LaunchedEffect(hubMode, selectedGameIndex, roundNumber) {
        if (hubMode != ActiveGameHubMode.GREEDY_WHEEL) return@LaunchedEffect
        val activeGame = kokGreedyGames[selectedGameIndex]
        phase = GreedyPhase.BETTING
        secondsRemaining = if (selectedGameIndex == 3) 28 else 20
        highlightedOptionIndex = -1
        winningOptionIndex = -1
        lastOutcome = null

        while (secondsRemaining > 0) {
            delay(1000L)
            secondsRemaining -= 1
        }

        phase = GreedyPhase.SPINNING
        val winnerIdx = pickWeightedOptionIndex(activeGame.options)
        val totalSpinSteps = 16 + winnerIdx
        for (step in 0..totalSpinSteps) {
            highlightedOptionIndex = step % activeGame.options.size
            val stepDelay = if (step > totalSpinSteps - 5) 140L else 75L
            delay(stepDelay)
        }

        winningOptionIndex = winnerIdx
        highlightedOptionIndex = winnerIdx
        val winner = activeGame.options[winnerIdx]
        val snapshotBets = currentBets.toMap()

        latestOnResolveRound(
            activeGame.title,
            snapshotBets,
            winner.label,
            winner.multiplier
        ) { outcome ->
            lastOutcome = outcome
        }

        phase = GreedyPhase.RESULT_REVEALED
        delay(4200L)
        currentBets.clear()
        roundNumber += 1
    }

    fun switchToGreedyWheel(targetIdx: Int) {
        currentBets.clear()
        betFeedback = null
        highlightedOptionIndex = -1
        winningOptionIndex = -1
        lastOutcome = null
        phase = GreedyPhase.BETTING
        secondsRemaining = if (targetIdx == 3) 28 else 20
        selectedGameIndex = targetIdx
        hubMode = ActiveGameHubMode.GREEDY_WHEEL
        roundNumber += 1
    }

    fun switchToRocketCrash() {
        currentBets.clear()
        betFeedback = null
        hubMode = ActiveGameHubMode.ROCKET_CRASH
    }

    fun stakeOnOption(option: GreedyOption) {
        if (phase != GreedyPhase.BETTING) return
        val totalStaked = safeSumBets(currentBets)
        val remaining = (currentUserCoins - totalStaked).coerceAtLeast(0L)
        if (remaining <= 0L) {
            betFeedback = "Balance is 0! Add coins in Wallet or Admin."
            return
        }
        val addAmount = minOf(selectedStakeCoins, remaining)
        val existing = currentBets[option.label] ?: 0L
        currentBets[option.label] = if (Long.MAX_VALUE - existing < addAmount) {
            Long.MAX_VALUE
        } else {
            existing + addAmount
        }
    }

    fun stakeOnCombo(optionsList: List<GreedyOption>, labelFeedback: String) {
        if (phase != GreedyPhase.BETTING || optionsList.isEmpty()) return
        var placedAny = false
        optionsList.forEach { opt ->
            val remaining = (currentUserCoins - safeSumBets(currentBets)).coerceAtLeast(0L)
            if (remaining >= GreedyBetHistoryEntity.MIN_BET_COINS) {
                val addAmount = minOf(selectedStakeCoins, remaining)
                val existing = currentBets[opt.label] ?: 0L
                currentBets[opt.label] = if (Long.MAX_VALUE - existing < addAmount) {
                    Long.MAX_VALUE
                } else {
                    existing + addAmount
                }
                placedAny = true
            }
        }
        betFeedback = if (placedAny) "Bet stacked on $labelFeedback" else "Not enough remaining coins!"
    }

    fun doubleCurrentBets() {
        if (phase != GreedyPhase.BETTING) return
        if (currentBets.isEmpty()) {
            betFeedback = "Tap any item first to place a bet!"
            return
        }
        var doubledAny = false
        currentBets.keys.toList().forEach { key ->
            val current = currentBets[key] ?: 0L
            val remaining = (currentUserCoins - safeSumBets(currentBets)).coerceAtLeast(0L)
            if (remaining > 0L && current > 0L) {
                val addAmt = minOf(current, remaining)
                currentBets[key] = if (Long.MAX_VALUE - current < addAmt) Long.MAX_VALUE else current + addAmt
                doubledAny = true
            }
        }
        if (!doubledAny) {
            betFeedback = "Full balance already staked!"
        }
    }

    fun maxStakeOnFavorite(activeGame: GreedyGameDefinition) {
        if (phase != GreedyPhase.BETTING) return
        val remaining = (currentUserCoins - safeSumBets(currentBets)).coerceAtLeast(0L)
        if (remaining <= 0L) {
            betFeedback = "Full balance already staked!"
            return
        }
        val targetLabel = currentBets.keys.firstOrNull() ?: activeGame.options.first().label
        val existing = currentBets[targetLabel] ?: 0L
        currentBets[targetLabel] = if (Long.MAX_VALUE - existing < remaining) Long.MAX_VALUE else existing + remaining
    }

    ModalBottomSheet(
        onDismissRequest = {
            onStopGameMusic()
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = KokSurfaceCard
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .padding(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Show unified header only in Lobby, Rocket Crash, or History (the 4 themed Greedy boards render their own authentic screenshot headers!)
            if (hubMode != ActiveGameHubMode.GREEDY_WHEEL || showHistoryTab) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (hubMode != ActiveGameHubMode.LOBBY && !showHistoryTab) {
                            IconButton(
                                onClick = {
                                    currentBets.clear()
                                    hubMode = ActiveGameHubMode.LOBBY
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("back_to_games_list_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "All Games",
                                    tint = KokNeonCyan
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Casino,
                                contentDescription = null,
                                tint = KokWarningAmber,
                                modifier = Modifier.padding(end = 4.dp)
                            )
                        }
                        Column {
                            Text(
                                text = when {
                                    showHistoryTab -> "Bet History"
                                    hubMode == ActiveGameHubMode.ROCKET_CRASH -> "Rocket Crash X"
                                    else -> "Room Games Hub"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = when {
                                    showHistoryTab -> "All Greedy & Rocket Crash Rounds"
                                    hubMode == ActiveGameHubMode.ROCKET_CRASH -> "Starfield Dual Thrusters • Safe Until Pulled"
                                    else -> "5 Games • In-Room Only ($roomId)"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = KokTextSecondary
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(
                            onClick = onToggleGameMusic,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .testTag("game_music_toggle")
                        ) {
                            Icon(
                                imageVector = if (isGameMusicEnabled) Icons.Filled.MusicNote else Icons.Filled.MusicOff,
                                contentDescription = if (isGameMusicEnabled) "Mute game music" else "Play game music",
                                tint = if (isGameMusicEnabled) KokNeonCyan else KokTextMuted
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = KokSurfaceElevated,
                            border = BorderStroke(1.dp, KokWarningAmber.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.Diamond, contentDescription = null, tint = KokWarningAmber, modifier = Modifier.size(13.dp))
                                Text(
                                    text = KokRepository.formatMillions(currentUserCoins),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = KokWarningAmber
                                )
                            }
                        }

                        Surface(
                            onClick = { showHistoryTab = !showHistoryTab },
                            shape = CircleShape,
                            color = if (showHistoryTab) KokElectricViolet else KokSurfaceElevated,
                            border = BorderStroke(1.dp, if (showHistoryTab) KokNeonCyan else KokSurfaceBorder),
                            modifier = Modifier.testTag("greedy_history_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.History, contentDescription = "Bet History", tint = Color.White, modifier = Modifier.size(14.dp))
                                Text("History", style = MaterialTheme.typography.labelSmall, color = Color.White)
                            }
                        }
                    }
                }
            }

            when {
                showHistoryTab -> {
                    GreedyBetHistoryPanel(
                        betHistory = betHistory,
                        onBackToGame = { showHistoryTab = false }
                    )
                }

                hubMode == ActiveGameHubMode.LOBBY -> {
                    GreedyGameLauncherList(
                        onSelectGreedyGame = { idx -> switchToGreedyWheel(idx) },
                        onSelectRocketCrash = { switchToRocketCrash() }
                    )
                }

                hubMode == ActiveGameHubMode.ROCKET_CRASH -> {
                    RocketCrashXGameBoard(
                        currentUserCoins = currentUserCoins,
                        selectedStakeCoins = selectedStakeCoins,
                        onSelectStakeCoins = { selectedStakeCoins = it },
                        onResolveRocketCrash = onResolveRocketCrash
                    )
                }

                else -> {
                    val activeGame = kokGreedyGames[selectedGameIndex]
                    val baseJackpots = listOf(22_991_512L, 23_983_112L, 21_670_312L, 23_252_512L)
                    val baseRounds = listOf(421, 420, 419, 385)
                    val jackpotValue = baseJackpots[selectedGameIndex] + jackpotTickOffset
                    val roundDisplay = baseRounds[selectedGameIndex] + roundNumber - 1

                    when (selectedGameIndex) {
                        0 -> GreedyProWheelBoard(
                            activeGame = activeGame,
                            roundDisplay = roundDisplay,
                            jackpotValue = jackpotValue,
                            currentUserCoins = currentUserCoins,
                            todayWinnings = todayWinnings,
                            betHistory = betHistory,
                            selectedStakeCoins = selectedStakeCoins,
                            onSelectStakeCoins = { selectedStakeCoins = it },
                            currentBets = currentBets,
                            phase = phase,
                            secondsRemaining = secondsRemaining,
                            highlightedOptionIndex = highlightedOptionIndex,
                            winningOptionIndex = winningOptionIndex,
                            lastOutcome = lastOutcome,
                            betFeedback = betFeedback,
                            isGameMusicEnabled = isGameMusicEnabled,
                            onToggleGameMusic = onToggleGameMusic,
                            onOpenHistory = { showHistoryTab = true },
                            onOpenSwitcher = { showSwitcherDialog = true },
                            onStakeOption = ::stakeOnOption,
                            onStakeCombo = ::stakeOnCombo,
                            onAdvanceNextRound = {
                                currentBets.clear()
                                roundNumber += 1
                            }
                        )

                        1 -> LuckyFruitArcadeBoard(
                            activeGame = activeGame,
                            roundDisplay = roundDisplay,
                            jackpotValue = jackpotValue,
                            currentUserCoins = currentUserCoins,
                            todayWinnings = todayWinnings,
                            betHistory = betHistory,
                            selectedStakeCoins = selectedStakeCoins,
                            onSelectStakeCoins = { selectedStakeCoins = it },
                            currentBets = currentBets,
                            phase = phase,
                            secondsRemaining = secondsRemaining,
                            highlightedOptionIndex = highlightedOptionIndex,
                            winningOptionIndex = winningOptionIndex,
                            lastOutcome = lastOutcome,
                            betFeedback = betFeedback,
                            isGameMusicEnabled = isGameMusicEnabled,
                            onToggleGameMusic = onToggleGameMusic,
                            onOpenHistory = { showHistoryTab = true },
                            onOpenSwitcher = { showSwitcherDialog = true },
                            onStakeOption = ::stakeOnOption,
                            onDoubleBets = ::doubleCurrentBets,
                            onStakeFiveXCombo = {
                                stakeOnCombo(activeGame.options.filter { it.multiplier == 5 }, "All 5x Fruits")
                            },
                            onMaxBetFavorite = { maxStakeOnFavorite(activeGame) },
                            onAdvanceNextRound = {
                                currentBets.clear()
                                roundNumber += 1
                            }
                        )

                        2 -> LuckyProArcadeBoard(
                            activeGame = activeGame,
                            roundDisplay = roundDisplay,
                            jackpotValue = jackpotValue,
                            currentUserCoins = currentUserCoins,
                            todayWinnings = todayWinnings,
                            betHistory = betHistory,
                            selectedStakeCoins = selectedStakeCoins,
                            onSelectStakeCoins = { selectedStakeCoins = it },
                            currentBets = currentBets,
                            phase = phase,
                            secondsRemaining = secondsRemaining,
                            highlightedOptionIndex = highlightedOptionIndex,
                            winningOptionIndex = winningOptionIndex,
                            lastOutcome = lastOutcome,
                            betFeedback = betFeedback,
                            isGameMusicEnabled = isGameMusicEnabled,
                            onToggleGameMusic = onToggleGameMusic,
                            onOpenHistory = { showHistoryTab = true },
                            onOpenSwitcher = { showSwitcherDialog = true },
                            onStakeOption = ::stakeOnOption,
                            onLuckyCombo = { stakeOnCombo(activeGame.options, "Lucky All Fruits") },
                            onDoubleBets = ::doubleCurrentBets,
                            onStakeFiveXCombo = {
                                stakeOnCombo(activeGame.options.filter { it.multiplier == 5 }, "All 5x Fruits")
                            },
                            onMaxBetFavorite = { maxStakeOnFavorite(activeGame) },
                            onAdvanceNextRound = {
                                currentBets.clear()
                                roundNumber += 1
                            }
                        )

                        else -> DragonChestTreasuryBoard(
                            activeGame = activeGame,
                            playerName = "KOK VIP",
                            roundDisplay = roundDisplay,
                            jackpotValue = jackpotValue,
                            currentUserCoins = currentUserCoins,
                            todayWinnings = todayWinnings,
                            betHistory = betHistory,
                            selectedStakeCoins = selectedStakeCoins,
                            onSelectStakeCoins = { selectedStakeCoins = it },
                            currentBets = currentBets,
                            phase = phase,
                            secondsRemaining = secondsRemaining,
                            highlightedOptionIndex = highlightedOptionIndex,
                            winningOptionIndex = winningOptionIndex,
                            lastOutcome = lastOutcome,
                            betFeedback = betFeedback,
                            isGameMusicEnabled = isGameMusicEnabled,
                            onToggleGameMusic = onToggleGameMusic,
                            onOpenHistory = { showHistoryTab = true },
                            onOpenSwitcher = { showSwitcherDialog = true },
                            onCloseToHub = {
                                currentBets.clear()
                                hubMode = ActiveGameHubMode.LOBBY
                            },
                            onStakeOption = ::stakeOnOption,
                            onAdvanceNextRound = {
                                currentBets.clear()
                                roundNumber += 1
                            }
                        )
                    }
                }
            }
        }
    }

    if (showSwitcherDialog) {
        AlertDialog(
            onDismissRequest = { showSwitcherDialog = false },
            containerColor = KokSurfaceCard,
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Switch Room Game", color = Color.White, style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = { showSwitcherDialog = false }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = KokTextMuted)
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    kokGreedyGames.forEachIndexed { idx, game ->
                        val active = hubMode == ActiveGameHubMode.GREEDY_WHEEL && selectedGameIndex == idx
                        Surface(
                            onClick = {
                                showSwitcherDialog = false
                                if (phase == GreedyPhase.BETTING || selectedGameIndex != idx) {
                                    switchToGreedyWheel(idx)
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) game.accent.copy(alpha = 0.25f) else KokSurfaceElevated,
                            border = BorderStroke(1.2.dp, if (active) game.accent else KokSurfaceBorder),
                            modifier = Modifier.fillMaxWidth().testTag("greedy_game_tab_${game.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                GreedyItemArtwork(
                                    itemId = game.options.first().id,
                                    modifier = Modifier.size(30.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(game.title, color = Color.White, style = MaterialTheme.typography.labelLarge)
                                    Text(game.subtitle, color = KokTextSecondary, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                }
                                if (active) {
                                    StatusPill("LIVE", KokSuccessEmerald.copy(alpha = 0.22f), KokSuccessEmerald)
                                }
                            }
                        }
                    }
                    Surface(
                        onClick = {
                            showSwitcherDialog = false
                            switchToRocketCrash()
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = KokDeepNavy,
                        border = BorderStroke(1.2.dp, KokNeonCyan),
                        modifier = Modifier.fillMaxWidth().testTag("greedy_game_tab_rocket_crash")
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Filled.RocketLaunch, contentDescription = null, tint = KokWarningAmber, modifier = Modifier.size(28.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Rocket Crash X", color = Color.White, style = MaterialTheme.typography.labelLarge)
                                Text("Dual Thrusters • Safe Until Pulled", color = KokTextSecondary, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSwitcherDialog = false
                        currentBets.clear()
                        hubMode = ActiveGameHubMode.LOBBY
                    }
                ) {
                    Text("All Games Lobby", color = KokNeonCyan)
                }
            }
        )
    }
}

@Composable
private fun GreedyGameLauncherList(
    onSelectGreedyGame: (Int) -> Unit,
    onSelectRocketCrash: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .testTag("greedy_games_lobby")
    ) {
        Text(
            text = "Available Room Games (${kokGreedyGames.size + 1})",
            style = MaterialTheme.typography.labelLarge,
            color = KokNeonCyan
        )

        // Featured Rocket Crash Game Card
        Surface(
            onClick = onSelectRocketCrash,
            shape = RoundedCornerShape(22.dp),
            color = KokDeepNavy,
            border = BorderStroke(1.5.dp, KokNeonCyan.copy(alpha = 0.85f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("launch_game_rocket_crash")
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = KokWarningAmber.copy(alpha = 0.22f),
                    border = BorderStroke(1.2.dp, KokWarningAmber),
                    modifier = Modifier.size(50.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.RocketLaunch,
                            contentDescription = "Rocket Crash X",
                            tint = KokWarningAmber,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Rocket Crash X",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        StatusPill(
                            text = "NEW X",
                            containerColor = KokSuccessEmerald.copy(alpha = 0.25f),
                            contentColor = KokSuccessEmerald
                        )
                    }
                    Text(
                        text = "Starfield Flight • Dual Thrusters • Safe Until Pulled!",
                        style = MaterialTheme.typography.bodySmall,
                        color = KokTextSecondary
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = KokNeonCyan.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, KokNeonCyan)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = KokNeonCyan, modifier = Modifier.size(16.dp))
                        Text("Play", style = MaterialTheme.typography.labelMedium, color = Color.White)
                    }
                }
            }
        }

        val gameCardBgBrushes = listOf(
            Brush.horizontalGradient(listOf(Color(0xFF28125E), Color(0xFF190A40))),
            Brush.horizontalGradient(listOf(Color(0xFF5A3B1B), Color(0xFF2B1A0C))),
            Brush.horizontalGradient(listOf(Color(0xFF5A0B0B), Color(0xFF260404))),
            Brush.horizontalGradient(listOf(Color(0xFF47110A), Color(0xFF220705)))
        )

        val previewIds = listOf("chef", "strawberry", "grapes", "chest_red_dragon")

        kokGreedyGames.forEachIndexed { idx, game ->
            Surface(
                onClick = { onSelectGreedyGame(idx) },
                shape = RoundedCornerShape(22.dp),
                color = Color.Transparent,
                border = BorderStroke(1.4.dp, game.accent.copy(alpha = 0.85f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(gameCardBgBrushes[idx % gameCardBgBrushes.size])
                    .testTag("launch_game_${game.id}")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = game.accent.copy(alpha = 0.20f),
                        border = BorderStroke(1.2.dp, game.accent),
                        modifier = Modifier.size(50.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(6.dp)) {
                            GreedyItemArtwork(
                                itemId = previewIds[idx % previewIds.size],
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = game.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = game.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = KokTextSecondary
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = game.accent.copy(alpha = 0.24f),
                        border = BorderStroke(1.dp, game.accent)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Text("Play", style = MaterialTheme.typography.labelMedium, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GreedyBetHistoryPanel(
    betHistory: List<GreedyBetHistoryEntity>,
    onBackToGame: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 260.dp, max = 380.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Bet History (${betHistory.size})", style = MaterialTheme.typography.titleMedium, color = Color.White)
            TextButton(onClick = onBackToGame) {
                Text("Back to Games", color = KokNeonCyan)
            }
        }

        if (betHistory.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = KokSurfaceElevated,
                border = BorderStroke(1.dp, KokSurfaceBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "No bets completed yet. Tap options or play Rocket Crash X before the timer ends!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KokTextMuted,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(betHistory, key = { it.id }) { entry ->
                    val won = entry.payoutCoins > 0L
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = KokSurfaceElevated,
                        border = BorderStroke(1.dp, if (won) KokSuccessEmerald.copy(alpha = 0.6f) else KokSurfaceBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${entry.gameName} • ${entry.winningOption}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = formatClockTime(entry.timestamp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = KokTextMuted
                                )
                            }
                            Text(
                                text = "Bets: ${entry.betsSummary}",
                                style = MaterialTheme.typography.bodySmall,
                                color = KokTextSecondary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Staked: ${KokRepository.formatMillions(entry.totalBetCoins)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = KokWarningAmber
                                )
                                Text(
                                    text = if (won) "Payout: +${KokRepository.formatMillions(entry.payoutCoins)}" else "Lost Round",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (won) KokSuccessEmerald else KokErrorCoral
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun pickWeightedOptionIndex(options: List<GreedyOption>): Int {
    val totalWeight = options.sumOf { it.weight }
    var roll = Random.nextInt(totalWeight)
    options.forEachIndexed { idx, option ->
        if (roll < option.weight) return idx
        roll -= option.weight
    }
    return 0
}
