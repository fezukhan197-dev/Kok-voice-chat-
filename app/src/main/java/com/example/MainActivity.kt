package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.KokViewModel
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CreateRoomScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MessagesListScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PrivateChatScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchUserScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.UserProfileDetailScreen
import com.example.ui.screens.VoiceRoomScreen
import com.example.ui.theme.KokDeepNavy
import com.example.ui.theme.KokErrorCoral
import com.example.ui.theme.KokNeonCyan
import com.example.ui.theme.KokRoyalBlue
import com.example.ui.theme.KokTextMuted
import com.example.ui.theme.KokVoiceChatTheme

object KokRoutes {
    const val SPLASH = "splash"
    const val AUTH = "auth"
    const val HOME = "home"
    const val MESSAGES = "messages"
    const val PROFILE = "profile"
    const val CREATE_ROOM = "create_room"
    const val SEARCH_USER = "search_user"
    const val NOTIFICATIONS = "notifications"
    const val SETTINGS = "settings"
    const val ADMIN_PANEL = "admin_panel"
    const val VOICE_ROOM = "voice_room/{roomId}"
    const val PRIVATE_CHAT = "private_chat/{userId}"
    const val USER_DETAIL = "user_detail/{userId}"

    fun voiceRoom(roomId: String) = "voice_room/$roomId"
    fun privateChat(userId: String) = "private_chat/$userId"
    fun userDetail(userId: String) = "user_detail/$userId"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KokVoiceChatTheme {
                KokVoiceChatApp()
            }
        }
    }
}

