package com.example.data

import android.content.Context
import com.example.R
import com.example.core.AntiSpamFilter
import com.example.core.OperationType
import com.example.core.VoiceVerificationResult
import com.example.core.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class LunaRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun est() = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE

    // --- Admin Check ---

    fun observeIsAdmin(uid: String): Flow<Boolean> =
        db.collection("admins").document(uid)
            .snapshots()
            .map { snap ->
                val email = auth.currentUser?.email
                val verified = auth.currentUser?.isEmailVerified == true
                snap.exists() || (verified && email == LunaConstants.ADMIN_EMAIL)
            }

    // --- User Profiles & Onboarding ---

    fun observeCurrentUser(uid: String): Flow<UserProfile?> =
        db.collection("users").document(uid)
            .snapshots()
            .map { snap ->
                if (snap.exists()) snap.toObject(UserProfile::class.java, est()) else null
            }

    fun observeDiscoveryUsers(): Flow<List<UserProfile>> =
        db.collection("users")
            .whereEqualTo("banned", false)
            .snapshots()
            .map { snap -> snap.toObjects(UserProfile::class.java, est()) }

    fun observeAllUsersAdmin(): Flow<List<UserProfile>> =
        db.collection("users")
            .snapshots()
            .map { snap -> snap.toObjects(UserProfile::class.java, est()) }

    suspend fun createVerifiedUserProfile(
        displayName: String,
        avatarUrl: String,
        gender: String,
        age: Long,
        bio: String,
        verificationResult: VoiceVerificationResult?
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val cleanName = displayName.trim().take(40).ifBlank { "Luna User" }
            val cleanBio = bio.trim().take(200).ifBlank { "Ready to party & chat!" }
            val payload = mapOf(
                "userId" to uid,
                "displayName" to cleanName,
                "avatarUrl" to avatarUrl.take(500),
                "gender" to gender,
                "age" to age.coerceIn(18L, 99L),
                "bio" to cleanBio,
                "distanceKm" to 1.8,
                "vipLevel" to 0L,
                "activeBadge" to "",
                "badges" to emptyList<String>(),
                "animatedAvatarFrame" to "",
                "unlockedRoomBackgrounds" to emptyList<String>(),
                "customVoicePackUrl" to "",
                "relationshipStatus" to "",
                "relationshipPartnerName" to "",
                "online" to true,
                "banned" to false,
                "voiceVerified" to (verificationResult?.passed ?: (gender == "ADMIN")),
                "coins" to 300L,
                "diamonds" to 0L,
                "followingCount" to 0L,
                "friendsCount" to 0L,
                "followersCount" to 0L,
                "visitorsCount" to 0L,
                "agencyId" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val batch = db.batch()
            batch.set(db.collection("users").document(uid), payload)

            val privatePayload = mapOf(
                "userId" to uid,
                "email" to (auth.currentUser?.email ?: ""),
                "verificationPitchHz" to (verificationResult?.estimatedPitchHz ?: 0.0),
                "verificationSummary" to (verificationResult?.aiSummary ?: "Admin account"),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            batch.set(
                db.collection("users").document(uid).collection("private").document("info"),
                privatePayload
            )

            if (verificationResult != null) {
                val logRef = db.collection("verification_logs").document()
                batch.set(
                    logRef,
                    mapOf(
                        "userId" to uid,
                        "userName" to cleanName,
                        "selectedGender" to verificationResult.selectedGender,
                        "detectedGender" to verificationResult.detectedGender,
                        "estimatedPitchHz" to verificationResult.estimatedPitchHz,
                        "aiSummary" to verificationResult.aiSummary.take(300),
                        "passed" to verificationResult.passed,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun logFailedVoiceAttempt(
        userName: String,
        result: VoiceVerificationResult
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            db.collection("verification_logs").document().set(
                mapOf(
                    "userId" to uid,
                    "userName" to userName.take(40).ifBlank { "Applicant" },
                    "selectedGender" to result.selectedGender,
                    "detectedGender" to result.detectedGender,
                    "estimatedPitchHz" to result.estimatedPitchHz,
                    "aiSummary" to result.aiSummary.take(300),
                    "passed" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "verification_logs")
            Result.failure(e)
        }
    }

    suspend fun updateOwnProfile(displayName: String, bio: String, age: Long, avatarUrl: String): Result<Unit> {
        val uid = requireUserId()
        val path = "users/$uid"
        return try {
            db.document(path).update(
                mapOf(
                    "displayName" to displayName.trim().take(40),
                    "bio" to bio.trim().take(200),
                    "age" to age.coerceIn(18L, 99L),
                    "avatarUrl" to avatarUrl.take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordProfileVisit(targetUserId: String, visitor: UserProfile): Result<Unit> {
        val uid = requireUserId()
        if (targetUserId == uid || targetUserId.isBlank()) return Result.success(Unit)
        return try {
            val batch = db.batch()
            val visitorRef = db.collection("users").document(targetUserId)
                .collection("visitors").document(uid)
            batch.set(
                visitorRef,
                mapOf(
                    "visitorId" to uid,
                    "visitorName" to visitor.displayName.take(40),
                    "visitorAvatar" to visitor.avatarUrl.take(500),
                    "visitedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            )
            batch.update(
                db.collection("users").document(targetUserId),
                mapOf(
                    "visitorsCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$targetUserId/visitors/$uid")
            Result.failure(e)
        }
    }

    fun observeVisitors(uid: String): Flow<List<ProfileVisitor>> =
        db.collection("users").document(uid).collection("visitors")
            .orderBy("visitedAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snap -> snap.toObjects(ProfileVisitor::class.java, est()) }

    // --- Moments ---

    fun observeMoments(): Flow<List<MomentPost>> =
        db.collection("moments")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(MomentPost::class.java, est())
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    fun observeAllMomentsAdmin(): Flow<List<MomentPost>> =
        db.collection("moments")
            .snapshots()
            .map { snap ->
                snap.toObjects(MomentPost::class.java, est())
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    suspend fun publishMoment(
        author: UserProfile,
        caption: String,
        mediaUrl: String,
        mediaType: String,
        durationSec: Long
    ): Result<Unit> {
        val uid = requireUserId()
        return try {
            val cleanCaption = caption.trim().take(400)
            require(cleanCaption.isNotBlank()) { "Caption cannot be empty." }
            val docRef = db.collection("moments").document()
            docRef.set(
                mapOf(
                    "authorId" to uid,
                    "authorName" to author.displayName.take(40),
                    "authorAvatar" to author.avatarUrl.take(500),
                    "authorGender" to author.gender,
                    "authorVipLevel" to author.vipLevel,
                    "authorFrame" to author.animatedAvatarFrame,
                    "authorBadge" to author.activeBadge,
                    "caption" to cleanCaption,
                    "mediaUrl" to mediaUrl.take(600),
                    "mediaType" to mediaType,
                    "durationSec" to durationSec.coerceIn(0L, 600L),
                    "distanceKm" to author.distanceKm,
                    "likesCount" to 0L,
                    "commentsCount" to 0L,
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "moments")
            Result.failure(e)
        }
    }

    suspend fun likeMoment(momentId: String): Result<Unit> {
        requireUserId()
        return try {
            db.collection("moments").document(momentId).update(
                mapOf(
                    "likesCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "moments/$momentId")
            Result.failure(e)
        }
    }

    fun observeMomentComments(momentId: String): Flow<List<MomentComment>> =
        db.collection("moments").document(momentId).collection("comments")
            .snapshots()
            .map { snap ->
                snap.toObjects(MomentComment::class.java, est())
                    .sortedBy { it.createdAt ?: Timestamp(0, 0) }
            }

    suspend fun addMomentComment(momentId: String, author: UserProfile, text: String): Result<Unit> {
        val uid = requireUserId()
        val spamErr = AntiSpamFilter.validationError(text)
        if (spamErr != null) return Result.failure(IllegalArgumentException(spamErr))
        return try {
            val batch = db.batch()
            val commentRef = db.collection("moments").document(momentId).collection("comments").document()
            batch.set(
                commentRef,
                mapOf(
                    "momentId" to momentId,
                    "authorId" to uid,
                    "authorName" to author.displayName.take(40),
                    "text" to text.trim().take(300),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("moments").document(momentId),
                mapOf(
                    "commentsCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "moments/$momentId/comments")
            Result.failure(e)
        }
    }

    suspend fun deleteMomentAdmin(momentId: String): Result<Unit> {
        requireUserId()
        return try {
            db.collection("moments").document(momentId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "moments/$momentId")
            Result.failure(e)
        }
    }

    // --- Live Voice Rooms ---

    fun observeRooms(): Flow<List<VoiceRoom>> =
        db.collection("rooms")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(VoiceRoom::class.java, est())
                    .sortedByDescending { it.listenerCount }
            }

    fun observeRoomSeats(roomId: String): Flow<List<RoomSeat>> =
        db.collection("rooms").document(roomId).collection("seats")
            .snapshots()
            .map { snap ->
                snap.toObjects(RoomSeat::class.java, est()).sortedBy { it.seatIndex }
            }

    fun observeRoomMessages(roomId: String): Flow<List<RoomMessage>> =
        db.collection("rooms").document(roomId).collection("messages")
            .snapshots()
            .map { snap ->
                snap.toObjects(RoomMessage::class.java, est())
                    .sortedBy { it.createdAt ?: Timestamp(0, 0) }
            }

    suspend fun createVoiceRoom(
        host: UserProfile,
        title: String,
        bio: String,
        category: String,
        backgroundTheme: String
    ): Result<String> {
        val uid = requireUserId()
        return try {
            val roomRef = db.collection("rooms").document()
            val batch = db.batch()
            batch.set(
                roomRef,
                mapOf(
                    "hostId" to uid,
                    "hostName" to host.displayName.take(40),
                    "hostAvatar" to host.avatarUrl.take(500),
                    "hostGender" to host.gender,
                    "hostVipLevel" to host.vipLevel,
                    "hostBadge" to host.activeBadge,
                    "hostFrame" to host.animatedAvatarFrame,
                    "title" to title.trim().take(80).ifBlank { "${host.displayName}'s Party" },
                    "hostBio" to bio.trim().take(180).ifBlank { "Join & chill on the mic!" },
                    "category" to category,
                    "coverUrl" to "",
                    "roomLevel" to (host.vipLevel + 1L).coerceAtLeast(1L),
                    "listenerCount" to 1L,
                    "backgroundTheme" to backgroundTheme,
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            // Initialize 8 mic seats (seat 0 occupied by host)
            for (idx in 0 until 8) {
                val seatRef = roomRef.collection("seats").document("seat_$idx")
                val seatMap = if (idx == 0) {
                    mapOf(
                        "seatIndex" to idx.toLong(),
                        "occupantId" to uid,
                        "occupantName" to host.displayName.take(40),
                        "occupantAvatar" to host.avatarUrl.take(500),
                        "occupantVipLevel" to host.vipLevel,
                        "occupantFrame" to host.animatedAvatarFrame,
                        "occupantBadge" to host.activeBadge,
                        "muted" to false,
                        "speaking" to false,
                        "locked" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                } else {
                    mapOf(
                        "seatIndex" to idx.toLong(),
                        "occupantId" to "",
                        "occupantName" to "",
                        "occupantAvatar" to "",
                        "occupantVipLevel" to 0L,
                        "occupantFrame" to "",
                        "occupantBadge" to "",
                        "muted" to false,
                        "speaking" to false,
                        "locked" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                }
                batch.set(seatRef, seatMap)
            }
            batch.commit().await()
            Result.success(roomRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "rooms")
            Result.failure(e)
        }
    }

    suspend fun enterRoom(roomId: String, user: UserProfile, resolvedVoiceLabel: String): Result<Unit> {
        val uid = requireUserId()
        return try {
            val batch = db.batch()
            batch.update(
                db.collection("rooms").document(roomId),
                mapOf(
                    "listenerCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val msgRef = db.collection("rooms").document(roomId).collection("messages").document()
            batch.set(
                msgRef,
                mapOf(
                    "roomId" to roomId,
                    "senderId" to uid,
                    "senderName" to user.displayName.take(40),
                    "senderVipLevel" to user.vipLevel,
                    "senderBadge" to user.activeBadge,
                    "senderFrame" to user.animatedAvatarFrame,
                    "senderVoicePack" to resolvedVoiceLabel.take(120),
                    "text" to "${user.displayName} joined the room",
                    "type" to "ENTRY",
                    "giftName" to "",
                    "giftCoins" to 0L,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "rooms/$roomId/entry")
            Result.failure(e)
        }
    }

    suspend fun leaveRoom(roomId: String): Result<Unit> {
        requireUserId()
        return try {
            db.collection("rooms").document(roomId).update(
                mapOf(
                    "listenerCount" to FieldValue.increment(-1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/$roomId")
            Result.failure(e)
        }
    }

    suspend fun takeOrLeaveSeat(roomId: String, seatIndex: Long, user: UserProfile?, occupy: Boolean): Result<Unit> {
        val uid = requireUserId()
        val seatPath = "rooms/$roomId/seats/seat_$seatIndex"
        return try {
            val payload = if (occupy && user != null) {
                mapOf(
                    "seatIndex" to seatIndex,
                    "occupantId" to uid,
                    "occupantName" to user.displayName.take(40),
                    "occupantAvatar" to user.avatarUrl.take(500),
                    "occupantVipLevel" to user.vipLevel,
                    "occupantFrame" to user.animatedAvatarFrame,
                    "occupantBadge" to user.activeBadge,
                    "muted" to false,
                    "speaking" to false,
                    "locked" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            } else {
                mapOf(
                    "seatIndex" to seatIndex,
                    "occupantId" to "",
                    "occupantName" to "",
                    "occupantAvatar" to "",
                    "occupantVipLevel" to 0L,
                    "occupantFrame" to "",
                    "occupantBadge" to "",
                    "muted" to false,
                    "speaking" to false,
                    "locked" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            db.document(seatPath).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, seatPath)
            Result.failure(e)
        }
    }

    suspend fun updateSeatMicState(roomId: String, seatIndex: Long, muted: Boolean, speaking: Boolean): Result<Unit> {
        requireUserId()
        val seatPath = "rooms/$roomId/seats/seat_$seatIndex"
        return try {
            db.document(seatPath).update(
                mapOf(
                    "muted" to muted,
                    "speaking" to speaking,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, seatPath)
            Result.failure(e)
        }
    }

    suspend fun updateRoomBackground(roomId: String, theme: String): Result<Unit> {
        requireUserId()
        return try {
            db.collection("rooms").document(roomId).update(
                mapOf(
                    "backgroundTheme" to theme,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/$roomId")
            Result.failure(e)
        }
    }

    suspend fun sendRoomMessage(
        roomId: String,
        sender: UserProfile,
        text: String,
        type: String = "CHAT",
        giftName: String = "",
        giftCoins: Long = 0L
    ): Result<Unit> {
        val uid = requireUserId()
        if (type == "CHAT") {
            val spamErr = AntiSpamFilter.validationError(text)
            if (spamErr != null) return Result.failure(IllegalArgumentException(spamErr))
        }
        return try {
            db.collection("rooms").document(roomId).collection("messages").document().set(
                mapOf(
                    "roomId" to roomId,
                    "senderId" to uid,
                    "senderName" to sender.displayName.take(40),
                    "senderVipLevel" to sender.vipLevel,
                    "senderBadge" to sender.activeBadge,
                    "senderFrame" to sender.animatedAvatarFrame,
                    "senderVoicePack" to "",
                    "text" to text.trim().take(300),
                    "type" to type,
                    "giftName" to giftName.take(60),
                    "giftCoins" to giftCoins,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "rooms/$roomId/messages")
            Result.failure(e)
        }
    }

    suspend fun sendGiftInRoom(
        roomId: String,
        sender: UserProfile,
        recipientId: String,
        recipientName: String,
        gift: GiftCatalogItem
    ): Result<Unit> {
        val uid = requireUserId()
        if (sender.coins < gift.coins) {
            return Result.failure(IllegalStateException("Insufficient coins (${sender.coins}/${gift.coins}). Recharge to send ${gift.name}!"))
        }
        return try {
            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "coins" to FieldValue.increment(-gift.coins),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (recipientId.isNotBlank() && recipientId != uid) {
                batch.update(
                    db.collection("users").document(recipientId),
                    mapOf(
                        "diamonds" to FieldValue.increment(gift.diamondsEarned),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            val msgRef = db.collection("rooms").document(roomId).collection("messages").document()
            batch.set(
                msgRef,
                mapOf(
                    "roomId" to roomId,
                    "senderId" to uid,
                    "senderName" to sender.displayName.take(40),
                    "senderVipLevel" to sender.vipLevel,
                    "senderBadge" to sender.activeBadge,
                    "senderFrame" to sender.animatedAvatarFrame,
                    "senderVoicePack" to "",
                    "text" to "sent ${gift.emoji} ${gift.name} to $recipientName (+${gift.diamondsEarned} Diamonds)",
                    "type" to "GIFT",
                    "giftName" to gift.name,
                    "giftCoins" to gift.coins,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "rooms/$roomId/gift")
            Result.failure(e)
        }
    }

    // --- Private Conversations & 30-Coin Messaging ---

    fun deterministicConversationId(uidA: String, uidB: String): String =
        if (uidA <= uidB) "${uidA}_$uidB" else "${uidB}_$uidA"

    fun observeConversations(uid: String): Flow<List<Conversation>> =
        db.collection("conversations")
            .whereArrayContains("participantUids", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(Conversation::class.java, est())
                    .sortedByDescending { it.updatedAt ?: Timestamp(0, 0) }
            }

    fun observePrivateMessages(conversationId: String, uid: String): Flow<List<PrivateMessage>> =
        db.collection("conversations").document(conversationId).collection("messages")
            .whereArrayContains("participantUids", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(PrivateMessage::class.java, est())
                    .sortedBy { it.createdAt ?: Timestamp(0, 0) }
            }

    suspend fun sendPrivateMessage(
        sender: UserProfile,
        recipient: UserProfile,
        text: String
    ): Result<String> {
        val uid = requireUserId()
        val spamErr = AntiSpamFilter.validationError(text)
        if (spamErr != null) return Result.failure(IllegalArgumentException(spamErr))

        if (sender.coins < LunaConstants.PRIVATE_MESSAGE_COIN_COST) {
            return Result.failure(
                IllegalStateException("Insufficient coins! Sending a private message costs ${LunaConstants.PRIVATE_MESSAGE_COIN_COST} Coins.")
            )
        }

        val convoId = deterministicConversationId(uid, recipient.userId)
        val participants = listOf(uid, recipient.userId).sorted()

        return try {
            val convoRef = db.collection("conversations").document(convoId)
            val existingConvo = convoRef.get().await()
            val batch = db.batch()

            // Deduct 30 Coins in real time
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "coins" to FieldValue.increment(-LunaConstants.PRIVATE_MESSAGE_COIN_COST),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            val cleanText = text.trim().take(500)
            if (!existingConvo.exists()) {
                batch.set(
                    convoRef,
                    mapOf(
                        "participantUids" to participants,
                        "participantNames" to mapOf(uid to sender.displayName, recipient.userId to recipient.displayName),
                        "participantAvatars" to mapOf(uid to sender.avatarUrl, recipient.userId to recipient.avatarUrl),
                        "favoriteBy" to emptyList<String>(),
                        "lastMessage" to cleanText,
                        "lastSenderId" to uid,
                        "unreadCounts" to mapOf(uid to 0L, recipient.userId to 1L),
                        "messageCount" to 1L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.update(
                    convoRef,
                    mapOf(
                        "participantNames" to mapOf(uid to sender.displayName, recipient.userId to recipient.displayName),
                        "participantAvatars" to mapOf(uid to sender.avatarUrl, recipient.userId to recipient.avatarUrl),
                        "lastMessage" to cleanText,
                        "lastSenderId" to uid,
                        "unreadCounts.${recipient.userId}" to FieldValue.increment(1L),
                        "messageCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            val msgRef = convoRef.collection("messages").document()
            batch.set(
                msgRef,
                mapOf(
                    "conversationId" to convoId,
                    "participantUids" to participants,
                    "senderId" to uid,
                    "senderName" to sender.displayName.take(40),
                    "text" to cleanText,
                    "type" to "TEXT",
                    "coinsSpent" to LunaConstants.PRIVATE_MESSAGE_COIN_COST,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(convoId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "conversations/$convoId")
            Result.failure(e)
        }
    }

    suspend fun markConversationRead(conversationId: String): Result<Unit> {
        val uid = requireUserId()
        return try {
            db.collection("conversations").document(conversationId).update(
                mapOf(
                    "unreadCounts.$uid" to 0L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "conversations/$conversationId")
            Result.failure(e)
        }
    }

    suspend fun toggleConversationFavorite(conversation: Conversation): Result<Unit> {
        val uid = requireUserId()
        return try {
            val updated = if (uid in conversation.favoriteBy) {
                conversation.favoriteBy - uid
            } else {
                (conversation.favoriteBy + uid).distinct().take(2)
            }
            db.collection("conversations").document(conversation.id).update(
                mapOf(
                    "favoriteBy" to updated,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "conversations/${conversation.id}")
            Result.failure(e)
        }
    }

    // --- Matches & Relationships (Couple, Bestie, CP) ---

    fun observeMatches(uid: String): Flow<List<UserMatch>> =
        db.collection("matches")
            .whereArrayContains("participantUids", uid)
            .snapshots()
            .map { snap -> snap.toObjects(UserMatch::class.java, est()) }

    suspend fun createOrUpdateRelationship(
        currentUser: UserProfile,
        partner: UserProfile,
        status: String
    ): Result<Unit> {
        val uid = requireUserId()
        val matchId = deterministicConversationId(uid, partner.userId)
        val participants = listOf(uid, partner.userId).sorted()
        return try {
            val docRef = db.collection("matches").document(matchId)
            val snap = docRef.get().await()
            val batch = db.batch()
            if (!snap.exists()) {
                batch.set(
                    docRef,
                    mapOf(
                        "participantUids" to participants,
                        "userAId" to uid,
                        "userAName" to currentUser.displayName.take(40),
                        "userBId" to partner.userId,
                        "userBName" to partner.displayName.take(40),
                        "status" to status,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.update(
                    docRef,
                    mapOf(
                        "status" to status,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            if (status in listOf("COUPLE", "BESTIE", "CP")) {
                batch.update(
                    db.collection("users").document(uid),
                    mapOf(
                        "relationshipStatus" to status,
                        "relationshipPartnerName" to partner.displayName.take(40),
                        "friendsCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "matches/$matchId")
            Result.failure(e)
        }
    }

    // --- Recharge, Coin Packages, IBAN & Resellers ---

    fun observeCoinPackages(): Flow<List<CoinPackage>> =
        db.collection("coin_packages")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                val list = snap.toObjects(CoinPackage::class.java, est()).sortedBy { it.sortOrder }
                list.ifEmpty { LunaConstants.DEFAULT_COIN_PACKAGES }
            }

    fun observeResellers(): Flow<List<Reseller>> =
        db.collection("resellers")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                val list = snap.toObjects(Reseller::class.java, est())
                list.ifEmpty { LunaConstants.DEFAULT_RESELLERS }
            }

    fun observeTopUpHistory(uid: String): Flow<List<TopUpRequest>> =
        db.collection("topup_requests")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(TopUpRequest::class.java, est())
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    fun observeAllTopUpsAdmin(): Flow<List<TopUpRequest>> =
        db.collection("topup_requests")
            .snapshots()
            .map { snap ->
                snap.toObjects(TopUpRequest::class.java, est())
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    suspend fun submitCoinPurchase(
        user: UserProfile,
        pkg: CoinPackage,
        paymentMethod: String, // CARD, EASYPAISA, IBAN
        referenceCode: String
    ): Result<String> {
        val uid = requireUserId()
        return try {
            val isInstant = paymentMethod == "CARD" || paymentMethod == "EASYPAISA"
            val status = if (isInstant) "COMPLETED" else "PENDING"
            val batch = db.batch()
            val reqRef = db.collection("topup_requests").document()
            batch.set(
                reqRef,
                mapOf(
                    "userId" to uid,
                    "userName" to user.displayName.take(40),
                    "packageId" to pkg.id,
                    "coins" to pkg.coins,
                    "pricePkr" to pkg.pricePkr,
                    "paymentMethod" to paymentMethod,
                    "referenceCode" to referenceCode.trim().take(100),
                    "ibanTarget" to if (paymentMethod == "IBAN") LunaConstants.OFFICIAL_IBAN else "",
                    "status" to status,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (isInstant) {
                batch.update(
                    db.collection("users").document(uid),
                    mapOf(
                        "coins" to FieldValue.increment(pkg.coins),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            val msg = if (isInstant) {
                "Success! +${pkg.coins} Coins credited to your wallet via $paymentMethod."
            } else {
                "IBAN transfer submitted to ${LunaConstants.OFFICIAL_IBAN}. Pending verification for +${pkg.coins} Coins."
            }
            Result.success(msg)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "topup_requests")
            Result.failure(e)
        }
    }

    // --- Agency & Diamond Withdrawals ---

    fun observeAgencies(): Flow<List<Agency>> =
        db.collection("agencies")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap -> snap.toObjects(Agency::class.java, est()) }

    fun observeUserWithdrawals(uid: String): Flow<List<WithdrawalRequest>> =
        db.collection("withdrawals")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(WithdrawalRequest::class.java, est())
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    fun observeAllWithdrawalsAdmin(): Flow<List<WithdrawalRequest>> =
        db.collection("withdrawals")
            .snapshots()
            .map { snap ->
                snap.toObjects(WithdrawalRequest::class.java, est())
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    suspend fun createAgency(owner: UserProfile, name: String): Result<Unit> {
        val uid = requireUserId()
        return try {
            val agencyRef = db.collection("agencies").document()
            val batch = db.batch()
            batch.set(
                agencyRef,
                mapOf(
                    "name" to name.trim().take(50),
                    "ownerId" to uid,
                    "ownerName" to owner.displayName.take(40),
                    "memberCount" to 1L,
                    "totalDiamonds" to owner.diamonds,
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "agencyId" to agencyRef.id,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "agencies")
            Result.failure(e)
        }
    }

    suspend fun joinAgency(agency: Agency): Result<Unit> {
        val uid = requireUserId()
        return try {
            val batch = db.batch()
            batch.update(
                db.collection("agencies").document(agency.id),
                mapOf(
                    "memberCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "agencyId" to agency.id,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "agencies/${agency.id}")
            Result.failure(e)
        }
    }

    suspend fun submitWithdrawalRequest(
        user: UserProfile,
        diamondsAmount: Long,
        payoutMethod: String,
        accountInfo: String
    ): Result<Unit> {
        val uid = requireUserId()
        if (diamondsAmount <= 0L || user.diamonds < diamondsAmount) {
            return Result.failure(IllegalArgumentException("Insufficient Diamonds balance (${user.diamonds})."))
        }
        return try {
            val payoutPkr = (diamondsAmount * 2L).coerceAtLeast(1L)
            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "diamonds" to FieldValue.increment(-diamondsAmount),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val wRef = db.collection("withdrawals").document()
            batch.set(
                wRef,
                mapOf(
                    "userId" to uid,
                    "userName" to user.displayName.take(40),
                    "agencyId" to user.agencyId,
                    "diamonds" to diamondsAmount,
                    "payoutPkr" to payoutPkr,
                    "payoutMethod" to payoutMethod,
                    "accountInfo" to accountInfo.trim().take(100),
                    "status" to "PENDING",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "withdrawals")
            Result.failure(e)
        }
    }

    // --- Voice Packs & Verification Logs ---

    fun observeVoicePacks(): Flow<List<VoicePack>> =
        db.collection("voice_packs")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                val list = snap.toObjects(VoicePack::class.java, est())
                list.ifEmpty { LunaConstants.DEFAULT_VOICE_PACKS }
            }

    fun observeVerificationLogsAdmin(): Flow<List<VerificationLog>> =
        db.collection("verification_logs")
            .snapshots()
            .map { snap ->
                snap.toObjects(VerificationLog::class.java, est())
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    // --- Admin Controls ---

    suspend fun adminSetBanned(targetUserId: String, banned: Boolean): Result<Unit> {
        requireUserId()
        return try {
            db.collection("users").document(targetUserId).update(
                mapOf(
                    "banned" to banned,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$targetUserId")
            Result.failure(e)
        }
    }

    suspend fun adminAdjustWallet(targetUserId: String, coinsDelta: Long, diamondsDelta: Long): Result<Unit> {
        requireUserId()
        return try {
            val userDoc = db.collection("users").document(targetUserId).get().await()
            val curCoins = userDoc.getLong("coins") ?: 0L
            val curDiamonds = userDoc.getLong("diamonds") ?: 0L
            val nextCoins = (curCoins + coinsDelta).coerceAtLeast(0L)
            val nextDiamonds = (curDiamonds + diamondsDelta).coerceAtLeast(0L)
            val batch = db.batch()
            batch.update(
                db.collection("users").document(targetUserId),
                mapOf(
                    "coins" to nextCoins,
                    "diamonds" to nextDiamonds,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (coinsDelta > 0L) {
                batch.set(
                    db.collection("topup_requests").document(),
                    mapOf(
                        "userId" to targetUserId,
                        "userName" to (userDoc.getString("displayName") ?: "User"),
                        "packageId" to "admin_manual",
                        "coins" to coinsDelta,
                        "pricePkr" to 0L,
                        "paymentMethod" to "ADMIN_TOPUP",
                        "referenceCode" to "Admin Manual Credit",
                        "ibanTarget" to "",
                        "status" to "COMPLETED",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$targetUserId")
            Result.failure(e)
        }
    }

    suspend fun adminAssignPerks(
        targetUserId: String,
        vipLevel: Long,
        activeBadge: String,
        badges: List<String>,
        animatedAvatarFrame: String,
        unlockedRoomBackgrounds: List<String>,
        customVoicePackUrl: String
    ): Result<Unit> {
        requireUserId()
        return try {
            db.collection("users").document(targetUserId).update(
                mapOf(
                    "vipLevel" to vipLevel.coerceIn(0L, 15L),
                    "activeBadge" to activeBadge,
                    "badges" to badges.take(10),
                    "animatedAvatarFrame" to animatedAvatarFrame,
                    "unlockedRoomBackgrounds" to unlockedRoomBackgrounds.take(10),
                    "customVoicePackUrl" to customVoicePackUrl.trim().take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$targetUserId")
            Result.failure(e)
        }
    }

    suspend fun adminSaveCoinPackage(packageId: String?, coins: Long, pricePkr: Long, badgeTag: String, sortOrder: Long): Result<Unit> {
        requireUserId()
        return try {
            val ref = if (packageId.isNullOrBlank()) {
                db.collection("coin_packages").document()
            } else {
                db.collection("coin_packages").document(packageId)
            }
            ref.set(
                mapOf(
                    "coins" to coins,
                    "pricePkr" to pricePkr,
                    "badgeTag" to badgeTag.take(30),
                    "sortOrder" to sortOrder,
                    "active" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "coin_packages")
            Result.failure(e)
        }
    }

    suspend fun adminDeleteCoinPackage(packageId: String): Result<Unit> {
        requireUserId()
        return try {
            db.collection("coin_packages").document(packageId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "coin_packages/$packageId")
            Result.failure(e)
        }
    }

    suspend fun adminSaveReseller(
        resellerId: String?,
        resellerUserId: String,
        displayName: String,
        discountNote: String,
        contactHandle: String,
        online: Boolean
    ): Result<Unit> {
        requireUserId()
        return try {
            val ref = if (resellerId.isNullOrBlank()) {
                db.collection("resellers").document()
            } else {
                db.collection("resellers").document(resellerId)
            }
            ref.set(
                mapOf(
                    "resellerUserId" to resellerUserId.trim().take(128),
                    "displayName" to displayName.trim().take(50),
                    "avatarUrl" to "",
                    "badgeLabel" to "Reseller",
                    "online" to online,
                    "discountNote" to discountNote.trim().take(120),
                    "contactHandle" to contactHandle.trim().take(80),
                    "active" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "resellers")
            Result.failure(e)
        }
    }

    suspend fun adminDeleteReseller(resellerId: String): Result<Unit> {
        requireUserId()
        return try {
            db.collection("resellers").document(resellerId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "resellers/$resellerId")
            Result.failure(e)
        }
    }

    suspend fun adminSaveVoicePack(
        targetType: String,
        targetKey: String,
        title: String,
        assetFileName: String,
        cloudAudioUrl: String
    ): Result<Unit> {
        requireUserId()
        return try {
            db.collection("voice_packs").document().set(
                mapOf(
                    "targetType" to targetType,
                    "targetKey" to targetKey.trim().take(128),
                    "title" to title.trim().take(60),
                    "assetFileName" to assetFileName.trim().take(120).ifBlank { "official.mp3" },
                    "cloudAudioUrl" to cloudAudioUrl.trim().take(500),
                    "active" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "voice_packs")
            Result.failure(e)
        }
    }

    suspend fun adminProcessTopUp(req: TopUpRequest, approve: Boolean): Result<Unit> {
        requireUserId()
        return try {
            val batch = db.batch()
            batch.update(
                db.collection("topup_requests").document(req.id),
                mapOf(
                    "status" to if (approve) "COMPLETED" else "REJECTED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (approve) {
                batch.update(
                    db.collection("users").document(req.userId),
                    mapOf(
                        "coins" to FieldValue.increment(req.coins),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "topup_requests/${req.id}")
            Result.failure(e)
        }
    }

    suspend fun adminProcessWithdrawal(req: WithdrawalRequest, approve: Boolean): Result<Unit> {
        requireUserId()
        return try {
            val batch = db.batch()
            batch.update(
                db.collection("withdrawals").document(req.id),
                mapOf(
                    "status" to if (approve) "APPROVED" else "REJECTED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (!approve) {
                batch.update(
                    db.collection("users").document(req.userId),
                    mapOf(
                        "diamonds" to FieldValue.increment(req.diamonds),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "withdrawals/${req.id}")
            Result.failure(e)
        }
    }

    suspend fun adminInitializeDefaultCatalog(): Result<Unit> {
        requireUserId()
        return try {
            val batch = db.batch()
            for (pkg in LunaConstants.DEFAULT_COIN_PACKAGES) {
                batch.set(
                    db.collection("coin_packages").document(pkg.id),
                    mapOf(
                        "coins" to pkg.coins,
                        "pricePkr" to pkg.pricePkr,
                        "badgeTag" to pkg.badgeTag,
                        "sortOrder" to pkg.sortOrder,
                        "active" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            for (res in LunaConstants.DEFAULT_RESELLERS) {
                batch.set(
                    db.collection("resellers").document(res.id),
                    mapOf(
                        "resellerUserId" to res.resellerUserId,
                        "displayName" to res.displayName,
                        "avatarUrl" to res.avatarUrl,
                        "badgeLabel" to res.badgeLabel,
                        "online" to res.online,
                        "discountNote" to res.discountNote,
                        "contactHandle" to res.contactHandle,
                        "active" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            for (vp in LunaConstants.DEFAULT_VOICE_PACKS) {
                batch.set(
                    db.collection("voice_packs").document(vp.id),
                    mapOf(
                        "targetType" to vp.targetType,
                        "targetKey" to vp.targetKey,
                        "title" to vp.title,
                        "assetFileName" to vp.assetFileName,
                        "cloudAudioUrl" to vp.cloudAudioUrl,
                        "active" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "catalog_init")
            Result.failure(e)
        }
    }
}
