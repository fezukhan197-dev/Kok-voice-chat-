package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Hexagon
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.local.GreedyBetHistoryEntity
import com.example.data.local.RoomChatMessageEntity
import com.example.data.local.RoomEntity
import com.example.data.local.RoomMemberEntity
import com.example.data.local.UserEntity
import com.example.data.repository.GiftSendResult
import com.example.data.repository.GreedyRoundOutcome
import com.example.data.repository.KokRepository
import com.example.ui.components.RoomCoverView
import com.example.ui.components.UserAvatarView
import com.example.ui.theme.KokDeepNavy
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
import kotlin.math.roundToInt

@Composable
fun VoiceRoomScreen(
    room: RoomEntity?,
    currentUserId: String,
    currentUserCoins: Long,
    members: List<RoomMemberEntity>,
    roomMessages: List<RoomChatMessageEntity>,
    otherUsers: List<UserEntity>,
    greedyBetHistory: List<GreedyBetHistoryEntity>,
    micLevel: Float,
    isSpeakerOn: Boolean,
    isGameMusicEnabled: Boolean,
    onEnterAudioSession: (unmuted: Boolean) -> Unit,
    onToggleSelfMute: (currentlyMuted: Boolean) -> Unit,
    onToggleSpeaker: () -> Unit,
    onToggleGameMusic: () -> Unit,
    onStartGameMusic: () -> Unit,
    onStopGameMusic: () -> Unit,
    onSelectSeat: (seatIndex: Int) -> Unit,
    onToggleHostMute: (String) -> Unit,
    onToggleAdminRole: (String) -> Unit,
    onKickMember: (String) -> Unit,
    onInviteUser: (String) -> Unit,
    onSendRoomMessage: (String) -> Unit,
    onSendGift: (giftName: String, unitCostCoins: Long, quantity: Int, recipientName: String, onResult: (GiftSendResult) -> Unit) -> Unit,
    onResolveGreedyRound: (gameName: String, placedBets: Map<String, Long>, winningOption: String, winningMultiplier: Int, onOutcome: (GreedyRoundOutcome) -> Unit) -> Unit,
    onResolveRocketCrash: (bet1Coins: Long, cashOut1Multiplier: Double?, bet2Coins: Long, cashOut2Multiplier: Double?, crashedAtMultiplier: Double, onOutcome: (GreedyRoundOutcome) -> Unit) -> Unit,
    onOpenUserProfile: (String) -> Unit,
    onLeaveRoom: () -> Unit
) {
    val context = LocalContext.current
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionDeniedBanner by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        permissionDeniedBanner = !granted
        if (granted) {
            onEnterAudioSession(true)
        }
    }

    val selfMember = remember(members, currentUserId) {
        members.firstOrNull { it.userId == currentUserId }
    }
    val isSelfMuted = selfMember?.isMutedBySelf == true || selfMember?.isMutedByHost == true
    val isCurrentUserOwner = selfMember?.role == RoomMemberEntity.ROLE_OWNER
    val isCurrentUserAdmin = selfMember?.role == RoomMemberEntity.ROLE_ADMIN || isCurrentUserOwner

    LaunchedEffect(room?.roomId, hasMicPermission, isSelfMuted) {
        if (room != null) {
            if (!hasMicPermission) {
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            } else {
                onEnterAudioSession(!isSelfMuted)
            }
        }
    }

    BackHandler(onBack = onLeaveRoom)

    var selectedMemberForAction by remember { mutableStateOf<RoomMemberEntity?>(null) }
    var showInviteDialog by remember { mutableStateOf(false) }
    var showRoomSettingsDialog by remember { mutableStateOf(false) }
    var showRewardDialog by remember { mutableStateOf(false) }
    var showGameDialog by remember { mutableStateOf(false) }
    var showGiftSheet by remember { mutableStateOf(false) }
    var showChatComposer by remember { mutableStateOf(false) }
    var showEmojiStrip by remember { mutableStateOf(false) }
    var isChatExpanded by remember { mutableStateOf(true) }
    var chatInput by remember { mutableStateOf("") }

    var rocketLaunchTick by remember { mutableIntStateOf(0) }
    var rocketBannerText by remember { mutableStateOf<String?>(null) }
    val rocketFlyProgress = remember { Animatable(0f) }

    LaunchedEffect(rocketLaunchTick) {
        if (rocketLaunchTick > 0) {
            rocketFlyProgress.snapTo(0f)
            rocketFlyProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1500, easing = FastOutSlowInEasing)
            )
            rocketBannerText = null
        }
    }

    val animatedLevel by animateFloatAsState(targetValue = micLevel, label = "mic_level_anim")
    val roomChatListState = rememberLazyListState()

    LaunchedEffect(roomMessages.size) {
        if (roomMessages.isNotEmpty()) {
            roomChatListState.animateScrollToItem(roomMessages.lastIndex)
        }
    }

    if (room == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(KokGradients.background)
                .safeDrawingPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Room closed or unavailable", style = MaterialTheme.typography.titleLarge, color = Color.White)
                TextButton(onClick = onLeaveRoom) {
                    Text("Return Home", color = KokNeonCyan)
                }
            }
        }
        return
    }

    val hostMember = remember(members, room.ownerId) {
        members.firstOrNull { it.userId == room.ownerId || it.role == RoomMemberEntity.ROLE_OWNER }
    }

    val seatedBySlot = remember(members) {
        val map = mutableMapOf<Int, RoomMemberEntity>()
        val unplaced = mutableListOf<RoomMemberEntity>()
        members.forEach { member ->
            if (member.seatIndex in 0..7 && !map.containsKey(member.seatIndex)) {
                map[member.seatIndex] = member
            } else {
                unplaced.add(member)
            }
        }
        unplaced.forEach { member ->
            val open = (0..7).firstOrNull { !map.containsKey(it) }
            if (open != null) map[open] = member
        }
        map
    }

    val nextMilestone = RoomEntity.ROCKET_MILESTONES.firstOrNull { it > room.rocketCoins }
        ?: RoomEntity.ROCKET_MILESTONES.last()
    val rocketProgress = (room.rocketCoins.toFloat() / nextMilestone.toFloat()).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        CampfireNightBackdrop()

        Column(
            modifier = Modifier
                .widthIn(max = 660.dp)
                .align(Alignment.TopCenter)
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            // Top Room Header: Cover Avatar + Title + ID/Users | Settings, Forward/Invite, Power/Leave
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        border = BorderStroke(1.5.dp, Color(0xFF40C4FF)),
                        modifier = Modifier.size(42.dp)
                    ) {
                        RoomCoverView(
                            coverUri = room.coverUri,
                            contentDescription = stringResource(R.string.cd_room_cover),
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = room.name,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "ID:${room.roomId}",
                                fontSize = 11.5.sp,
                                color = Color(0xFFB0BEC5)
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Group,
                                    contentDescription = null,
                                    tint = Color(0xFFB0BEC5),
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = members.size.toString(),
                                    fontSize = 11.5.sp,
                                    color = Color(0xFFB0BEC5)
                                )
                            }
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = { showRoomSettingsDialog = true },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Hexagon,
                            contentDescription = "Room settings",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(
                        onClick = { showInviteDialog = true },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("invite_friends_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Reply,
                            contentDescription = stringResource(R.string.action_invite_friends),
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(
                        onClick = onLeaveRoom,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("leave_room_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PowerSettingsNew,
                            contentDescription = stringResource(R.string.action_leave_room),
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Second Pill Row: [Trophy Score >] [Mic Music >]  ......  [Genie +180]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = { showGiftSheet = true },
                        shape = RoundedCornerShape(50),
                        color = Color(0x45000000)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = Color(0xFFFFC107),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = KokRepository.formatMillions(room.rocketCoins),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = null,
                                tint = Color(0xFFB0BEC5),
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }

                    Surface(
                        onClick = onToggleGameMusic,
                        shape = RoundedCornerShape(50),
                        color = if (isGameMusicEnabled) Color(0x664A148C) else Color(0x45000000)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Mic,
                                contentDescription = null,
                                tint = Color(0xFFE040FB),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (isGameMusicEnabled) "Music On" else "Music",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White
                            )
                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = null,
                                tint = Color(0xFFB0BEC5),
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }

                // Floating Genie Lamp Bonus Badge (+180)
                Surface(
                    onClick = { showRewardDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0x66221840),
                    border = BorderStroke(1.dp, Color(0xFFFFD54F).copy(alpha = 0.7f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = "Daily Bonus",
                            tint = Color(0xFFFFD54F),
                            modifier = Modifier.size(18.dp)
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF7B1FA2)
                        ) {
                            Text(
                                text = "+180",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }

            // Mic Permission Banner if Denied
            AnimatedVisibility(visible = permissionDeniedBanner || !hasMicPermission) {
                Surface(
                    color = KokWarningAmber.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, KokWarningAmber.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Microphone permission needed for live voice.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = KokWarningAmber,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO) }) {
                            Text("Grant", color = KokNeonCyan)
                        }
                    }
                }
            }

            // Center Host Avatar + Warm Name Label
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 10.dp)
                    .clickable {
                        hostMember?.let { if (it.userId != currentUserId) selectedMemberForAction = it }
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                UserAvatarView(
                    username = room.ownerName,
                    avatarUri = room.ownerAvatarUri,
                    size = 60.dp,
                    isSpeaking = hostMember?.isSpeaking == true &&
                        !(hostMember.isMutedBySelf || hostMember.isMutedByHost) &&
                        animatedLevel > 0.05f
                )
                Text(
                    text = room.ownerName,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFD68C69),
                    maxLines = 1
                )
            }

            // 8 Circular Glass Mic Seats (1..8)
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .testTag("voice_seats_grid")
            ) {
                items(8, key = { it }) { seatIdx ->
                    val occupant = seatedBySlot[seatIdx]
                    if (occupant != null) {
                        CircularRoomMemberSeat(
                            seatNumber = seatIdx + 1,
                            member = occupant,
                            isSelf = occupant.userId == currentUserId,
                            onClick = {
                                if (occupant.userId != currentUserId) {
                                    selectedMemberForAction = occupant
                                }
                            }
                        )
                    } else {
                        CircularVacantRoomSeat(
                            seatNumber = seatIdx + 1,
                            onClick = { onSelectSeat(seatIdx) }
                        )
                    }
                }
            }

            // Lower Area: Floating Translucent Chat Bubbles on Left + Rocket & Mini Game Card on Right
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth(0.76f)
                        .padding(bottom = if (showChatComposer) 66.dp else 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // "All ^" collapsible tab pill
                    Surface(
                        onClick = { isChatExpanded = !isChatExpanded },
                        shape = RoundedCornerShape(50),
                        color = Color(0x55000000),
                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "All",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                            Icon(
                                imageVector = if (isChatExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                                contentDescription = "Toggle chat",
                                tint = Color(0xFFB0BEC5),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    AnimatedVisibility(visible = isChatExpanded) {
                        LazyColumn(
                            state = roomChatListState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(164.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            item(key = "welcome_notice") {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0x50000000)
                                ) {
                                    Text(
                                        text = "Welcome to KOK. Please respect each other and chat in a decent manner.",
                                        fontSize = 12.sp,
                                        color = Color(0xFFD6CE4B),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                    )
                                }
                            }

                            items(roomMessages, key = { it.id }) { msg ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0x50000000)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (msg.senderId != "SYSTEM") {
                                            UserAvatarView(username = msg.senderName, avatarUri = null, size = 18.dp)
                                        }
                                        Text(
                                            text = "${msg.senderName} ",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (msg.senderId == "SYSTEM") Color(0xFFD6CE4B) else Color(0xFFFFC107)
                                        )
                                        Text(
                                            text = msg.text,
                                            fontSize = 12.sp,
                                            color = Color.White,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Right Floating Rocket + Mini Greedy Games Card
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = if (showChatComposer) 66.dp else 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = { showGiftSheet = true },
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0x660B1726),
                        border = BorderStroke(1.dp, KokNeonCyan.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .width(72.dp)
                            .testTag("rocket_widget_button")
                    ) {
                        Column(
                            modifier = Modifier.padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.RocketLaunch,
                                contentDescription = "Rocket Level ${room.rocketLevel}",
                                tint = Color(0xFFE0E7FF),
                                modifier = Modifier.size(26.dp)
                            )
                            LinearProgressIndicator(
                                progress = { rocketProgress },
                                color = KokNeonCyan,
                                trackColor = Color(0xFF1F2D3D),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                            Text(
                                text = "Lv.${room.rocketLevel}",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = KokNeonCyan
                            )
                        }
                    }

                    // Mini Greedy Games Poster Preview Card
                    Surface(
                        onClick = { showGameDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF3E1F04),
                        border = BorderStroke(1.2.dp, Color(0xFFFFD54F)),
                        modifier = Modifier.size(width = 58.dp, height = 68.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF6B3908), Color(0xFF281203))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Filled.SportsEsports,
                                    contentDescription = "Greedy Games",
                                    tint = Color(0xFFFFE082),
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "GAMES",
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFFFF3C4)
                                )
                            }
                        }
                    }
                }

                // Expandable Chat Input Bar
                Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showChatComposer
                    ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xCC0A131E), RoundedCornerShape(16.dp))
                            .padding(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = chatInput,
                            onValueChange = { chatInput = it },
                            placeholder = { Text("Type in room chat...", color = KokTextMuted) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    if (chatInput.isNotBlank()) {
                                        onSendRoomMessage(chatInput)
                                        chatInput = ""
                                    }
                                }
                            ),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = KokNeonCyan,
                                unfocusedBorderColor = KokSurfaceBorder,
                                focusedContainerColor = KokSurfaceElevated,
                                unfocusedContainerColor = KokDeepNavy,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("room_chat_input")
                        )
                        IconButton(
                            onClick = {
                                if (chatInput.isNotBlank()) {
                                    onSendRoomMessage(chatInput)
                                    chatInput = ""
                                }
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(KokRoyalBlue)
                                .testTag("room_chat_send_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = stringResource(R.string.action_send),
                                tint = Color.White
                            )
                        }
                    }
                    }
                }

                // Animated Quick Emoji Bar
                Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showEmojiStrip && !showChatComposer
                    ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xCC0D1826),
                        border = BorderStroke(1.dp, KokSurfaceBorder),
                        modifier = Modifier.padding(bottom = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            listOf("🔥", "❤️", "👏", "🎉", "🚀", "💎").forEach { emoji ->
                                Text(
                                    text = emoji,
                                    fontSize = 20.sp,
                                    modifier = Modifier.clickable {
                                        onSendRoomMessage(emoji)
                                        showEmojiStrip = false
                                    }
                                )
                            }
                        }
                    }
                }
                }

                // Animated Flying Rocket when a Gift is Sent
                if (rocketFlyProgress.isRunning || rocketBannerText != null) {
                    val p = rocketFlyProgress.value
                    val riseY = (-240f * p).roundToInt()
                    val fade = if (p < 0.8f) 1f else ((1f - p) / 0.2f).coerceIn(0f, 1f)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 24.dp, bottom = 52.dp)
                            .offset { IntOffset(0, riseY) }
                            .alpha(fade)
                            .scale(1f + 0.35f * p)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = KokWarningAmber.copy(alpha = 0.25f),
                            border = BorderStroke(1.5.dp, KokNeonCyan),
                            modifier = Modifier.size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.RocketLaunch,
                                    contentDescription = "Rocket Launching",
                                    tint = KokWarningAmber,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                        rocketBannerText?.let { banner ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = KokElectricViolet,
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Text(
                                    text = banner,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Control Icon Row matching Screenshot:
            // [Chat]   [Envelope] [Speaker] [Mic] [Emoji] [4-Square] [Controller]   [3D Gift Box]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val hostLocked = selfMember?.isMutedByHost == true
                RoomCircleIconButton(
                    icon = Icons.AutoMirrored.Filled.Chat,
                    contentDescription = "Message",
                    active = showChatComposer,
                    onClick = {
                        showEmojiStrip = false
                        showChatComposer = !showChatComposer
                    },
                    modifier = Modifier.testTag("room_message_toggle_button")
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RoomCircleIconButton(
                        icon = Icons.Filled.MailOutline,
                        contentDescription = "Invite",
                        active = showInviteDialog,
                        onClick = { showInviteDialog = true }
                    )
                    RoomCircleIconButton(
                        icon = if (isSpeakerOn) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                        contentDescription = stringResource(R.string.cd_speaker_toggle),
                        active = isSpeakerOn,
                        onClick = onToggleSpeaker,
                        modifier = Modifier.testTag("speaker_toggle_button")
                    )
                    RoomCircleIconButton(
                        icon = if (isSelfMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                        contentDescription = if (isSelfMuted) "Unmute" else "Mute",
                        active = !isSelfMuted,
                        tintOverride = if (isSelfMuted) KokErrorCoral else Color.White,
                        onClick = {
                            if (!hasMicPermission) {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            } else if (!hostLocked) {
                                onToggleSelfMute(selfMember?.isMutedBySelf == true)
                            }
                        },
                        modifier = Modifier.testTag("mic_toggle_button")
                    )
                    RoomCircleIconButton(
                        icon = Icons.Filled.EmojiEmotions,
                        contentDescription = "Emoji",
                        active = showEmojiStrip,
                        onClick = {
                            showChatComposer = false
                            showEmojiStrip = !showEmojiStrip
                        }
                    )
                    RoomCircleIconButton(
                        icon = Icons.Filled.GridView,
                        contentDescription = "Rewards",
                        active = showRewardDialog,
                        onClick = { showRewardDialog = true }
                    )
                    RoomCircleIconButton(
                        icon = Icons.Filled.SportsEsports,
                        contentDescription = "Games",
                        active = showGameDialog,
                        onClick = { showGameDialog = true },
                        modifier = Modifier.testTag("room_game_button")
                    )
                }

                // Far Right Vibrant Gift Box Button
                Surface(
                    onClick = { showGiftSheet = true },
                    shape = CircleShape,
                    color = Color(0xFFFFB300),
                    border = BorderStroke(1.5.dp, Color(0xFFFFF59D)),
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("room_gift_box_button")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFFFF6D00), Color(0xFFFFC107))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CardGiftcard,
                            contentDescription = "Gift Box",
                            tint = Color.White,
                            modifier = Modifier.size(23.dp)
                        )
                    }
                }
            }
        }
    }

    if (showRoomSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showRoomSettingsDialog = false },
            containerColor = KokSurfaceCard,
            title = { Text(room.name, color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Room ID: ${room.roomId}", color = KokNeonCyan)
                    Text("Topic: ${room.topic} • ${room.category}", color = KokTextSecondary)
                    Text("Your Coins: ${KokRepository.formatMillions(currentUserCoins)}", color = KokWarningAmber)
                }
            },
            confirmButton = {
                TextButton(onClick = { showRoomSettingsDialog = false }) {
                    Text("Close", color = KokNeonCyan)
                }
            }
        )
    }

    if (showRewardDialog) {
        GameRewardDialog(
            currentCoins = currentUserCoins,
            onDismiss = { showRewardDialog = false },
            onClaimGameReward = { title, coinsWon ->
                onSendRoomMessage("won ${KokRepository.formatMillions(coinsWon)} in $title!")
            },
            onShareIcebreaker = { prompt ->
                onSendRoomMessage(prompt)
                showRewardDialog = false
            }
        )
    }

    selectedMemberForAction?.let { target ->
        MemberActionDialog(
            target = target,
            isCurrentUserAdmin = isCurrentUserAdmin,
            isCurrentUserOwner = isCurrentUserOwner,
            onDismiss = { selectedMemberForAction = null },
            onOpenUserProfile = onOpenUserProfile,
            onToggleHostMute = onToggleHostMute,
            onToggleAdminRole = onToggleAdminRole,
            onKickMember = onKickMember
        )
    }

    if (showInviteDialog) {
        InviteFriendsDialog(
            roomName = room.name,
            otherUsers = otherUsers,
            onDismiss = { showInviteDialog = false },
            onInviteUser = onInviteUser
        )
    }

    if (showGameDialog) {
        GreedyGamesRoomSheet(
            roomId = room.roomId,
            currentUserCoins = currentUserCoins,
            betHistory = greedyBetHistory,
            isGameMusicEnabled = isGameMusicEnabled,
            onToggleGameMusic = onToggleGameMusic,
            onStartGameMusic = onStartGameMusic,
            onStopGameMusic = onStopGameMusic,
            onDismiss = { showGameDialog = false },
            onResolveRound = onResolveGreedyRound,
            onResolveRocketCrash = onResolveRocketCrash
        )
    }

    if (showGiftSheet) {
        GiftBoxBottomSheet(
            room = room,
            currentUserCoins = currentUserCoins,
            members = members,
            onDismiss = { showGiftSheet = false },
            onSendGift = { gift, qty, recipient ->
                onSendGift(gift.name, gift.priceCoins, qty, recipient) { result ->
                    showGiftSheet = false
                    rocketBannerText = if (result.milestoneReached != null) {
                        "ROCKET LV.${result.newRocketLevel} LAUNCH!"
                    } else {
                        "${gift.name} ×$qty Rocket Boost!"
                    }
                    rocketLaunchTick += 1
                }
            }
        )
    }
}

