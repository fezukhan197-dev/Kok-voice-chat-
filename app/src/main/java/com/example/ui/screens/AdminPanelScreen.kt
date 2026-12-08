package com.example.ui.screens

import android.accounts.AccountManager
import android.app.Activity
import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.GreedyBetHistoryEntity
import com.example.data.local.RoomEntity
import com.example.data.local.UserEntity
import com.example.data.repository.KokRepository
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.StatusPill
import com.example.ui.components.UserAvatarView
import com.example.ui.components.formatClockTime
import com.example.ui.theme.KokElectricViolet
import com.example.ui.theme.KokErrorCoral
import com.example.ui.theme.KokGradients
import com.example.ui.theme.KokNeonCyan
import com.example.ui.theme.KokRoyalBlue
import com.example.ui.theme.KokSuccessEmerald
import com.example.ui.theme.KokSurfaceBorder
import com.example.ui.theme.KokSurfaceCard
import com.example.ui.theme.KokSurfaceElevated
import com.example.ui.theme.KokTextMuted
import com.example.ui.theme.KokTextSecondary
import com.example.ui.theme.KokWarningAmber
import java.math.BigInteger

@Composable
fun AdminPanelScreen(
    currentUser: UserEntity?,
    allUsers: List<UserEntity>,
    allRooms: List<RoomEntity>,
    allGreedyHistory: List<GreedyBetHistoryEntity>,
    onBack: () -> Unit,
    onAdjustUserCoins: (targetUserId: String, deltaCoins: Long, note: String) -> Unit,
    onSetUserVip: (targetUserId: String, tier: String) -> Unit,
    onBoostRoomRocket: (roomId: String, addCoins: Long) -> Unit,
    onResetRoomRocket: (roomId: String) -> Unit,
    onCloseRoom: (roomId: String) -> Unit,
    onAdminEnterRoom: (roomId: String) -> Unit,
    onSendBroadcast: (title: String, message: String, onSuccess: () -> Unit) -> Unit,
    onClearGreedyHistory: () -> Unit
) {
    // Hard UI-layer guard: strictly only owner's Google ID may access Admin Panel
    if (currentUser == null || !currentUser.isMasterAdmin()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(KokGradients.background)
                .safeDrawingPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(24.dp)
            ) {
                Icon(Icons.Filled.Lock, contentDescription = null, tint = KokErrorCoral, modifier = Modifier.size(48.dp))
                Text("Owner Access Only", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                Text(
                    text = "This Master Admin Panel is locked exclusively to the owner ID.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KokTextSecondary
                )
                TextButton(onClick = onBack) {
                    Text("Go Back", color = KokNeonCyan)
                }
            }
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var userSearch by remember { mutableStateOf("") }
    var broadcastTitle by remember { mutableStateOf("") }
    var broadcastBody by remember { mutableStateOf("") }
    var confirmClearHistory by remember { mutableStateOf(false) }

    val totalWalletCoins = remember(allUsers) {
        allUsers.fold(BigInteger.ZERO) { acc, u -> acc.add(BigInteger.valueOf(u.coins.coerceAtLeast(0L))) }
            .min(BigInteger.valueOf(Long.MAX_VALUE))
            .toLong()
    }
    val totalRocketCoins = remember(allRooms) { allRooms.sumOf { it.rocketCoins } }
    val totalStaked = remember(allGreedyHistory) {
        allGreedyHistory.fold(BigInteger.ZERO) { acc, h -> acc.add(BigInteger.valueOf(h.totalBetCoins.coerceAtLeast(0L))) }
            .min(BigInteger.valueOf(Long.MAX_VALUE))
            .toLong()
    }
    val totalPayout = remember(allGreedyHistory) {
        allGreedyHistory.fold(BigInteger.ZERO) { acc, h -> acc.add(BigInteger.valueOf(h.payoutCoins.coerceAtLeast(0L))) }
            .min(BigInteger.valueOf(Long.MAX_VALUE))
            .toLong()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(KokGradients.background)
            .safeDrawingPadding()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = Color.White)
                    }
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = KokWarningAmber, modifier = Modifier.size(20.dp))
                            Text("Master Admin Panel", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        }
                        Text("Owner ID: ${currentUser.email}", style = MaterialTheme.typography.labelSmall, color = KokNeonCyan)
                    }
                }
                StatusPill(
                    text = "OWNER ONLY",
                    containerColor = KokWarningAmber.copy(alpha = 0.22f),
                    contentColor = KokWarningAmber
                )
            }

            // Section Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Overview", "Users & Coins", "Rooms & Rocket", "Greedy Games").forEachIndexed { idx, label ->
                    val active = selectedTab == idx
                    Surface(
                        onClick = { selectedTab = idx },
                        shape = RoundedCornerShape(14.dp),
                        color = if (active) KokRoyalBlue else KokSurfaceCard,
                        border = BorderStroke(1.dp, if (active) KokNeonCyan else KokSurfaceBorder),
                        modifier = Modifier.testTag("admin_tab_$idx")
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) Color.White else KokTextSecondary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AdminKpiTile("Total Users", allUsers.size.toString(), Icons.Filled.People, KokNeonCyan, Modifier.weight(1f))
                                AdminKpiTile("Live Rooms", allRooms.size.toString(), Icons.Filled.MeetingRoom, KokElectricViolet, Modifier.weight(1f))
                            }
                        }
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AdminKpiTile("Total Coins", KokRepository.formatMillions(totalWalletCoins), Icons.Filled.Diamond, KokWarningAmber, Modifier.weight(1f))
                                AdminKpiTile("Rocket Pool", KokRepository.formatMillions(totalRocketCoins), Icons.Filled.RocketLaunch, KokSuccessEmerald, Modifier.weight(1f))
                            }
                        }
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = KokSurfaceCard,
                                border = BorderStroke(1.dp, KokWarningAmber.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("Quick Owner Wallet Top-Up", style = MaterialTheme.typography.titleMedium, color = KokWarningAmber)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        AdminSmallActionButton(
                                            text = "+100M",
                                            accent = KokNeonCyan,
                                            onClick = { onAdjustUserCoins(currentUser.userId, 100_000_000L, "Owner Top-Up") },
                                            modifier = Modifier.weight(1f).testTag("admin_self_100m_button")
                                        )
                                        AdminSmallActionButton(
                                            text = "+1B",
                                            accent = KokSuccessEmerald,
                                            onClick = { onAdjustUserCoins(currentUser.userId, 1_000_000_000L, "Owner Top-Up") },
                                            modifier = Modifier.weight(1f).testTag("admin_self_1b_button")
                                        )
                                        AdminSmallActionButton(
                                            text = "+100B",
                                            accent = KokNeonCyan,
                                            onClick = { onAdjustUserCoins(currentUser.userId, 100_000_000_000L, "100 Billion Top-Up") },
                                            modifier = Modifier.weight(1.1f).testTag("admin_self_100b_button")
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        AdminSmallActionButton(
                                            text = "+500T Coins",
                                            accent = KokSuccessEmerald,
                                            onClick = { onAdjustUserCoins(currentUser.userId, 500_000_000_000_000L, "500 Trillion Top-Up") },
                                            modifier = Modifier.weight(1f).testTag("admin_self_500t_button")
                                        )
                                        AdminSmallActionButton(
                                            text = "+900 Arab Cr",
                                            accent = KokWarningAmber,
                                            onClick = { onAdjustUserCoins(currentUser.userId, 9_000_000_000_000_000_000L, "900 Arab Crore Top-Up") },
                                            modifier = Modifier.weight(1.2f).testTag("admin_self_900ac_button")
                                        )
                                    }
                                }
                            }
                        }
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = KokSurfaceCard,
                                border = BorderStroke(1.dp, KokSurfaceBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Filled.Campaign, contentDescription = null, tint = KokNeonCyan)
                                        Text("Global Announcement", style = MaterialTheme.typography.titleMedium, color = Color.White)
                                    }
                                    OutlinedTextField(
                                        value = broadcastTitle,
                                        onValueChange = { broadcastTitle = it },
                                        label = { Text("Title (optional)") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = broadcastBody,
                                        onValueChange = { broadcastBody = it },
                                        label = { Text("Announcement to all KOK users...") },
                                        minLines = 2,
                                        maxLines = 4,
                                        modifier = Modifier.fillMaxWidth().testTag("admin_broadcast_input")
                                    )
                                    GradientPrimaryButton(
                                        onClick = {
                                            onSendBroadcast(broadcastTitle, broadcastBody) {
                                                broadcastTitle = ""
                                                broadcastBody = ""
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth().testTag("admin_broadcast_send_button")
                                    ) {
                                        Icon(Icons.Filled.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Send Notification to All Users")
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        item {
                            OutlinedTextField(
                                value = userSearch,
                                onValueChange = { userSearch = it },
                                placeholder = { Text("Search user ID, name or email...") },
                                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = KokNeonCyan) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        val filteredUsers = allUsers.filter { u ->
                            val q = userSearch.trim().lowercase()
                            q.isEmpty() || u.userId.contains(q) || u.username.lowercase().contains(q) || u.email.lowercase().contains(q)
                        }
                        items(filteredUsers, key = { it.userId }) { u ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = KokSurfaceCard,
                                border = BorderStroke(1.dp, if (u.isMasterAdmin()) KokWarningAmber.copy(alpha = 0.7f) else KokSurfaceBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        UserAvatarView(username = u.username, avatarUri = u.avatarUri, size = 44.dp, onlineStatus = u.onlineStatus)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Text(u.username, style = MaterialTheme.typography.titleMedium, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                if (u.isMasterAdmin()) {
                                                    StatusPill("OWNER", KokWarningAmber.copy(alpha = 0.25f), KokWarningAmber)
                                                }
                                            }
                                            val contactLabel = u.phoneNumber ?: u.email.removePrefix("fb:")
                                            Text("ID: ${u.userId} • ${u.authProviderLabel()} ($contactLabel)", style = MaterialTheme.typography.labelSmall, color = KokTextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text("Wallet: ${KokRepository.formatMillions(u.coins)} • VIP: ${u.vipTier}", style = MaterialTheme.typography.labelMedium, color = KokWarningAmber)
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                        AdminSmallActionButton("+100B", KokNeonCyan, { onAdjustUserCoins(u.userId, 100_000_000_000L, "100 Billion Grant") }, Modifier.weight(0.95f))
                                        AdminSmallActionButton("+500T", KokSuccessEmerald, { onAdjustUserCoins(u.userId, 500_000_000_000_000L, "500 Trillion Grant") }, Modifier.weight(0.95f))
                                        AdminSmallActionButton("+900ACr", KokWarningAmber, { onAdjustUserCoins(u.userId, 9_000_000_000_000_000_000L, "900 Arab Crore Grant") }, Modifier.weight(1.1f))
                                        AdminSmallActionButton("-40M", KokErrorCoral, { onAdjustUserCoins(u.userId, -40_000_000L, "Deduction") }, Modifier.weight(0.85f))
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                        listOf(UserEntity.VIP_NONE, UserEntity.VIP_GOLD, UserEntity.VIP_SVIP).forEach { tier ->
                                            val chosen = u.vipTier == tier
                                            Surface(
                                                onClick = { if (!chosen) onSetUserVip(u.userId, tier) },
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (chosen) KokElectricViolet.copy(alpha = 0.28f) else KokSurfaceElevated,
                                                border = BorderStroke(1.dp, if (chosen) KokNeonCyan else KokSurfaceBorder),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(vertical = 7.dp),
                                                    horizontalArrangement = Arrangement.Center,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    if (tier != UserEntity.VIP_NONE) {
                                                        Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = KokWarningAmber, modifier = Modifier.size(14.dp))
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                    }
                                                    Text(tier, style = MaterialTheme.typography.labelSmall, color = Color.White)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        if (allRooms.isEmpty()) {
                            item {
                                Surface(shape = RoundedCornerShape(16.dp), color = KokSurfaceCard, modifier = Modifier.fillMaxWidth()) {
                                    Text("No voice rooms created yet.", color = KokTextMuted, modifier = Modifier.padding(18.dp))
                                }
                            }
                        } else {
                            items(allRooms, key = { it.roomId }) { room ->
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = KokSurfaceCard,
                                    border = BorderStroke(1.dp, KokSurfaceBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("${room.name} (${room.roomId})", style = MaterialTheme.typography.titleMedium, color = Color.White)
                                                Text("Owner: ${room.ownerName} • ${room.onlineCount}/8 online • ${if (room.isPrivate) "Private" else "Public"}", style = MaterialTheme.typography.labelSmall, color = KokTextSecondary)
                                                Text("Rocket Lv.${room.rocketLevel} • ${KokRepository.formatMillions(room.rocketCoins)}", style = MaterialTheme.typography.labelMedium, color = KokNeonCyan)
                                            }
                                            TextButton(onClick = { onAdminEnterRoom(room.roomId) }) {
                                                Text("Enter", color = KokNeonCyan)
                                            }
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                            AdminSmallActionButton("+30M Rocket", KokNeonCyan, { onBoostRoomRocket(room.roomId, 30_000_000L) }, Modifier.weight(1f))
                                            AdminSmallActionButton("Reset Rocket", KokWarningAmber, { onResetRoomRocket(room.roomId) }, Modifier.weight(1f))
                                            AdminSmallActionButton("Close Room", KokErrorCoral, { onCloseRoom(room.roomId) }, Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = KokSurfaceCard,
                                border = BorderStroke(1.dp, KokSurfaceBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(Icons.Filled.Casino, contentDescription = null, tint = KokWarningAmber)
                                            Text("Greedy House Summary", style = MaterialTheme.typography.titleMedium, color = Color.White)
                                        }
                                        if (allGreedyHistory.isNotEmpty()) {
                                            TextButton(onClick = { confirmClearHistory = true }) {
                                                Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = KokErrorCoral, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Clear", color = KokErrorCoral)
                                            }
                                        }
                                    }
                                    Text(
                                        text = "Rounds: ${allGreedyHistory.size} • Staked: ${KokRepository.formatMillions(totalStaked)} • Payouts: ${KokRepository.formatMillions(totalPayout)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = KokNeonCyan
                                    )
                                }
                            }
                        }

                        if (allGreedyHistory.isEmpty()) {
                            item {
                                Surface(shape = RoundedCornerShape(16.dp), color = KokSurfaceCard, modifier = Modifier.fillMaxWidth()) {
                                    Text("No Greedy game rounds recorded yet.", color = KokTextMuted, modifier = Modifier.padding(18.dp))
                                }
                            }
                        } else {
                            items(allGreedyHistory, key = { it.id }) { entry ->
                                val won = entry.payoutCoins > 0L
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = KokSurfaceElevated,
                                    border = BorderStroke(1.dp, if (won) KokSuccessEmerald.copy(alpha = 0.5f) else KokSurfaceBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("${entry.gameName} • ${entry.winningOption} (${entry.winningMultiplier}x)", style = MaterialTheme.typography.labelLarge, color = Color.White)
                                            Text(formatClockTime(entry.timestamp), style = MaterialTheme.typography.labelSmall, color = KokTextMuted)
                                        }
                                        Text("User: ${entry.userId} • Room: ${entry.roomId}", style = MaterialTheme.typography.labelSmall, color = KokNeonCyan)
                                        Text("Bets: ${entry.betsSummary}", style = MaterialTheme.typography.bodySmall, color = KokTextSecondary)
                                        Text(
                                            text = "Staked: ${KokRepository.formatMillions(entry.totalBetCoins)} • Payout: ${KokRepository.formatMillions(entry.payoutCoins)}",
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
    }

    if (confirmClearHistory) {
        AlertDialog(
            onDismissRequest = { confirmClearHistory = false },
            containerColor = KokSurfaceCard,
            title = { Text("Clear Greedy History?") },
            text = { Text("Remove all recorded Greedy bet history entries?", color = KokTextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    confirmClearHistory = false
                    onClearGreedyHistory()
                }) { Text("Clear All", color = KokErrorCoral) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearHistory = false }) { Text("Cancel", color = KokTextSecondary) }
            }
        )
    }
}

@Composable
private fun AdminKpiTile(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = KokSurfaceCard,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(shape = CircleShape, color = accent.copy(alpha = 0.2f), modifier = Modifier.size(38.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                }
            }
            Column {
                Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = Color.White, maxLines = 1)
                Text(label, style = MaterialTheme.typography.labelSmall, color = KokTextSecondary, maxLines = 1)
            }
        }
    }
}

@Composable
private fun AdminSmallActionButton(
    text: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.18f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
        modifier = modifier.height(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
            Text(text, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = accent, maxLines = 1)
        }
    }
}

@Composable
fun OwnerAdminVerifyDialog(
    onDismiss: () -> Unit,
    onVerifyGoogleEmail: (
        email: String,
        onSuccess: (UserEntity) -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    onOwnerVerified: () -> Unit
) {
    var googleEmailInput by remember { mutableStateOf("") }
    var isVerifying by remember { mutableStateOf(false) }
    var verifyError by remember { mutableStateOf<String?>(null) }

    fun submitEmail(candidate: String) {
        val cleaned = candidate.trim()
        if (!cleaned.contains("@") || !cleaned.substringAfter("@").contains(".")) {
            verifyError = "Please enter a valid Google email address."
            return
        }
        isVerifying = true
        verifyError = null
        onVerifyGoogleEmail(
            cleaned,
            { signedInUser ->
                isVerifying = false
                if (signedInUser.isMasterAdmin()) {
                    onDismiss()
                    onOwnerVerified()
                } else {
                    verifyError = "Access denied: This Google email is not authorized for the Owner Admin Panel."
                }
            },
            { err ->
                isVerifying = false
                verifyError = err
            }
        )
    }

    val googlePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val pickedEmail = if (result.resultCode == Activity.RESULT_OK) {
            result.data?.getStringExtra(AccountManager.KEY_ACCOUNT_NAME)
        } else {
            null
        }
        if (!pickedEmail.isNullOrBlank()) {
            googleEmailInput = pickedEmail
            submitEmail(pickedEmail)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = KokSurfaceCard,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = KokWarningAmber)
                Text("Owner Admin Panel", color = Color.White)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Master Admin Panel opens only with the phone's authorized Owner Google ID. Choose your Google account from this device or verify your Google email below.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KokTextSecondary
                )

                Surface(
                    onClick = {
                        if (!isVerifying) {
                            verifyError = null
                            try {
                                val intent = AccountManager.newChooseAccountIntent(
                                    null,
                                    null,
                                    arrayOf("com.google"),
                                    null,
                                    null,
                                    null,
                                    null
                                )
                                googlePickerLauncher.launch(intent)
                            } catch (_: ActivityNotFoundException) {
                                verifyError = "No Google account picker available on this device. Enter your Google email below."
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("owner_verify_google_picker_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccountCircle,
                            contentDescription = null,
                            tint = Color(0xFF4285F4),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Select Device Google Account",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF0E1727)
                        )
                    }
                }

                OutlinedTextField(
                    value = googleEmailInput,
                    onValueChange = {
                        googleEmailInput = it
                        verifyError = null
                    },
                    label = { Text("Owner Google Email") },
                    leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                    singleLine = true,
                    isError = verifyError != null,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { submitEmail(googleEmailInput) }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("owner_verify_email_input")
                )

                if (!verifyError.isNullOrBlank()) {
                    Text(
                        text = verifyError.orEmpty(),
                        color = KokErrorCoral,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            GradientPrimaryButton(
                onClick = { if (!isVerifying) submitEmail(googleEmailInput) },
                modifier = Modifier.testTag("owner_verify_submit_button")
            ) {
                if (isVerifying) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text("Verify & Open", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = KokTextSecondary)
            }
        }
    )
}
