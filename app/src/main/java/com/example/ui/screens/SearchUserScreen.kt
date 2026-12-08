package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.FriendRelationEntity
import com.example.data.local.UserEntity
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.UserAvatarView
import com.example.ui.theme.KokGradients
import com.example.ui.theme.KokNeonCyan
import com.example.ui.theme.KokRoyalBlue
import com.example.ui.theme.KokSuccessEmerald
import com.example.ui.theme.KokSurfaceBorder
import com.example.ui.theme.KokSurfaceCard
import com.example.ui.theme.KokSurfaceElevated
import com.example.ui.theme.KokTextMuted
import com.example.ui.theme.KokTextSecondary
import kotlinx.coroutines.flow.Flow

@Composable
fun SearchUserScreen(
    currentUserId: String,
    relations: List<FriendRelationEntity>,
    searchUsersFlowProvider: (String) -> Flow<List<UserEntity>>,
    onBack: () -> Unit,
    onOpenUserProfile: (String) -> Unit,
    onSendFriendRequest: (String) -> Unit,
    onStartChat: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val searchFlow = remember(query) { searchUsersFlowProvider(query.trim()) }
    val results by searchFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val filtered = remember(results, currentUserId) {
        results.filter { it.userId != currentUserId }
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
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("search_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = Color.White
                    )
                }
                Text(
                    text = "Search User by ID",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Enter unique User ID or username...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = KokNeonCyan) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = KokNeonCyan,
                    unfocusedBorderColor = KokSurfaceBorder,
                    focusedContainerColor = KokSurfaceElevated,
                    unfocusedContainerColor = KokSurfaceCard
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("search_id_input")
            )

            Spacer(modifier = Modifier.height(14.dp))

            if (filtered.isEmpty()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = KokSurfaceCard,
                    border = BorderStroke(1.dp, KokSurfaceBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = KokNeonCyan,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = if (query.isBlank()) "Find Friends by User ID" else "No Matching User Found",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            text = if (query.isBlank()) {
                                "Enter another registered user's unique 8-digit ID or username to view their profile, send a friend request, or start a private chat."
                            } else {
                                "Double-check the User ID or create another account in Profile -> Switch Account to test multi-user messaging."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = KokTextMuted
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtered, key = { it.userId }) { user ->
                        val relation = relations.firstOrNull {
                            (it.requesterId == currentUserId && it.receiverId == user.userId) ||
                                (it.requesterId == user.userId && it.receiverId == currentUserId)
                        }
                        UserLookupCard(
                            user = user,
                            relationStatus = relation?.status,
                            onCardClick = { onOpenUserProfile(user.userId) },
                            onAddFriendClick = { onSendFriendRequest(user.userId) },
                            onMessageClick = { onStartChat(user.userId) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UserLookupCard(
    user: UserEntity,
    relationStatus: String?,
    onCardClick: () -> Unit,
    onAddFriendClick: () -> Unit,
    onMessageClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = KokSurfaceCard,
        border = BorderStroke(1.dp, KokSurfaceBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                UserAvatarView(
                    username = user.username,
                    avatarUri = user.avatarUri,
                    size = 54.dp,
                    onlineStatus = user.onlineStatus
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user.username,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Text(
                        text = "ID: ${user.userId}",
                        style = MaterialTheme.typography.labelSmall,
                        color = KokNeonCyan
                    )
                    if (user.bio.isNotBlank()) {
                        Text(
                            text = user.bio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = KokTextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val isFriend = relationStatus == FriendRelationEntity.STATUS_ACCEPTED
                val isPending = relationStatus == FriendRelationEntity.STATUS_PENDING
                Surface(
                    onClick = { if (!isFriend && !isPending) onAddFriendClick() },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isFriend) KokSuccessEmerald.copy(alpha = 0.2f) else KokSurfaceElevated,
                    border = BorderStroke(
                        1.dp,
                        if (isFriend) KokSuccessEmerald else KokSurfaceBorder
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("friend_request_${user.userId}")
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
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isFriend) KokSuccessEmerald else Color.White
                        )
                    }
                }

                GradientPrimaryButton(
                    onClick = onMessageClick,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("message_user_${user.userId}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Chat,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Message", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
