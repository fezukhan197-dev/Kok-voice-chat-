package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.GreedyBetHistoryEntity
import com.example.data.repository.KokRepository
import com.example.ui.theme.KokDeepNavy
import com.example.ui.theme.KokErrorCoral
import com.example.ui.theme.KokNeonCyan
import com.example.ui.theme.KokRoyalBlue
import com.example.ui.theme.KokSuccessEmerald
import com.example.ui.theme.KokSurfaceBorder
import com.example.ui.theme.KokSurfaceElevated
import com.example.ui.theme.KokTextMuted
import com.example.ui.theme.KokTextSecondary
import com.example.ui.theme.KokWarningAmber
import java.math.BigInteger
import java.util.Locale
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.roundToLong

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LongCoinStakeBar(
    selectedStakeCoins: Long,
    currentUserCoins: Long,
    totalStaked: Long,
    availableCoinsForNewBet: Long,
    canModifyBets: Boolean,
    onSelectStakeCoins: (Long) -> Unit,
    onClearBets: () -> Unit
) {
    val sliderMin = GreedyBetHistoryEntity.MIN_BET_COINS.toDouble()
    val sliderMaxLong = maxOf(40_000_000L, maxOf(currentUserCoins, selectedStakeCoins))
    val sliderMax = sliderMaxLong.toDouble()
    val logRange = ln(sliderMax / sliderMin).coerceAtLeast(1.0)
    val currentSliderPos = (ln(selectedStakeCoins.coerceAtLeast(GreedyBetHistoryEntity.MIN_BET_COINS).toDouble() / sliderMin) / logRange)
        .toFloat()
        .coerceIn(0f, 1f)

    var showCustomInput by remember { mutableStateOf(false) }
    var customNumberText by remember { mutableStateOf("") }
    var customUnitMultiplier by remember { mutableLongStateOf(1_000_000_000_000L) }

    val chipOptions = remember(currentUserCoins, availableCoinsForNewBet) {
        val allPresets = listOf(
            10_000L to "10K",
            50_000L to "50K",
            100_000L to "100K",
            200_000L to "200K",
            500_000L to "500K",
            1_000_000L to "1M",
            5_000_000L to "5M",
            40_000_000L to "4Cr",
            1_000_000_000L to "1B",
            100_000_000_000L to "100B",
            1_000_000_000_000L to "1T",
            50_000_000_000_000L to "50T",
            500_000_000_000_000L to "500T",
            1_000_000_000_000_000L to "1Q",
            100_000_000_000_000_000L to "100Q",
            1_000_000_000_000_000_000L to "1000Q"
        ).filter { (amt, _) ->
            amt <= 1_000_000_000_000L || currentUserCoins >= amt
        }
        val allAmt = maxOf(GreedyBetHistoryEntity.MIN_BET_COINS, availableCoinsForNewBet)
        allPresets + (allAmt to "ALL")
    }

    val stakedFraction = if (currentUserCoins > 0L) {
        (totalStaked.toDouble() / currentUserCoins.toDouble()).toFloat().coerceIn(0f, 1f)
    } else {
        0f
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = KokDeepNavy.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, KokNeonCyan.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("long_coin_stake_bar")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tap Bet: ${formatStakeCompact(selectedStakeCoins)}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = KokNeonCyan
                    )
                    Text(
                        text = "Can Stake: ${KokRepository.formatMillions(availableCoinsForNewBet)} • Staked: ${KokRepository.formatMillions(totalStaked)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = KokWarningAmber
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { showCustomInput = !showCustomInput },
                        shape = CircleShape,
                        color = if (showCustomInput) KokRoyalBlue else KokSurfaceElevated,
                        border = BorderStroke(1.dp, if (showCustomInput) KokNeonCyan else KokSurfaceBorder),
                        modifier = Modifier.testTag("toggle_custom_stake_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = "Custom Stake", tint = KokNeonCyan, modifier = Modifier.size(13.dp))
                            Text("Custom", style = MaterialTheme.typography.labelSmall, color = Color.White)
                        }
                    }

                    if (totalStaked > 0L && canModifyBets) {
                        Surface(
                            onClick = onClearBets,
                            shape = CircleShape,
                            color = KokErrorCoral.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, KokErrorCoral.copy(alpha = 0.7f)),
                            modifier = Modifier.testTag("clear_all_bets_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Filled.ClearAll, contentDescription = "Clear bets", tint = KokErrorCoral, modifier = Modifier.size(13.dp))
                                Text("Clear", style = MaterialTheme.typography.labelSmall, color = KokErrorCoral)
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = showCustomInput) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = customNumberText,
                        onValueChange = { txt -> customNumberText = txt.filter { it.isDigit() }.take(9) },
                        placeholder = { Text("Enter amount") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = KokNeonCyan,
                            unfocusedBorderColor = KokSurfaceBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("custom_stake_input")
                    )
                    listOf(
                        1_000_000L to "M",
                        1_000_000_000L to "B",
                        1_000_000_000_000L to "T",
                        1_000_000_000_000_000L to "Q"
                    ).forEach { (unitMult, unitLabel) ->
                        val active = customUnitMultiplier == unitMult
                        Surface(
                            onClick = { customUnitMultiplier = unitMult },
                            shape = CircleShape,
                            color = if (active) KokNeonCyan else KokSurfaceElevated,
                            border = BorderStroke(1.dp, if (active) KokNeonCyan else KokSurfaceBorder)
                        ) {
                            Text(
                                text = unitLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (active) KokDeepNavy else Color.White,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp)
                            )
                        }
                    }
                    Surface(
                        onClick = {
                            val num = customNumberText.toLongOrNull() ?: return@Surface
                            if (num > 0L) {
                                val raw = BigInteger.valueOf(num).multiply(BigInteger.valueOf(customUnitMultiplier))
                                val capped = raw.min(BigInteger.valueOf(Long.MAX_VALUE)).toLong()
                                    .coerceAtLeast(GreedyBetHistoryEntity.MIN_BET_COINS)
                                onSelectStakeCoins(capped)
                                showCustomInput = false
                            }
                        },
                        shape = CircleShape,
                        color = KokSuccessEmerald
                    ) {
                        Text(
                            text = "Set",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = KokDeepNavy,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                chipOptions.forEach { (amount, label) ->
                    val chosen = selectedStakeCoins == amount
                    Surface(
                        onClick = { onSelectStakeCoins(amount) },
                        shape = CircleShape,
                        color = if (chosen) KokRoyalBlue else KokSurfaceElevated,
                        border = BorderStroke(1.2.dp, if (chosen) KokNeonCyan else KokSurfaceBorder),
                        modifier = Modifier.testTag("bet_chip_$label")
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                LinearProgressIndicator(
                    progress = { stakedFraction },
                    color = if (availableCoinsForNewBet == 0L && totalStaked > 0L) KokWarningAmber else KokSuccessEmerald,
                    trackColor = KokSurfaceElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(CircleShape)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "0 Staked",
                        style = MaterialTheme.typography.labelSmall,
                        color = KokTextMuted
                    )
                    Text(
                        text = "Slide Stake (10K → ${KokRepository.formatMillions(sliderMaxLong)})",
                        style = MaterialTheme.typography.labelSmall,
                        color = KokTextSecondary
                    )
                }
            }

            Slider(
                value = currentSliderPos,
                onValueChange = { fraction ->
                    val raw = sliderMin * exp(fraction.toDouble() * logRange)
                    val snapped = when {
                        raw < 100_000.0 -> ((raw / 10_000.0).roundToLong() * 10_000L)
                        raw < 1_000_000.0 -> ((raw / 50_000.0).roundToLong() * 50_000L)
                        raw < 100_000_000.0 -> ((raw / 500_000.0).roundToLong() * 500_000L)
                        raw < 1_000_000_000_000.0 -> ((raw / 100_000_000.0).roundToLong() * 100_000_000L)
                        raw < 1_000_000_000_000_000.0 -> ((raw / 100_000_000_000.0).roundToLong() * 100_000_000_000L)
                        else -> {
                            val step = 100_000_000_000_000L
                            val units = (raw / step.toDouble()).roundToLong()
                                .coerceIn(1L, sliderMaxLong / step)
                            units * step
                        }
                    }.coerceIn(GreedyBetHistoryEntity.MIN_BET_COINS, sliderMaxLong)
                    onSelectStakeCoins(snapped)
                },
                colors = SliderDefaults.colors(
                    thumbColor = KokNeonCyan,
                    activeTrackColor = KokRoyalBlue,
                    inactiveTrackColor = KokSurfaceElevated
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .testTag("long_stake_slider")
            )
        }
    }
}

fun formatStakeCompact(coins: Long): String {
    return when {
        coins >= 1_000_000_000L -> KokRepository.formatMillions(coins)
        coins >= 10_000_000L -> {
            val cr = coins / 10_000_000.0
            val crStr = if (cr % 1.0 == 0.0) "${cr.toLong()} Cr" else String.format(Locale.US, "%.1f Cr", cr)
            "$crStr (${KokRepository.formatMillions(coins)})"
        }
        coins >= 1_000_000L -> KokRepository.formatMillions(coins)
        coins >= 100_000L -> {
            val k = coins / 1_000L
            "${k}K"
        }
        else -> "${(coins / 1_000L).coerceAtLeast(1L)}K"
    }
}
