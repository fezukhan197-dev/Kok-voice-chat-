package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.FriendRelationEntity
import com.example.data.local.RoomEntity
import com.example.data.local.UserEntity
import com.example.data.local.WalletTransactionEntity
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.StatusPill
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
import com.example.util.MediaStorageHelper

@Composable
fun ProfileScreen(
    user: UserEntity?,
    myRooms: List<RoomEntity>,
    joinedRooms: List<RoomEntity>,
    relations: List<FriendRelationEntity>,
    otherUsers: List<UserEntity>,
    walletTransactions: List<WalletTransactionEntity>,
    unreadNotificationCount: Int,
    onUpdateOnlineStatus: (String) -> Unit,
    onUpdateProfile: (username: String, bio: String, avatarUri: String?, onDone: (Result<Unit>) -> Unit) -> Unit,
    onClaimDailyBonus: () -> Unit,
    onTopUpWalletCoins: (packageTitle: String, coins: Long) -> Unit,
    onPurchaseVip: (targetTier: String, costCoins: Long) -> Unit,
    onRedeemInviteCode: (code: String, onDone: (Result<Long>) -> Unit) -> Unit,
    onRespondFriendRequest: (relationId: String, accept: Boolean) -> Unit,
    onJoinRoom: (RoomEntity) -> Unit,
    onDeleteRoom: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onVerifyOwnerGoogleEmail: (
        email: String,
        onSuccess: (UserEntity) -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (user == null) return
    val context = LocalContext.current
    var showEditDialog by remember { mutableStateOf(false) }
    var showWalletSheet by remember { mutableStateOf(false) }
    var showInviteSheet by remember { mutableStateOf(false) }
    var showOwnerAdminVerifyDialog by remember { mutableStateOf(false) }
    var activeFeatureSheet by remember { mutableStateOf<ProfileFeatureSheetType?>(null) }
    var selectedLanguage by remember { mutableStateOf("English") }
    var selectedNameplate by remember { mutableStateOf("India Royal Gold") }
    var showRoomsAndPermissions by remember { mutableStateOf(false) }

    val pendingIncoming = remember(relations, user.userId) {
        relations.filter {
            it.receiverId == user.userId && it.status == FriendRelationEntity.STATUS_PENDING
        }
    }
    val usersById = remember(otherUsers) { otherUsers.associateBy { it.userId } }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0E2934),
                        Color(0xFF0A1424),
                        Color(0xFF060B15)
                    )
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 660.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Top Header: Avatar + Copper Username + India Flag + Gender + Copyable ID
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { showEditDialog = true }
                            .border(2.dp, Color(0xFFD99B4E), CircleShape)
                            .padding(2.dp)
                            .testTag("edit_profile_button")
                    ) {
                        UserAvatarView(
                            username = user.username,
                            avatarUri = user.avatarUri,
                            size = 74.dp,
                            onlineStatus = user.onlineStatus
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = user.username.uppercase(),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp
                                ),
                                color = Color(0xFFD88D63),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Text(
                                text = "🇮🇳",
                                fontSize = 18.sp
                            )
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF1CB5E0),
                                modifier = Modifier.size(20.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Male,
                                        contentDescription = "Gender",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            if (user.isMasterAdmin()) {
                                StatusPill(
                                    text = "OWNER",
                                    containerColor = KokWarningAmber.copy(alpha = 0.24f),
                                    contentColor = KokWarningAmber
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("KOK User ID", user.userId))
                                    onShowMessage("Copied User ID ${user.userId}")
                                }
                                .padding(vertical = 2.dp)
                        ) {
                            Text(
                                text = "ID:${user.userId}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF7D8C9E)
                            )
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = "Copy User ID",
                                tint = Color(0xFF8C9BB0),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Row {
                            IconButton(
                                onClick = onOpenNotifications,
                                modifier = Modifier.size(40.dp).testTag("profile_notifications_button")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (unreadNotificationCount > 0) {
                                            Badge(containerColor = KokErrorCoral) {
                                                Text(unreadNotificationCount.toString(), color = Color.White)
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Notifications,
                                        contentDescription = stringResource(R.string.cd_notifications),
                                        tint = Color(0xFFB4C2D6),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = { showEditDialog = true },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "Edit Profile",
                                    tint = Color(0xFFB4C2D6),
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 2. Follow / Fans / like message 3-Column Stats Row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    ProfileStatItem(count = user.followingCount.toString(), label = "Follow")
                    ProfileStatItem(count = user.followersCount.toString(), label = "Fans")
                    ProfileStatItem(count = unreadNotificationCount.toString(), label = "like message")
                }
            }

            // 3. 4-Icon Quick Feature Card (Wallet, Aristocracy, Medal, Store)
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF101B2D).copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, Color(0xFF1F3047)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileQuickGridTile(
                            kind = 0,
                            label = "Wallet",
                            onClick = { showWalletSheet = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_wallet_card")
                        )
                        ProfileQuickGridTile(
                            kind = 1,
                            label = "Aristocracy",
                            onClick = { activeFeatureSheet = ProfileFeatureSheetType.ARISTOCRACY },
                            modifier = Modifier.weight(1f)
                        )
                        ProfileQuickGridTile(
                            kind = 2,
                            label = "Medal",
                            onClick = { activeFeatureSheet = ProfileFeatureSheetType.MEDAL },
                            modifier = Modifier.weight(1f)
                        )
                        ProfileQuickGridTile(
                            kind = 3,
                            label = "Store",
                            onClick = { activeFeatureSheet = ProfileFeatureSheetType.STORE },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 4. Metallic SVIP Banner with Protruding 3D S-SVIP Emblem
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .testTag("profile_vip_svip_card")
                ) {
                    Surface(
                        onClick = { activeFeatureSheet = ProfileFeatureSheetType.SVIP },
                        shape = RoundedCornerShape(14.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.2.dp, Color(0xFFB58643)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(74.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFF563612),
                                        Color(0xFF9C6B32),
                                        Color(0xFF42270B)
                                    )
                                )
                            )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 18.dp, end = 92.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "SVIP",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 19.sp
                                ),
                                color = Color(0xFFFFF3CC)
                            )
                            Text(
                                text = "Unlock More Privileges",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                color = Color(0xFFE7C28D)
                            )
                        }
                    }

                    SvipEmblemCrest(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 10.dp)
                            .offset(y = (-6).dp)
                    )
                }
            }

            // 5. Metallic Level Banner with Protruding 3D Gold Shield Emblem
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                ) {
                    Surface(
                        onClick = { activeFeatureSheet = ProfileFeatureSheetType.LEVEL },
                        shape = RoundedCornerShape(14.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.2.dp, Color(0xFF557396)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(74.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFF172D4A),
                                        Color(0xFF33547D),
                                        Color(0xFF0E1B2D)
                                    )
                                )
                            )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 18.dp, end = 92.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Level",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 19.sp
                                ),
                                color = Color(0xFFFFEFC2)
                            )
                            Text(
                                text = "Unlock More Privileges",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                color = Color(0xFFCBD9EC)
                            )
                        }
                    }

                    LevelEmblemShield(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 10.dp)
                            .offset(y = (-6).dp)
                    )
                }
            }

            // 6. Clean Menu List Matching Screenshots 1 & 2 Order
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    ProfileMenuActionRow(
                        icon = Icons.Filled.BookmarkAdd,
                        iconTint = Color(0xFFFF8C42),
                        title = "Invite get coins",
                        onClick = { showInviteSheet = true },
                        modifier = Modifier.testTag("profile_invite_friends_card")
                    )
                    ProfileMenuActionRow(
                        icon = Icons.Filled.ShoppingBag,
                        iconTint = Color(0xFF00C2A8),
                        title = "Prop Warehouse",
                        onClick = { activeFeatureSheet = ProfileFeatureSheetType.PROP_WAREHOUSE }
                    )
                    ProfileMenuActionRow(
                        icon = Icons.Filled.Favorite,
                        iconTint = Color(0xFF9C4DFF),
                        title = "Love House",
                        onClick = { activeFeatureSheet = ProfileFeatureSheetType.LOVE_HOUSE }
                    )
                    ProfileMenuActionRow(
                        icon = Icons.Filled.MonitorHeart,
                        iconTint = Color(0xFFFF4081),
                        title = "CP Level",
                        onClick = { activeFeatureSheet = ProfileFeatureSheetType.CP_LEVEL }
                    )
                    ProfileMenuActionRow(
                        icon = Icons.Filled.Groups,
                        iconTint = Color(0xFFFF7828),
                        title = "Family",
                        onClick = { activeFeatureSheet = ProfileFeatureSheetType.FAMILY }
                    )
                    ProfileMenuActionRow(
                        icon = Icons.Filled.AccountBalance,
                        iconTint = Color(0xFFD69A1D),
                        title = "Collection Hall",
                        onClick = { activeFeatureSheet = ProfileFeatureSheetType.COLLECTION_HALL }
                    )
                    ProfileMenuActionRow(
                        icon = Icons.Filled.Shield,
                        iconTint = Color(0xFF3E8CFF),
                        title = "Nameplate",
                        onClick = { activeFeatureSheet = ProfileFeatureSheetType.NAMEPLATE }
                    )

                    if (user.isMasterAdmin()) {
                        ProfileMenuActionRow(
                            icon = Icons.Filled.AdminPanelSettings,
                            iconTint = KokWarningAmber,
                            title = "Master Admin Panel",
                            trailingBadge = "OWNER",
                            onClick = onOpenAdminPanel,
                            modifier = Modifier.testTag("open_admin_panel_card")
                        )
                    } else {
                        ProfileMenuActionRow(
                            icon = Icons.Filled.Lock,
                            iconTint = KokWarningAmber,
                            title = "Master Admin Panel",
                            trailingBadge = "OWNER ONLY",
                            onClick = { showOwnerAdminVerifyDialog = true },
                            modifier = Modifier.testTag("open_admin_panel_locked_card")
                        )
                    }

                    HorizontalDivider(
                        color = Color(0xFF152236),
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    ProfileMenuActionRow(
                        icon = Icons.Filled.HeadsetMic,
                        iconTint = Color(0xFF8392A7),
                        title = "Customer service",
                        offlinePill = true,
                        onClick = { activeFeatureSheet = ProfileFeatureSheetType.CUSTOMER_SERVICE }
                    )
                    ProfileMenuActionRow(
                        icon = Icons.Filled.Language,
                        iconTint = Color(0xFF8392A7),
                        title = "Language",
                        trailingBadge = selectedLanguage,
                        onClick = { activeFeatureSheet = ProfileFeatureSheetType.LANGUAGE }
                    )
                    ProfileMenuActionRow(
                        icon = Icons.Filled.RateReview,
                        iconTint = Color(0xFF8392A7),
                        title = "Feedback",
                        onClick = { activeFeatureSheet = ProfileFeatureSheetType.FEEDBACK }
                    )
                    ProfileMenuActionRow(
                        icon = Icons.Filled.Settings,
                        iconTint = Color(0xFF8392A7),
                        title = "Settings",
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("profile_settings_button")
                    )
                }
            }

            // 7. Pending Friend Requests (shown when incoming requests exist)
            if (pendingIncoming.isNotEmpty()) {
                item {
                    Text(
                        text = "Friend Requests (${pendingIncoming.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }
                items(pendingIncoming, key = { it.relationId }) { req ->
                    val sender = usersById[req.requesterId]
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF101B2D),
                        border = BorderStroke(1.dp, KokSurfaceBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            UserAvatarView(
                                username = sender?.username ?: req.requesterId,
                                avatarUri = sender?.avatarUri,
                                size = 44.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = sender?.username ?: "User ${req.requesterId}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = "ID: ${req.requesterId}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = KokNeonCyan
                                )
                            }
                            IconButton(
                                onClick = { onRespondFriendRequest(req.relationId, false) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(KokErrorCoral.copy(alpha = 0.2f))
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Decline", tint = KokErrorCoral)
                            }
                            IconButton(
                                onClick = { onRespondFriendRequest(req.relationId, true) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(KokSuccessEmerald.copy(alpha = 0.2f))
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = "Accept", tint = KokSuccessEmerald)
                            }
                        }
                    }
                }
            }

            // 8. Expandable Rooms, Online Status & Permissions Footer
            item {
                Surface(
                    onClick = { showRoomsAndPermissions = !showRoomsAndPermissions },
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF0E1727),
                    border = BorderStroke(1.dp, Color(0xFF1D2C44)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "My Rooms (${myRooms.size}) • Joined (${joinedRooms.size}) • Permissions",
                            style = MaterialTheme.typography.labelLarge,
                            color = KokTextSecondary
                        )
                        Icon(
                            imageVector = if (showRoomsAndPermissions) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = "Toggle Rooms and Permissions",
                            tint = KokTextSecondary
                        )
                    }
                }
            }

            if (showRoomsAndPermissions) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            UserEntity.STATUS_ONLINE to "Online",
                            UserEntity.STATUS_BUSY to "Busy",
                            UserEntity.STATUS_OFFLINE to "Invisible"
                        ).forEach { (status, label) ->
                            val selected = user.onlineStatus == status
                            Surface(
                                onClick = { onUpdateOnlineStatus(status) },
                                shape = RoundedCornerShape(50),
                                color = if (selected) KokRoyalBlue else KokDeepNavy,
                                border = BorderStroke(1.dp, if (selected) KokNeonCyan else KokSurfaceBorder)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) Color.White else KokTextSecondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                items(myRooms, key = { "my_${it.roomId}" }) { room ->
                    ProfileRoomRow(
                        room = room,
                        canDelete = true,
                        onJoin = { onJoinRoom(room) },
                        onDelete = { onDeleteRoom(room.roomId) }
                    )
                }

                items(joinedRooms, key = { "joined_${it.roomId}" }) { room ->
                    ProfileRoomRow(
                        room = room,
                        canDelete = false,
                        onJoin = { onJoinRoom(room) },
                        onDelete = {}
                    )
                }

                item {
                    ProfileAppPermissionsCard(
                        onOpenSettings = onOpenSettings,
                        onShowMessage = onShowMessage
                    )
                }
            }
        }
    }

    if (showEditDialog) {
        EditProfileDialog(
            user = user,
            onDismiss = { showEditDialog = false },
            onSave = { newName, newBio, newAvatar ->
                onUpdateProfile(newName, newBio, newAvatar) { res ->
                    res.onSuccess {
                        showEditDialog = false
                        onShowMessage("Profile updated!")
                    }.onFailure {
                        onShowMessage(it.message ?: "Could not update profile.")
                    }
                }
            }
        )
    }

    if (showWalletSheet) {
        WalletRechargeBottomSheet(
            user = user,
            transactions = walletTransactions,
            onDismiss = { showWalletSheet = false },
            onClaimDailyBonus = onClaimDailyBonus,
            onTopUpPackage = onTopUpWalletCoins
        )
    }

    if (showInviteSheet) {
        InviteFriendsBottomSheet(
            user = user,
            myInviteCode = "KOK-${user.userId}",
            onDismiss = { showInviteSheet = false },
            onRedeemInviteCode = onRedeemInviteCode,
            onShowMessage = onShowMessage
        )
    }

    activeFeatureSheet?.let { sheetType ->
        ProfileFeatureDetailSheet(
            sheetType = sheetType,
            user = user,
            currentLanguage = selectedLanguage,
            activeNameplate = selectedNameplate,
            onSelectLanguage = { selectedLanguage = it },
            onSelectNameplate = { selectedNameplate = it },
            onPurchaseVip = onPurchaseVip,
            onShowMessage = onShowMessage,
            onDismiss = { activeFeatureSheet = null }
        )
    }

    if (showOwnerAdminVerifyDialog) {
        OwnerAdminVerifyDialog(
            onDismiss = { showOwnerAdminVerifyDialog = false },
            onVerifyGoogleEmail = onVerifyOwnerGoogleEmail,
            onOwnerVerified = onOpenAdminPanel
        )
    }
}

