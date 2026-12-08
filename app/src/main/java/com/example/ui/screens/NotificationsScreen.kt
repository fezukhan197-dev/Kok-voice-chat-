package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.FriendRelationEntity
import com.example.data.local.NotificationEntity
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.KokElectricViolet
import com.example.ui.theme.KokErrorCoral
import com.example.ui.theme.KokGradients
import com.example.ui.theme.KokNeonCyan
import com.example.ui.theme.KokRoyalBlue
import com.example.ui.theme.KokSuccessEmerald
import com.example.ui.theme.KokSurfaceBorder
import com.example.ui.theme.KokSurfaceCard
import com.example.ui.theme.KokTextMuted
import com.example.ui.theme.KokTextSecondary
import com.example.ui.theme.KokWarningAmber

@Composable
fun NotificationsScreen(
    notifications: List<NotificationEntity>,
    relations: List<FriendRelationEntity>,
    onBack: () -> Unit,
    onMarkAllRead: () -> Unit,
    onMarkRead: (Long) -> Unit,
    onRespondFriendRequest: (String, Boolean) -> Unit,
    onOpenChat: (String) -> Unit,
    onJoinRoomFromInvite: (String) -> Unit
) {
    val relationMap = relations.associateBy { it.relationId }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(KokGradients.background)
            .safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 660.dp)
                .fillMaxSize()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("notifications_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = Color.White)
                    }
                    Text("Notifications", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                }
                if (notifications.any { !it.isRead }) {
                    TextButton(onClick = onMarkAllRead) {
                        Icon(Icons.Filled.DoneAll, contentDescription = null, tint = KokNeonCyan, modifier = Modifier.size(16.dp))
                        Text(" Read all", color = KokNeonCyan)
                    }
                }
            }

            if (notifications.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = KokSurfaceCard,
                    border = BorderStroke(1.dp, KokSurfaceBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.NotificationsNone, contentDescription = null, tint = KokNeonCyan, modifier = Modifier.size(38.dp))
                        Text("You're All Caught Up", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Text(
                            text = "New messages, friend requests, room invitations, and account updates appear here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = KokTextMuted
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(notifications, key = { it.id }) { notif ->
                        val (icon, tint) = when (notif.type) {
                            NotificationEntity.TYPE_MESSAGE -> Icons.AutoMirrored.Filled.Chat to KokNeonCyan
                            NotificationEntity.TYPE_FRIEND_REQUEST -> Icons.Filled.GroupAdd to KokElectricViolet
                            NotificationEntity.TYPE_ROOM_INVITE -> Icons.Filled.Mic to KokWarningAmber
                            NotificationEntity.TYPE_ROOM_ACTIVITY -> Icons.Filled.Campaign to KokRoyalBlue
                            else -> Icons.Filled.AccountCircle to KokSuccessEmerald
                        }

                        val pendingRelation = if (notif.type == NotificationEntity.TYPE_FRIEND_REQUEST && notif.referenceId != null) {
                            relationMap[notif.referenceId]?.takeIf { it.status == FriendRelationEntity.STATUS_PENDING }
                        } else null

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (notif.isRead) KokSurfaceCard else KokSurfaceCard.copy(alpha = 0.98f),
                            border = BorderStroke(
                                1.dp,
                                if (notif.isRead) KokSurfaceBorder else KokRoyalBlue.copy(alpha = 0.8f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable {
                                    onMarkRead(notif.id)
                                    when (notif.type) {
                                        NotificationEntity.TYPE_MESSAGE -> notif.referenceId?.let(onOpenChat)
                                        NotificationEntity.TYPE_ROOM_INVITE -> notif.referenceId?.let(onJoinRoomFromInvite)
                                    }
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = tint.copy(alpha = 0.18f),
                                        modifier = Modifier.size(42.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = notif.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = Color.White,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = formatRelativeTime(notif.timestamp),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = KokTextMuted
                                            )
                                        }
                                        Text(
                                            text = notif.body,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = KokTextSecondary
                                        )
                                    }
                                }

                                if (pendingRelation != null) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        TextButton(
                                            onClick = {
                                                onMarkRead(notif.id)
                                                onRespondFriendRequest(pendingRelation.relationId, false)
                                            }
                                        ) {
                                            Icon(Icons.Filled.Close, contentDescription = null, tint = KokErrorCoral, modifier = Modifier.size(16.dp))
                                            Text(" Decline", color = KokErrorCoral)
                                        }
                                        TextButton(
                                            onClick = {
                                                onMarkRead(notif.id)
                                                onRespondFriendRequest(pendingRelation.relationId, true)
                                            }
                                        ) {
                                            Icon(Icons.Filled.Check, contentDescription = null, tint = KokSuccessEmerald, modifier = Modifier.size(16.dp))
                                            Text(" Accept", color = KokSuccessEmerald)
                                        }
                                    }
                                } else if (notif.type == NotificationEntity.TYPE_ROOM_INVITE && !notif.referenceId.isNullOrBlank()) {
                                    TextButton(
                                        onClick = {
                                            onMarkRead(notif.id)
                                            onJoinRoomFromInvite(notif.referenceId)
                                        }
                                    ) {
                                        Text("Join Invited Room", color = KokNeonCyan)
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
