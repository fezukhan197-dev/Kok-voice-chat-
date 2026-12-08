package com.example.data.repository

import com.example.data.local.DirectMessageEntity
import com.example.data.local.FriendRelationEntity
import com.example.data.local.GreedyBetHistoryEntity
import com.example.data.local.KokDatabase
import com.example.data.local.NotificationEntity
import com.example.data.local.RoomChatMessageEntity
import com.example.data.local.RoomEntity
import com.example.data.local.RoomMemberEntity
import com.example.data.local.UserEntity
import com.example.data.local.WalletTransactionEntity
import com.example.data.preferences.SessionPreferences
import com.example.notifications.KokNotificationManager
import com.example.util.SecurityHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode
import java.util.Locale
import kotlin.math.roundToInt

data class GiftSendResult(
    val newRocketCoins: Long,
    val newRocketLevel: Int,
    val milestoneReached: Long?,
    val bonusAwarded: Long
)

data class GreedyRoundOutcome(
    val gameName: String,
    val winningOption: String,
    val winningMultiplier: Int,
    val totalBetCoins: Long,
    val payoutCoins: Long,
    val netCoins: Long
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class KokRepository(
    private val db: KokDatabase,
    private val prefs: SessionPreferences,
    private val notificationManager: KokNotificationManager
) {
    private val userDao = db.userDao()
    private val roomDao = db.roomDao()
    private val socialDao = db.socialDao()

    val currentUserIdFlow: Flow<String?> = prefs.currentUserId
    val noiseGateFlow: Flow<Boolean> = prefs.noiseGateEnabled
    val systemNotificationsFlow: Flow<Boolean> = prefs.systemNotificationsEnabled
    val highQualityAudioFlow: Flow<Boolean> = prefs.highQualityAudioEnabled

    val currentUserFlow: Flow<UserEntity?> = currentUserIdFlow.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) flowOf(null) else userDao.observeUserById(uid)
    }

    val allRoomsFlow: Flow<List<RoomEntity>> = roomDao.observeAllRooms()

    val myRoomsFlow: Flow<List<RoomEntity>> = currentUserIdFlow.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) flowOf(emptyList()) else roomDao.observeMyRooms(uid)
    }

    val joinedRoomsFlow: Flow<List<RoomEntity>> = currentUserIdFlow.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) flowOf(emptyList()) else roomDao.observeJoinedRooms(uid)
    }

    val otherUsersFlow: Flow<List<UserEntity>> = currentUserIdFlow.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) flowOf(emptyList()) else userDao.observeOtherUsers(uid)
    }

    val friendRelationsFlow: Flow<List<FriendRelationEntity>> = currentUserIdFlow.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) flowOf(emptyList()) else socialDao.observeRelationsForUser(uid)
    }

    val allDirectMessagesFlow: Flow<List<DirectMessageEntity>> = currentUserIdFlow.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) flowOf(emptyList()) else socialDao.observeAllMessagesForUser(uid)
    }

    val unreadMessageCountFlow: Flow<Int> = currentUserIdFlow.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) flowOf(0) else socialDao.observeUnreadMessageCount(uid)
    }

    val notificationsFlow: Flow<List<NotificationEntity>> = currentUserIdFlow.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) flowOf(emptyList()) else socialDao.observeNotifications(uid)
    }

    val unreadNotificationCountFlow: Flow<Int> = currentUserIdFlow.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) flowOf(0) else socialDao.observeUnreadNotificationCount(uid)
    }

    val walletTransactionsFlow: Flow<List<WalletTransactionEntity>> = currentUserIdFlow.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) flowOf(emptyList()) else socialDao.observeWalletTransactions(uid)
    }

    val greedyBetHistoryFlow: Flow<List<GreedyBetHistoryEntity>> = currentUserIdFlow.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) flowOf(emptyList()) else socialDao.observeGreedyBetHistory(uid)
    }

    val allUsersForAdminFlow: Flow<List<UserEntity>> = currentUserFlow.flatMapLatest { user ->
        if (user?.isMasterAdmin() == true) userDao.observeAllUsers() else flowOf(emptyList())
    }

    val allGreedyHistoryForAdminFlow: Flow<List<GreedyBetHistoryEntity>> = currentUserFlow.flatMapLatest { user ->
        if (user?.isMasterAdmin() == true) socialDao.observeAllGreedyBetHistory() else flowOf(emptyList())
    }

    fun observeUser(userId: String): Flow<UserEntity?> = userDao.observeUserById(userId)
    fun searchUsers(query: String): Flow<List<UserEntity>> = userDao.searchUsers(query)
    fun observeRoom(roomId: String): Flow<RoomEntity?> = roomDao.observeRoomById(roomId)
    fun observeRoomMembers(roomId: String): Flow<List<RoomMemberEntity>> = roomDao.observeRoomMembers(roomId)
    fun observeRoomMessages(roomId: String): Flow<List<RoomChatMessageEntity>> = roomDao.observeRoomMessages(roomId)

    fun observeConversation(userA: String, userB: String): Flow<List<DirectMessageEntity>> {
        val convId = SecurityHelper.conversationIdFor(userA, userB)
        return socialDao.observeConversationMessages(convId)
    }

    suspend fun quickCreateId(
        username: String,
        bio: String = "",
        avatarUri: String? = null
    ): Result<UserEntity> {
        val cleanName = username.trim()
        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("Please enter a username (at least 2 characters)."))
        }
        var candidateId = SecurityHelper.generateUniqueUserId()
        while (userDao.getUserById(candidateId) != null) {
            candidateId = SecurityHelper.generateUniqueUserId()
        }
        val salt = SecurityHelper.generateSalt()
        val hash = SecurityHelper.hashPassword(candidateId, salt)
        val user = UserEntity(
            userId = candidateId,
            email = "id_$candidateId@kok.local",
            username = cleanName,
            bio = bio.trim().ifBlank { "Hey! I'm hanging out on KOK VOICE CHAT." },
            avatarUri = avatarUri,
            passwordHash = hash,
            passwordSalt = salt,
            onlineStatus = UserEntity.STATUS_ONLINE,
            coins = UserEntity.WELCOME_BONUS_COINS
        )
        userDao.upsertUser(user)
        socialDao.insertWalletTransaction(
            WalletTransactionEntity(
                userId = user.userId,
                title = "Welcome Bonus (5M Coins)",
                amount = UserEntity.WELCOME_BONUS_COINS
            )
        )
        prefs.setCurrentUserId(user.userId)
        postNotification(
            targetUserId = user.userId,
            type = NotificationEntity.TYPE_ACCOUNT_UPDATE,
            title = "Welcome Bonus: 5M Coins!",
            body = "Your User ID is ${user.userId} and 5 Million free coins have been added to your Wallet.",
            referenceId = user.userId
        )
        return Result.success(user)
    }

    suspend fun registerUser(
        email: String,
        password: String,
        username: String,
        bio: String,
        avatarUri: String?
    ): Result<UserEntity> {
        val cleanIdentifier = email.trim()
        val cleanName = username.trim()
        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("Username must be at least 2 characters."))
        }
        if (cleanIdentifier.length < 3) {
            return Result.failure(IllegalArgumentException("Please enter an email or phone/handle (min 3 characters)."))
        }
        if (password.length < 4) {
            return Result.failure(IllegalArgumentException("Password must be at least 4 characters."))
        }
        if (userDao.getUserByEmail(cleanIdentifier) != null) {
            return Result.failure(IllegalStateException("An account with this email or handle already exists."))
        }

        var candidateId = SecurityHelper.generateUniqueUserId()
        while (userDao.getUserById(candidateId) != null) {
            candidateId = SecurityHelper.generateUniqueUserId()
        }

        val salt = SecurityHelper.generateSalt()
        val hash = SecurityHelper.hashPassword(password, salt)

        val user = UserEntity(
            userId = candidateId,
            email = cleanIdentifier,
            username = cleanName,
            bio = bio.trim().ifBlank { "Hey! I'm hanging out on KOK VOICE CHAT." },
            avatarUri = avatarUri,
            passwordHash = hash,
            passwordSalt = salt,
            onlineStatus = UserEntity.STATUS_ONLINE,
            coins = UserEntity.WELCOME_BONUS_COINS
        )
        userDao.upsertUser(user)
        socialDao.insertWalletTransaction(
            WalletTransactionEntity(
                userId = user.userId,
                title = "Welcome Bonus (5M Coins)",
                amount = UserEntity.WELCOME_BONUS_COINS
            )
        )
        prefs.setCurrentUserId(user.userId)
        postNotification(
            targetUserId = user.userId,
            type = NotificationEntity.TYPE_ACCOUNT_UPDATE,
            title = "Welcome Bonus: 5M Coins!",
            body = "Account created (ID: ${user.userId}) with 5 Million free coins in your Wallet!",
            referenceId = user.userId
        )
        return Result.success(user)
    }

    suspend fun loginUser(emailOrId: String, password: String): Result<UserEntity> {
        val cleanInput = emailOrId.trim()
        if (cleanInput.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter your Email/User ID and password."))
        }
        val user = userDao.getUserByEmail(cleanInput)
            ?: userDao.getUserById(cleanInput)
            ?: return Result.failure(IllegalStateException("No account found for \"$cleanInput\". Please create an ID first."))
        if (!SecurityHelper.verifyPassword(password, user.passwordSalt, user.passwordHash)) {
            return Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
        }
        userDao.updateOnlineStatus(user.userId, UserEntity.STATUS_ONLINE)
        prefs.setCurrentUserId(user.userId)
        return Result.success(user.copy(onlineStatus = UserEntity.STATUS_ONLINE))
    }

    suspend fun signInWithGoogleEmail(email: String): Result<UserEntity> {
        val cleanEmail = email.trim().lowercase(Locale.US)
        if (cleanEmail.isBlank() || !cleanEmail.contains("@") || !cleanEmail.substringAfter("@").contains(".")) {
            return Result.failure(IllegalArgumentException("Please select a valid Google email address."))
        }
        val isOwnerEmail = cleanEmail.equals(UserEntity.MASTER_ADMIN_EMAIL, ignoreCase = true)
        val existing = userDao.getUserByEmail(cleanEmail)
        if (existing != null) {
            userDao.updateOnlineStatus(existing.userId, UserEntity.STATUS_ONLINE)
            var updatedUser = existing.copy(onlineStatus = UserEntity.STATUS_ONLINE)
            if (updatedUser.isMasterAdmin()) {
                if (updatedUser.coins < UserEntity.OWNER_INITIAL_COINS) {
                    val delta = UserEntity.OWNER_INITIAL_COINS - updatedUser.coins
                    userDao.setCoins(updatedUser.userId, UserEntity.OWNER_INITIAL_COINS)
                    socialDao.insertWalletTransaction(
                        WalletTransactionEntity(
                            userId = updatedUser.userId,
                            title = "Owner Wallet Balance (100B Coins)",
                            amount = delta
                        )
                    )
                    updatedUser = updatedUser.copy(coins = UserEntity.OWNER_INITIAL_COINS)
                }
                postNotification(
                    targetUserId = updatedUser.userId,
                    type = NotificationEntity.TYPE_ACCOUNT_UPDATE,
                    title = "Master Admin Owner Verified",
                    body = "Master Admin Panel is unlocked for your Owner Google ID.",
                    referenceId = updatedUser.userId
                )
            }
            prefs.setCurrentUserId(updatedUser.userId)
            return Result.success(updatedUser)
        }

        var candidateId = SecurityHelper.generateUniqueUserId()
        while (userDao.getUserById(candidateId) != null) {
            candidateId = SecurityHelper.generateUniqueUserId()
        }
        val rawPrefix = cleanEmail.substringBefore("@")
            .replace(".", " ")
            .replace("_", " ")
            .trim()
        val displayName = rawPrefix
            .split(" ")
            .filter { it.isNotBlank() }
            .joinToString(" ") { part -> part.replaceFirstChar { it.uppercaseChar() } }
            .ifBlank { "KOK User" }
            .take(22)

        val salt = SecurityHelper.generateSalt()
        val hash = SecurityHelper.hashPassword(candidateId, salt)
        val initialCoins = if (isOwnerEmail) UserEntity.OWNER_INITIAL_COINS else UserEntity.WELCOME_BONUS_COINS
        val newUser = UserEntity(
            userId = candidateId,
            email = cleanEmail,
            username = displayName,
            bio = if (isOwnerEmail) {
                "KOK Master Admin Owner • Verified Google ID"
            } else {
                "Signed in with Google • Ready to chat!"
            },
            passwordHash = hash,
            passwordSalt = salt,
            onlineStatus = UserEntity.STATUS_ONLINE,
            coins = initialCoins,
            vipTier = if (isOwnerEmail) UserEntity.VIP_SVIP else UserEntity.VIP_NONE,
            authProvider = UserEntity.PROVIDER_GOOGLE
        )
        userDao.upsertUser(newUser)
        socialDao.insertWalletTransaction(
            WalletTransactionEntity(
                userId = newUser.userId,
                title = if (isOwnerEmail) {
                    "Owner Wallet Balance (100B Coins)"
                } else {
                    "Google Sign-In Bonus (5M Coins)"
                },
                amount = initialCoins
            )
        )
        prefs.setCurrentUserId(newUser.userId)
        postNotification(
            targetUserId = newUser.userId,
            type = NotificationEntity.TYPE_ACCOUNT_UPDATE,
            title = if (isOwnerEmail) "Master Admin Active!" else "Welcome Bonus: 5M Coins!",
            body = if (isOwnerEmail) {
                "Owner Google ID verified (${newUser.userId}) with 100B coins. Master Admin Panel is unlocked on your Profile."
            } else {
                "Google ID created (${newUser.userId}) with 5 Million free coins!"
            },
            referenceId = newUser.userId
        )
        return Result.success(newUser)
    }

    suspend fun signInWithFacebook(
        displayName: String,
        handleOrEmail: String
    ): Result<UserEntity> {
        val cleanName = displayName.trim()
        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("Please enter your Facebook name (min 2 characters)."))
        }
        val cleanHandle = handleOrEmail.trim().lowercase()
        val canonicalKey = if (cleanHandle.isNotBlank()) {
            "fb:$cleanHandle"
        } else {
            val slug = cleanName.lowercase().replace(Regex("[^a-z0-9._-]"), "")
            if (slug.length < 2) {
                return Result.failure(IllegalArgumentException("Please enter a valid Facebook username or email."))
            }
            "fb:$slug"
        }

        val existing = userDao.getUserByEmail(canonicalKey)
        if (existing != null) {
            userDao.updateOnlineStatus(existing.userId, UserEntity.STATUS_ONLINE)
            prefs.setCurrentUserId(existing.userId)
            return Result.success(existing.copy(onlineStatus = UserEntity.STATUS_ONLINE))
        }

        var candidateId = SecurityHelper.generateUniqueUserId()
        while (userDao.getUserById(candidateId) != null) {
            candidateId = SecurityHelper.generateUniqueUserId()
        }
        val salt = SecurityHelper.generateSalt()
        val hash = SecurityHelper.hashPassword(candidateId, salt)
        val newUser = UserEntity(
            userId = candidateId,
            email = canonicalKey,
            username = cleanName.take(24),
            bio = "Signed in with Facebook • Ready to chat!",
            passwordHash = hash,
            passwordSalt = salt,
            onlineStatus = UserEntity.STATUS_ONLINE,
            coins = UserEntity.WELCOME_BONUS_COINS,
            authProvider = UserEntity.PROVIDER_FACEBOOK
        )
        userDao.upsertUser(newUser)
        socialDao.insertWalletTransaction(
            WalletTransactionEntity(
                userId = newUser.userId,
                title = "Facebook Sign-In Bonus (5M Coins)",
                amount = UserEntity.WELCOME_BONUS_COINS
            )
        )
        prefs.setCurrentUserId(newUser.userId)
        postNotification(
            targetUserId = newUser.userId,
            type = NotificationEntity.TYPE_ACCOUNT_UPDATE,
            title = "Welcome Bonus: 5M Coins!",
            body = "Facebook ID created (${newUser.userId}) with 5 Million free coins!",
            referenceId = newUser.userId
        )
        return Result.success(newUser)
    }

    suspend fun signInWithPhone(
        normalizedPhone: String,
        displayName: String
    ): Result<UserEntity> {
        val cleanPhone = normalizedPhone.trim()
        if (!cleanPhone.startsWith("+") || cleanPhone.length < 8 || !cleanPhone.drop(1).all { it.isDigit() }) {
            return Result.failure(IllegalArgumentException("Please enter a valid phone number."))
        }
        val existing = userDao.getUserByPhone(cleanPhone)
        if (existing != null) {
            userDao.updateOnlineStatus(existing.userId, UserEntity.STATUS_ONLINE)
            prefs.setCurrentUserId(existing.userId)
            return Result.success(existing.copy(onlineStatus = UserEntity.STATUS_ONLINE))
        }

        var candidateId = SecurityHelper.generateUniqueUserId()
        while (userDao.getUserById(candidateId) != null) {
            candidateId = SecurityHelper.generateUniqueUserId()
        }
        val cleanName = displayName.trim().take(24).let {
            if (it.length >= 2) it else "KOK • ${cleanPhone.takeLast(4)}"
        }
        val salt = SecurityHelper.generateSalt()
        val hash = SecurityHelper.hashPassword(candidateId, salt)
        val newUser = UserEntity(
            userId = candidateId,
            email = "phone_${cleanPhone.removePrefix("+")}@kok.local",
            username = cleanName,
            bio = "Verified Phone ID • Ready to chat!",
            passwordHash = hash,
            passwordSalt = salt,
            onlineStatus = UserEntity.STATUS_ONLINE,
            coins = UserEntity.WELCOME_BONUS_COINS,
            authProvider = UserEntity.PROVIDER_PHONE,
            phoneNumber = cleanPhone
        )
        userDao.upsertUser(newUser)
        socialDao.insertWalletTransaction(
            WalletTransactionEntity(
                userId = newUser.userId,
                title = "Phone Sign-In Bonus (5M Coins)",
                amount = UserEntity.WELCOME_BONUS_COINS
            )
        )
        prefs.setCurrentUserId(newUser.userId)
        postNotification(
            targetUserId = newUser.userId,
            type = NotificationEntity.TYPE_ACCOUNT_UPDATE,
            title = "Welcome Bonus: 5M Coins!",
            body = "Phone ID created (${newUser.userId}) with 5 Million free coins!",
            referenceId = newUser.userId
        )
        return Result.success(newUser)
    }

    suspend fun signOut() {
        val uid = prefs.currentUserId.first()
        if (!uid.isNullOrBlank()) {
            userDao.updateOnlineStatus(uid, UserEntity.STATUS_OFFLINE)
        }
        prefs.setCurrentUserId(null)
    }

    suspend fun updateProfile(username: String, bio: String, avatarUri: String?): Result<Unit> {
        val uid = prefs.currentUserId.first()
            ?: return Result.failure(IllegalStateException("Not signed in."))
        val cleanName = username.trim()
        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("Username must be at least 2 characters."))
        }
        userDao.updateProfile(uid, cleanName, bio.trim(), avatarUri)
        postNotification(
            targetUserId = uid,
            type = NotificationEntity.TYPE_ACCOUNT_UPDATE,
            title = "Profile Updated",
            body = "Your profile details were updated successfully.",
            referenceId = uid
        )
        return Result.success(Unit)
    }

    suspend fun updateOnlineStatus(status: String) {
        val uid = prefs.currentUserId.first() ?: return
        userDao.updateOnlineStatus(uid, status)
    }

    suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit> {
        val uid = prefs.currentUserId.first()
            ?: return Result.failure(IllegalStateException("Not signed in."))
        val user = userDao.getUserById(uid)
            ?: return Result.failure(IllegalStateException("User not found."))
        if (!SecurityHelper.verifyPassword(currentPassword, user.passwordSalt, user.passwordHash)) {
            return Result.failure(IllegalArgumentException("Current password is incorrect."))
        }
        if (newPassword.length < 4) {
            return Result.failure(IllegalArgumentException("New password must be at least 4 characters."))
        }
        val newSalt = SecurityHelper.generateSalt()
        val newHash = SecurityHelper.hashPassword(newPassword, newSalt)
        userDao.updatePassword(uid, newHash, newSalt)
        postNotification(
            targetUserId = uid,
            type = NotificationEntity.TYPE_ACCOUNT_UPDATE,
            title = "Password Changed",
            body = "Your account password was updated.",
            referenceId = uid
        )
        return Result.success(Unit)
    }

    suspend fun deleteCurrentAccount(): Result<Unit> {
        val uid = prefs.currentUserId.first()
            ?: return Result.failure(IllegalStateException("Not signed in."))
        userDao.deleteUser(uid)
        prefs.setCurrentUserId(null)
        return Result.success(Unit)
    }

    suspend fun claimDailyWalletBonus(): Result<Long> {
        val uid = prefs.currentUserId.first()
            ?: return Result.failure(IllegalStateException("Not signed in."))
        val user = userDao.getUserById(uid)
            ?: return Result.failure(IllegalStateException("User not found."))
        val now = System.currentTimeMillis()
        val cooldownMs = 12 * 60 * 60 * 1000L
        if (now - user.lastDailyClaimAt < cooldownMs) {
            return Result.failure(IllegalStateException("Daily bonus already claimed! Come back later or play Room Game Rewards."))
        }
        val bonus = 5_000_000L
        val nextCoins = clampAddCoins(user.coins, bonus)
        userDao.setCoins(uid, nextCoins)
        userDao.claimDailyCoins(uid, 0L, now)
        socialDao.insertWalletTransaction(
            WalletTransactionEntity(
                userId = uid,
                title = "Daily Wallet Bonus (+5M)",
                amount = bonus
            )
        )
        return Result.success(bonus)
    }

    suspend fun grantGameRewardCoins(rewardTitle: String, coinsWon: Long): Result<Long> {
        val uid = prefs.currentUserId.first()
            ?: return Result.failure(IllegalStateException("Not signed in."))
        val user = userDao.getUserById(uid)
            ?: return Result.failure(IllegalStateException("User not found."))
        userDao.setCoins(uid, clampAddCoins(user.coins, coinsWon))
        socialDao.insertWalletTransaction(
            WalletTransactionEntity(
                userId = uid,
                title = rewardTitle,
                amount = coinsWon
            )
        )
        return Result.success(coinsWon)
    }

    private fun clampAddCoins(current: Long, delta: Long): Long {
        return BigInteger.valueOf(current)
            .add(BigInteger.valueOf(delta))
            .coerceIn(BigInteger.ZERO, BigInteger.valueOf(Long.MAX_VALUE))
            .toLong()
    }

    suspend fun resolveGreedyRound(
        roomId: String,
        gameName: String,
        placedBets: Map<String, Long>,
        winningOption: String,
        winningMultiplier: Int
    ): Result<GreedyRoundOutcome> {
        val uid = prefs.currentUserId.first()
            ?: return Result.failure(IllegalStateException("Not signed in."))
        val user = userDao.getUserById(uid)
            ?: return Result.failure(IllegalStateException("User not found."))

        if (placedBets.isEmpty()) {
            return Result.success(
                GreedyRoundOutcome(
                    gameName = gameName,
                    winningOption = winningOption,
                    winningMultiplier = winningMultiplier,
                    totalBetCoins = 0L,
                    payoutCoins = 0L,
                    netCoins = 0L
                )
            )
        }

        if (placedBets.values.any { it < GreedyBetHistoryEntity.MIN_BET_COINS }) {
            return Result.failure(IllegalArgumentException("Minimum bet is 10K coins per option."))
        }

        val totalBetBig = placedBets.values.fold(BigInteger.ZERO) { acc, v -> acc.add(BigInteger.valueOf(v)) }
        val userCoinsBig = BigInteger.valueOf(user.coins.coerceAtLeast(0L))
        if (totalBetBig > userCoinsBig) {
            return Result.failure(IllegalStateException("Insufficient coins for placed bets!"))
        }

        val totalBet = totalBetBig.min(BigInteger.valueOf(Long.MAX_VALUE)).toLong()
        val winningStake = placedBets[winningOption] ?: 0L
        val payoutBig = BigInteger.valueOf(winningStake).multiply(BigInteger.valueOf(winningMultiplier.toLong()))
        val maxCoinsCap = BigInteger.valueOf(Long.MAX_VALUE)
        val payout = payoutBig.min(maxCoinsCap).toLong()
        val netDeltaBig = payoutBig.subtract(totalBetBig)
        val netDelta = netDeltaBig.coerceIn(BigInteger.valueOf(Long.MIN_VALUE / 2L), maxCoinsCap).toLong()

        val nextBalance = BigInteger.valueOf(user.coins)
            .add(netDeltaBig)
            .coerceIn(BigInteger.ZERO, maxCoinsCap)
            .toLong()
        if (nextBalance != user.coins) {
            userDao.setCoins(uid, nextBalance)
            socialDao.insertWalletTransaction(
                WalletTransactionEntity(
                    userId = uid,
                    title = "$gameName ($winningOption ${winningMultiplier}x)",
                    amount = netDelta
                )
            )
        }

        val summary = placedBets.entries.joinToString(", ") { (opt, amt) ->
            "$opt: ${formatMillions(amt)}"
        }
        socialDao.insertGreedyBetHistory(
            GreedyBetHistoryEntity(
                userId = uid,
                roomId = roomId,
                gameName = gameName,
                winningOption = winningOption,
                winningMultiplier = winningMultiplier,
                betsSummary = summary,
                totalBetCoins = totalBet,
                payoutCoins = payout
            )
        )

        if (payout > 0L) {
            roomDao.insertRoomMessage(
                RoomChatMessageEntity(
                    roomId = roomId,
                    senderId = user.userId,
                    senderName = user.username,
                    text = "Won ${formatMillions(payout)} on $winningOption (${winningMultiplier}x) in $gameName!"
                )
            )
        }

        return Result.success(
            GreedyRoundOutcome(
                gameName = gameName,
                winningOption = winningOption,
                winningMultiplier = winningMultiplier,
                totalBetCoins = totalBet,
                payoutCoins = payout,
                netCoins = netDelta
            )
        )
    }

    suspend fun resolveRocketCrashRound(
        roomId: String,
        bet1Coins: Long,
        cashOut1Multiplier: Double?,
        bet2Coins: Long,
        cashOut2Multiplier: Double?,
        crashedAtMultiplier: Double
    ): Result<GreedyRoundOutcome> {
        val uid = prefs.currentUserId.first()
            ?: return Result.failure(IllegalStateException("Not signed in."))
        val user = userDao.getUserById(uid)
            ?: return Result.failure(IllegalStateException("User not found."))

        val totalBetBig = BigInteger.valueOf(bet1Coins.coerceAtLeast(0L))
            .add(BigInteger.valueOf(bet2Coins.coerceAtLeast(0L)))
        if (totalBetBig <= BigInteger.ZERO) {
            return Result.success(
                GreedyRoundOutcome(
                    gameName = "Rocket Crash X",
                    winningOption = String.format(Locale.US, "%.2fx", crashedAtMultiplier),
                    winningMultiplier = crashedAtMultiplier.roundToInt().coerceAtLeast(1),
                    totalBetCoins = 0L,
                    payoutCoins = 0L,
                    netCoins = 0L
                )
            )
        }

        if ((bet1Coins > 0L && bet1Coins < GreedyBetHistoryEntity.MIN_BET_COINS) ||
            (bet2Coins > 0L && bet2Coins < GreedyBetHistoryEntity.MIN_BET_COINS)
        ) {
            return Result.failure(IllegalArgumentException("Minimum bet per slot is 10K coins."))
        }

        val userCoinsBig = BigInteger.valueOf(user.coins.coerceAtLeast(0L))
        if (totalBetBig > userCoinsBig) {
            return Result.failure(IllegalStateException("Insufficient coins for Rocket Crash X bets!"))
        }

        val maxCap = BigInteger.valueOf(Long.MAX_VALUE)
        fun calcSlotPayout(stake: Long, mult: Double?): BigInteger {
            if (stake <= 0L || mult == null || mult < 1.0) return BigInteger.ZERO
            return BigDecimal.valueOf(stake)
                .multiply(BigDecimal.valueOf(mult))
                .setScale(0, RoundingMode.DOWN)
                .toBigInteger()
        }

        val payout1Big = calcSlotPayout(bet1Coins, cashOut1Multiplier)
        val payout2Big = calcSlotPayout(bet2Coins, cashOut2Multiplier)
        val totalPayoutBig = payout1Big.add(payout2Big)
        val totalPayout = totalPayoutBig.min(maxCap).toLong()
        val totalBet = totalBetBig.min(maxCap).toLong()
        val netDeltaBig = totalPayoutBig.subtract(totalBetBig)
        val netDelta = netDeltaBig.coerceIn(BigInteger.valueOf(Long.MIN_VALUE / 2L), maxCap).toLong()

        val slotLabels = buildList {
            if (bet1Coins > 0L) {
                add(
                    if (cashOut1Multiplier != null) {
                        String.format(Locale.US, "B1 %.2fx", cashOut1Multiplier)
                    } else {
                        "B1 Lost"
                    }
                )
            }
            if (bet2Coins > 0L) {
                add(
                    if (cashOut2Multiplier != null) {
                        String.format(Locale.US, "B2 %.2fx", cashOut2Multiplier)
                    } else {
                        "B2 Lost"
                    }
                )
            }
        }
        val optionLabel = slotLabels.joinToString(" • ").ifBlank {
            String.format(Locale.US, "Crashed %.2fx", crashedAtMultiplier)
        }
        val bestMult = listOfNotNull(cashOut1Multiplier, cashOut2Multiplier).maxOrNull() ?: crashedAtMultiplier
        val displayMult = bestMult.roundToInt().coerceAtLeast(1)

        val nextBalance = BigInteger.valueOf(user.coins)
            .add(netDeltaBig)
            .coerceIn(BigInteger.ZERO, maxCap)
            .toLong()
        if (nextBalance != user.coins) {
            userDao.setCoins(uid, nextBalance)
            socialDao.insertWalletTransaction(
                WalletTransactionEntity(
                    userId = uid,
                    title = "Rocket Crash X ($optionLabel)",
                    amount = netDelta
                )
            )
        }

        val summaryParts = buildList {
            if (bet1Coins > 0L) add("Bet1: ${formatMillions(bet1Coins)}")
            if (bet2Coins > 0L) add("Bet2: ${formatMillions(bet2Coins)}")
        }
        socialDao.insertGreedyBetHistory(
            GreedyBetHistoryEntity(
                userId = uid,
                roomId = roomId,
                gameName = "Rocket Crash X",
                winningOption = optionLabel,
                winningMultiplier = displayMult,
                betsSummary = summaryParts.joinToString(", "),
                totalBetCoins = totalBet,
                payoutCoins = totalPayout
            )
        )

        if (totalPayout > 0L) {
            roomDao.insertRoomMessage(
                RoomChatMessageEntity(
                    roomId = roomId,
                    senderId = user.userId,
                    senderName = user.username,
                    text = "Pulled ${formatMillions(totalPayout)} ($optionLabel) in Rocket Crash X!"
                )
            )
        }

        return Result.success(
            GreedyRoundOutcome(
                gameName = "Rocket Crash X",
                winningOption = optionLabel,
                winningMultiplier = displayMult,
                totalBetCoins = totalBet,
                payoutCoins = totalPayout,
                netCoins = netDelta
            )
        )
    }

    suspend fun topUpWalletCoins(packageTitle: String, coinsToAdd: Long): Result<Long> {
        val uid = prefs.currentUserId.first()
            ?: return Result.failure(IllegalStateException("Not signed in."))
        val user = userDao.getUserById(uid)
            ?: return Result.failure(IllegalStateException("User not found."))
        userDao.setCoins(uid, clampAddCoins(user.coins, coinsToAdd))
        socialDao.insertWalletTransaction(
            WalletTransactionEntity(
                userId = uid,
                title = packageTitle,
                amount = coinsToAdd
            )
        )
        return Result.success(coinsToAdd)
    }

    suspend fun redeemInviteCode(rawCode: String): Result<Long> {
        val uid = prefs.currentUserId.first()
            ?: return Result.failure(IllegalStateException("Not signed in."))
        val user = userDao.getUserById(uid)
            ?: return Result.failure(IllegalStateException("User not found."))
        if (!user.redeemedInviteCode.isNullOrBlank()) {
            return Result.failure(IllegalStateException("You already applied invite code ${user.redeemedInviteCode}."))
        }

        val normalized = rawCode.trim().uppercase()
        val targetId = normalized.removePrefix("KOK-")
        if (targetId.length < 6 || !targetId.all { it.isDigit() }) {
            return Result.failure(IllegalArgumentException("Enter a valid invite code (e.g. KOK-12345678)."))
        }
        if (targetId == user.userId) {
            return Result.failure(IllegalArgumentException("You cannot apply your own invite code."))
        }

        val canonicalCode = "KOK-$targetId"
        val referralReward = 1_000_000_000L
        userDao.updateRedeemedInviteCode(uid, canonicalCode)
        userDao.setCoins(uid, clampAddCoins(user.coins, referralReward))
        socialDao.insertWalletTransaction(
            WalletTransactionEntity(
                userId = uid,
                title = "Invite Code Bonus ($canonicalCode)",
                amount = referralReward
            )
        )

        val inviter = userDao.getUserById(targetId)
        if (inviter != null) {
            userDao.setCoins(inviter.userId, clampAddCoins(inviter.coins, 50_000_000L))
            socialDao.insertWalletTransaction(
                WalletTransactionEntity(
                    userId = inviter.userId,
                    title = "Friend Joined (${user.username})",
                    amount = 50_000_000L
                )
            )
            postNotification(
                targetUserId = inviter.userId,
                type = NotificationEntity.TYPE_ACCOUNT_UPDATE,
                title = "Invite Code Used!",
                body = "${user.username} joined using $canonicalCode. You earned 50M bonus coins!",
                referenceId = user.userId
            )
        }
        return Result.success(referralReward)
    }

    suspend fun purchaseVipTier(targetTier: String, costCoins: Long): Result<String> {
        val uid = prefs.currentUserId.first()
            ?: return Result.failure(IllegalStateException("Not signed in."))
        val user = userDao.getUserById(uid)
            ?: return Result.failure(IllegalStateException("User not found."))
        if (user.vipTier == targetTier) {
            return Result.failure(IllegalStateException("You already have $targetTier active!"))
        }
        if (user.coins < costCoins) {
            return Result.failure(IllegalStateException("Not enough coins! Win more in Room Game Rewards or claim Wallet bonus."))
        }
        userDao.adjustCoins(uid, -costCoins)
        userDao.updateVipTier(uid, targetTier)
        roomDao.updateMemberVipTier(uid, targetTier)
        socialDao.insertWalletTransaction(
            WalletTransactionEntity(
                userId = uid,
                title = "Activated $targetTier Membership",
                amount = -costCoins
            )
        )
        postNotification(
            targetUserId = uid,
            type = NotificationEntity.TYPE_ACCOUNT_UPDATE,
            title = "$targetTier Activated!",
            body = "You unlocked $targetTier badge & exclusive stage aura!",
            referenceId = uid
        )
        return Result.success(targetTier)
    }

    suspend fun sendRoomGift(
        roomId: String,
        giftName: String,
        unitCostCoins: Long,
        quantity: Int,
        recipientName: String
    ): Result<GiftSendResult> {
        val uid = prefs.currentUserId.first()
            ?: return Result.failure(IllegalStateException("Not signed in."))
        val sender = userDao.getUserById(uid)
            ?: return Result.failure(IllegalStateException("User not found."))
        val room = roomDao.getRoomById(roomId)
            ?: return Result.failure(IllegalStateException("Room not found."))

        val qty = quantity.coerceIn(1, 50)
        val totalCost = unitCostCoins * qty
        if (sender.coins < totalCost) {
            return Result.failure(IllegalStateException("Insufficient coins! Need ${formatMillions(totalCost)} coins."))
        }

        val afterGiftCoins = clampAddCoins(sender.coins, -totalCost)
        userDao.setCoins(uid, afterGiftCoins)
        socialDao.insertWalletTransaction(
            WalletTransactionEntity(
                userId = uid,
                title = "Sent $qty× $giftName in ${room.name}",
                amount = -totalCost
            )
        )

        val previousLevel = room.rocketLevel
        val newRocketCoins = room.rocketCoins + totalCost
        val newRocketLevel = RoomEntity.ROCKET_MILESTONES.count { newRocketCoins >= it }
        roomDao.updateRocketProgress(roomId, newRocketCoins, newRocketLevel)

        var milestoneReached: Long? = null
        var bonusAwarded = 0L
        if (newRocketLevel > previousLevel) {
            milestoneReached = RoomEntity.ROCKET_MILESTONES.getOrNull(newRocketLevel - 1)
            bonusAwarded = when (newRocketLevel) {
                1 -> 5_000_000L
                2 -> 10_000_000L
                3 -> 20_000_000L
                4 -> 35_000_000L
                else -> 75_000_000L
            }
            userDao.setCoins(uid, clampAddCoins(afterGiftCoins, bonusAwarded))
            socialDao.insertWalletTransaction(
                WalletTransactionEntity(
                    userId = uid,
                    title = "Rocket Level $newRocketLevel Launch Reward",
                    amount = bonusAwarded
                )
            )
        }

        roomDao.insertRoomMessage(
            RoomChatMessageEntity(
                roomId = roomId,
                senderId = sender.userId,
                senderName = sender.username,
                text = "Sent $qty× $giftName (${formatMillions(totalCost)}) to $recipientName!"
            )
        )
        if (milestoneReached != null) {
            roomDao.insertRoomMessage(
                RoomChatMessageEntity(
                    roomId = roomId,
                    senderId = "SYSTEM",
                    senderName = "ROCKET LAUNCH",
                    text = "Rocket Level $newRocketLevel launched at ${formatMillions(milestoneReached)}! +${formatMillions(bonusAwarded)} reward!"
                )
            )
        }

        return Result.success(
            GiftSendResult(
                newRocketCoins = newRocketCoins,
                newRocketLevel = newRocketLevel,
                milestoneReached = milestoneReached,
                bonusAwarded = bonusAwarded
            )
        )
    }

    suspend fun createRoom(
        name: String,
        description: String,
        category: String,
        topic: String,
        coverUri: String?,
        isPrivate: Boolean,
        password: String
    ): Result<RoomEntity> {
        val uid = prefs.currentUserId.first()
            ?: return Result.failure(IllegalStateException("Sign in to create a room."))
        val owner = userDao.getUserById(uid)
            ?: return Result.failure(IllegalStateException("User profile not found."))

        val cleanName = name.trim()
        if (cleanName.length < 3) {
            return Result.failure(IllegalArgumentException("Room name must be at least 3 characters."))
        }
        if (isPrivate && password.trim().length < 4) {
            return Result.failure(IllegalArgumentException("Private room password must be at least 4 characters."))
        }

        var roomId = SecurityHelper.generateRoomId()
        while (roomDao.getRoomById(roomId) != null) {
            roomId = SecurityHelper.generateRoomId()
        }

        val salt = if (isPrivate) SecurityHelper.generateSalt() else null
        val hash = if (isPrivate && salt != null) SecurityHelper.hashPassword(password.trim(), salt) else null

        val room = RoomEntity(
            roomId = roomId,
            name = cleanName,
            description = description.trim().ifBlank { "Live voice hangout in $cleanName" },
            category = category,
            topic = topic,
            coverUri = coverUri ?: RoomEntity.COVER_STUDIO,
            ownerId = owner.userId,
            ownerName = owner.username,
            ownerAvatarUri = owner.avatarUri,
            isPrivate = isPrivate,
            passwordHash = hash,
            passwordSalt = salt,
            onlineCount = 1
        )
        roomDao.upsertRoom(room)
        roomDao.upsertMember(
            RoomMemberEntity(
                roomId = room.roomId,
                userId = owner.userId,
                username = owner.username,
                avatarUri = owner.avatarUri,
                role = RoomMemberEntity.ROLE_OWNER,
                isMutedBySelf = false,
                seatIndex = 0,
                vipTier = owner.vipTier
            )
        )
        postNotification(
            targetUserId = owner.userId,
            type = NotificationEntity.TYPE_ROOM_ACTIVITY,
            title = "Room Live: ${room.name}",
            body = "Room ${room.roomId} is now active on Home.",
            referenceId = room.roomId
        )
        return Result.success(room)
    }

    suspend fun joinRoom(
        roomId: String,
        passwordAttempt: String? = null,
        bypassPasswordAsAdmin: Boolean = false
    ): Result<RoomEntity> {
        val uid = prefs.currentUserId.first()
            ?: return Result.failure(IllegalStateException("Sign in to join a room."))
        val user = userDao.getUserById(uid)
            ?: return Result.failure(IllegalStateException("User profile not found."))
        val room = roomDao.getRoomById(roomId)
            ?: return Result.failure(IllegalStateException("Room not found."))

        val existing = roomDao.getMember(roomId, uid)
        if (existing != null) {
            return Result.success(room)
        }

        val adminBypass = bypassPasswordAsAdmin && user.isMasterAdmin()
        if (room.isPrivate && room.ownerId != uid && !adminBypass) {
            val attempt = passwordAttempt?.trim().orEmpty()
            val salt = room.passwordSalt.orEmpty()
            val hash = room.passwordHash.orEmpty()
            if (attempt.isBlank() || !SecurityHelper.verifyPassword(attempt, salt, hash)) {
                return Result.failure(IllegalArgumentException("Invalid room password."))
            }
        }

        val currentMembers = roomDao.getRoomMembersList(roomId)
        val takenSeats = currentMembers.map { it.seatIndex }.toSet()
        val firstOpenSeat = (0 until 8).firstOrNull { it !in takenSeats } ?: currentMembers.size

        val role = if (room.ownerId == uid) RoomMemberEntity.ROLE_OWNER else RoomMemberEntity.ROLE_MEMBER
        roomDao.upsertMember(
            RoomMemberEntity(
                roomId = room.roomId,
                userId = user.userId,
                username = user.username,
                avatarUri = user.avatarUri,
                role = role,
                seatIndex = firstOpenSeat,
                vipTier = user.vipTier
            )
        )
        val count = roomDao.countMembers(room.roomId).coerceAtLeast(1)
        roomDao.updateOnlineCount(room.roomId, count)

        if (room.ownerId != uid) {
            postNotification(
                targetUserId = room.ownerId,
                type = NotificationEntity.TYPE_ROOM_ACTIVITY,
                title = "${user.username} joined ${room.name}",
                body = "User ${user.userId} entered your voice room.",
                referenceId = room.roomId
            )
        }
        return Result.success(room.copy(onlineCount = count))
    }

    suspend fun moveToSeat(roomId: String, targetSeatIndex: Int): Result<Unit> {
        val uid = prefs.currentUserId.first()
            ?: return Result.failure(IllegalStateException("Not signed in."))
        val members = roomDao.getRoomMembersList(roomId)
        if (members.any { it.seatIndex == targetSeatIndex && it.userId != uid }) {
            return Result.failure(IllegalStateException("Seat ${targetSeatIndex + 1} is already occupied."))
        }
        roomDao.updateSeatIndex(roomId, uid, targetSeatIndex)
        return Result.success(Unit)
    }

    suspend fun leaveRoom(roomId: String) {
        val uid = prefs.currentUserId.first() ?: return
        roomDao.removeMember(roomId, uid)
        val remaining = roomDao.countMembers(roomId)
        roomDao.updateOnlineCount(roomId, remaining)
    }

    suspend fun deleteRoom(roomId: String): Result<Unit> {
        val uid = prefs.currentUserId.first()
            ?: return Result.failure(IllegalStateException("Not signed in."))
        val room = roomDao.getRoomById(roomId)
            ?: return Result.failure(IllegalStateException("Room not found."))
        if (room.ownerId != uid) {
            return Result.failure(IllegalStateException("Only the room owner can delete this room."))
        }
        roomDao.deleteRoom(roomId)
        return Result.success(Unit)
    }

    suspend fun setSelfMuted(roomId: String, muted: Boolean) {
        val uid = prefs.currentUserId.first() ?: return
        roomDao.setSelfMuted(roomId, uid, muted)
    }

    suspend fun setSpeaking(roomId: String, speaking: Boolean) {
        val uid = prefs.currentUserId.first() ?: return
        roomDao.setSpeaking(roomId, uid, speaking)
    }

    suspend fun toggleHostMuteMember(roomId: String, targetUserId: String): Result<Unit> {
        val uid = prefs.currentUserId.first()
            ?: return Result.failure(IllegalStateException("Not signed in."))
        val actor = roomDao.getMember(roomId, uid)
        if (actor == null || (actor.role != RoomMemberEntity.ROLE_OWNER && actor.role != RoomMemberEntity.ROLE_ADMIN)) {
            return Result.failure(IllegalStateException("Only owners or admins can mute members."))
        }
        val target = roomDao.getMember(roomId, targetUserId)
            ?: return Result.failure(IllegalStateException("Member not in room."))
        if (target.role == RoomMemberEntity.ROLE_OWNER) {
            return Result.failure(IllegalStateException("Cannot mute the room owner."))
        }
        roomDao.setHostMuted(roomId, targetUserId, !target.isMutedByHost)
        return Result.success(Unit)
    }

    suspend fun toggleAdminRole(roomId: String, targetUserId: String): Result<Unit> {
        val uid = prefs.currentUserId.first()
            ?: return Result.failure(IllegalStateException("Not signed in."))
        val actor = roomDao.getMember(roomId, uid)
        if (actor?.role != RoomMemberEntity.ROLE_OWNER) {
            return Result.failure(IllegalStateException("Only the room owner can manage administrators."))
        }
        val target = roomDao.getMember(roomId, targetUserId)
            ?: return Result.failure(IllegalStateException("Member not in room."))
        if (target.role == RoomMemberEntity.ROLE_OWNER) return Result.success(Unit)
        val newRole = if (target.role == RoomMemberEntity.ROLE_ADMIN) {
            RoomMemberEntity.ROLE_MEMBER
        } else {
            RoomMemberEntity.ROLE_ADMIN
        }
        roomDao.setMemberRole(roomId, targetUserId, newRole)
        return Result.success(Unit)
    }

    suspend fun kickMember(roomId: String, targetUserId: String): Result<Unit> {
        val uid = prefs.currentUserId.first()
            ?: return Result.failure(IllegalStateException("Not signed in."))
        val actor = roomDao.getMember(roomId, uid)
        if (actor == null || (actor.role != RoomMemberEntity.ROLE_OWNER && actor.role != RoomMemberEntity.ROLE_ADMIN)) {
            return Result.failure(IllegalStateException("Only owners or admins can remove members."))
        }
        val target = roomDao.getMember(roomId, targetUserId)
            ?: return Result.failure(IllegalStateException("Member not found."))
        if (target.role == RoomMemberEntity.ROLE_OWNER) {
            return Result.failure(IllegalStateException("Cannot remove the room owner."))
        }
        roomDao.removeMember(roomId, targetUserId)
        val count = roomDao.countMembers(roomId)
        roomDao.updateOnlineCount(roomId, count)
        val room = roomDao.getRoomById(roomId)
        postNotification(
            targetUserId = targetUserId,
            type = NotificationEntity.TYPE_ROOM_ACTIVITY,
            title = "Removed from ${room?.name ?: roomId}",
            body = "You were removed from the voice room by ${actor.username}.",
            referenceId = roomId
        )
        return Result.success(Unit)
    }

    suspend fun sendRoomChatMessage(roomId: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val uid = prefs.currentUserId.first() ?: return
        val user = userDao.getUserById(uid) ?: return
        roomDao.insertRoomMessage(
            RoomChatMessageEntity(
                roomId = roomId,
                senderId = user.userId,
                senderName = user.username,
                text = clean
            )
        )
    }

    suspend fun inviteUserToRoom(roomId: String, targetUserId: String): Result<Unit> {
        val uid = prefs.currentUserId.first()
            ?: return Result.failure(IllegalStateException("Not signed in."))
        val sender = userDao.getUserById(uid)
            ?: return Result.failure(IllegalStateException("Sender not found."))
        val target = userDao.getUserById(targetUserId)
            ?: return Result.failure(IllegalStateException("User ID $targetUserId not found."))
        val room = roomDao.getRoomById(roomId)
            ?: return Result.failure(IllegalStateException("Room not found."))
        postNotification(
            targetUserId = target.userId,
            type = NotificationEntity.TYPE_ROOM_INVITE,
            title = "Room Invitation from ${sender.username}",
            body = "Join \"${room.name}\" (${room.roomId}) now!",
            referenceId = room.roomId
        )
        return Result.success(Unit)
    }

    suspend fun sendFriendRequest(targetUserId: String): Result<Unit> {
        val uid = prefs.currentUserId.first()
            ?: return Result.failure(IllegalStateException("Not signed in."))
        if (uid == targetUserId) {
            return Result.failure(IllegalArgumentException("You cannot send a friend request to yourself."))
        }
        val sender = userDao.getUserById(uid)
            ?: return Result.failure(IllegalStateException("Sender not found."))
        val target = userDao.getUserById(targetUserId)
            ?: return Result.failure(IllegalStateException("User ID $targetUserId not found."))

        val existing = socialDao.getRelationBetween(uid, targetUserId)
        if (existing != null && existing.status == FriendRelationEntity.STATUS_ACCEPTED) {
            return Result.failure(IllegalStateException("You are already friends with ${target.username}."))
        }
        if (existing != null && existing.status == FriendRelationEntity.STATUS_PENDING) {
            return Result.failure(IllegalStateException("A friend request is already pending."))
        }

        val relationId = "${uid}_$targetUserId"
        socialDao.upsertRelation(
            FriendRelationEntity(
                relationId = relationId,
                requesterId = uid,
                receiverId = targetUserId,
                status = FriendRelationEntity.STATUS_PENDING
            )
        )
        postNotification(
            targetUserId = targetUserId,
            type = NotificationEntity.TYPE_FRIEND_REQUEST,
            title = "New Friend Request",
            body = "${sender.username} (ID: ${sender.userId}) wants to connect with you.",
            referenceId = relationId
        )
        return Result.success(Unit)
    }

    suspend fun respondToFriendRequest(relationId: String, accept: Boolean): Result<Unit> {
        val uid = prefs.currentUserId.first()
            ?: return Result.failure(IllegalStateException("Not signed in."))
        val relation = socialDao.getRelationById(relationId)
            ?: return Result.failure(IllegalStateException("Friend request not found."))
        if (relation.receiverId != uid) {
            return Result.failure(IllegalStateException("Only the recipient can respond to this request."))
        }
        val newStatus = if (accept) FriendRelationEntity.STATUS_ACCEPTED else FriendRelationEntity.STATUS_DECLINED
        socialDao.upsertRelation(
            relation.copy(status = newStatus, updatedAt = System.currentTimeMillis())
        )
        if (accept && relation.status != FriendRelationEntity.STATUS_ACCEPTED) {
            userDao.adjustFollowersCount(relation.receiverId, 1)
            userDao.adjustFollowingCount(relation.requesterId, 1)
            userDao.adjustFollowersCount(relation.requesterId, 1)
            userDao.adjustFollowingCount(relation.receiverId, 1)

            val receiver = userDao.getUserById(uid)
            postNotification(
                targetUserId = relation.requesterId,
                type = NotificationEntity.TYPE_FRIEND_REQUEST,
                title = "Friend Request Accepted",
                body = "${receiver?.username ?: uid} accepted your friend request.",
                referenceId = uid
            )
        }
        return Result.success(Unit)
    }

    suspend fun sendDirectMessage(receiverId: String, text: String, imageUri: String?): Result<Unit> {
        val uid = prefs.currentUserId.first()
            ?: return Result.failure(IllegalStateException("Not signed in."))
        val cleanText = text.trim()
        if (cleanText.isEmpty() && imageUri.isNullOrBlank()) {
            return Result.failure(IllegalArgumentException("Message cannot be empty."))
        }
        val sender = userDao.getUserById(uid)
            ?: return Result.failure(IllegalStateException("Sender not found."))
        val receiver = userDao.getUserById(receiverId)
            ?: return Result.failure(IllegalStateException("Recipient not found."))

        val convId = SecurityHelper.conversationIdFor(uid, receiverId)
        socialDao.insertDirectMessage(
            DirectMessageEntity(
                conversationId = convId,
                senderId = uid,
                receiverId = receiverId,
                text = cleanText,
                imageUri = imageUri,
                isRead = false
            )
        )
        val preview = if (!imageUri.isNullOrBlank() && cleanText.isEmpty()) "Sent a photo" else cleanText
        postNotification(
            targetUserId = receiver.userId,
            type = NotificationEntity.TYPE_MESSAGE,
            title = "Message from ${sender.username}",
            body = preview,
            referenceId = sender.userId
        )
        return Result.success(Unit)
    }

    suspend fun markConversationRead(otherUserId: String) {
        val uid = prefs.currentUserId.first() ?: return
        val convId = SecurityHelper.conversationIdFor(uid, otherUserId)
        socialDao.markConversationRead(convId, uid)
    }

    suspend fun markAllNotificationsRead() {
        val uid = prefs.currentUserId.first() ?: return
        socialDao.markAllNotificationsRead(uid)
    }

    suspend fun markNotificationRead(id: Long) {
        socialDao.markNotificationRead(id)
    }

    suspend fun setNoiseGateEnabled(enabled: Boolean) = prefs.setNoiseGateEnabled(enabled)
    suspend fun setSystemNotificationsEnabled(enabled: Boolean) = prefs.setSystemNotificationsEnabled(enabled)
    suspend fun setHighQualityAudioEnabled(enabled: Boolean) = prefs.setHighQualityAudioEnabled(enabled)

    private suspend fun postNotification(
        targetUserId: String,
        type: String,
        title: String,
        body: String,
        referenceId: String?
    ) {
        socialDao.insertNotification(
            NotificationEntity(
                targetUserId = targetUserId,
                type = type,
                title = title,
                body = body,
                referenceId = referenceId
            )
        )
        val systemEnabled = prefs.systemNotificationsEnabled.first()
        val activeUid = prefs.currentUserId.first()
        if (systemEnabled && activeUid == targetUserId) {
            notificationManager.showSystemNotification(
                id = (System.currentTimeMillis() % Int.MAX_VALUE).toInt(),
                title = title,
                body = body
            )
        }
    }

    // =========================================================================
    // Owner-Only Master Admin Panel Operations
    // =========================================================================

    private suspend fun requireMasterAdmin(): UserEntity {
        val uid = prefs.currentUserId.first()
            ?: throw SecurityException("Sign in required.")
        val user = userDao.getUserById(uid)
            ?: throw SecurityException("Account not found.")
        if (!user.isMasterAdmin()) {
            throw SecurityException("Access denied: Owner ID only.")
        }
        return user
    }

    suspend fun adminAdjustUserCoins(targetUserId: String, deltaCoins: Long, note: String): Result<String> {
        return runCatching {
            requireMasterAdmin()
            val target = userDao.getUserById(targetUserId)
                ?: throw IllegalArgumentException("User ID $targetUserId not found.")
            val nextCoins = clampAddCoins(target.coins, deltaCoins)
            val actualDelta = nextCoins - target.coins
            if (actualDelta != 0L) {
                userDao.setCoins(target.userId, nextCoins)
                socialDao.insertWalletTransaction(
                    WalletTransactionEntity(
                        userId = target.userId,
                        title = "Admin: $note",
                        amount = actualDelta
                    )
                )
            }
            val sign = if (actualDelta >= 0) "+" else "-"
            "${target.username}: $sign${formatMillions(kotlin.math.abs(actualDelta))} coins updated."
        }
    }

    suspend fun adminSetUserVip(targetUserId: String, targetTier: String): Result<String> {
        return runCatching {
            requireMasterAdmin()
            val target = userDao.getUserById(targetUserId)
                ?: throw IllegalArgumentException("User ID $targetUserId not found.")
            if (targetTier !in setOf(UserEntity.VIP_NONE, UserEntity.VIP_GOLD, UserEntity.VIP_SVIP)) {
                throw IllegalArgumentException("Invalid VIP tier.")
            }
            userDao.updateVipTier(target.userId, targetTier)
            roomDao.updateMemberVipTier(target.userId, targetTier)
            "${target.username} set to $targetTier."
        }
    }

    suspend fun adminBoostRoomRocket(roomId: String, addCoins: Long): Result<String> {
        return runCatching {
            requireMasterAdmin()
            val room = roomDao.getRoomById(roomId)
                ?: throw IllegalArgumentException("Room $roomId not found.")
            val newCoins = (room.rocketCoins + addCoins).coerceAtLeast(0L)
            val newLevel = RoomEntity.ROCKET_MILESTONES.count { newCoins >= it }
            roomDao.updateRocketProgress(room.roomId, newCoins, newLevel)
            roomDao.insertRoomMessage(
                RoomChatMessageEntity(
                    roomId = room.roomId,
                    senderId = "SYSTEM",
                    senderName = "ADMIN BOOST",
                    text = "Master Admin boosted Rocket to ${formatMillions(newCoins)} (Lv.$newLevel)!"
                )
            )
            "${room.name}: Rocket Lv.$newLevel (${formatMillions(newCoins)})."
        }
    }

    suspend fun adminResetRoomRocket(roomId: String): Result<String> {
        return runCatching {
            requireMasterAdmin()
            val room = roomDao.getRoomById(roomId)
                ?: throw IllegalArgumentException("Room $roomId not found.")
            roomDao.updateRocketProgress(room.roomId, 0L, 0)
            "${room.name}: Rocket reset to Lv.0."
        }
    }

    suspend fun adminCloseRoom(roomId: String): Result<String> {
        return runCatching {
            requireMasterAdmin()
            val room = roomDao.getRoomById(roomId)
                ?: throw IllegalArgumentException("Room $roomId not found.")
            roomDao.deleteRoom(room.roomId)
            "Room \"${room.name}\" (${room.roomId}) closed."
        }
    }

    suspend fun adminSendGlobalBroadcast(title: String, message: String): Result<Int> {
        return runCatching {
            requireMasterAdmin()
            val cleanTitle = title.trim().ifBlank { "KOK Official Announcement" }
            val cleanBody = message.trim()
            if (cleanBody.length < 3) {
                throw IllegalArgumentException("Please enter an announcement message (min 3 chars).")
            }
            val allUsers = userDao.getAllUsersList()
            allUsers.forEach { recipient ->
                postNotification(
                    targetUserId = recipient.userId,
                    type = NotificationEntity.TYPE_ACCOUNT_UPDATE,
                    title = cleanTitle,
                    body = cleanBody,
                    referenceId = "ADMIN_BROADCAST"
                )
            }
            allUsers.size
        }
    }

    suspend fun adminClearGreedyHistory(): Result<Unit> {
        return runCatching {
            requireMasterAdmin()
            socialDao.clearAllGreedyBetHistory()
        }
    }

    companion object {
        fun formatMillions(coins: Long): String {
            return when {
                coins >= 1_000_000_000_000_000L -> {
                    val q = coins / 1_000_000_000_000_000.0
                    if (q % 1.0 == 0.0) "${q.toLong()}Q" else String.format(java.util.Locale.US, "%.2f", q).trimEnd('0').trimEnd('.') + "Q"
                }
                coins >= 1_000_000_000_000L -> {
                    val t = coins / 1_000_000_000_000.0
                    if (t % 1.0 == 0.0) "${t.toLong()}T" else String.format(java.util.Locale.US, "%.2f", t).trimEnd('0').trimEnd('.') + "T"
                }
                coins >= 1_000_000_000L -> {
                    val b = coins / 1_000_000_000.0
                    if (b % 1.0 == 0.0) "${b.toLong()}B" else String.format(java.util.Locale.US, "%.2f", b).trimEnd('0').trimEnd('.') + "B"
                }
                coins >= 1_000_000L -> {
                    val m = coins / 1_000_000.0
                    if (m % 1.0 == 0.0) "${m.toLong()}M" else String.format(java.util.Locale.US, "%.1fM", m)
                }
                coins >= 1_000L -> "${coins / 1_000L}K"
                else -> coins.toString()
            }
        }
    }
}