@Composable
private fun ProfileQuickGridTile(
    kind: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ProfileQuickActionArtwork(kind = kind)
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
            color = Color(0xFFE3EAF4),
            maxLines = 1
        )
    }
}

@Composable
private fun ProfileMenuActionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    trailingBadge: String? = null,
    offlinePill: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = Color(0xFFEAF0F8),
            modifier = Modifier.weight(1f)
        )
        if (offlinePill) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFFF2F5FA)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFA0AEC0))
                    )
                    Text(
                        text = "Offline",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color(0xFF4A5568)
                    )
                }
            }
        } else if (!trailingBadge.isNullOrBlank()) {
            StatusPill(
                text = trailingBadge,
                containerColor = KokRoyalBlue.copy(alpha = 0.25f),
                contentColor = KokNeonCyan
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = Color(0xFF6B7B90),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun ProfileStatItem(count: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp),
            color = Color.White
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color(0xFF7D8C9E)
        )
    }
}

@Composable
private fun ProfileRoomRow(
    room: RoomEntity,
    canDelete: Boolean,
    onJoin: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = KokSurfaceCard,
        border = BorderStroke(1.dp, KokSurfaceBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onJoin)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(room.name, style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text("${room.roomId} • ${room.onlineCount} online", style = MaterialTheme.typography.labelSmall, color = KokNeonCyan)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onJoin) {
                    Text("Enter", color = KokNeonCyan)
                }
                if (canDelete) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete room", tint = KokErrorCoral)
                    }
                }
            }
        }
    }
}