@Composable
private fun CircularRoomMemberSeat(
    seatNumber: Int,
    member: RoomMemberEntity,
    isSelf: Boolean,
    onClick: () -> Unit
) {
    val muted = member.isMutedBySelf || member.isMutedByHost
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("seat_occupied_$seatNumber")
    ) {
        Box(contentAlignment = Alignment.BottomEnd) {
            UserAvatarView(
                username = member.username,
                avatarUri = member.avatarUri,
                size = 54.dp,
                isSpeaking = member.isSpeaking && !muted
            )
            Surface(
                shape = CircleShape,
                color = if (muted) KokErrorCoral else KokSuccessEmerald,
                modifier = Modifier.size(16.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (muted) Icons.Filled.MicOff else Icons.Filled.Mic,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(10.dp)
                    )
                }
            }
        }
        Text(
            text = if (isSelf) "You" else member.username,
            fontSize = 11.5.sp,
            color = Color(0xFFDCE4EE),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CircularVacantRoomSeat(
    seatNumber: Int,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("seat_vacant_$seatNumber")
    ) {
        Surface(
            shape = CircleShape,
            color = Color(0x22FFFFFF),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
            modifier = Modifier.size(54.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.Mic,
                    contentDescription = "Open Seat $seatNumber",
                    tint = Color.White.copy(alpha = 0.55f),
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Text(
            text = seatNumber.toString(),
            fontSize = 12.sp,
            color = Color(0xFFB4C3D4)
        )
    }
}

@Composable
private fun RoomCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tintOverride: Color? = null
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (active) Color(0x552979FF) else Color(0x50000000),
        modifier = modifier.size(38.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tintOverride ?: if (active) Color.White else Color(0xFFE0E6ED),
                modifier = Modifier.size(19.dp)
            )
        }
    }
}
