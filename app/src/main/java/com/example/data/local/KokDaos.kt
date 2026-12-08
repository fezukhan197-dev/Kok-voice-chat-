package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    fun observeUserById(userId: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    suspend fun getUserById(userId: String): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE phoneNumber = :phoneNumber LIMIT 1")
    suspend fun getUserByPhone(phoneNumber: String): UserEntity?

    @Query("SELECT * FROM users WHERE userId != :excludeUserId ORDER BY createdAt DESC")
    fun observeOtherUsers(excludeUserId: String): Flow<List<UserEntity>>

    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun observeAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users")
    suspend fun getAllUsersList(): List<UserEntity>

    @Query("SELECT * FROM users WHERE userId LIKE '%' || :query || '%' OR LOWER(username) LIKE '%' || LOWER(:query) || '%' LIMIT 25")
    fun searchUsers(query: String): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserEntity)

    @Query("UPDATE users SET onlineStatus = :status WHERE userId = :userId")
    suspend fun updateOnlineStatus(userId: String, status: String)

    @Query("UPDATE users SET username = :username, bio = :bio, avatarUri = :avatarUri WHERE userId = :userId")
    suspend fun updateProfile(userId: String, username: String, bio: String, avatarUri: String?)

    @Query("UPDATE users SET passwordHash = :hash, passwordSalt = :salt WHERE userId = :userId")
    suspend fun updatePassword(userId: String, hash: String, salt: String)

    @Query("UPDATE users SET coins = coins + :delta WHERE userId = :userId")
    suspend fun adjustCoins(userId: String, delta: Long)

    @Query("UPDATE users SET coins = :newCoins WHERE userId = :userId")
    suspend fun setCoins(userId: String, newCoins: Long)

    @Query("UPDATE users SET coins = coins + :delta, lastDailyClaimAt = :claimTime WHERE userId = :userId")
    suspend fun claimDailyCoins(userId: String, delta: Long, claimTime: Long)

    @Query("UPDATE users SET vipTier = :vipTier WHERE userId = :userId")
    suspend fun updateVipTier(userId: String, vipTier: String)

    @Query("UPDATE users SET redeemedInviteCode = :inviteCode WHERE userId = :userId")
    suspend fun updateRedeemedInviteCode(userId: String, inviteCode: String)

    @Query("UPDATE users SET followersCount = followersCount + :delta WHERE userId = :userId")
    suspend fun adjustFollowersCount(userId: String, delta: Int)

    @Query("UPDATE users SET followingCount = followingCount + :delta WHERE userId = :userId")
    suspend fun adjustFollowingCount(userId: String, delta: Int)

    @Query("DELETE FROM users WHERE userId = :userId")
    suspend fun deleteUser(userId: String)
}

@Dao
interface RoomDao {
    @Query("SELECT * FROM voice_rooms ORDER BY onlineCount DESC, createdAt DESC")
    fun observeAllRooms(): Flow<List<RoomEntity>>

    @Query("SELECT * FROM voice_rooms WHERE roomId = :roomId LIMIT 1")
    fun observeRoomById(roomId: String): Flow<RoomEntity?>

    @Query("SELECT * FROM voice_rooms WHERE roomId = :roomId LIMIT 1")
    suspend fun getRoomById(roomId: String): RoomEntity?

    @Query("SELECT * FROM voice_rooms WHERE ownerId = :ownerId ORDER BY createdAt DESC")
    fun observeMyRooms(ownerId: String): Flow<List<RoomEntity>>

    @Query(
        """
        SELECT r.* FROM voice_rooms r
        INNER JOIN room_members m ON r.roomId = m.roomId
        WHERE m.userId = :userId
        ORDER BY m.joinedAt DESC
        """
    )
    fun observeJoinedRooms(userId: String): Flow<List<RoomEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoom(room: RoomEntity)

    @Query("UPDATE voice_rooms SET onlineCount = :count WHERE roomId = :roomId")
    suspend fun updateOnlineCount(roomId: String, count: Int)

    @Query("UPDATE voice_rooms SET rocketCoins = :rocketCoins, rocketLevel = :rocketLevel WHERE roomId = :roomId")
    suspend fun updateRocketProgress(roomId: String, rocketCoins: Long, rocketLevel: Int)

    @Query("DELETE FROM voice_rooms WHERE roomId = :roomId")
    suspend fun deleteRoom(roomId: String)

    @Query("SELECT * FROM room_members WHERE roomId = :roomId ORDER BY seatIndex ASC, joinedAt ASC")
    fun observeRoomMembers(roomId: String): Flow<List<RoomMemberEntity>>

    @Query("SELECT * FROM room_members WHERE roomId = :roomId")
    suspend fun getRoomMembersList(roomId: String): List<RoomMemberEntity>

