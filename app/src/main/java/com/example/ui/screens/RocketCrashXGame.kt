package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.repository.GreedyRoundOutcome
import com.example.data.repository.KokRepository
import com.example.ui.components.StatusPill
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
import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode
import java.util.Locale
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.random.Random

private enum class AstroFlightPhase {
    COUNTDOWN,
    SOARING,
    BURST
}

private data class StarSeed(
    val xNorm: Float,
    val yNorm: Float,
    val sizeDp: Float,
    val speedFactor: Float
)

@Composable
fun RocketCrashXGameBoard(
    currentUserCoins: Long,
    selectedStakeCoins: Long,
    onSelectStakeCoins: (Long) -> Unit,
    onResolveRocketCrash: (
        bet1Coins: Long,
        cashOut1Multiplier: Double?,
        bet2Coins: Long,
        cashOut2Multiplier: Double?,
        crashedAtMultiplier: Double,
        onOutcome: (GreedyRoundOutcome) -> Unit
    ) -> Unit
) {
    val latestResolve by rememberUpdatedState(onResolveRocketCrash)

    var roundNumber by remember { mutableIntStateOf(1) }
    var launchNowTrigger by remember { mutableIntStateOf(0) }
    var phase by remember { mutableStateOf(AstroFlightPhase.COUNTDOWN) }
    var secondsRemaining by remember { mutableIntStateOf(10) }
    var flightElapsedSeconds by remember { mutableDoubleStateOf(0.0) }
    var currentMultiplier by remember { mutableDoubleStateOf(1.00) }
    var burstMultiplier by remember { mutableDoubleStateOf(2.50) }

    // Dual Simultaneous Bet Slots
    var bet1Coins by remember { mutableLongStateOf(0L) }
    var bet2Coins by remember { mutableLongStateOf(0L) }
    var cashOut1Multiplier by remember { mutableStateOf<Double?>(null) }
    var cashOut2Multiplier by remember { mutableStateOf<Double?>(null) }
    var autoTarget1 by remember { mutableStateOf<Double?>(null) }
    var autoTarget2 by remember { mutableStateOf<Double?>(null) }

    var settledThisRound by remember { mutableStateOf(false) }
    var lastOutcome by remember { mutableStateOf<GreedyRoundOutcome?>(null) }
    var feedbackText by remember { mutableStateOf<String?>(null) }
    val recentHistory = remember { mutableStateListOf(4.25, 2.10, 9.80, 1.75, 16.40) }

    val stars = remember {
        List(32) { idx ->
            StarSeed(
                xNorm = ((idx * 37) % 100) / 100f,
                yNorm = ((idx * 61) % 100) / 100f,
                sizeDp = 1.4f + (idx % 3) * 0.9f,
                speedFactor = 0.6f + (idx % 4) * 0.35f
            )
        }
    }

    val totalStaked = safeAddAstroCoins(bet1Coins, bet2Coins)
    val availableCoinsForNewBet = (currentUserCoins - totalStaked).coerceAtLeast(0L)

    LaunchedEffect(feedbackText) {
        if (feedbackText != null) {
            delay(2200L)
            feedbackText = null
        }
    }

    LaunchedEffect(roundNumber) {
        phase = AstroFlightPhase.COUNTDOWN
        secondsRemaining = 10
        flightElapsedSeconds = 0.0
        currentMultiplier = 1.00
        cashOut1Multiplier = null
        cashOut2Multiplier = null
        settledThisRound = false
        lastOutcome = null

        val triggerAtStart = launchNowTrigger
        while (secondsRemaining > 0 && launchNowTrigger == triggerAtStart) {
            delay(1000L)
            if (launchNowTrigger != triggerAtStart) break
            secondsRemaining -= 1
        }

        val hadAnyBetAtLaunch = bet1Coins > 0L || bet2Coins > 0L
        val spectatorBurst = pickSpectatorAstroBurst()
        var postPullBurst: Double? = null
        burstMultiplier = spectatorBurst
        phase = AstroFlightPhase.SOARING

        val startMs = System.currentTimeMillis()
        while (phase == AstroFlightPhase.SOARING) {
            val elapsed = (System.currentTimeMillis() - startMs) / 1000.0
            flightElapsedSeconds = elapsed
            val nextMult = 1.0 + 0.14 * elapsed + 0.18 * elapsed.pow(1.85)

            // Optional user-configured auto cash-out triggers
            if (bet1Coins > 0L && cashOut1Multiplier == null) {
                val target1 = autoTarget1
                if (target1 != null && nextMult >= target1) {
                    cashOut1Multiplier = target1
                }
            }
            if (bet2Coins > 0L && cashOut2Multiplier == null) {
                val target2 = autoTarget2
                if (target2 != null && nextMult >= target2) {
                    cashOut2Multiplier = target2
                }
            }

            if (hadAnyBetAtLaunch) {
                val holding1 = bet1Coins > 0L && cashOut1Multiplier == null
                val holding2 = bet2Coins > 0L && cashOut2Multiplier == null
                if (holding1 || holding2) {
                    // Shielded Flight: NEVER bursts until user clicks to pull/stop ALL active bets
                    currentMultiplier = nextMult
                } else {
                    if (postPullBurst == null) {
                        postPullBurst = nextMult + (0.30 + Random.nextDouble() * 0.70)
                        burstMultiplier = postPullBurst!!
                    }
                    val target = postPullBurst!!
                    currentMultiplier = nextMult.coerceAtMost(target)
                    if (nextMult >= target) break
                }
            } else {
                currentMultiplier = nextMult.coerceAtMost(spectatorBurst)
                if (nextMult >= spectatorBurst) break
            }
            delay(50L)
        }

        phase = AstroFlightPhase.BURST
        recentHistory.add(0, burstMultiplier)
        if (recentHistory.size > 8) {
            recentHistory.removeAt(recentHistory.lastIndex)
        }

        if (!settledThisRound) {
            settledThisRound = true
            latestResolve(
                bet1Coins,
                cashOut1Multiplier,
                bet2Coins,
                cashOut2Multiplier,
                burstMultiplier
            ) { outcome ->
                lastOutcome = outcome
            }
        }

        delay(2800L)
        bet1Coins = 0L
        bet2Coins = 0L
        roundNumber += 1
    }

    val pulse = rememberInfiniteTransition(label = "astro_rocket_pulse")
    val flameScale by pulse.animateFloat(
        initialValue = 0.90f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "astro_flame"
    )

    val holdingBet1 = bet1Coins > 0L && cashOut1Multiplier == null
    val holdingBet2 = bet2Coins > 0L && cashOut2Multiplier == null
    val shieldOn = phase == AstroFlightPhase.SOARING && (holdingBet1 || holdingBet2)

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .testTag("rocket_crash_board")
    ) {
        // Recent Burst Multiplier Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Flights:", style = MaterialTheme.typography.labelSmall, color = KokTextMuted)
            recentHistory.forEach { mult ->
                val badgeColor = when {
                    mult >= 6.0 -> KokWarningAmber
                    mult >= 2.2 -> KokSuccessEmerald
                    else -> KokNeonCyan
                }
                StatusPill(
                    text = String.format(Locale.US, "%.2fx", mult),
                    containerColor = badgeColor.copy(alpha = 0.18f),
                    contentColor = badgeColor
                )
            }
        }

        // Panoramic Starfield Flight Deck
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = KokDeepNavy,
            border = BorderStroke(
                width = 1.6.dp,
                color = when {
                    phase == AstroFlightPhase.BURST -> KokErrorCoral
                    shieldOn -> KokSuccessEmerald
                    phase == AstroFlightPhase.SOARING -> KokNeonCyan
                    else -> KokElectricViolet
                }
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(214.dp)
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val deckW = maxWidth
                val deckH = maxHeight
                val density = LocalDensity.current
                val deckWPx = with(density) { deckW.toPx() }
                val deckHPx = with(density) { deckH.toPx() }

                val climbProgress = when (phase) {
                    AstroFlightPhase.COUNTDOWN -> 0f
                    AstroFlightPhase.SOARING -> ((currentMultiplier - 1.0) / 7.5).toFloat().coerceIn(0.05f, 0.94f)
                    AstroFlightPhase.BURST -> 0.96f
                }
                val rocketX = deckWPx * (0.10f + 0.74f * climbProgress)
                val rocketY = deckHPx * (0.84f - 0.62f * climbProgress)

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF141D48),
                                    Color(0xFF070B1E)
                                )
                            )
                        )
                ) {
                    // Animated Parallax Stars
                    val scrollPhase = if (phase == AstroFlightPhase.SOARING) {
                        (flightElapsedSeconds * 0.25).toFloat()
                    } else {
                        0f
                    }
                    stars.forEach { s ->
                        val sx = ((s.xNorm - scrollPhase * s.speedFactor) % 1f).let {
                            if (it < 0f) it + 1f else it
                        } * size.width
                        val sy = ((s.yNorm + scrollPhase * s.speedFactor * 0.6f) % 1f) * size.height
                        drawCircle(
                            color = Color.White.copy(alpha = if (phase == AstroFlightPhase.SOARING) 0.75f else 0.35f),
                            radius = s.sizeDp.dp.toPx() / 2f,
                            center = Offset(sx, sy)
                        )
                    }

                    // Horizontal Altitude Lines
                    for (step in 1..3) {
                        val yLine = size.height * (step / 4f)
                        drawLine(
                            color = KokSurfaceBorder.copy(alpha = 0.28f),
                            start = Offset(0f, yLine),
                            end = Offset(size.width, yLine),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Trajectory Curve + Glowing Area Fill
                    if (phase != AstroFlightPhase.COUNTDOWN) {
                        val startX = size.width * 0.08f
                        val startY = size.height * 0.86f
                        val ctrlX = startX + (rocketX - startX) * 0.58f
                        val ctrlY = startY - (startY - rocketY) * 0.14f

                        val areaPath = Path().apply {
                            moveTo(startX, startY)
                            quadraticTo(ctrlX, ctrlY, rocketX, rocketY)
                            lineTo(rocketX, size.height)
                            lineTo(startX, size.height)
                            close()
                        }
                        drawPath(
                            path = areaPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    (if (phase == AstroFlightPhase.BURST) KokErrorCoral else KokNeonCyan).copy(alpha = 0.30f),
                                    Color.Transparent
                                )
                            )
                        )

                        val linePath = Path().apply {
                            moveTo(startX, startY)
                            quadraticTo(ctrlX, ctrlY, rocketX, rocketY)
                        }
                        drawPath(
                            path = linePath,
                            brush = Brush.linearGradient(
                                listOf(
                                    KokElectricViolet,
                                    KokNeonCyan,
                                    if (phase == AstroFlightPhase.BURST) KokErrorCoral else KokWarningAmber
                                )
                            ),
                            style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }

                // Flying Rocket Vector Riding the Curve Tip
                if (phase != AstroFlightPhase.COUNTDOWN) {
                    val iconSizePx = with(density) { 36.dp.toPx() }
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    (rocketX - iconSizePx / 2f).roundToInt(),
                                    (rocketY - iconSizePx / 2f).roundToInt()
                                )
                            }
                            .size(36.dp)
                            .scale(if (phase == AstroFlightPhase.SOARING) flameScale else 1.25f),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (phase == AstroFlightPhase.BURST) {
                                Icons.Filled.LocalFireDepartment
                            } else {
                                Icons.Filled.RocketLaunch
                            },
                            contentDescription = "Astro Rocket",
                            tint = if (phase == AstroFlightPhase.BURST) KokErrorCoral else KokWarningAmber,
                            modifier = Modifier
                                .size(30.dp)
                                .rotate(if (phase == AstroFlightPhase.SOARING) -12f else 0f)
                        )
                    }
                }

                // Top HUD: Live Timer & Shield Pill
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = KokSurfaceCard.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, KokNeonCyan.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.Timer, contentDescription = "Timer", tint = KokNeonCyan, modifier = Modifier.size(14.dp))
                            Text(
                                text = when (phase) {
                                    AstroFlightPhase.COUNTDOWN -> "Launch ${secondsRemaining}s"
                                    AstroFlightPhase.SOARING -> String.format(Locale.US, "Flight %.1fs", flightElapsedSeconds)
                                    AstroFlightPhase.BURST -> String.format(Locale.US, "Ended %.1fs", flightElapsedSeconds)
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.testTag("rocket_timer_badge")
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = if (shieldOn) KokSuccessEmerald.copy(alpha = 0.25f) else KokSurfaceCard.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, if (shieldOn) KokSuccessEmerald else KokSurfaceBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (shieldOn) Icons.Filled.Shield else Icons.Filled.Bolt,
                                contentDescription = null,
                                tint = if (shieldOn) KokSuccessEmerald else KokWarningAmber,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = when {
                                    shieldOn -> "SAFE • PULL TO CLAIM"
                                    phase == AstroFlightPhase.SOARING && totalStaked > 0L -> "PULLED"
                                    phase == AstroFlightPhase.SOARING -> "SPECTATING"
                                    phase == AstroFlightPhase.BURST -> "DETONATED"
                                    else -> "DUAL COCKPIT"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (shieldOn) KokSuccessEmerald else Color.White
                            )
                        }
                    }
                }

                // Center Hero Multiplier / Countdown Display
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = when (phase) {
                            AstroFlightPhase.COUNTDOWN -> "${secondsRemaining}s"
                            else -> String.format(Locale.US, "%.2fx", currentMultiplier)
                        },
                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = when {
                            phase == AstroFlightPhase.BURST -> KokErrorCoral
                            shieldOn -> KokSuccessEmerald
                            currentMultiplier >= 5.0 -> KokWarningAmber
                            phase == AstroFlightPhase.SOARING -> KokNeonCyan
                            else -> Color.White
                        },
                        modifier = Modifier.testTag("rocket_multiplier_text")
                    )
                    Text(
                        text = when (phase) {
                            AstroFlightPhase.COUNTDOWN ->
                                if (totalStaked > 0L) "Total Staked: ${KokRepository.formatMillions(totalStaked)}" else "PLACE DUAL BETS BELOW"
                            AstroFlightPhase.SOARING ->
                                if (shieldOn) "Rocket locked safe until you pull bets!" else "Rocket soaring..."
                            AstroFlightPhase.BURST ->
                                "Burst at ${String.format(Locale.US, "%.2fx", burstMultiplier)}"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = KokTextSecondary
                    )
                }

                if (phase == AstroFlightPhase.COUNTDOWN) {
                    LinearProgressIndicator(
                        progress = { (secondsRemaining / 10f).coerceIn(0f, 1f) },
                        color = if (secondsRemaining <= 3) KokErrorCoral else KokNeonCyan,
                        trackColor = KokSurfaceElevated,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(5.dp)
                    )
                }
            }
        }

        AnimatedVisibility(visible = !feedbackText.isNullOrBlank()) {
            Surface(
                shape = CircleShape,
                color = KokWarningAmber.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, KokWarningAmber.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = feedbackText.orEmpty(),
                    style = MaterialTheme.typography.labelMedium,
                    color = KokWarningAmber,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        // Dual Independent Thruster Pods (Slot 1 + Slot 2)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AstroThrusterSlotCard(
                slotNumber = 1,
                accentColor = KokNeonCyan,
                slotCoins = bet1Coins,
                cashedOutMultiplier = cashOut1Multiplier,
                autoTarget = autoTarget1,
                currentMultiplier = currentMultiplier,
                phase = phase,
                selectedStakeCoins = selectedStakeCoins,
                availableCoinsForNewBet = availableCoinsForNewBet,
                onCycleAutoTarget = { autoTarget1 = nextAutoTarget(autoTarget1) },
                onAddBet = {
                    if (availableCoinsForNewBet <= 0L) {
                        feedbackText = "Balance is 0! Add coins in Wallet or Admin."
                    } else {
                        bet1Coins = safeAddAstroCoins(bet1Coins, minOf(selectedStakeCoins, availableCoinsForNewBet))
                    }
                },
                onDoubleBet = {
                    if (bet1Coins <= 0L) {
                        val amt = minOf(selectedStakeCoins, availableCoinsForNewBet)
                        if (amt > 0L) bet1Coins = amt else feedbackText = "Balance is 0!"
                    } else if (availableCoinsForNewBet <= 0L) {
                        feedbackText = "Full balance already staked!"
                    } else {
                        bet1Coins = safeAddAstroCoins(bet1Coins, minOf(bet1Coins, availableCoinsForNewBet))
                    }
                },
                onMaxBet = {
                    if (availableCoinsForNewBet <= 0L) {
                        feedbackText = "No remaining coins available!"
                    } else {
                        bet1Coins = safeAddAstroCoins(bet1Coins, availableCoinsForNewBet)
                    }
                },
                onClearBet = { bet1Coins = 0L },
                onPullBet = { cashOut1Multiplier = currentMultiplier },
                modifier = Modifier.weight(1f)
            )

            AstroThrusterSlotCard(
                slotNumber = 2,
                accentColor = KokWarningAmber,
                slotCoins = bet2Coins,
                cashedOutMultiplier = cashOut2Multiplier,
                autoTarget = autoTarget2,
                currentMultiplier = currentMultiplier,
                phase = phase,
                selectedStakeCoins = selectedStakeCoins,
                availableCoinsForNewBet = availableCoinsForNewBet,
                onCycleAutoTarget = { autoTarget2 = nextAutoTarget(autoTarget2) },
                onAddBet = {
                    if (availableCoinsForNewBet <= 0L) {
                        feedbackText = "Balance is 0! Add coins in Wallet or Admin."
                    } else {
                        bet2Coins = safeAddAstroCoins(bet2Coins, minOf(selectedStakeCoins, availableCoinsForNewBet))
                    }
                },
                onDoubleBet = {
                    if (bet2Coins <= 0L) {
                        val amt = minOf(selectedStakeCoins, availableCoinsForNewBet)
                        if (amt > 0L) bet2Coins = amt else feedbackText = "Balance is 0!"
                    } else if (availableCoinsForNewBet <= 0L) {
                        feedbackText = "Full balance already staked!"
                    } else {
                        bet2Coins = safeAddAstroCoins(bet2Coins, minOf(bet2Coins, availableCoinsForNewBet))
                    }
                },
                onMaxBet = {
                    if (availableCoinsForNewBet <= 0L) {
                        feedbackText = "No remaining coins available!"
                    } else {
                        bet2Coins = safeAddAstroCoins(bet2Coins, availableCoinsForNewBet)
                    }
                },
                onClearBet = { bet2Coins = 0L },
                onPullBet = { cashOut2Multiplier = currentMultiplier },
                modifier = Modifier.weight(1f)
            )
        }

        // Master Launch / Pull Both Action Bar
        when (phase) {
            AstroFlightPhase.COUNTDOWN -> {
                if (totalStaked > 0L) {
                    Button(
                        onClick = { launchNowTrigger += 1 },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = KokSuccessEmerald, contentColor = KokDeepNavy),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("rocket_launch_now_button")
                    ) {
                        Text(
                            text = "LAUNCH ASTRO ROCKET (${KokRepository.formatMillions(totalStaked)})",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                        )
                    }
                }
            }

            AstroFlightPhase.SOARING -> {
                if (holdingBet1 && holdingBet2) {
                    val combinedWin = safeAddAstroCoins(
                        computeAstroPayout(bet1Coins, currentMultiplier),
                        computeAstroPayout(bet2Coins, currentMultiplier)
                    )
                    Button(
                        onClick = {
                            val pullMult = currentMultiplier
                            cashOut1Multiplier = pullMult
                            cashOut2Multiplier = pullMult
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = KokSuccessEmerald, contentColor = KokDeepNavy),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("rocket_pull_both_button")
                    ) {
                        Text(
                            text = "PULL BOTH BETS • ${String.format(Locale.US, "%.2fx", currentMultiplier)} (+${KokRepository.formatMillions(combinedWin)})",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                        )
                    }
                }
            }

            AstroFlightPhase.BURST -> {
                val wonCoins = lastOutcome?.payoutCoins ?: 0L
                val won = wonCoins > 0L
                Surface(
                    shape = CircleShape,
                    color = if (won) KokSuccessEmerald.copy(alpha = 0.22f) else KokSurfaceElevated,
                    border = BorderStroke(1.2.dp, if (won) KokSuccessEmerald else KokErrorCoral),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = when {
                            totalStaked == 0L -> "Burst at ${String.format(Locale.US, "%.2fx", burstMultiplier)} • Next flight..."
                            won -> "Round Won +${KokRepository.formatMillions(wonCoins)}! (${lastOutcome?.winningOption.orEmpty()})"
                            else -> "Burst at ${String.format(Locale.US, "%.2fx", burstMultiplier)}"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (won) KokSuccessEmerald else KokErrorCoral,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                    )
                }
            }
        }

        // Long Bottom Coin-Stake Bar
        LongCoinStakeBar(
            selectedStakeCoins = selectedStakeCoins,
            currentUserCoins = currentUserCoins,
            totalStaked = totalStaked,
            availableCoinsForNewBet = availableCoinsForNewBet,
            canModifyBets = phase == AstroFlightPhase.COUNTDOWN,
            onSelectStakeCoins = onSelectStakeCoins,
            onClearBets = {
                bet1Coins = 0L
                bet2Coins = 0L
            }
        )
    }
}

