package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.DirectMessageEntity
import com.example.data.local.FriendRelationEntity
import com.example.data.local.UserEntity
import com.example.ui.ConversationSummary
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.UserAvatarView
import com.example.ui.components.formatClockTime
import com.example.ui.components.formatRelativeTime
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
import com.example.util.MediaStorageHelper

@Composable
fun MessagesListScreen(
    currentUserId: String,
    conversations: List<ConversationSummary>,
    otherUsers: List<UserEntity>,
    relations: List<FriendRelationEntity>,
    onSearchIdClick: () -> Unit,
    onOpenChat: (String) -> Unit,
    onOpenUserProfile: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val acceptedFriendIds = remember(relations, currentUserId) {
        relations.filter { it.status == FriendRelationEntity.STATUS_ACCEPTED }
            .map { if (it.requesterId == currentUserId) it.receiverId else it.requesterId }
            .toSet()
    }
    val friends = remember(otherUsers, acceptedFriendIds) {
        otherUsers.filter { it.userId in acceptedFriendIds }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(KokGradients.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 660.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Messages",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White
                        )
                        Text(
                            text = "Private 1-to-1 chats & media sharing",
                            style = MaterialTheme.typography.bodyMedium,
                            color = KokTextSecondary
                        )
                    }
                    Surface(
                        onClick = onSearchIdClick,
                        shape = RoundedCornerShape(14.dp),
                        color = KokSurfaceElevated,
                        border = BorderStroke(1.dp, KokSurfaceBorder),
                        modifier = Modifier.testTag("messages_search_id_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = stringResource(R.string.action_search_id),
                                tint = KokNeonCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Text("Search ID", style = MaterialTheme.typography.labelLarge, color = Color.White)
                        }
                    }
                }
            }

            if (friends.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Friends",
                            style = MaterialTheme.typography.labelLarge,
                            color = KokTextSecondary
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(friends, key = { "friend_${it.userId}" }) { friend ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onOpenChat(friend.userId) }
                                        .padding(4.dp)
                                ) {
                                    UserAvatarView(
                                        username = friend.username,
                                        avatarUri = friend.avatarUri,
                                        size = 54.dp,
                                        onlineStatus = friend.onlineStatus
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = friend.username,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (conversations.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = KokSurfaceCard,
                        border = BorderStroke(1.dp, KokSurfaceBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                contentDescription = null,
                                tint = KokNeonCyan,
                                modifier = Modifier.size(38.dp)
                            )
                            Text(
                                text = "No Conversations Yet",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Text(
                                text = "Search a user by their unique ID to view their profile, add them as a friend, or start a private chat.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = KokTextMuted
                            )
                            GradientPrimaryButton(onClick = onSearchIdClick) {
                                Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Search User by ID", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            } else {
                items(conversations, key = { it.otherUser.userId }) { summary ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = KokSurfaceCard,
                        border = BorderStroke(1.dp, KokSurfaceBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenChat(summary.otherUser.userId) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onOpenUserProfile(summary.otherUser.userId) }
                            ) {
                                UserAvatarView(
                                    username = summary.otherUser.username,
                                    avatarUri = summary.otherUser.avatarUri,
                                    size = 52.dp,
                                    onlineStatus = summary.otherUser.onlineStatus
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = summary.otherUser.username,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = formatRelativeTime(summary.lastMessage.timestamp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = KokTextMuted
                                    )
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val previewText = when {
                                        summary.lastMessage.text.isNotBlank() -> summary.lastMessage.text
                                        !summary.lastMessage.imageUri.isNullOrBlank() -> "Photo attachment"
                                        else -> ""
                                    }
                                    Text(
                                        text = previewText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (summary.unreadCount > 0) Color.White else KokTextSecondary,
                                        fontWeight = if (summary.unreadCount > 0) FontWeight.SemiBold else FontWeight.Normal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (summary.unreadCount > 0) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Badge(containerColor = KokRoyalBlue) {
                                            Text(summary.unreadCount.toString(), color = Color.White)
                                        }
                                    }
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
fun PrivateChatScreen(
    currentUserId: String,
    otherUser: UserEntity?,
    messages: List<DirectMessageEntity>,
    onBack: () -> Unit,
    onOpenProfile: (String) -> Unit,
    onMarkRead: () -> Unit,
    onSendMessage: (text: String, imageUri: String?) -> Unit
) {
    val context = LocalContext.current
    var text by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val saved = MediaStorageHelper.persistPickedImage(context, uri, prefix = "chat")
            if (saved != null) {
                onSendMessage(text, saved)
                text = ""
            }
        }
    }

    LaunchedEffect(messages.size, otherUser?.userId) {
        onMarkRead()
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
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
                .widthIn(max = 660.dp)
                .fillMaxSize()
        ) {
            // Chat Header
            Surface(
                color = KokSurfaceCard,
                border = BorderStroke(1.dp, KokSurfaceBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("chat_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = Color.White
                        )
                    }

                    if (otherUser != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onOpenProfile(otherUser.userId) }
                                .padding(4.dp)
                        ) {
                            UserAvatarView(
                                username = otherUser.username,
                                avatarUri = otherUser.avatarUri,
                                size = 42.dp,
                                onlineStatus = otherUser.onlineStatus
                            )
                            Column {
                                Text(
                                    text = otherUser.username,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = "${otherUser.onlineStatus} • ID: ${otherUser.userId}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (otherUser.onlineStatus == UserEntity.STATUS_ONLINE) KokSuccessEmerald else KokTextMuted
                                )
                            }
                        }
                    }
                }
            }

            // Messages Stream
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Send a message or photo to start chatting!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = KokTextMuted
                            )
                        }
                    }
                } else {
                    items(messages, key = { it.id }) { msg ->
                        val isMine = msg.senderId == currentUserId
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                        ) {
                            Surface(
                                shape = RoundedCornerShape(
                                    topStart = 18.dp,
                                    topEnd = 18.dp,
                                    bottomStart = if (isMine) 18.dp else 4.dp,
                                    bottomEnd = if (isMine) 4.dp else 18.dp
                                ),
                                color = if (isMine) KokRoyalBlue else KokSurfaceCard,
                                border = if (isMine) null else BorderStroke(1.dp, KokSurfaceBorder),
                                modifier = Modifier.widthIn(max = 280.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (!msg.imageUri.isNullOrBlank()) {
                                        AsyncImage(
                                            model = msg.imageUri,
                                            contentDescription = "Shared photo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(170.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                        )
                                    }
                                    if (msg.text.isNotBlank()) {
                                        Text(
                                            text = msg.text,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = Color.White
                                        )
                                    }
                                    Text(
                                        text = formatClockTime(msg.timestamp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isMine) Color.White.copy(alpha = 0.78f) else KokTextMuted,
                                        modifier = Modifier.align(Alignment.End)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Composer Bar
            Surface(
                color = KokSurfaceCard,
                border = BorderStroke(1.dp, KokSurfaceBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = {
                            imagePicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("chat_pick_image_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddPhotoAlternate,
                            contentDescription = stringResource(R.string.cd_pick_image),
                            tint = KokNeonCyan
                        )
                    }

                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        placeholder = { Text("Write a message...") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = KokRoyalBlue,
                            unfocusedBorderColor = KokSurfaceBorder,
                            focusedContainerColor = KokSurfaceElevated,
                            unfocusedContainerColor = KokDeepNavy
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_message_input")
                    )

                    IconButton(
                        onClick = {
                            if (text.isNotBlank()) {
                                onSendMessage(text, null)
                                text = ""
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(KokElectricViolet)
                            .testTag("chat_send_button")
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
    }
}
