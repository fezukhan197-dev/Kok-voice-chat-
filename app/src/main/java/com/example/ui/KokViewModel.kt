package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.LiveVoiceAudioEngine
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
import com.example.data.repository.GiftSendResult
import com.example.data.repository.GreedyRoundOutcome
import com.example.data.repository.KokRepository
import com.example.notifications.KokNotificationManager
import com.example.util.SecurityHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ConversationSummary(
    val otherUser: UserEntity,
    val lastMessage: DirectMessageEntity,
    val unreadCount: Int
)

data class PhoneOtpChallenge(
    val normalizedPhone: String,
    val previewCode: String,
    val expiresAtMs: Long,
    val attemptsRemaining: Int = 5
)

class KokViewModel(application: Application) : AndroidViewModel(application) {
    private val db = KokDatabase.getInstance(application)
    private val prefs = SessionPreferences(application)
    private val notificationManager = KokNotificationManager(application)
    val repository = KokRepository(db, prefs, notificationManager)
    val audioEngine = LiveVoiceAudioEngine(application)

    private val _isSessionLoaded = MutableStateFlow(false)
    val isSessionLoaded: StateFlow<Boolean> = _isSessionLoaded.asStateFlow()

    val currentUserId: StateFlow<String?> = repository.currentUserIdFlow
        .onEach { _isSessionLoaded.value = true }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val currentUser: StateFlow<UserEntity?> = repository.currentUserFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allRooms: StateFlow<List<RoomEntity>> = repository.allRoomsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val myRooms: StateFlow<List<RoomEntity>> = repository.myRoomsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val joinedRooms: StateFlow<List<RoomEntity>> = repository.joinedRoomsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val otherUsers: StateFlow<List<UserEntity>> = repository.otherUsersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val friendRelations: StateFlow<List<FriendRelationEntity>> = repository.friendRelationsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadMessageCount: StateFlow<Int> = repository.unreadMessageCountFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val notifications: StateFlow<List<NotificationEntity>> = repository.notificationsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadNotificationCount: StateFlow<Int> = repository.unreadNotificationCountFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val walletTransactions: StateFlow<List<WalletTransactionEntity>> = repository.walletTransactionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val greedyBetHistory: StateFlow<List<GreedyBetHistoryEntity>> = repository.greedyBetHistoryFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsersForAdmin: StateFlow<List<UserEntity>> = repository.allUsersForAdminFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allGreedyHistoryForAdmin: StateFlow<List<GreedyBetHistoryEntity>> = repository.allGreedyHistoryForAdminFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val noiseGateEnabled: StateFlow<Boolean> = repository.noiseGateFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val systemNotificationsEnabled: StateFlow<Boolean> = repository.systemNotificationsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val highQualityAudioEnabled: StateFlow<Boolean> = repository.highQualityAudioFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val conversations: StateFlow<List<ConversationSummary>> = combine(
        repository.currentUserIdFlow,
        repository.otherUsersFlow,
        repository.allDirectMessagesFlow
    ) { uid, others, messages ->
        if (uid.isNullOrBlank()) return@combine emptyList()
        val userMap = others.associateBy { it.userId }
        messages
            .groupBy { msg -> if (msg.senderId == uid) msg.receiverId else msg.senderId }
            .mapNotNull { (otherId, msgs) ->
                val user = userMap[otherId] ?: return@mapNotNull null
                val latest = msgs.maxByOrNull { it.timestamp } ?: return@mapNotNull null
                val unread = msgs.count { it.receiverId == uid && !it.isRead }
                ConversationSummary(user, latest, unread)
            }
            .sortedByDescending { it.lastMessage.timestamp }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _activeRoomId = MutableStateFlow<String?>(null)
    val activeRoomId: StateFlow<String?> = _activeRoomId.asStateFlow()

    private val _phoneOtpChallenge = MutableStateFlow<PhoneOtpChallenge?>(null)
    val phoneOtpChallenge: StateFlow<PhoneOtpChallenge?> = _phoneOtpChallenge.asStateFlow()

    init {
        viewModelScope.launch {
            audioEngine.isSpeaking.collect { speaking ->
                val rid = _activeRoomId.value ?: return@collect
                repository.setSpeaking(rid, speaking)
            }
        }
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun showBanner(msg: String) {
        _statusBanner.value = msg
    }

    fun observeUser(userId: String): Flow<UserEntity?> = repository.observeUser(userId)
    fun searchUsers(query: String): Flow<List<UserEntity>> = repository.searchUsers(query)
    fun observeRoom(roomId: String): Flow<RoomEntity?> = repository.observeRoom(roomId)
    fun observeRoomMembers(roomId: String): Flow<List<RoomMemberEntity>> = repository.observeRoomMembers(roomId)
    fun observeRoomMessages(roomId: String): Flow<List<RoomChatMessageEntity>> = repository.observeRoomMessages(roomId)

    fun observeConversation(otherUserId: String): Flow<List<DirectMessageEntity>> {
        val uid = currentUserId.value.orEmpty()
        return repository.observeConversation(uid, otherUserId)
    }

    fun quickCreateId(
        username: String,
        bio: String,
        avatarUri: String?,
        onSuccess: (UserEntity) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            repository.quickCreateId(username, bio, avatarUri)
                .onSuccess { user ->
                    _statusBanner.value = "Welcome ${user.username}! Your KOK ID is ${user.userId}"
                    onSuccess(user)
                }
                .onFailure { onError(it.message ?: "Could not create ID.") }
        }
    }

    fun signIn(email: String, password: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            repository.loginUser(email, password)
                .onSuccess { onSuccess() }
                .onFailure { onError(it.message ?: "Sign in failed.") }
        }
    }