@Composable
fun KokVoiceChatApp(
    viewModel: KokViewModel = viewModel()
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val isSessionLoaded by viewModel.isSessionLoaded.collectAsStateWithLifecycle()
    val currentUserId by viewModel.currentUserId.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val allRooms by viewModel.allRooms.collectAsStateWithLifecycle()
    val myRooms by viewModel.myRooms.collectAsStateWithLifecycle()
    val joinedRooms by viewModel.joinedRooms.collectAsStateWithLifecycle()
    val otherUsers by viewModel.otherUsers.collectAsStateWithLifecycle()
    val relations by viewModel.friendRelations.collectAsStateWithLifecycle()
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    val unreadMessageCount by viewModel.unreadMessageCount.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val unreadNotificationCount by viewModel.unreadNotificationCount.collectAsStateWithLifecycle()
    val walletTransactions by viewModel.walletTransactions.collectAsStateWithLifecycle()
    val greedyBetHistory by viewModel.greedyBetHistory.collectAsStateWithLifecycle()
    val noiseGateEnabled by viewModel.noiseGateEnabled.collectAsStateWithLifecycle()
    val systemNotificationsEnabled by viewModel.systemNotificationsEnabled.collectAsStateWithLifecycle()
    val highQualityAudioEnabled by viewModel.highQualityAudioEnabled.collectAsStateWithLifecycle()
    val micLevel by viewModel.audioEngine.micLevel.collectAsStateWithLifecycle()
    val isSpeakerOn by viewModel.audioEngine.isSpeakerOn.collectAsStateWithLifecycle()
    val isGameMusicEnabled by viewModel.audioEngine.isGameMusicEnabled.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val allUsersForAdmin by viewModel.allUsersForAdmin.collectAsStateWithLifecycle()
    val allGreedyHistoryForAdmin by viewModel.allGreedyHistoryForAdmin.collectAsStateWithLifecycle()
    val phoneOtpChallenge by viewModel.phoneOtpChallenge.collectAsStateWithLifecycle()

    LaunchedEffect(statusBanner) {
        statusBanner?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in setOf(
        KokRoutes.HOME,
        KokRoutes.MESSAGES,
        KokRoutes.PROFILE
    )

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = KokDeepNavy,
                    tonalElevation = androidx.compose.ui.unit.Dp(0f)
                ) {
                    NavigationBarItem(
                        selected = currentRoute == KokRoutes.HOME,
                        onClick = {
                            navController.navigate(KokRoutes.HOME) {
                                popUpTo(KokRoutes.HOME) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentRoute == KokRoutes.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                                contentDescription = stringResource(R.string.nav_home)
                            )
                        },
                        label = { Text(stringResource(R.string.nav_home)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = KokNeonCyan,
                            selectedTextColor = KokNeonCyan,
                            indicatorColor = KokRoyalBlue.copy(alpha = 0.25f),
                            unselectedIconColor = KokTextMuted,
                            unselectedTextColor = KokTextMuted
                        ),
                        modifier = Modifier.testTag("bottom_nav_home")
                    )

                    NavigationBarItem(
                        selected = currentRoute == KokRoutes.MESSAGES,
                        onClick = {
                            navController.navigate(KokRoutes.MESSAGES) {
                                popUpTo(KokRoutes.HOME) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (unreadMessageCount > 0) {
                                        Badge(containerColor = KokErrorCoral) {
                                            Text(unreadMessageCount.toString(), color = Color.White)
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (currentRoute == KokRoutes.MESSAGES) {
                                        Icons.AutoMirrored.Filled.Chat
                                    } else {
                                        Icons.AutoMirrored.Outlined.Chat
                                    },
                                    contentDescription = stringResource(R.string.nav_messages)
                                )
                            }
                        },
                        label = { Text(stringResource(R.string.nav_messages)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = KokNeonCyan,
                            selectedTextColor = KokNeonCyan,
                            indicatorColor = KokRoyalBlue.copy(alpha = 0.25f),
                            unselectedIconColor = KokTextMuted,
                            unselectedTextColor = KokTextMuted
                        ),
                        modifier = Modifier.testTag("bottom_nav_messages")
                    )

                    NavigationBarItem(
                        selected = currentRoute == KokRoutes.PROFILE,
                        onClick = {
                            navController.navigate(KokRoutes.PROFILE) {
                                popUpTo(KokRoutes.HOME) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentRoute == KokRoutes.PROFILE) Icons.Filled.Person else Icons.Outlined.Person,
                                contentDescription = stringResource(R.string.nav_profile)
                            )
                        },
                        label = { Text(stringResource(R.string.nav_profile)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = KokNeonCyan,
                            selectedTextColor = KokNeonCyan,
                            indicatorColor = KokRoyalBlue.copy(alpha = 0.25f),
                            unselectedIconColor = KokTextMuted,
                            unselectedTextColor = KokTextMuted
                        ),
                        modifier = Modifier.testTag("bottom_nav_profile")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = KokRoutes.SPLASH
            ) {
                composable(KokRoutes.SPLASH) {
                    SplashScreen(
                        isSessionLoaded = isSessionLoaded,
                        onFinished = {
                            val target = if (currentUserId.isNullOrBlank()) KokRoutes.AUTH else KokRoutes.HOME
                            navController.navigate(target) {
                                popUpTo(KokRoutes.SPLASH) { inclusive = true }
                            }
                        }
                    )
                }

                composable(KokRoutes.AUTH) {
                    AuthScreen(
                        phoneOtpChallenge = phoneOtpChallenge,
                        onGoogleEmailSignIn = viewModel::signInWithGoogleEmail,
                        onFacebookSignIn = viewModel::signInWithFacebook,
                        onRequestPhoneOtp = viewModel::requestPhoneOtp,
                        onVerifyPhoneOtp = viewModel::verifyPhoneOtp,
                        onClearPhoneOtp = viewModel::clearPhoneOtp,
                        onAuthenticated = {
                            navController.navigate(KokRoutes.HOME) {
                                popUpTo(KokRoutes.AUTH) { inclusive = true }
                            }
                        }
                    )
                }

                composable(KokRoutes.HOME) {
                    HomeScreen(
                        currentUserId = currentUserId.orEmpty(),
                        rooms = allRooms,
                        unreadNotificationCount = unreadNotificationCount,
                        onCreateRoomClick = { navController.navigate(KokRoutes.CREATE_ROOM) },
                        onSearchIdClick = { navController.navigate(KokRoutes.SEARCH_USER) },
                        onNotificationsClick = { navController.navigate(KokRoutes.NOTIFICATIONS) },
                        onJoinRoom = { roomId, pwd, onSuccess, onError ->
                            viewModel.joinRoom(roomId, pwd, { onSuccess() }, onError)
                        },
                        onRoomEntered = { roomId ->
                            navController.navigate(KokRoutes.voiceRoom(roomId))
                        },
                        onShowMessage = viewModel::showBanner
                    )
                }

                composable(KokRoutes.MESSAGES) {
                    MessagesListScreen(
                        currentUserId = currentUserId.orEmpty(),
                        conversations = conversations,
                        otherUsers = otherUsers,
                        relations = relations,
                        onSearchIdClick = { navController.navigate(KokRoutes.SEARCH_USER) },
                        onOpenChat = { userId -> navController.navigate(KokRoutes.privateChat(userId)) },
                        onOpenUserProfile = { userId -> navController.navigate(KokRoutes.userDetail(userId)) }
                    )
                }

                composable(KokRoutes.PROFILE) {
                    ProfileScreen(
                        user = currentUser,
                        myRooms = myRooms,
                        joinedRooms = joinedRooms,
                        relations = relations,
                        otherUsers = otherUsers,
                        walletTransactions = walletTransactions,
                        unreadNotificationCount = unreadNotificationCount,
                        onUpdateOnlineStatus = viewModel::updateOnlineStatus,
                        onUpdateProfile = viewModel::updateProfile,
                        onClaimDailyBonus = viewModel::claimDailyWalletBonus,
                        onTopUpWalletCoins = viewModel::topUpWalletCoins,
                        onPurchaseVip = viewModel::purchaseVipTier,
                        onRedeemInviteCode = viewModel::redeemInviteCode,
                        onRespondFriendRequest = viewModel::respondToFriendRequest,
                        onJoinRoom = { room ->
                            viewModel.joinRoom(
                                roomId = room.roomId,
                                onSuccess = { navController.navigate(KokRoutes.voiceRoom(room.roomId)) },
                                onError = { viewModel.showBanner(it) }
                            )
                        },
                        onDeleteRoom = viewModel::deleteRoom,
                        onOpenSettings = { navController.navigate(KokRoutes.SETTINGS) },
                        onOpenNotifications = { navController.navigate(KokRoutes.NOTIFICATIONS) },
                        onOpenAdminPanel = { navController.navigate(KokRoutes.ADMIN_PANEL) },
                        onVerifyOwnerGoogleEmail = viewModel::signInWithGoogleEmail,
                        onShowMessage = viewModel::showBanner
                    )
                }

                composable(KokRoutes.CREATE_ROOM) {
                    CreateRoomScreen(
                        onBack = { navController.popBackStack() },
                        onCreateRoom = viewModel::createRoom,
                        onCreated = {
                            navController.popBackStack()
                        }
                    )
                }

                composable(KokRoutes.SEARCH_USER) {
                    SearchUserScreen(
                        currentUserId = currentUserId.orEmpty(),
                        relations = relations,
                        searchUsersFlowProvider = viewModel::searchUsers,
                        onBack = { navController.popBackStack() },
                        onOpenUserProfile = { uid -> navController.navigate(KokRoutes.userDetail(uid)) },
                        onSendFriendRequest = viewModel::sendFriendRequest,
                        onStartChat = { uid -> navController.navigate(KokRoutes.privateChat(uid)) }
                    )
                }

                composable(KokRoutes.NOTIFICATIONS) {
                    NotificationsScreen(
                        notifications = notifications,
                        relations = relations,
                        onBack = { navController.popBackStack() },
                        onMarkAllRead = viewModel::markAllNotificationsRead,
                        onMarkRead = viewModel::markNotificationRead,
                        onRespondFriendRequest = viewModel::respondToFriendRequest,
                        onOpenChat = { uid -> navController.navigate(KokRoutes.privateChat(uid)) },
                        onJoinRoomFromInvite = { roomId ->
                            viewModel.joinRoom(
                                roomId = roomId,
                                onSuccess = { navController.navigate(KokRoutes.voiceRoom(roomId)) },
                                onError = { viewModel.showBanner(it) }
                            )
                        }
                    )
                }

                composable(KokRoutes.SETTINGS) {
                    SettingsScreen(
                        user = currentUser,
                        noiseGateEnabled = noiseGateEnabled,
                        highQualityAudioEnabled = highQualityAudioEnabled,
                        systemNotificationsEnabled = systemNotificationsEnabled,
                        onToggleNoiseGate = viewModel::setNoiseGateEnabled,
                        onToggleHighQualityAudio = viewModel::setHighQualityAudioEnabled,
                        onToggleSystemNotifications = viewModel::setSystemNotificationsEnabled,
                        onOpenAdminPanel = { navController.navigate(KokRoutes.ADMIN_PANEL) },
                        onVerifyOwnerGoogleEmail = viewModel::signInWithGoogleEmail,
                        onSignOut = {
                            viewModel.signOut()
                            navController.navigate(KokRoutes.AUTH) {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                        onDeleteAccount = {
                            viewModel.deleteAccount {
                                navController.navigate(KokRoutes.AUTH) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(KokRoutes.ADMIN_PANEL) {
                    AdminPanelScreen(
                        currentUser = currentUser,
                        allUsers = allUsersForAdmin,
                        allRooms = allRooms,
                        allGreedyHistory = allGreedyHistoryForAdmin,
                        onBack = { navController.popBackStack() },
                        onAdjustUserCoins = viewModel::adminAdjustUserCoins,
                        onSetUserVip = viewModel::adminSetUserVip,
                        onBoostRoomRocket = viewModel::adminBoostRoomRocket,
                        onResetRoomRocket = viewModel::adminResetRoomRocket,
                        onCloseRoom = viewModel::adminCloseRoom,
                        onAdminEnterRoom = { roomId ->
                            viewModel.joinRoom(
                                roomId = roomId,
                                onSuccess = { navController.navigate(KokRoutes.voiceRoom(roomId)) },
                                onError = { viewModel.showBanner(it) },
                                bypassPasswordAsAdmin = true
                            )
                        },
                        onSendBroadcast = viewModel::adminSendGlobalBroadcast,
                        onClearGreedyHistory = viewModel::adminClearGreedyHistory
                    )
                }

                composable(
                    route = KokRoutes.VOICE_ROOM,
                    arguments = listOf(navArgument("roomId") { type = NavType.StringType })
                ) { entry ->
                    val roomId = entry.arguments?.getString("roomId").orEmpty()
                    val roomFlow = remember(roomId) { viewModel.observeRoom(roomId) }
                    val membersFlow = remember(roomId) { viewModel.observeRoomMembers(roomId) }
                    val messagesFlow = remember(roomId) { viewModel.observeRoomMessages(roomId) }
                    val room by roomFlow.collectAsStateWithLifecycle(initialValue = null)
                    val members by membersFlow.collectAsStateWithLifecycle(initialValue = emptyList())
                    val roomMessages by messagesFlow.collectAsStateWithLifecycle(initialValue = emptyList())

                    VoiceRoomScreen(
                        room = room,
                        currentUserId = currentUserId.orEmpty(),
                        currentUserCoins = currentUser?.coins ?: 0L,
                        members = members,
                        roomMessages = roomMessages,
                        otherUsers = otherUsers,
                        greedyBetHistory = greedyBetHistory,
                        micLevel = micLevel,
                        isSpeakerOn = isSpeakerOn,
                        isGameMusicEnabled = isGameMusicEnabled,
                        onEnterAudioSession = { unmuted -> viewModel.enterAudioSession(roomId, unmuted) },
                        onToggleSelfMute = { currentlyMuted -> viewModel.toggleSelfMute(roomId, currentlyMuted) },
                        onToggleSpeaker = viewModel::toggleSpeaker,
                        onToggleGameMusic = { viewModel.toggleGameMusic(playWhenEnabled = true) },
                        onStartGameMusic = viewModel::startGameMusic,
                        onStopGameMusic = viewModel::stopGameMusic,
                        onSelectSeat = { seatIdx -> viewModel.moveToSeat(roomId, seatIdx) },
                        onToggleHostMute = { targetId -> viewModel.toggleHostMuteMember(roomId, targetId) },
                        onToggleAdminRole = { targetId -> viewModel.toggleAdminRole(roomId, targetId) },
                        onKickMember = { targetId -> viewModel.kickMember(roomId, targetId) },
                        onInviteUser = { targetId -> viewModel.inviteUserToRoom(roomId, targetId) },
                        onSendRoomMessage = { text -> viewModel.sendRoomChatMessage(roomId, text) },
                        onSendGift = { giftName, unitCost, qty, recipient, onResult ->
                            viewModel.sendRoomGift(roomId, giftName, unitCost, qty, recipient, onResult)
                        },
                        onResolveGreedyRound = { gameName, bets, winOpt, winMult, onOutcome ->
                            viewModel.resolveGreedyRound(roomId, gameName, bets, winOpt, winMult, onOutcome)
                        },
                        onResolveRocketCrash = { b1, c1, b2, c2, crashedAt, onOutcome ->
                            viewModel.resolveRocketCrashRound(roomId, b1, c1, b2, c2, crashedAt, onOutcome)
                        },
                        onOpenUserProfile = { uid -> navController.navigate(KokRoutes.userDetail(uid)) },
                        onLeaveRoom = {
                            viewModel.leaveRoom(roomId)
                            navController.popBackStack()
                        }
                    )
                }

                composable(
                    route = KokRoutes.PRIVATE_CHAT,
                    arguments = listOf(navArgument("userId") { type = NavType.StringType })
                ) { entry ->
                    val otherUserId = entry.arguments?.getString("userId").orEmpty()
                    val otherUserFlow = remember(otherUserId) { viewModel.observeUser(otherUserId) }
                    val conversationFlow = remember(otherUserId, currentUserId) { viewModel.observeConversation(otherUserId) }
                    val otherUser by otherUserFlow.collectAsStateWithLifecycle(initialValue = null)
                    val messages by conversationFlow.collectAsStateWithLifecycle(initialValue = emptyList())

                    PrivateChatScreen(
                        currentUserId = currentUserId.orEmpty(),
                        otherUser = otherUser,
                        messages = messages,
                        onBack = { navController.popBackStack() },
                        onOpenProfile = { uid -> navController.navigate(KokRoutes.userDetail(uid)) },
                        onMarkRead = { viewModel.markConversationRead(otherUserId) },
                        onSendMessage = { text, img ->
                            viewModel.sendDirectMessage(otherUserId, text, img)
                        }
                    )
                }

                composable(
                    route = KokRoutes.USER_DETAIL,
                    arguments = listOf(navArgument("userId") { type = NavType.StringType })
                ) { entry ->
                    val userId = entry.arguments?.getString("userId").orEmpty()
                    val targetUserFlow = remember(userId) { viewModel.observeUser(userId) }
                    val targetUser by targetUserFlow.collectAsStateWithLifecycle(initialValue = null)

                    UserProfileDetailScreen(
                        targetUser = targetUser,
                        currentUserId = currentUserId.orEmpty(),
                        relations = relations,
                        onBack = { navController.popBackStack() },
                        onSendFriendRequest = viewModel::sendFriendRequest,
                        onStartChat = { uid -> navController.navigate(KokRoutes.privateChat(uid)) }
                    )
                }
            }
        }
    }
}