@Composable
private fun AstroThrusterSlotCard(
    slotNumber: Int,
    accentColor: Color,
    slotCoins: Long,
    cashedOutMultiplier: Double?,
    autoTarget: Double?,
    currentMultiplier: Double,
    phase: AstroFlightPhase,
    selectedStakeCoins: Long,
    availableCoinsForNewBet: Long,
    onCycleAutoTarget: () -> Unit,
    onAddBet: () -> Unit,
    onDoubleBet: () -> Unit,
    onMaxBet: () -> Unit,
    onClearBet: () -> Unit,
    onPullBet: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = KokSurfaceCard,
        border = BorderStroke(
            1.4.dp,
            when {
                cashedOutMultiplier != null -> KokSuccessEmerald
                slotCoins > 0L -> accentColor
                else -> KokSurfaceBorder
            }
        ),
        modifier = modifier.testTag("rocket_dual_pod_$slotNumber")
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "THRUSTER $slotNumber",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = accentColor
                )
                Surface(
                    onClick = onCycleAutoTarget,
                    shape = CircleShape,
                    color = if (autoTarget != null) KokElectricViolet.copy(alpha = 0.25f) else KokSurfaceElevated,
                    border = BorderStroke(1.dp, if (autoTarget != null) KokElectricViolet else KokSurfaceBorder)
                ) {
                    Text(
                        text = if (autoTarget != null) "Auto ${autoTarget.toInt()}x" else "Manual",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (autoTarget != null) Color.White else KokTextMuted,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (slotCoins > 0L) KokRepository.formatMillions(slotCoins) else "0 Coins",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (slotCoins > 0L) Color.White else KokTextMuted
                )
                if (slotCoins > 0L && phase == AstroFlightPhase.COUNTDOWN) {
                    Text(
                        text = "Clear",
                        style = MaterialTheme.typography.labelSmall,
                        color = KokErrorCoral,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onClearBet)
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }

            when (phase) {
                AstroFlightPhase.COUNTDOWN -> {
                    Surface(
                        onClick = onAddBet,
                        shape = CircleShape,
                        color = accentColor.copy(alpha = 0.22f),
                        border = BorderStroke(1.2.dp, accentColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("rocket_place_bet_$slotNumber")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                            Text(
                                text = "+${formatStakeCompact(minOf(selectedStakeCoins, availableCoinsForNewBet.coerceAtLeast(selectedStakeCoins)))}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Surface(
                            onClick = onDoubleBet,
                            shape = CircleShape,
                            color = KokSurfaceElevated,
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("rocket_double_bet_$slotNumber")
                        ) {
                            Text(
                                text = "2x",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = accentColor,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 6.dp)
                            )
                        }
                        Surface(
                            onClick = onMaxBet,
                            shape = CircleShape,
                            color = KokSurfaceElevated,
                            border = BorderStroke(1.dp, KokWarningAmber.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("rocket_all_bet_$slotNumber")
                        ) {
                            Text(
                                text = "MAX",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = KokWarningAmber,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 6.dp)
                            )
                        }
                    }
                }

                AstroFlightPhase.SOARING -> {
                    if (slotCoins <= 0L) {
                        Text(
                            text = "Standby",
                            style = MaterialTheme.typography.labelSmall,
                            color = KokTextMuted,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else if (cashedOutMultiplier != null) {
                        val won = computeAstroPayout(slotCoins, cashedOutMultiplier)
                        Surface(
                            shape = CircleShape,
                            color = KokSuccessEmerald.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, KokSuccessEmerald),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "PULLED ${String.format(Locale.US, "%.2fx", cashedOutMultiplier)}\n+${KokRepository.formatMillions(won)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = KokSuccessEmerald,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp)
                            )
                        }
                    } else {
                        val liveWin = computeAstroPayout(slotCoins, currentMultiplier)
                        Button(
                            onClick = onPullBet,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = KokSuccessEmerald,
                                contentColor = KokDeepNavy
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("rocket_pull_bet_$slotNumber")
                        ) {
                            Text(
                                text = "PULL\n+${KokRepository.formatMillions(liveWin)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                AstroFlightPhase.BURST -> {
                    val resultText = when {
                        slotCoins <= 0L -> "Idle"
                        cashedOutMultiplier != null -> "+${KokRepository.formatMillions(computeAstroPayout(slotCoins, cashedOutMultiplier))}"
                        else -> "Burst"
                    }
                    Text(
                        text = resultText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (cashedOutMultiplier != null) KokSuccessEmerald else KokTextMuted,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                }
            }
        }
    }
}

private fun nextAutoTarget(current: Double?): Double? = when (current) {
    null -> 2.0
    2.0 -> 5.0
    5.0 -> 10.0
    10.0 -> 25.0
    else -> null
}

private fun pickSpectatorAstroBurst(): Double {
    val roll = Random.nextInt(100)
    return when {
        roll < 45 -> 1.80 + Random.nextDouble() * 1.50
        roll < 82 -> 3.30 + Random.nextDouble() * 5.00
        else -> 8.30 + Random.nextDouble() * 16.00
    }
}

private fun safeAddAstroCoins(a: Long, b: Long): Long {
    val maxCap = Long.MAX_VALUE
    return if (maxCap - a < b) maxCap else a + b
}

private fun computeAstroPayout(betCoins: Long, multiplier: Double): Long {
    if (betCoins <= 0L) return 0L
    val raw = BigDecimal.valueOf(betCoins)
        .multiply(BigDecimal.valueOf(multiplier))
        .setScale(0, RoundingMode.DOWN)
        .toBigInteger()
    return raw.min(BigInteger.valueOf(Long.MAX_VALUE)).toLong()
}