@Composable
private fun EditProfileDialog(
    user: UserEntity,
    onDismiss: () -> Unit,
    onSave: (String, String, String?) -> Unit
) {
    val context = LocalContext.current
    var username by remember { mutableStateOf(user.username) }
    var bio by remember { mutableStateOf(user.bio) }
    var avatarUri by remember { mutableStateOf(user.avatarUri) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            avatarUri = MediaStorageHelper.persistPickedImage(context, uri, prefix = "avatar")
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = KokSurfaceCard,
        title = { Text("Edit Profile") },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                    contentAlignment = Alignment.BottomEnd
                ) {
                    UserAvatarView(username = username.ifBlank { "K" }, avatarUri = avatarUri, size = 76.dp)
                    Surface(
                        shape = CircleShape,
                        color = KokRoyalBlue,
                        modifier = Modifier.size(26.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.AddAPhoto, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                    }
                }

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("Bio") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(username, bio, avatarUri) }) {
                Text("Save", color = KokNeonCyan)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = KokTextSecondary)
            }
        }
    )
}

@Composable
fun UserProfileDetailScreen(
    targetUser: UserEntity?,
    currentUserId: String,
    relations: List<FriendRelationEntity>,
    onBack: () -> Unit,
    onSendFriendRequest: (String) -> Unit,
    onStartChat: (String) -> Unit
) {
    val relation = remember(relations, currentUserId, targetUser?.userId) {
        if (targetUser == null) null
        else relations.firstOrNull {
            (it.requesterId == currentUserId && it.receiverId == targetUser.userId) ||
                (it.requesterId == targetUser.userId && it.receiverId == currentUserId)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(KokGradients.background)
            .safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = Color.White)
                }
                Text("User Profile", style = MaterialTheme.typography.headlineMedium, color = Color.White)
            }

            if (targetUser == null) {
                Text("User not found.", color = KokTextMuted)
            } else {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = KokSurfaceCard,
                    border = BorderStroke(1.dp, KokSurfaceBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        UserAvatarView(
                            username = targetUser.username,
                            avatarUri = targetUser.avatarUri,
                            size = 92.dp,
                            onlineStatus = targetUser.onlineStatus
                        )
                        Text(targetUser.username, style = MaterialTheme.typography.headlineMedium, color = Color.White)
                        StatusPill(
                            text = "ID: ${targetUser.userId}",
                            containerColor = KokSurfaceElevated,
                            contentColor = KokNeonCyan
                        )
                        Text(
                            text = targetUser.bio.ifBlank { "KOK Voice Chat member" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = KokTextSecondary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ProfileStatItem(targetUser.followersCount.toString(), "Followers")
                            ProfileStatItem(targetUser.followingCount.toString(), "Following")
                        }

                        if (targetUser.userId != currentUserId) {
                            val isFriend = relation?.status == FriendRelationEntity.STATUS_ACCEPTED
                            val isPending = relation?.status == FriendRelationEntity.STATUS_PENDING
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Surface(
                                    onClick = { if (!isFriend && !isPending) onSendFriendRequest(targetUser.userId) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isFriend) KokSuccessEmerald.copy(alpha = 0.2f) else KokSurfaceElevated,
                                    border = BorderStroke(1.dp, if (isFriend) KokSuccessEmerald else KokSurfaceBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isFriend) Icons.Filled.Check else Icons.Filled.PersonAdd,
                                            contentDescription = null,
                                            tint = if (isFriend) KokSuccessEmerald else Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = when {
                                                isFriend -> "Friends"
                                                isPending -> "Pending"
                                                else -> "Add Friend"
                                            },
                                            color = if (isFriend) KokSuccessEmerald else Color.White
                                        )
                                    }
                                }

                                GradientPrimaryButton(
                                    onClick = { onStartChat(targetUser.userId) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Message", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    user: UserEntity?,
    noiseGateEnabled: Boolean,
    highQualityAudioEnabled: Boolean,
    systemNotificationsEnabled: Boolean,
    onToggleNoiseGate: (Boolean) -> Unit,
    onToggleHighQualityAudio: (Boolean) -> Unit,
    onToggleSystemNotifications: (Boolean) -> Unit,
    onOpenAdminPanel: () -> Unit,
    onVerifyOwnerGoogleEmail: (
        email: String,
        onSuccess: (UserEntity) -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit,
    onBack: () -> Unit
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showOwnerAdminVerifyDialog by remember { mutableStateOf(false) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onToggleSystemNotifications(granted)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(KokGradients.background)
            .safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = Color.White)
                }
                Text("Settings & Account", style = MaterialTheme.typography.headlineMedium, color = Color.White)
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = KokSurfaceCard,
                    border = BorderStroke(1.dp, KokSurfaceBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Voice & Audio", style = MaterialTheme.typography.titleMedium, color = KokNeonCyan)
                        SettingSwitchRow(
                            title = "Voice Noise Gate",
                            subtitle = "Filter low ambient noise during mic capture",
                            checked = noiseGateEnabled,
                            onCheckedChange = onToggleNoiseGate
                        )
                        SettingSwitchRow(
                            title = "Studio Voice Processing",
                            subtitle = "Optimize voice communication routing",
                            checked = highQualityAudioEnabled,
                            onCheckedChange = onToggleHighQualityAudio
                        )
                        SettingSwitchRow(
                            title = "System Notifications",
                            subtitle = "Show alerts for messages, invites & friend requests",
                            checked = systemNotificationsEnabled,
                            onCheckedChange = { enable ->
                                if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onToggleSystemNotifications(enable)
                                }
                            }
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = KokSurfaceCard,
                    border = BorderStroke(1.dp, KokSurfaceBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Account Management", style = MaterialTheme.typography.titleMedium, color = KokNeonCyan)
                        if (user != null) {
                            val handleLabel = user.phoneNumber ?: user.email.removePrefix("fb:")
                            Text(
                                text = "${user.authProviderLabel()}: ${user.username} ($handleLabel)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = KokTextSecondary
                            )
                        }

                        val isOwner = user?.isMasterAdmin() == true
                        Surface(
                            onClick = {
                                if (isOwner) onOpenAdminPanel() else showOwnerAdminVerifyDialog = true
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = KokWarningAmber.copy(alpha = if (isOwner) 0.16f else 0.10f),
                            border = BorderStroke(1.dp, KokWarningAmber.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_admin_panel_card")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (isOwner) Icons.Filled.AdminPanelSettings else Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = KokWarningAmber
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isOwner) "Open Master Admin Panel" else "Owner Admin Panel (Locked)",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Text(
                                        text = if (isOwner) {
                                            "Verified Owner Google ID active"
                                        } else {
                                            "Sign in with your phone's Owner Google ID to open"
                                        },
                                        color = KokTextSecondary,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                StatusPill(
                                    text = if (isOwner) "OWNER" else "VERIFY",
                                    containerColor = KokWarningAmber.copy(alpha = 0.22f),
                                    contentColor = KokWarningAmber
                                )
                            }
                        }

                        Surface(
                            onClick = onSignOut,
                            shape = RoundedCornerShape(14.dp),
                            color = KokSurfaceElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sign_out_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = KokWarningAmber)
                                Text("Sign Out / Switch Account", color = KokWarningAmber, style = MaterialTheme.typography.labelLarge)
                            }
                        }

                        Surface(
                            onClick = { showDeleteConfirm = true },
                            shape = RoundedCornerShape(14.dp),
                            color = KokErrorCoral.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, KokErrorCoral.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = KokErrorCoral)
                                Text("Delete Account", color = KokErrorCoral, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showOwnerAdminVerifyDialog) {
        OwnerAdminVerifyDialog(
            onDismiss = { showOwnerAdminVerifyDialog = false },
            onVerifyGoogleEmail = onVerifyOwnerGoogleEmail,
            onOwnerVerified = onOpenAdminPanel
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = KokSurfaceCard,
            title = { Text("Delete Account?") },
            text = { Text("This permanently deletes your local KOK Voice Chat account.", color = KokTextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    onDeleteAccount()
                }) {
                    Text("Delete", color = KokErrorCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel", color = KokTextSecondary)
                }
            }
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = Color.White)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = KokTextMuted)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
