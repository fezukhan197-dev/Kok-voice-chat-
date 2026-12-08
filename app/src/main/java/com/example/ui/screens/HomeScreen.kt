package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.RoomEntity
import com.example.data.repository.KokRepository
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.RoomCoverView
import com.example.ui.components.UserAvatarView
import com.example.ui.theme.KokErrorCoral
import com.example.ui.theme.KokNeonCyan
import com.example.ui.theme.KokRoyalBlue
import com.example.ui.theme.KokSuccessEmerald
import com.example.ui.theme.KokSurfaceBorder
import com.example.ui.theme.KokSurfaceCard
import com.example.ui.theme.KokSurfaceElevated
import com.example.ui.theme.KokTextMuted
import com.example.ui.theme.KokTextSecondary
import com.example.ui.theme.KokWarningAmber
import kotlinx.coroutines.delay

private val HomeDarkBg = Color(0xFF070D19)
private val HomeChipBg = Color(0xFF131D2E)
private val HomeHotPillBg = Color(0xFFFBE2B4)
private val HomeHotPillText = Color(0xFF422606)

private data class CountryRegion(val label: String, val flag: String)

private val countryRegions = listOf(
    CountryRegion("Hot", "🔥"),
    CountryRegion("India", "🇮🇳"),
    CountryRegion("Saudi Arabia", "🇸🇦"),
    CountryRegion("Nepal", "🇳🇵"),
    CountryRegion("Kuwait", "🇰🇼"),
    CountryRegion("Pakistan", "🇵🇰")
)

private fun resolveRoomRegion(room: RoomEntity): CountryRegion {
    val text = "${room.name} ${room.topic} ${room.description}".lowercase()
    return when {
        text.contains("saudi") || text.contains("arab") || text.contains("sarkar") -> countryRegions[2]
        text.contains("nepal") -> countryRegions[3]
        text.contains("kuwait") -> countryRegions[4]
        text.contains("pak") || text.contains("criminal") -> countryRegions[5]
        else -> {
            val pool = listOf(countryRegions[1], countryRegions[2], countryRegions[5], countryRegions[3], countryRegions[4])
            val idx = kotlin.math.abs(room.roomId.hashCode()) % pool.size
            pool[idx]
        }
    }
}