    fun signInWithGoogleEmail(email: String, onSuccess: (UserEntity) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            repository.signInWithGoogleEmail(email)
                .onSuccess { user ->
                    _statusBanner.value = "Signed in as ${user.username} (ID: ${user.userId})"
                    onSuccess(user)
                }
                .onFailure { onError(it.message ?: "Google Sign-In failed.") }
        }
    }

    fun signInWithFacebook(
        displayName: String,
        handleOrEmail: String,
        onSuccess: (UserEntity) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            repository.signInWithFacebook(displayName, handleOrEmail)
                .onSuccess { user ->
                    _statusBanner.value = "Facebook ID ready: ${user.username} (ID: ${user.userId})"
                    onSuccess(user)
                }
                .onFailure { onError(it.message ?: "Facebook Sign-In failed.") }
        }
    }

    fun requestPhoneOtp(
        countryCode: String,
        rawNumber: String,
        onError: (String) -> Unit
    ) {
        val normalized = SecurityHelper.normalizePhoneNumber(countryCode, rawNumber)
        if (normalized == null) {
            onError("Please enter a valid 7–12 digit phone number.")
            return
        }
        val code = SecurityHelper.generateSixDigitOtp()
        _phoneOtpChallenge.value = PhoneOtpChallenge(
            normalizedPhone = normalized,
            previewCode = code,
            expiresAtMs = System.currentTimeMillis() + 5 * 60 * 1000L,
            attemptsRemaining = 5
        )
    }

    fun verifyPhoneOtp(
        enteredOtp: String,
        displayName: String,
        onSuccess: (UserEntity) -> Unit,
        onError: (String) -> Unit
    ) {
        val challenge = _phoneOtpChallenge.value
        if (challenge == null) {
            onError("Please request an OTP verification code first.")
            return
        }
        if (System.currentTimeMillis() > challenge.expiresAtMs) {
            _phoneOtpChallenge.value = null
            onError("OTP expired. Please request a new verification code.")
            return
        }
        val cleanedOtp = enteredOtp.filter { it.isDigit() }
        if (cleanedOtp.length != 6 || cleanedOtp != challenge.previewCode) {
            val remaining = challenge.attemptsRemaining - 1
            if (remaining <= 0) {
                _phoneOtpChallenge.value = null
                onError("Too many incorrect OTP attempts. Please request a new code.")
            } else {
                _phoneOtpChallenge.value = challenge.copy(attemptsRemaining = remaining)
                onError("Invalid 6-digit OTP. $remaining attempt(s) left.")
            }
            return
        }
        viewModelScope.launch {
            repository.signInWithPhone(challenge.normalizedPhone, displayName)
                .onSuccess { user ->
                    _phoneOtpChallenge.value = null
                    _statusBanner.value = "Phone ID ready: ${user.username} (ID: ${user.userId})"
                    onSuccess(user)
                }
                .onFailure { onError(it.message ?: "Phone verification failed.") }
        }
    }

    fun clearPhoneOtp() {
        _phoneOtpChallenge.value = null
    }

    fun register(
        email: String,
        password: String,
        username: String,
        bio: String,
        avatarUri: String?,
        onSuccess: (UserEntity) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            repository.registerUser(email, password, username, bio, avatarUri)
                .onSuccess { user ->
                    _statusBanner.value = "ID created! Your KOK ID is ${user.userId}"
                    onSuccess(user)
                }
                .onFailure { onError(it.message ?: "Registration failed.") }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            _activeRoomId.value?.let { repository.leaveRoom(it) }
            _activeRoomId.value = null
            audioEngine.releaseSession()
            repository.signOut()
        }
    }

    fun updateProfile(username: String, bio: String, avatarUri: String?, onDone: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val res = repository.updateProfile(username, bio, avatarUri)
            onDone(res)
        }
    }

    fun updateOnlineStatus(status: String) {
        viewModelScope.launch { repository.updateOnlineStatus(status) }
    }

    fun changePassword(currentPwd: String, newPwd: String, onDone: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            onDone(repository.changePassword(currentPwd, newPwd))
        }
    }

    fun deleteAccount(onDone: () -> Unit) {
        viewModelScope.launch {
            _activeRoomId.value = null
            audioEngine.releaseSession()
            repository.deleteCurrentAccount()
            onDone()
        }
    }

    fun createRoom(
        name: String,
        description: String,
        category: String,
        topic: String,
        coverUri: String?,
        isPrivate: Boolean,
        password: String,
        onSuccess: (RoomEntity) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            repository.createRoom(name, description, category, topic, coverUri, isPrivate, password)
                .onSuccess {
                    _statusBanner.value = "Room \"${it.name}\" (${it.roomId}) is now live!"
                    onSuccess(it)
                }
                .onFailure { onError(it.message ?: "Could not create room.") }
        }
    }

    fun joinRoom(
        roomId: String,
        passwordAttempt: String? = null,
        onSuccess: (RoomEntity) -> Unit,
        onError: (String) -> Unit,
        bypassPasswordAsAdmin: Boolean = false
    ) {
        viewModelScope.launch {
            repository.joinRoom(roomId, passwordAttempt, bypassPasswordAsAdmin)
                .onSuccess { room ->
                    _activeRoomId.value = room.roomId
                    audioEngine.configureSession(speakerOn = true)
                    audioEngine.playAcousticCue(659.25, 95)
                    onSuccess(room)
                }
                .onFailure { onError(it.message ?: "Unable to join room.") }
        }
    }

    fun enterAudioSession(roomId: String, unmuted: Boolean) {
        _activeRoomId.value = roomId
        audioEngine.configureSession(audioEngine.isSpeakerOn.value)
        if (unmuted && audioEngine.hasRecordPermission()) {
            audioEngine.startMicCapture(noiseGateEnabled.value)
        } else {
            audioEngine.stopMicCapture()
        }
    }

    fun toggleSelfMute(roomId: String, currentlyMuted: Boolean) {
        viewModelScope.launch {
            val newMuted = !currentlyMuted
            repository.setSelfMuted(roomId, newMuted)
            if (newMuted) {
                audioEngine.stopMicCapture()
                audioEngine.playAcousticCue(392.0, 65)
            } else if (audioEngine.hasRecordPermission()) {
                audioEngine.startMicCapture(noiseGateEnabled.value)
                audioEngine.playAcousticCue(587.33, 65)
            }
        }
    }

    fun toggleSpeaker() {
        val next = !audioEngine.isSpeakerOn.value
        audioEngine.setSpeakerOn(next)
    }

    fun leaveRoom(roomId: String) {
        viewModelScope.launch {
            audioEngine.playAcousticCue(349.23, 85)
            audioEngine.releaseSession()
            _activeRoomId.value = null
            repository.leaveRoom(roomId)
        }
    }

    fun deleteRoom(roomId: String) {
        viewModelScope.launch {
            repository.deleteRoom(roomId)
                .onSuccess { _statusBanner.value = "Room removed." }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun toggleHostMuteMember(roomId: String, targetUserId: String) {
        viewModelScope.launch {
            repository.toggleHostMuteMember(roomId, targetUserId)
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun toggleAdminRole(roomId: String, targetUserId: String) {
        viewModelScope.launch {
            repository.toggleAdminRole(roomId, targetUserId)
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun kickMember(roomId: String, targetUserId: String) {
        viewModelScope.launch {
            repository.kickMember(roomId, targetUserId)
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun sendRoomChatMessage(roomId: String, text: String) {
        viewModelScope.launch { repository.sendRoomChatMessage(roomId, text) }
    }

    fun inviteUserToRoom(roomId: String, targetUserId: String) {
        viewModelScope.launch {
            repository.inviteUserToRoom(roomId, targetUserId)
                .onSuccess { _statusBanner.value = "Room invitation sent to ID $targetUserId." }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun moveToSeat(roomId: String, seatIndex: Int) {
        viewModelScope.launch {
            repository.moveToSeat(roomId, seatIndex)
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun sendRoomGift(
        roomId: String,
        giftName: String,
        unitCostCoins: Long,
        quantity: Int,
        recipientName: String,
        onGiftResult: (GiftSendResult) -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.sendRoomGift(roomId, giftName, unitCostCoins, quantity, recipientName)
                .onSuccess { result ->
                    audioEngine.playAcousticCue(if (result.milestoneReached != null) 880.0 else 740.0, 120)
                    if (result.milestoneReached != null) {
                        _statusBanner.value = "Rocket Level ${result.newRocketLevel} launched! +${KokRepository.formatMillions(result.bonusAwarded)} reward!"
                    }
                    onGiftResult(result)
                }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun grantGameRewardCoins(rewardTitle: String, coinsWon: Long) {
        viewModelScope.launch {
            repository.grantGameRewardCoins(rewardTitle, coinsWon)
                .onSuccess { won ->
                    audioEngine.playAcousticCue(784.0, 110)
                    _statusBanner.value = "You won +${KokRepository.formatMillions(won)} coins!"
                }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun resolveGreedyRound(
        roomId: String,
        gameName: String,
        placedBets: Map<String, Long>,
        winningOption: String,
        winningMultiplier: Int,
        onOutcome: (GreedyRoundOutcome) -> Unit
    ) {
        viewModelScope.launch {
            repository.resolveGreedyRound(roomId, gameName, placedBets, winningOption, winningMultiplier)
                .onSuccess { outcome ->
                    if (outcome.payoutCoins > 0L) {
                        audioEngine.playAcousticCue(880.0, 130)
                    } else if (outcome.totalBetCoins > 0L) {
                        audioEngine.playAcousticCue(392.0, 90)
                    }
                    onOutcome(outcome)
                }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun resolveRocketCrashRound(
        roomId: String,
        bet1Coins: Long,
        cashOut1Multiplier: Double?,
        bet2Coins: Long,
        cashOut2Multiplier: Double?,
        crashedAtMultiplier: Double,
        onOutcome: (GreedyRoundOutcome) -> Unit
    ) {
        viewModelScope.launch {
            repository.resolveRocketCrashRound(
                roomId = roomId,
                bet1Coins = bet1Coins,
                cashOut1Multiplier = cashOut1Multiplier,
                bet2Coins = bet2Coins,
                cashOut2Multiplier = cashOut2Multiplier,
                crashedAtMultiplier = crashedAtMultiplier
            )
                .onSuccess { outcome ->
                    if (outcome.payoutCoins > 0L) {
                        audioEngine.playAcousticCue(987.77, 150)
                    } else if (outcome.totalBetCoins > 0L) {
                        audioEngine.playAcousticCue(220.0, 130)
                    }
                    onOutcome(outcome)
                }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun startGameMusic() {
        audioEngine.startGameMusic()
    }

    fun stopGameMusic() {
        audioEngine.stopGameMusic()
    }

    fun toggleGameMusic(playWhenEnabled: Boolean = true) {
        audioEngine.toggleGameMusic(playWhenEnabled)
    }

    fun claimDailyWalletBonus() {
        viewModelScope.launch {
            repository.claimDailyWalletBonus()
                .onSuccess { bonus ->
                    _statusBanner.value = "Claimed +${KokRepository.formatMillions(bonus)} coins!"
                }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun topUpWalletCoins(packageTitle: String, coinsToAdd: Long) {
        viewModelScope.launch {
            repository.topUpWalletCoins(packageTitle, coinsToAdd)
                .onSuccess { added ->
                    _statusBanner.value = "Added +${KokRepository.formatMillions(added)} coins to KOK Wallet!"
                }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun redeemInviteCode(code: String, onDone: (Result<Long>) -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.redeemInviteCode(code)
            result.onSuccess { bonus ->
                _statusBanner.value = "Invite code applied! +${KokRepository.formatMillions(bonus)} coins added!"
            }.onFailure {
                _statusBanner.value = it.message
            }
            onDone(result)
        }
    }

    fun purchaseVipTier(targetTier: String, costCoins: Long) {
        viewModelScope.launch {
            repository.purchaseVipTier(targetTier, costCoins)
                .onSuccess { tier ->
                    _statusBanner.value = "$tier membership unlocked!"
                }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun sendFriendRequest(targetUserId: String) {
        viewModelScope.launch {
            repository.sendFriendRequest(targetUserId)
                .onSuccess { _statusBanner.value = "Friend request sent to ID $targetUserId." }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun respondToFriendRequest(relationId: String, accept: Boolean) {
        viewModelScope.launch {
            repository.respondToFriendRequest(relationId, accept)
                .onSuccess {
                    _statusBanner.value = if (accept) "Friend request accepted!" else "Friend request declined."
                }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun sendDirectMessage(receiverId: String, text: String, imageUri: String?) {
        viewModelScope.launch {
            repository.sendDirectMessage(receiverId, text, imageUri)
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun markConversationRead(otherUserId: String) {
        viewModelScope.launch { repository.markConversationRead(otherUserId) }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch { repository.markAllNotificationsRead() }
    }

    fun markNotificationRead(id: Long) {
        viewModelScope.launch { repository.markNotificationRead(id) }
    }

    fun setNoiseGateEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setNoiseGateEnabled(enabled) }
    }

    fun setSystemNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setSystemNotificationsEnabled(enabled) }
    }

    fun setHighQualityAudioEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setHighQualityAudioEnabled(enabled) }
    }

    fun adminAdjustUserCoins(targetUserId: String, deltaCoins: Long, note: String) {
        viewModelScope.launch {
            repository.adminAdjustUserCoins(targetUserId, deltaCoins, note)
                .onSuccess { _statusBanner.value = it }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun adminSetUserVip(targetUserId: String, vipTier: String) {
        viewModelScope.launch {
            repository.adminSetUserVip(targetUserId, vipTier)
                .onSuccess { _statusBanner.value = it }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun adminBoostRoomRocket(roomId: String, addCoins: Long) {
        viewModelScope.launch {
            repository.adminBoostRoomRocket(roomId, addCoins)
                .onSuccess { _statusBanner.value = it }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun adminResetRoomRocket(roomId: String) {
        viewModelScope.launch {
            repository.adminResetRoomRocket(roomId)
                .onSuccess { _statusBanner.value = it }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun adminCloseRoom(roomId: String) {
        viewModelScope.launch {
            repository.adminCloseRoom(roomId)
                .onSuccess { _statusBanner.value = it }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun adminSendGlobalBroadcast(title: String, message: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.adminSendGlobalBroadcast(title, message)
                .onSuccess { count ->
                    _statusBanner.value = "Broadcast delivered to $count user(s)."
                    onSuccess()
                }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    fun adminClearGreedyHistory() {
        viewModelScope.launch {
            repository.adminClearGreedyHistory()
                .onSuccess { _statusBanner.value = "Greedy bet history cleared." }
                .onFailure { _statusBanner.value = it.message }
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.releaseSession()
    }
}
