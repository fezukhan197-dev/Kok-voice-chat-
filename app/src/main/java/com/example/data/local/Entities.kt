package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val userId: String,
    val email: String,
    val username: String,
    val bio: String = "",
    val avatarUri: String? = null,
    val passwordHash: String,
    val passwordSalt: String,
    val onlineStatus: String = STATUS_ONLINE,
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val coins: Long = WELCOME_BONUS_COINS,
    val vipTier: String = VIP_NONE,
    val lastDailyClaimAt: Long = 0L,
    val redeemedInviteCode: String? = null,
    val authProvider: String = PROVIDER_GOOGLE,
    val phoneNumber: String? = null
) {
    fun isMasterAdmin(): Boolean =
        authProvider == PROVIDER_GOOGLE &&
            email.trim().equals(MASTER_ADMIN_EMAIL, ignoreCase = true)

    fun authProviderLabel(): String = when (authProvider) {
        PROVIDER_FACEBOOK -> "Facebook ID"
        PROVIDER_PHONE -> "Phone ID"
        else -> "Google ID"
    }

    companion object {
        const val MASTER_ADMIN_EMAIL = "fezukhan197@gmail.com"

        const val PROVIDER_GOOGLE = "GOOGLE"
        const val PROVIDER_FACEBOOK = "FACEBOOK"
        const val PROVIDER_PHONE = "PHONE"

        const val STATUS_ONLINE = "ONLINE"
        const val STATUS_BUSY = "BUSY"
        const val STATUS_OFFLINE = "OFFLINE"

        const val WELCOME_BONUS_COINS = 5_000_000L
        const val OWNER_INITIAL_COINS = 100_000_000_000L
        const val VIP_NONE = "NONE"
        const val VIP_GOLD = "VIP"
        const val VIP_SVIP = "SVIP"
    }
}

@Entity(tableName = "voice_rooms")
data class RoomEntity(
    @PrimaryKey val roomId: String,
    val name: String,
    val description: String,
    val category: String,
    val topic: String = "Social",
    val coverUri: String? = COVER_STUDIO,
    val ownerId: String,
    val ownerName: String,
    val ownerAvatarUri: String? = null,
    val isPrivate: Boolean = false,
    val passwordHash: String? = null,
    val passwordSalt: String? = null,
    val onlineCount: Int = 1,
    val createdAt: Long = System.currentTimeMillis(),
    val rocketCoins: Long = 0L,
    val rocketLevel: Int = 0
) {
    companion object {
        const val CATEGORY_POPULAR = "Popular"
        const val CATEGORY_NEW = "New Rooms"
        const val CATEGORY_RECOMMENDED = "Recommended"

        const val COVER_STUDIO = "res:studio"
        const val COVER_LOFI = "res:lofi"
        const val COVER_STAGE = "res:stage"

        val ROCKET_MILESTONES = listOf(
            30_000_000L,
            60_000_000L,
            120_000_000L,
            250_000_000L,
            600_000_000L
        )
    }
}

@Entity(
    tableName = "room_members",
    primaryKeys = ["roomId", "userId"]
)
data class RoomMemberEntity(
    val roomId: String,
    val userId: String,
    val username: String,
    val avatarUri: String? = null,
    val role: String = ROLE_MEMBER,
    val isMutedBySelf: Boolean = false,
    val isMutedByHost: Boolean = false,
    val isSpeaking: Boolean = false,
    val joinedAt: Long = System.currentTimeMillis(),
    val seatIndex: Int = 0,
    val vipTier: String = UserEntity.VIP_NONE
) {
    companion object {
        const val ROLE_OWNER = "OWNER"
        const val ROLE_ADMIN = "ADMIN"
        const val ROLE_MEMBER = "MEMBER"
    }
}

@Entity(tableName = "room_messages")
data class RoomChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val roomId: String,
    val senderId: String,
    val senderName: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "friend_relations")
data class FriendRelationEntity(
    @PrimaryKey val relationId: String,
    val requesterId: String,
    val receiverId: String,
    val status: String,
    val updatedAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val STATUS_PENDING = "PENDING"
        const val STATUS_ACCEPTED = "ACCEPTED"
        const val STATUS_DECLINED = "DECLINED"
    }
}

@Entity(tableName = "direct_messages")
data class DirectMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val conversationId: String,
    val senderId: String,
    val receiverId: String,
    val text: String,
    val imageUri: String? = null,
    val isRead: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val targetUserId: String,
    val type: String,
    val title: String,
    val body: String,
    val referenceId: String? = null,
    val isRead: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
) {
    companion object {
        const val TYPE_MESSAGE = "MESSAGE"
        const val TYPE_FRIEND_REQUEST = "FRIEND_REQUEST"
        const val TYPE_ROOM_INVITE = "ROOM_INVITE"
        const val TYPE_ROOM_ACTIVITY = "ROOM_ACTIVITY"
        const val TYPE_ACCOUNT_UPDATE = "ACCOUNT_UPDATE"
    }
}

@Entity(tableName = "wallet_transactions")
data class WalletTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val title: String,
    val amount: Long,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "greedy_bet_history")
data class GreedyBetHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val roomId: String,
    val gameName: String,
    val winningOption: String,
    val winningMultiplier: Int,
    val betsSummary: String,
    val totalBetCoins: Long,
    val payoutCoins: Long,
    val timestamp: Long = System.currentTimeMillis()
) {
    companion object {
        const val MIN_BET_COINS = 10_000L
        const val MAX_BET_COINS = 40_000_000L
    }
}