@Composable
fun HomeScreen(
    currentUserId: String,
    rooms: List<RoomEntity>,
    unreadNotificationCount: Int,
    onCreateRoomClick: () -> Unit,
    onSearchIdClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onJoinRoom: (roomId: String, passwordAttempt: String?, onSuccess: () -> Unit, onError: (String) -> Unit) -> Unit,
    onRoomEntered: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf(RoomEntity.CATEGORY_POPULAR) }
    var selectedRegion by remember { mutableStateOf("Hot") }
    var sortByRocket by remember { mutableStateOf(false) }
    var rankingDialogTab by remember { mutableStateOf<String?>(null) }
    var showPromoDialog by remember { mutableStateOf(false) }

    var passwordPromptRoom by remember { mutableStateOf<RoomEntity?>(null) }
    var passwordAttempt by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf<String?>(null) }

    val baseRooms = remember(rooms, selectedCategory) {
        when (selectedCategory) {
            RoomEntity.CATEGORY_POPULAR -> rooms.filter { it.category == RoomEntity.CATEGORY_POPULAR }
                .ifEmpty { rooms.sortedByDescending { it.onlineCount } }
            RoomEntity.CATEGORY_NEW -> rooms.filter { it.category == RoomEntity.CATEGORY_NEW }
                .ifEmpty { rooms.sortedByDescending { it.createdAt } }
            else -> rooms.filter { it.category == RoomEntity.CATEGORY_RECOMMENDED }
                .ifEmpty { rooms }
        }
    }

    val displayedRooms = remember(baseRooms, selectedRegion, sortByRocket) {
        val regionFiltered = if (selectedRegion == "Hot") {
            baseRooms
        } else {
            val matched = baseRooms.filter { resolveRoomRegion(it).label == selectedRegion }
            matched.ifEmpty { baseRooms }
        }
        if (sortByRocket) {
            regionFiltered.sortedByDescending { it.rocketCoins }
        } else {
            regionFiltered.sortedByDescending { it.onlineCount }
        }
    }

    val roomPairs = remember(displayedRooms) { displayedRooms.chunked(2) }

    fun attemptJoin(room: RoomEntity) {
        if (room.isPrivate && room.ownerId != currentUserId) {
            passwordAttempt = ""
            passwordError = null
            passwordPromptRoom = room
        } else {
            onJoinRoom(room.roomId, null, { onRoomEntered(room.roomId) }, { err ->
                onShowMessage(err)
            })
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(HomeDarkBg),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Navigation Header: Popular / Following / Recent + Trophy, Bell, Search, [+] Create
            item {
                HomeTopHeaderBar(
                    selectedCategory = selectedCategory,
                    unreadNotificationCount = unreadNotificationCount,
                    onSelectCategory = { selectedCategory = it },
                    onTrophyClick = { rankingDialogTab = "Contribution" },
                    onNotificationsClick = onNotificationsClick,
                    onSearchIdClick = onSearchIdClick,
                    onCreateRoomClick = onCreateRoomClick
                )
            }

            // Hero Golden Promo Carousel ("Friends Recharge 100% Rebate")
            item {
                HomePromoBannerCarousel(
                    onBannerClick = { showPromoDialog = true },
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
            }

            // 3 Mini Leaderboard Cards: Contribution | Charm | Room
            item {
                HomeLeaderboardRow(
                    rooms = rooms,
                    onCardClick = { tab -> rankingDialogTab = tab },
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
            }

            // Region Filter Chips + Sort Icon
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        countryRegions.forEach { region ->
                            val isSelected = selectedRegion == region.label
                            Surface(
                                onClick = { selectedRegion = region.label },
                                shape = RoundedCornerShape(50),
                                color = if (isSelected) HomeHotPillBg else HomeChipBg,
                                modifier = Modifier.height(34.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (region.label == "Hot") {
                                        Text(text = region.flag, fontSize = 13.sp)
                                    }
                                    Text(
                                        text = region.label,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (isSelected) HomeHotPillText else Color(0xFFB4BED2)
                                    )
                                }
                            }
                        }
                    }

                    IconButton(
                        onClick = {
                            sortByRocket = !sortByRocket
                            onShowMessage(if (sortByRocket) "Sorted by Rocket Rank" else "Sorted by Live Users")
                        },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Sort,
                            contentDescription = "Sort rooms",
                            tint = if (sortByRocket) KokNeonCyan else Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            if (displayedRooms.isEmpty()) {
                item {
                    EmptyRoomsState(
                        onCreateRoomClick = onCreateRoomClick,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    )
                }
            } else {
                items(roomPairs, key = { pair -> pair.joinToString("_") { it.roomId } }) { pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEachIndexed { idx, room ->
                            val globalRank = displayedRooms.indexOf(room) + 1
                            HomeRoomPosterCard(
                                room = room,
                                region = resolveRoomRegion(room),
                                showMonthTopBadge = globalRank in 1..4 && idx % 2 == 0,
                                onJoinClick = { attemptJoin(room) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    rankingDialogTab?.let { initialTab ->
        HomeRankingDialog(
            initialTab = initialTab,
            rooms = rooms,
            onDismiss = { rankingDialogTab = null },
            onJoinRoom = { room ->
                rankingDialogTab = null
                attemptJoin(room)
            }
        )
    }

    if (showPromoDialog) {
        AlertDialog(
            onDismissRequest = { showPromoDialog = false },
            containerColor = KokSurfaceCard,
            title = { Text("Friends Recharge 100% Rebate", color = KokWarningAmber) },
            text = {
                Text(
                    "Invite friends to KOK Voice Rooms and unlock up to 100% coin rebate bonuses, Rocket launch rewards, and Greedy Pro jackpots!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KokTextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showPromoDialog = false; onCreateRoomClick() }) {
                    Text("Open a Room", color = KokNeonCyan)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPromoDialog = false }) {
                    Text("Close", color = KokTextSecondary)
                }
            }
        )
    }

    passwordPromptRoom?.let { targetRoom ->
        fun submitPrivateJoin() {
            onJoinRoom(
                targetRoom.roomId,
                passwordAttempt,
                {
                    passwordPromptRoom = null
                    onRoomEntered(targetRoom.roomId)
                },
                { err -> passwordError = err }
            )
        }

        AlertDialog(
            onDismissRequest = { passwordPromptRoom = null },
            containerColor = KokSurfaceCard,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Lock, contentDescription = null, tint = KokWarningAmber)
                    Text("Private Room", style = MaterialTheme.typography.titleLarge)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Enter password to join \"${targetRoom.name}\" (${targetRoom.roomId}).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = KokTextSecondary
                    )
                    OutlinedTextField(
                        value = passwordAttempt,
                        onValueChange = { passwordAttempt = it; passwordError = null },
                        label = { Text("Room password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { submitPrivateJoin() }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("join_private_password_input")
                    )
                    if (!passwordError.isNullOrBlank()) {
                        Text(
                            text = passwordError.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = KokErrorCoral
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { submitPrivateJoin() }) {
                    Text("Join Room", color = KokNeonCyan)
                }
            },
            dismissButton = {
                TextButton(onClick = { passwordPromptRoom = null }) {
                    Text("Cancel", color = KokTextSecondary)
                }
            }
        )
    }
}

@Composable
private fun HomeTopHeaderBar(
    selectedCategory: String,
    unreadNotificationCount: Int,
    onSelectCategory: (String) -> Unit,
    onTrophyClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onSearchIdClick: () -> Unit,
    onCreateRoomClick: () -> Unit
) {
    val tabs = listOf(
        Triple("Popular", RoomEntity.CATEGORY_POPULAR, "category_popular"),
        Triple("Following", RoomEntity.CATEGORY_NEW, "category_new_rooms"),
        Triple("Recent", RoomEntity.CATEGORY_RECOMMENDED, "category_recommended")
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            tabs.forEach { (label, key, tag) ->
                val isSelected = selectedCategory == key
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onSelectCategory(key) }
                        .padding(vertical = 4.dp)
                        .testTag(tag)
                ) {
                    Text(
                        text = label,
                        fontSize = if (isSelected) 20.sp else 15.sp,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                        color = if (isSelected) Color.White else Color(0xFF7B8599)
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .width(26.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(KokNeonCyan, Color(0xFFFFD54F), Color(0xFFFF6D00))
                                    )
                                )
                        )
                    } else {
                        Spacer(modifier = Modifier.height(3.dp))
                    }
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            IconButton(onClick = onTrophyClick, modifier = Modifier.size(40.dp)) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = "Leaderboard",
                    tint = Color(0xFFFFC107),
                    modifier = Modifier.size(24.dp)
                )
            }

            IconButton(
                onClick = onNotificationsClick,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("notifications_button")
            ) {
                BadgedBox(
                    badge = {
                        if (unreadNotificationCount > 0) {
                            Badge(containerColor = KokErrorCoral) {
                                Text(
                                    text = if (unreadNotificationCount > 9) "9+" else unreadNotificationCount.toString(),
                                    color = Color.White,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Filled.Notifications,
                        contentDescription = stringResource(R.string.cd_notifications),
                        tint = Color.White.copy(alpha = 0.88f),
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            IconButton(
                onClick = onSearchIdClick,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("search_id_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = stringResource(R.string.action_search_id),
                    tint = Color.White,
                    modifier = Modifier.size(23.dp)
                )
            }

            Surface(
                onClick = onCreateRoomClick,
                shape = RoundedCornerShape(9.dp),
                color = Color.Transparent,
                border = BorderStroke(1.6.dp, Color(0xFF9DF3E8)),
                modifier = Modifier
                    .padding(start = 2.dp)
                    .size(30.dp)
                    .testTag("create_room_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.action_create_room),
                        tint = Color(0xFF9DF3E8),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HomePromoBannerCarousel(
    onBannerClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var slideIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(4200)
            slideIndex = (slideIndex + 1) % 4
        }
    }

    val slideTitles = listOf(
        "Friends Recharge" to "100% Rebate",
        "Greedy Pro & Rocket" to "9000Q Jackpot",
        "Voice Stage Bonus" to "Rocket Launch",
        "Invite & Earn" to "Instant Coins"
    )
    val (headline, bigText) = slideTitles[slideIndex]

    Surface(
        onClick = onBannerClick,
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF472404),
        modifier = modifier
            .fillMaxWidth()
            .height(98.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xFF3E1F03),
                            Color(0xFF8C5107),
                            Color(0xFF6B3904)
                        )
                    )
                )
        ) {
            // Left Golden Treasure Chest & Overflowing Coins Art
            Canvas(modifier = Modifier.fillMaxSize()) {
                val h = size.height
                // Soft golden aura
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x88FFD54F), Color.Transparent),
                        center = Offset(size.width * 0.22f, h * 0.55f),
                        radius = h * 0.9f
                    ),
                    center = Offset(size.width * 0.22f, h * 0.55f),
                    radius = h * 0.9f
                )
                // Treasure chest body
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFFD54F), Color(0xFF9E6208))),
                    topLeft = Offset(size.width * 0.05f, h * 0.25f),
                    size = Size(size.width * 0.26f, h * 0.62f),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                // Chest dark opening
                drawRect(
                    color = Color(0xFF3A1B03),
                    topLeft = Offset(size.width * 0.07f, h * 0.38f),
                    size = Size(size.width * 0.22f, h * 0.16f)
                )
                // Pile of bright gold coins overflowing
                val coins = listOf(
                    Offset(0.14f, 0.72f), Offset(0.19f, 0.66f), Offset(0.24f, 0.75f),
                    Offset(0.29f, 0.78f), Offset(0.34f, 0.72f), Offset(0.27f, 0.60f),
                    Offset(0.21f, 0.54f), Offset(0.16f, 0.58f), Offset(0.32f, 0.84f)
                )
                coins.forEach { (cx, cy) ->
                    val center = Offset(size.width * cx, h * cy)
                    drawCircle(color = Color(0xFFFFB300), radius = 15f, center = center)
                    drawCircle(color = Color(0xFFFFE57F), radius = 11f, center = center)
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 18.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "KOK Official",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFE082)
                )
                Text(
                    text = headline,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFF3C4)
                )
                Text(
                    text = bigText,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }

            // Bottom center dots
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                repeat(4) { idx ->
                    Box(
                        modifier = Modifier
                            .size(if (idx == slideIndex) 7.dp else 5.dp)
                            .clip(CircleShape)
                            .background(if (idx == slideIndex) Color.White else Color.White.copy(alpha = 0.4f))
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeLeaderboardRow(
    rooms: List<RoomEntity>,
    onCardClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val avatarList = remember(rooms) {
        rooms.map { it.ownerName to it.ownerAvatarUri }.ifEmpty {
            listOf("ARBAAZ" to null, "Joy" to null, "King" to null)
        }
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MiniLeaderboardCard(
            title = "Contribution",
            gradient = listOf(Color(0xFF43280B), Color(0xFF6B4112)),
            iconType = 0,
            avatars = avatarList.take(3),
            onClick = { onCardClick("Contribution") },
            modifier = Modifier.weight(1f)
        )
        MiniLeaderboardCard(
            title = "Charm",
            gradient = listOf(Color(0xFF470D1D), Color(0xFF7B1935)),
            iconType = 1,
            avatars = avatarList.reversed().take(3),
            onClick = { onCardClick("Charm") },
            modifier = Modifier.weight(1f)
        )
        MiniLeaderboardCard(
            title = "Room",
            gradient = listOf(Color(0xFF0A3A22), Color(0xFF136139)),
            iconType = 2,
            avatars = avatarList.drop(1).ifEmpty { avatarList }.take(3),
            onClick = { onCardClick("Room") },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun MiniLeaderboardCard(
    title: String,
    gradient: List<Color>,
    iconType: Int,
    avatars: List<Pair<String, String?>>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = Color.Transparent,
        modifier = modifier.height(58.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.horizontalGradient(gradient))
                .padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            // Left golden emblem artwork
            Canvas(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(34.dp)
            ) {
                val w = size.width
                val h = size.height
                when (iconType) {
                    0 -> { // Trophy
                        drawRoundRect(
                            brush = Brush.verticalGradient(listOf(Color(0xFFFFEA70), Color(0xFFB87A0B))),
                            topLeft = Offset(w * 0.18f, h * 0.14f),
                            size = Size(w * 0.64f, h * 0.45f),
                            cornerRadius = CornerRadius(12f, 12f)
                        )
                        drawRect(
                            color = Color(0xFFD49617),
                            topLeft = Offset(w * 0.42f, h * 0.56f),
                            size = Size(w * 0.16f, h * 0.24f)
                        )
                        drawRoundRect(
                            color = Color(0xFF8C5A05),
                            topLeft = Offset(w * 0.26f, h * 0.78f),
                            size = Size(w * 0.48f, h * 0.14f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                    }
                    1 -> { // Ribbon Gift Box
                        drawRoundRect(
                            brush = Brush.verticalGradient(listOf(Color(0xFFFFD54F), Color(0xFFD88408))),
                            topLeft = Offset(w * 0.16f, h * 0.30f),
                            size = Size(w * 0.68f, h * 0.58f),
                            cornerRadius = CornerRadius(8f, 8f)
                        )
                        drawRect(
                            color = Color(0xFFFF5252),
                            topLeft = Offset(w * 0.44f, h * 0.26f),
                            size = Size(w * 0.12f, h * 0.62f)
                        )
                    }
                    else -> { // Golden Studio Mic
                        drawRoundRect(
                            brush = Brush.verticalGradient(listOf(Color(0xFFFFE57F), Color(0xFFB57B0A))),
                            topLeft = Offset(w * 0.30f, h * 0.10f),
                            size = Size(w * 0.40f, h * 0.54f),
                            cornerRadius = CornerRadius(18f, 18f)
                        )
                        drawRect(
                            color = Color(0xFFD49617),
                            topLeft = Offset(w * 0.45f, h * 0.64f),
                            size = Size(w * 0.10f, h * 0.20f)
                        )
                        drawRoundRect(
                            color = Color(0xFF8C5A05),
                            topLeft = Offset(w * 0.28f, h * 0.82f),
                            size = Size(w * 0.44f, h * 0.10f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.align(Alignment.TopEnd),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(modifier = Modifier.width(52.dp).height(24.dp)) {
                    avatars.forEachIndexed { idx, (name, uri) ->
                        Box(
                            modifier = Modifier
                                .offset(x = (idx * 13).dp)
                                .size(23.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFD54F))
                                .padding(1.dp)
                        ) {
                            UserAvatarView(username = name, avatarUri = uri, size = 21.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeRoomPosterCard(
    room: RoomEntity,
    region: CountryRegion,
    showMonthTopBadge: Boolean,
    onJoinClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "wave_${room.roomId}")
    val wave by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave_h"
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onJoinClick)
            .testTag("join_room_${room.roomId}"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.02f)
                .clip(RoundedCornerShape(14.dp))
        ) {
            RoomCoverView(
                coverUri = room.coverUri,
                contentDescription = stringResource(R.string.cd_room_cover),
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.08f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.45f)
                            )
                        )
                    )
            )

            // Top-left Rocket emblem + Month Top badge (or lock)
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xAA0C1322),
                    border = BorderStroke(1.dp, Color(0xFFFFD54F).copy(alpha = 0.7f)),
                    modifier = Modifier.size(26.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (room.isPrivate) Icons.Filled.Lock else Icons.Filled.RocketLaunch,
                            contentDescription = null,
                            tint = if (room.isPrivate) KokWarningAmber else Color(0xFFFFC107),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                if (showMonthTopBadge) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFB71C1C),
                        border = BorderStroke(0.8.dp, Color(0xFFFFD54F))
                    ) {
                        Text(
                            text = "Month Top 4",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFF3C4),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Bottom-right Sound-wave + online count pill
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0x99000000),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(7.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(1.5.dp),
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier.height(11.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height((4 + 6 * wave).dp)
                                .background(Color.White, RoundedCornerShape(1.dp))
                        )
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height((10 - 5 * wave).dp)
                                .background(Color.White, RoundedCornerShape(1.dp))
                        )
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height((5 + 5 * wave).dp)
                                .background(Color.White, RoundedCornerShape(1.dp))
                        )
                    }
                    Text(
                        text = room.onlineCount.toString(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(text = region.flag, fontSize = 15.sp)
            Text(
                text = room.name,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun HomeRankingDialog(
    initialTab: String,
    rooms: List<RoomEntity>,
    onDismiss: () -> Unit,
    onJoinRoom: (RoomEntity) -> Unit
) {
    var activeTab by remember { mutableStateOf(initialTab) }
    val sortedRooms = remember(rooms, activeTab) {
        when (activeTab) {
            "Contribution" -> rooms.sortedByDescending { it.rocketCoins }
            "Charm" -> rooms.sortedByDescending { it.onlineCount * 100L + it.rocketLevel }
            else -> rooms.sortedByDescending { it.onlineCount }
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
                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = KokWarningAmber)
                Text("Live Rankings", color = Color.White)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Contribution", "Charm", "Room").forEach { tab ->
                        val selected = activeTab == tab
                        Surface(
                            onClick = { activeTab = tab },
                            shape = RoundedCornerShape(50),
                            color = if (selected) KokRoyalBlue else KokSurfaceElevated,
                            border = BorderStroke(1.dp, if (selected) KokNeonCyan else KokSurfaceBorder)
                        ) {
                            Text(
                                text = tab,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                sortedRooms.take(5).forEachIndexed { index, room ->
                    Surface(
                        onClick = { onJoinRoom(room) },
                        shape = RoundedCornerShape(12.dp),
                        color = KokSurfaceElevated,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "#${index + 1}",
                                fontWeight = FontWeight.ExtraBold,
                                color = if (index == 0) KokWarningAmber else KokNeonCyan
                            )
                            UserAvatarView(username = room.ownerName, avatarUri = room.ownerAvatarUri, size = 34.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(room.name, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    text = "${room.ownerName} • ${KokRepository.formatMillions(room.rocketCoins)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = KokTextSecondary
                                )
                            }
                            Text("Join", color = KokSuccessEmerald, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = KokNeonCyan)
            }
        }
    )
}

@Composable
private fun EmptyRoomsState(
    onCreateRoomClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = KokSurfaceCard,
        border = BorderStroke(1.dp, KokSurfaceBorder)
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = KokSurfaceElevated,
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = null,
                        tint = KokNeonCyan,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
            Text(
                text = "No Voice Rooms Live Yet",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Launch the first KOK voice stage, customize your cover art, and invite friends to chat live.",
                style = MaterialTheme.typography.bodyMedium,
                color = KokTextMuted
            )
            GradientPrimaryButton(
                onClick = onCreateRoomClick,
                modifier = Modifier.testTag("empty_create_room_button")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Create Your First Room", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
