package com.lunaparty.shared.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

class LunaRepository(
    private val db: LunaRoomDatabase,
    private val api: SupabaseApiService?
) {
    private val dao = db.dao()

    val isCloudConnected: Boolean
        get() = api != null

    suspend fun ensureOperationalCatalogSeeded() = withContext(Dispatchers.IO) {
        if (dao.getPaymentSettingsSync() == null) {
            val defaultSettings = PaymentSettings()
            dao.upsertPaymentSettings(PaymentSettingsEntity.fromModel(defaultSettings))
            runCatching { api?.upsertPaymentSettings(defaultSettings) }
        }
        if (dao.countCoinPackages() == 0) {
            dao.upsertCoinPackages(LunaConstants.DEFAULT_COIN_PACKAGES.map { CoinPackageEntity.fromModel(it) })
            LunaConstants.DEFAULT_COIN_PACKAGES.forEach { pkg ->
                runCatching { api?.upsertCoinPackage(pkg) }
            }
        }
        if (dao.countResellers() == 0) {
            dao.upsertResellers(LunaConstants.DEFAULT_RESELLERS.map { ResellerEntity.fromModel(it) })
            LunaConstants.DEFAULT_RESELLERS.forEach { reseller ->
                runCatching { api?.upsertReseller(reseller) }
            }
        }
        if (dao.countVoicePacks() == 0) {
            dao.upsertVoicePacks(LunaConstants.DEFAULT_VOICE_PACKS.map { VoicePackEntity.fromModel(it) })
            LunaConstants.DEFAULT_VOICE_PACKS.forEach { vp ->
                runCatching { api?.upsertVoicePack(vp) }
            }
        }
        // NOTE: conversations and private_messages intentionally remain completely empty on fresh install.
    }

    suspend fun syncFromCloud(currentUserId: String? = null) = withContext(Dispatchers.IO) {
        val remote = api ?: return@withContext
        runCatching {
            remote.getPaymentSettings().body()?.firstOrNull()?.let {
                dao.upsertPaymentSettings(PaymentSettingsEntity.fromModel(it))
            }
        }
        runCatching {
            remote.getUsers().body()?.let { list ->
                dao.upsertUsers(list.map { UserProfileEntity.fromModel(it) })
            }
        }
        runCatching {
            remote.getMoments().body()?.let { list ->
                dao.upsertMoments(list.map { MomentPostEntity.fromModel(it) })
            }
        }
        runCatching {
            remote.getRooms().body()?.let { list ->
                dao.upsertRooms(list.map { VoiceRoomEntity.fromModel(it) })
            }
        }
        runCatching {
            remote.getConversations().body()?.let { list ->
                dao.upsertConversations(list.map { ConversationEntity.fromModel(it) })
            }
        }
        runCatching {
            remote.getMatches().body()?.let { list ->
                dao.upsertMatches(list.map { UserMatchEntity.fromModel(it) })
            }
        }
        runCatching {
            remote.getCoinPackages().body()?.takeIf { it.isNotEmpty() }?.let { list ->
                dao.upsertCoinPackages(list.map { CoinPackageEntity.fromModel(it) })
            }
        }
        runCatching {
            remote.getResellers().body()?.takeIf { it.isNotEmpty() }?.let { list ->
                dao.upsertResellers(list.map { ResellerEntity.fromModel(it) })
            }
        }
        runCatching {
            remote.getTopUpRequests().body()?.let { list ->
                dao.upsertTopUpRequests(list.map { TopUpRequestEntity.fromModel(it) })
            }
        }
        runCatching {
            remote.getAgencies().body()?.let { list ->
                dao.upsertAgencies(list.map { AgencyEntity.fromModel(it) })
            }
        }
        runCatching {
            remote.getWithdrawals().body()?.let { list ->
                dao.upsertWithdrawals(list.map { WithdrawalRequestEntity.fromModel(it) })
            }
        }
        runCatching {
            remote.getVoicePacks().body()?.takeIf { it.isNotEmpty() }?.let { list ->
                dao.upsertVoicePacks(list.map { VoicePackEntity.fromModel(it) })
            }
        }
        runCatching {
            remote.getVerificationLogs().body()?.let { list ->
                dao.upsertVerificationLogs(list.map { VerificationLogEntity.fromModel(it) })
            }
        }
        if (!currentUserId.isNullOrBlank()) {
            runCatching {
                remote.getVisitors("eq.$currentUserId").body()?.let { list ->
                    dao.upsertVisitors(list.map { ProfileVisitorEntity.fromModel(it) })
                }
            }
        }
    }

    suspend fun syncRoomDetails(roomId: String) = withContext(Dispatchers.IO) {
        val remote = api ?: return@withContext
        runCatching {
            remote.getRoomSeats("eq.$roomId").body()?.let { list ->
                dao.upsertRoomSeats(list.map { RoomSeatEntity.fromModel(it) })
            }
        }
        runCatching {
            remote.getRoomMessages("eq.$roomId").body()?.let { list ->
                dao.upsertRoomMessages(list.map { RoomMessageEntity.fromModel(it) })
            }
        }
    }

    suspend fun syncConversationMessages(conversationId: String) = withContext(Dispatchers.IO) {
        val remote = api ?: return@withContext
        runCatching {
            remote.getPrivateMessages("eq.$conversationId").body()?.let { list ->
                dao.upsertPrivateMessages(list.map { PrivateMessageEntity.fromModel(it) })
            }
        }
    }

    // Reactive Streams
    fun observePaymentSettings(): Flow<PaymentSettings> =
        dao.observePaymentSettings().map { it?.toModel() ?: PaymentSettings() }

    fun observeUsers(): Flow<List<UserProfile>> =
        dao.observeUsers().map { list -> list.map { it.toModel() } }

    fun observeUser(uid: String): Flow<UserProfile?> =
        dao.observeUser(uid).map { it?.toModel() }

    fun observeMoments(): Flow<List<MomentPost>> =
        dao.observeMoments().map { list -> list.map { it.toModel() } }

    fun observeMomentComments(momentId: String): Flow<List<MomentComment>> =
        dao.observeMomentComments(momentId).map { list -> list.map { it.toModel() } }

    fun observeRooms(): Flow<List<VoiceRoom>> =
        dao.observeRooms().map { list -> list.map { it.toModel() } }

    fun observeRoom(roomId: String): Flow<VoiceRoom?> =
        dao.observeRoom(roomId).map { it?.toModel() }

    fun observeRoomSeats(roomId: String): Flow<List<RoomSeat>> =
        dao.observeRoomSeats(roomId).map { list -> list.map { it.toModel() } }

    fun observeRoomMessages(roomId: String): Flow<List<RoomMessage>> =
        dao.observeRoomMessages(roomId).map { list -> list.map { it.toModel() } }

    fun observeConversations(uid: String): Flow<List<Conversation>> =
        dao.observeConversations().map { list ->
            list.map { it.toModel() }.filter { it.participantUids.contains(uid) }
        }

    fun observePrivateMessages(conversationId: String): Flow<List<PrivateMessage>> =
        dao.observePrivateMessages(conversationId).map { list -> list.map { it.toModel() } }

    fun observeMatches(uid: String): Flow<List<UserMatch>> =
        dao.observeMatches().map { list ->
            list.map { it.toModel() }.filter { it.participantUids.contains(uid) }
        }

    fun observeCoinPackages(): Flow<List<CoinPackage>> =
        dao.observeCoinPackages().map { list -> list.map { it.toModel() } }

    fun observeResellers(): Flow<List<Reseller>> =
        dao.observeResellers().map { list -> list.map { it.toModel() } }

    fun observeTopUpRequests(): Flow<List<TopUpRequest>> =
        dao.observeTopUpRequests().map { list -> list.map { it.toModel() } }

    fun observeAgencies(): Flow<List<Agency>> =
        dao.observeAgencies().map { list -> list.map { it.toModel() } }

    fun observeWithdrawals(): Flow<List<WithdrawalRequest>> =
        dao.observeWithdrawals().map { list -> list.map { it.toModel() } }

    fun observeVoicePacks(): Flow<List<VoicePack>> =
        dao.observeVoicePacks().map { list -> list.map { it.toModel() } }

    fun observeVerificationLogs(): Flow<List<VerificationLog>> =
        dao.observeVerificationLogs().map { list -> list.map { it.toModel() } }

    fun observeVisitors(uid: String): Flow<List<ProfileVisitor>> =
        dao.observeVisitors(uid).map { list -> list.map { it.toModel() } }

    // Payment Settings (Admin live edit for IBAN & SadaPay)
    suspend fun updatePaymentSettings(
        ibanNumber: String,
        sadaPayNumber: String,
        accountHolderName: String,
        offlineNotice: String
    ) = withContext(Dispatchers.IO) {
        val updated = PaymentSettings(
            id = "default",
            ibanNumber = ibanNumber.trim(),
            sadaPayNumber = sadaPayNumber.trim(),
            accountHolderName = accountHolderName.trim(),
            offlineNotice = offlineNotice.trim(),
            updatedAtMs = System.currentTimeMillis()
        )
        dao.upsertPaymentSettings(PaymentSettingsEntity.fromModel(updated))
        runCatching { api?.upsertPaymentSettings(updated) }
    }

    // Users & Profile
    suspend fun getUser(uid: String): UserProfile? = withContext(Dispatchers.IO) {
        dao.getUserSync(uid)?.toModel()
    }

    suspend fun saveUserProfile(profile: UserProfile) = withContext(Dispatchers.IO) {
        val updated = profile.copy(
            id = profile.id.ifBlank { profile.userId },
            updatedAtMs = System.currentTimeMillis()
        )
        dao.upsertUser(UserProfileEntity.fromModel(updated))
        runCatching { api?.upsertUser(updated) }
    }

    suspend fun recordVerificationLog(log: VerificationLog) = withContext(Dispatchers.IO) {
        val id = log.id.ifBlank { "vlog_${UUID.randomUUID().toString().take(8)}" }
        val entry = log.copy(id = id, createdAtMs = System.currentTimeMillis())
        dao.upsertVerificationLog(VerificationLogEntity.fromModel(entry))
        runCatching { api?.insertVerificationLog(entry) }
    }

    suspend fun recordProfileVisit(targetUserId: String, visitor: UserProfile) = withContext(Dispatchers.IO) {
        if (targetUserId == visitor.userId) return@withContext
        val id = "${targetUserId}_${visitor.userId}"
        val entry = ProfileVisitor(
            id = id,
            targetUserId = targetUserId,
            visitorId = visitor.userId,
            visitorName = visitor.displayName,
            visitorAvatar = visitor.avatarUrl,
            visitedAtMs = System.currentTimeMillis()
        )
        dao.upsertVisitor(ProfileVisitorEntity.fromModel(entry))
        runCatching { api?.upsertVisitor(entry) }

        val target = dao.getUserSync(targetUserId)?.toModel()
        if (target != null) {
            saveUserProfile(target.copy(visitorsCount = target.visitorsCount + 1L))
        }
    }

    suspend fun toggleFollowAndMatch(currentUser: UserProfile, targetUser: UserProfile) = withContext(Dispatchers.IO) {
        val sorted = listOf(currentUser.userId, targetUser.userId).sorted()
        val matchId = "match_${sorted[0]}_${sorted[1]}"
        val match = UserMatch(
            id = matchId,
            participantUids = sorted,
            userAId = sorted[0],
            userAName = if (sorted[0] == currentUser.userId) currentUser.displayName else targetUser.displayName,
            userBId = sorted[1],
            userBName = if (sorted[1] == currentUser.userId) currentUser.displayName else targetUser.displayName,
            status = "MATCHED",
            updatedAtMs = System.currentTimeMillis()
        )
        dao.upsertMatch(UserMatchEntity.fromModel(match))
        runCatching { api?.upsertMatch(match) }

        saveUserProfile(currentUser.copy(followingCount = currentUser.followingCount + 1L, friendsCount = currentUser.friendsCount + 1L))
        saveUserProfile(targetUser.copy(followersCount = targetUser.followersCount + 1L, friendsCount = targetUser.friendsCount + 1L))
    }

    suspend fun setRelationship(currentUser: UserProfile, partnerName: String, status: String) = withContext(Dispatchers.IO) {
        saveUserProfile(currentUser.copy(relationshipStatus = status, relationshipPartnerName = partnerName))
    }

    // Moments
    suspend fun createMoment(
        author: UserProfile,
        caption: String,
        mediaUrl: String,
        mediaType: String,
        durationSec: Long
    ) = withContext(Dispatchers.IO) {
        val id = "mom_${UUID.randomUUID().toString().take(10)}"
        val post = MomentPost(
            id = id,
            authorId = author.userId,
            authorName = author.displayName,
            authorAvatar = author.avatarUrl,
            authorGender = author.gender,
            authorVipLevel = author.vipLevel,
            authorFrame = author.animatedAvatarFrame,
            authorBadge = author.activeBadge,
            caption = caption,
            mediaUrl = mediaUrl,
            mediaType = mediaType,
            durationSec = durationSec,
            distanceKm = author.distanceKm,
            likesCount = 0L,
            commentsCount = 0L,
            active = true
        )
        dao.upsertMoment(MomentPostEntity.fromModel(post))
        runCatching { api?.upsertMoment(post) }
    }

    suspend fun likeMoment(moment: MomentPost) = withContext(Dispatchers.IO) {
        val updated = moment.copy(likesCount = moment.likesCount + 1L, updatedAtMs = System.currentTimeMillis())
        dao.upsertMoment(MomentPostEntity.fromModel(updated))
        runCatching { api?.upsertMoment(updated) }
    }

    suspend fun addMomentComment(moment: MomentPost, author: UserProfile, text: String) = withContext(Dispatchers.IO) {
        val comment = MomentComment(
            id = "cmt_${UUID.randomUUID().toString().take(10)}",
            momentId = moment.id,
            authorId = author.userId,
            authorName = author.displayName,
            text = text
        )
        dao.upsertMomentComments(listOf(MomentCommentEntity.fromModel(comment)))
        runCatching { api?.insertMomentComment(comment) }

        val updated = moment.copy(commentsCount = moment.commentsCount + 1L, updatedAtMs = System.currentTimeMillis())
        dao.upsertMoment(MomentPostEntity.fromModel(updated))
        runCatching { api?.upsertMoment(updated) }
    }

    suspend fun deleteMoment(momentId: String) = withContext(Dispatchers.IO) {
        dao.deleteMoment(momentId)
        runCatching { api?.deleteMoment("eq.$momentId") }
    }

    // Rooms
    suspend fun createVoiceRoom(
        host: UserProfile,
        title: String,
        category: String,
        requestedBackground: String
    ): String = withContext(Dispatchers.IO) {
        val canUseCustomBg = host.vipLevel >= 5L || host.unlockedRoomBackgrounds.contains(requestedBackground)
        val approvedBg = if (canUseCustomBg) requestedBackground else "DEFAULT"
        val roomId = "room_${UUID.randomUUID().toString().take(8)}"
        val room = VoiceRoom(
            id = roomId,
            hostId = host.userId,
            hostName = host.displayName,
            hostAvatar = host.avatarUrl,
            hostGender = host.gender,
            hostVipLevel = host.vipLevel,
            hostBadge = host.activeBadge,
            hostFrame = host.animatedAvatarFrame,
            title = title,
            hostBio = host.bio.ifBlank { "Live audio party room" },
            category = category,
            coverUrl = host.avatarUrl,
            roomLevel = (host.vipLevel + 1L).coerceAtLeast(1L),
            listenerCount = 1L,
            backgroundTheme = approvedBg,
            active = true
        )
        dao.upsertRoom(VoiceRoomEntity.fromModel(room))
        runCatching { api?.upsertRoom(room) }

        val seats = (0L..7L).map { idx ->
            RoomSeat(
                id = "${roomId}_seat_$idx",
                roomId = roomId,
                seatIndex = idx,
                occupantId = if (idx == 0L) host.userId else "",
                occupantName = if (idx == 0L) host.displayName else "",
                occupantAvatar = if (idx == 0L) host.avatarUrl else "",
                occupantVipLevel = if (idx == 0L) host.vipLevel else 0L,
                occupantFrame = if (idx == 0L) host.animatedAvatarFrame else "",
                occupantBadge = if (idx == 0L) host.activeBadge else ""
            )
        }
        dao.upsertRoomSeats(seats.map { RoomSeatEntity.fromModel(it) })
        seats.forEach { s -> runCatching { api?.upsertRoomSeat(s) } }
        roomId
    }

    suspend fun joinRoomAndAnnounce(roomId: String, user: UserProfile, voicePackKey: String) = withContext(Dispatchers.IO) {
        val existingSeats = dao.getRoomSeatsSync(roomId)
        if (existingSeats.isEmpty()) {
            val defaultSeats = (0L..7L).map { idx ->
                RoomSeat(id = "${roomId}_seat_$idx", roomId = roomId, seatIndex = idx)
            }
            dao.upsertRoomSeats(defaultSeats.map { RoomSeatEntity.fromModel(it) })
            defaultSeats.forEach { s -> runCatching { api?.upsertRoomSeat(s) } }
        }
        val entryMsg = RoomMessage(
            id = "rmsg_${UUID.randomUUID().toString().take(10)}",
            roomId = roomId,
            senderId = user.userId,
            senderName = user.displayName,
            senderVipLevel = user.vipLevel,
            senderBadge = user.activeBadge,
            senderFrame = user.animatedAvatarFrame,
            senderVoicePack = voicePackKey,
            text = "${user.displayName} joined the room",
            type = "ENTRY"
        )
        dao.upsertRoomMessage(RoomMessageEntity.fromModel(entryMsg))
        runCatching { api?.insertRoomMessage(entryMsg) }
        syncRoomDetails(roomId)
    }

    suspend fun takeOrLeaveSeat(roomId: String, seatIndex: Long, user: UserProfile) = withContext(Dispatchers.IO) {
        val seatId = "${roomId}_seat_$seatIndex"
        val currentSeat = dao.getRoomSeatsSync(roomId).find { it.seatIndex == seatIndex }?.toModel()
            ?: RoomSeat(id = seatId, roomId = roomId, seatIndex = seatIndex)
        val updated = if (currentSeat.occupantId == user.userId) {
            currentSeat.copy(
                occupantId = "", occupantName = "", occupantAvatar = "",
                occupantVipLevel = 0L, occupantFrame = "", occupantBadge = "",
                muted = false, speaking = false, updatedAtMs = System.currentTimeMillis()
            )
        } else if (currentSeat.occupantId.isBlank() && !currentSeat.locked) {
            currentSeat.copy(
                occupantId = user.userId, occupantName = user.displayName, occupantAvatar = user.avatarUrl,
                occupantVipLevel = user.vipLevel, occupantFrame = user.animatedAvatarFrame,
                occupantBadge = user.activeBadge, muted = false, speaking = false,
                updatedAtMs = System.currentTimeMillis()
            )
        } else currentSeat

        dao.upsertRoomSeat(RoomSeatEntity.fromModel(updated))
        runCatching { api?.upsertRoomSeat(updated) }
    }

    suspend fun setSeatMicState(roomId: String, seatIndex: Long, muted: Boolean, speaking: Boolean) = withContext(Dispatchers.IO) {
        val seat = dao.getRoomSeatsSync(roomId).find { it.seatIndex == seatIndex }?.toModel() ?: return@withContext
        val updated = seat.copy(muted = muted, speaking = speaking, updatedAtMs = System.currentTimeMillis())
        dao.upsertRoomSeat(RoomSeatEntity.fromModel(updated))
        runCatching { api?.upsertRoomSeat(updated) }
    }

    suspend fun updateRoomBackground(room: VoiceRoom, user: UserProfile, theme: String): Result<Unit> = withContext(Dispatchers.IO) {
        val allowed = user.vipLevel >= 5L || user.unlockedRoomBackgrounds.contains(theme) || theme == "DEFAULT"
        if (!allowed) {
            return@withContext Result.failure(IllegalStateException("Requires VIP 5+ badge or Admin unlock for this animated background."))
        }
        val updated = room.copy(backgroundTheme = theme, updatedAtMs = System.currentTimeMillis())
        dao.upsertRoom(VoiceRoomEntity.fromModel(updated))
        runCatching { api?.upsertRoom(updated) }
        Result.success(Unit)
    }

    suspend fun sendRoomChatMessage(roomId: String, user: UserProfile, text: String) = withContext(Dispatchers.IO) {
        val msg = RoomMessage(
            id = "rmsg_${UUID.randomUUID().toString().take(10)}",
            roomId = roomId,
            senderId = user.userId,
            senderName = user.displayName,
            senderVipLevel = user.vipLevel,
            senderBadge = user.activeBadge,
            senderFrame = user.animatedAvatarFrame,
            text = text,
            type = "CHAT"
        )
        dao.upsertRoomMessage(RoomMessageEntity.fromModel(msg))
        runCatching { api?.insertRoomMessage(msg) }
    }

    suspend fun sendRoomGift(
        roomId: String,
        sender: UserProfile,
        recipientId: String,
        gift: GiftCatalogItem
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val freshSender = dao.getUserSync(sender.userId)?.toModel() ?: sender
        if (freshSender.coins < gift.coins) {
            return@withContext Result.failure(IllegalStateException("Not enough coins. Need ${gift.coins} coins."))
        }
        saveUserProfile(freshSender.copy(coins = freshSender.coins - gift.coins))

        val recipient = dao.getUserSync(recipientId)?.toModel()
        if (recipient != null) {
            saveUserProfile(recipient.copy(diamonds = recipient.diamonds + gift.diamondsEarned))
        }
        val giftMsg = RoomMessage(
            id = "rmsg_${UUID.randomUUID().toString().take(10)}",
            roomId = roomId,
            senderId = sender.userId,
            senderName = sender.displayName,
            senderVipLevel = sender.vipLevel,
            senderBadge = sender.activeBadge,
            text = "sent ${gift.emoji} ${gift.name} (${gift.coins} Coins)",
            type = "GIFT",
            giftName = gift.name,
            giftCoins = gift.coins
        )
        dao.upsertRoomMessage(RoomMessageEntity.fromModel(giftMsg))
        runCatching { api?.insertRoomMessage(giftMsg) }
        Result.success(Unit)
    }

    // Private Messaging (30 Coins per message; empty on fresh install)
    suspend fun openOrCreateConversation(currentUser: UserProfile, otherId: String, otherName: String, otherAvatar: String): String =
        withContext(Dispatchers.IO) {
            val sorted = listOf(currentUser.userId, otherId).sorted()
            val convoId = "chat_${sorted[0]}_${sorted[1]}"
            val existing = dao.getConversationSync(convoId)?.toModel()
            if (existing == null) {
                val created = Conversation(
                    id = convoId,
                    participantUids = sorted,
                    participantNames = mapOf(currentUser.userId to currentUser.displayName, otherId to otherName),
                    participantAvatars = mapOf(currentUser.userId to currentUser.avatarUrl, otherId to otherAvatar),
                    unreadCounts = mapOf(currentUser.userId to 0L, otherId to 0L)
                )
                dao.upsertConversation(ConversationEntity.fromModel(created))
                runCatching { api?.upsertConversation(created) }
            }
            syncConversationMessages(convoId)
            convoId
        }

    /**
     * When user clicks "Message / Contact" on a Reseller ID in Offline Recharge, opens their real-time
     * conversation AND posts an automatic reseller payment info card containing the live Admin-configured
     * IBAN + SadaPay Number + Account Holder Name so the user immediately receives payment details.
     */
    suspend fun openResellerRechargeChat(currentUser: UserProfile, reseller: Reseller): String = withContext(Dispatchers.IO) {
        val convoId = openOrCreateConversation(
            currentUser = currentUser,
            otherId = reseller.resellerUserId,
            otherName = reseller.displayName,
            otherAvatar = reseller.avatarUrl
        )
        val settings = dao.getPaymentSettingsSync()?.toModel() ?: PaymentSettings()
        val effectiveIban = reseller.ibanOverride.ifBlank { settings.ibanNumber }
        val effectiveSadaPay = reseller.sadaPayOverride.ifBlank { settings.sadaPayNumber }
        val holder = settings.accountHolderName

        val infoText = buildString {
            appendLine("OFFICIAL OFFLINE RECHARGE DETAILS")
            appendLine("Reseller: ${reseller.displayName} (${reseller.resellerUserId})")
            appendLine("Bank IBAN: $effectiveIban")
            appendLine("SadaPay Number: $effectiveSadaPay")
            appendLine("Account Title: $holder")
            append("Send your coin package PKR amount & reply here with screenshot/TXN ID.")
        }

        val lastMsg = dao.getLastPrivateMessage(convoId)
        if (lastMsg == null || lastMsg.type != "PAYMENT_INFO" || lastMsg.text != infoText) {
            val sorted = listOf(currentUser.userId, reseller.resellerUserId).sorted()
            val msg = PrivateMessage(
                id = "pmsg_${UUID.randomUUID().toString().take(10)}",
                conversationId = convoId,
                participantUids = sorted,
                senderId = reseller.resellerUserId,
                senderName = reseller.displayName,
                text = infoText,
                type = "PAYMENT_INFO",
                coinsSpent = 0L
            )
            dao.upsertPrivateMessage(PrivateMessageEntity.fromModel(msg))
            runCatching { api?.insertPrivateMessage(msg) }

            val convo = dao.getConversationSync(convoId)?.toModel()
            if (convo != null) {
                val updatedConvo = convo.copy(
                    lastMessage = "IBAN: $effectiveIban • SadaPay: $effectiveSadaPay",
                    lastSenderId = reseller.resellerUserId,
                    messageCount = convo.messageCount + 1L,
                    updatedAtMs = System.currentTimeMillis()
                )
                dao.upsertConversation(ConversationEntity.fromModel(updatedConvo))
                runCatching { api?.upsertConversation(updatedConvo) }
            }
        }
        convoId
    }

    suspend fun sendPrivateMessageWithCoinCost(
        conversationId: String,
        sender: UserProfile,
        otherUserId: String,
        text: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val freshSender = dao.getUserSync(sender.userId)?.toModel() ?: sender
        val cost = LunaConstants.PRIVATE_MESSAGE_COIN_COST
        if (freshSender.coins < cost) {
            return@withContext Result.failure(IllegalStateException("Insufficient coins. Each private message costs $cost Coins."))
        }
        saveUserProfile(freshSender.copy(coins = freshSender.coins - cost))

        val sorted = listOf(sender.userId, otherUserId).sorted()
        val msg = PrivateMessage(
            id = "pmsg_${UUID.randomUUID().toString().take(10)}",
            conversationId = conversationId,
            participantUids = sorted,
            senderId = sender.userId,
            senderName = sender.displayName,
            text = text,
            type = "TEXT",
            coinsSpent = cost
        )
        dao.upsertPrivateMessage(PrivateMessageEntity.fromModel(msg))
        runCatching { api?.insertPrivateMessage(msg) }

        val convo = dao.getConversationSync(conversationId)?.toModel()
        if (convo != null) {
            val nextUnread = convo.unreadCounts.toMutableMap()
            nextUnread[otherUserId] = (nextUnread[otherUserId] ?: 0L) + 1L
            nextUnread[sender.userId] = 0L
            val updated = convo.copy(
                lastMessage = text,
                lastSenderId = sender.userId,
                unreadCounts = nextUnread,
                messageCount = convo.messageCount + 1L,
                updatedAtMs = System.currentTimeMillis()
            )
            dao.upsertConversation(ConversationEntity.fromModel(updated))
            runCatching { api?.upsertConversation(updated) }
        }
        Result.success(Unit)
    }

    suspend fun markConversationRead(conversationId: String, userId: String) = withContext(Dispatchers.IO) {
        val convo = dao.getConversationSync(conversationId)?.toModel() ?: return@withContext
        val nextUnread = convo.unreadCounts.toMutableMap()
        nextUnread[userId] = 0L
        val updated = convo.copy(unreadCounts = nextUnread)
        dao.upsertConversation(ConversationEntity.fromModel(updated))
        runCatching { api?.upsertConversation(updated) }
    }

    suspend fun toggleFavoriteConversation(conversation: Conversation, userId: String) = withContext(Dispatchers.IO) {
        val nextFavs = if (conversation.favoriteBy.contains(userId)) {
            conversation.favoriteBy - userId
        } else {
            conversation.favoriteBy + userId
        }
        val updated = conversation.copy(favoriteBy = nextFavs)
        dao.upsertConversation(ConversationEntity.fromModel(updated))
        runCatching { api?.upsertConversation(updated) }
    }

    // Recharge & Top-Up Requests
    suspend fun completeGooglePlayCoinTopUp(
        user: UserProfile,
        pkg: CoinPackage,
        purchaseToken: String
    ) = withContext(Dispatchers.IO) {
        val fresh = dao.getUserSync(user.userId)?.toModel() ?: user
        saveUserProfile(fresh.copy(coins = fresh.coins + pkg.coins))
        val req = TopUpRequest(
            id = "top_${UUID.randomUUID().toString().take(10)}",
            userId = user.userId,
            userName = user.displayName,
            packageId = pkg.id,
            coins = pkg.coins,
            pricePkr = pkg.pricePkr,
            paymentMethod = "GOOGLE_PLAY",
            referenceCode = purchaseToken.take(24),
            status = "COMPLETED"
        )
        dao.upsertTopUpRequest(TopUpRequestEntity.fromModel(req))
        runCatching { api?.upsertTopUpRequest(req) }
    }

    suspend fun submitOfflineTransferRequest(
        user: UserProfile,
        pkg: CoinPackage,
        method: String,
        referenceCode: String
    ) = withContext(Dispatchers.IO) {
        val settings = dao.getPaymentSettingsSync()?.toModel() ?: PaymentSettings()
        val req = TopUpRequest(
            id = "top_${UUID.randomUUID().toString().take(10)}",
            userId = user.userId,
            userName = user.displayName,
            packageId = pkg.id,
            coins = pkg.coins,
            pricePkr = pkg.pricePkr,
            paymentMethod = method,
            referenceCode = referenceCode.trim(),
            ibanTarget = settings.ibanNumber,
            sadaPayTarget = settings.sadaPayNumber,
            status = "PENDING"
        )
        dao.upsertTopUpRequest(TopUpRequestEntity.fromModel(req))
        runCatching { api?.upsertTopUpRequest(req) }
    }

    suspend fun approveOfflineTopUp(req: TopUpRequest) = withContext(Dispatchers.IO) {
        if (req.status == "COMPLETED") return@withContext
        val user = dao.getUserSync(req.userId)?.toModel()
        if (user != null) {
            saveUserProfile(user.copy(coins = user.coins + req.coins))
        }
        val updated = req.copy(status = "COMPLETED", updatedAtMs = System.currentTimeMillis())
        dao.upsertTopUpRequest(TopUpRequestEntity.fromModel(updated))
        runCatching { api?.upsertTopUpRequest(updated) }
    }

    suspend fun rejectOfflineTopUp(req: TopUpRequest) = withContext(Dispatchers.IO) {
        val updated = req.copy(status = "REJECTED", updatedAtMs = System.currentTimeMillis())
        dao.upsertTopUpRequest(TopUpRequestEntity.fromModel(updated))
        runCatching { api?.upsertTopUpRequest(updated) }
    }

    // Agencies & Withdrawals
    suspend fun createOrJoinAgency(user: UserProfile, agencyName: String?, existingAgency: Agency?) = withContext(Dispatchers.IO) {
        if (existingAgency != null) {
            val updated = existingAgency.copy(memberCount = existingAgency.memberCount + 1L, updatedAtMs = System.currentTimeMillis())
            dao.upsertAgency(AgencyEntity.fromModel(updated))
            runCatching { api?.upsertAgency(updated) }
            saveUserProfile(user.copy(agencyId = existingAgency.id))
        } else if (!agencyName.isNullOrBlank()) {
            val id = "ag_${UUID.randomUUID().toString().take(8)}"
            val created = Agency(
                id = id,
                name = agencyName.trim(),
                ownerId = user.userId,
                ownerName = user.displayName,
                memberCount = 1L,
                totalDiamonds = user.diamonds
            )
            dao.upsertAgency(AgencyEntity.fromModel(created))
            runCatching { api?.upsertAgency(created) }
            saveUserProfile(user.copy(agencyId = id))
        }
    }

    suspend fun submitWithdrawal(
        user: UserProfile,
        diamonds: Long,
        payoutMethod: String,
        accountInfo: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val fresh = dao.getUserSync(user.userId)?.toModel() ?: user
        if (diamonds <= 0L || fresh.diamonds < diamonds) {
            return@withContext Result.failure(IllegalStateException("Insufficient diamonds for withdrawal."))
        }
        saveUserProfile(fresh.copy(diamonds = fresh.diamonds - diamonds))
        val req = WithdrawalRequest(
            id = "wd_${UUID.randomUUID().toString().take(10)}",
            userId = user.userId,
            userName = user.displayName,
            agencyId = user.agencyId,
            diamonds = diamonds,
            payoutPkr = diamonds * 2L,
            payoutMethod = payoutMethod,
            accountInfo = accountInfo.trim(),
            status = "PENDING"
        )
        dao.upsertWithdrawal(WithdrawalRequestEntity.fromModel(req))
        runCatching { api?.upsertWithdrawal(req) }
        Result.success(Unit)
    }

    suspend fun updateWithdrawalStatus(req: WithdrawalRequest, newStatus: String) = withContext(Dispatchers.IO) {
        val updated = req.copy(status = newStatus, updatedAtMs = System.currentTimeMillis())
        dao.upsertWithdrawal(WithdrawalRequestEntity.fromModel(updated))
        runCatching { api?.upsertWithdrawal(updated) }
    }

    // Admin Controls
    suspend fun adminBanUser(user: UserProfile, ban: Boolean) = withContext(Dispatchers.IO) {
        saveUserProfile(user.copy(banned = ban))
    }

    suspend fun adminAdjustWallet(user: UserProfile, coinDelta: Long, diamondDelta: Long) = withContext(Dispatchers.IO) {
        saveUserProfile(
            user.copy(
                coins = (user.coins + coinDelta).coerceAtLeast(0L),
                diamonds = (user.diamonds + diamondDelta).coerceAtLeast(0L)
            )
        )
    }

    suspend fun adminUpdateUserPrivileges(
        user: UserProfile,
        vipLevel: Long,
        activeBadge: String,
        animatedFrame: String,
        unlockedBackgrounds: List<String>,
        customVoiceUrl: String
    ) = withContext(Dispatchers.IO) {
        val nextBadges = if (activeBadge.isNotBlank() && !user.badges.contains(activeBadge)) {
            user.badges + activeBadge
        } else user.badges
        saveUserProfile(
            user.copy(
                vipLevel = vipLevel,
                activeBadge = activeBadge,
                badges = nextBadges,
                animatedAvatarFrame = animatedFrame,
                unlockedRoomBackgrounds = unlockedBackgrounds,
                customVoicePackUrl = customVoiceUrl
            )
        )
    }

    suspend fun upsertCoinPackage(pkg: CoinPackage) = withContext(Dispatchers.IO) {
        val id = pkg.id.ifBlank { "pkg_${pkg.coins}" }
        val finalPkg = pkg.copy(id = id, updatedAtMs = System.currentTimeMillis())
        dao.upsertCoinPackage(CoinPackageEntity.fromModel(finalPkg))
        runCatching { api?.upsertCoinPackage(finalPkg) }
    }

    suspend fun deleteCoinPackage(id: String) = withContext(Dispatchers.IO) {
        dao.deleteCoinPackage(id)
        runCatching { api?.deleteCoinPackage("eq.$id") }
    }

    suspend fun upsertReseller(reseller: Reseller) = withContext(Dispatchers.IO) {
        val id = reseller.id.ifBlank { "res_${UUID.randomUUID().toString().take(8)}" }
        val finalReseller = reseller.copy(id = id, updatedAtMs = System.currentTimeMillis())
        dao.upsertReseller(ResellerEntity.fromModel(finalReseller))
        runCatching { api?.upsertReseller(finalReseller) }
    }

    suspend fun deleteReseller(id: String) = withContext(Dispatchers.IO) {
        dao.deleteReseller(id)
        runCatching { api?.deleteReseller("eq.$id") }
    }

    suspend fun upsertVoicePack(pack: VoicePack) = withContext(Dispatchers.IO) {
        val id = pack.id.ifBlank { "vp_${UUID.randomUUID().toString().take(8)}" }
        val finalPack = pack.copy(id = id, updatedAtMs = System.currentTimeMillis())
        dao.upsertVoicePack(VoicePackEntity.fromModel(finalPack))
        runCatching { api?.upsertVoicePack(finalPack) }
    }
}