    @Query("SELECT * FROM room_members WHERE roomId = :roomId AND userId = :userId LIMIT 1")
    suspend fun getMember(roomId: String, userId: String): RoomMemberEntity?

    @Query("SELECT COUNT(*) FROM room_members WHERE roomId = :roomId")
    suspend fun countMembers(roomId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMember(member: RoomMemberEntity)

    @Query("UPDATE room_members SET seatIndex = :seatIndex WHERE roomId = :roomId AND userId = :userId")
    suspend fun updateSeatIndex(roomId: String, userId: String, seatIndex: Int)

    @Query("UPDATE room_members SET vipTier = :vipTier WHERE userId = :userId")
    suspend fun updateMemberVipTier(userId: String, vipTier: String)

    @Query("UPDATE room_members SET isMutedBySelf = :muted WHERE roomId = :roomId AND userId = :userId")
    suspend fun setSelfMuted(roomId: String, userId: String, muted: Boolean)

    @Query("UPDATE room_members SET isMutedByHost = :muted WHERE roomId = :roomId AND userId = :userId")
    suspend fun setHostMuted(roomId: String, userId: String, muted: Boolean)

    @Query("UPDATE room_members SET isSpeaking = :speaking WHERE roomId = :roomId AND userId = :userId")
    suspend fun setSpeaking(roomId: String, userId: String, speaking: Boolean)

    @Query("UPDATE room_members SET role = :role WHERE roomId = :roomId AND userId = :userId")
    suspend fun setMemberRole(roomId: String, userId: String, role: String)

    @Query("DELETE FROM room_members WHERE roomId = :roomId AND userId = :userId")
    suspend fun removeMember(roomId: String, userId: String)

    @Query("SELECT * FROM room_messages WHERE roomId = :roomId ORDER BY timestamp ASC")
    fun observeRoomMessages(roomId: String): Flow<List<RoomChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoomMessage(message: RoomChatMessageEntity)
}

@Dao
interface SocialDao {
    @Query("SELECT * FROM friend_relations WHERE requesterId = :userId OR receiverId = :userId ORDER BY updatedAt DESC")
    fun observeRelationsForUser(userId: String): Flow<List<FriendRelationEntity>>

    @Query("SELECT * FROM friend_relations WHERE relationId = :relationId LIMIT 1")
    suspend fun getRelationById(relationId: String): FriendRelationEntity?

    @Query(
        """
        SELECT * FROM friend_relations
        WHERE (requesterId = :userA AND receiverId = :userB)
           OR (requesterId = :userB AND receiverId = :userA)
        LIMIT 1
        """
    )
    suspend fun getRelationBetween(userA: String, userB: String): FriendRelationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRelation(relation: FriendRelationEntity)

    @Query("SELECT * FROM direct_messages WHERE senderId = :userId OR receiverId = :userId ORDER BY timestamp DESC")
    fun observeAllMessagesForUser(userId: String): Flow<List<DirectMessageEntity>>

    @Query("SELECT * FROM direct_messages WHERE conversationId = :conversationId ORDER BY timestamp ASC")
    fun observeConversationMessages(conversationId: String): Flow<List<DirectMessageEntity>>

    @Query("SELECT COUNT(*) FROM direct_messages WHERE receiverId = :userId AND isRead = 0")
    fun observeUnreadMessageCount(userId: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDirectMessage(message: DirectMessageEntity)

    @Query("UPDATE direct_messages SET isRead = 1 WHERE conversationId = :conversationId AND receiverId = :userId AND isRead = 0")
    suspend fun markConversationRead(conversationId: String, userId: String)

    @Query("SELECT * FROM notifications WHERE targetUserId = :userId ORDER BY timestamp DESC")
    fun observeNotifications(userId: String): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM notifications WHERE targetUserId = :userId AND isRead = 0")
    fun observeUnreadNotificationCount(userId: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1 WHERE targetUserId = :userId")
    suspend fun markAllNotificationsRead(userId: String)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationRead(id: Long)

    @Query("SELECT * FROM wallet_transactions WHERE userId = :userId ORDER BY timestamp DESC LIMIT 40")
    fun observeWalletTransactions(userId: String): Flow<List<WalletTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWalletTransaction(tx: WalletTransactionEntity)

    @Query("SELECT * FROM greedy_bet_history WHERE userId = :userId ORDER BY timestamp DESC LIMIT 50")
    fun observeGreedyBetHistory(userId: String): Flow<List<GreedyBetHistoryEntity>>

    @Query("SELECT * FROM greedy_bet_history ORDER BY timestamp DESC LIMIT 100")
    fun observeAllGreedyBetHistory(): Flow<List<GreedyBetHistoryEntity>>

    @Query("DELETE FROM greedy_bet_history")
    suspend fun clearAllGreedyBetHistory()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGreedyBetHistory(entry: GreedyBetHistoryEntity)
}
