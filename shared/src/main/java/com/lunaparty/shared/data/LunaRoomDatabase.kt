package com.lunaparty.shared.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow

class LunaTypeConverters {
    private val moshi: Moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val listType = Types.newParameterizedType(List::class.java, String::class.java)
    private val mapStringType = Types.newParameterizedType(Map::class.java, String::class.java, String::class.java)
    private val mapLongType = Types.newParameterizedType(Map::class.java, String::class.java, Long::class.javaObjectType)

    private val listAdapter = moshi.adapter<List<String>>(listType)
    private val mapStringAdapter = moshi.adapter<Map<String, String>>(mapStringType)
    private val mapLongAdapter = moshi.adapter<Map<String, Long>>(mapLongType)

    @TypeConverter
    fun fromStringList(value: List<String>?): String = listAdapter.toJson(value ?: emptyList())

    @TypeConverter
    fun toStringList(json: String?): List<String> =
        if (json.isNullOrBlank()) emptyList() else (listAdapter.fromJson(json) ?: emptyList())

    @TypeConverter
    fun fromStringMap(value: Map<String, String>?): String = mapStringAdapter.toJson(value ?: emptyMap())

    @TypeConverter
    fun toStringMap(json: String?): Map<String, String> =
        if (json.isNullOrBlank()) emptyMap() else (mapStringAdapter.fromJson(json) ?: emptyMap())

    @TypeConverter
    fun fromLongMap(value: Map<String, Long>?): String = mapLongAdapter.toJson(value ?: emptyMap())

    @TypeConverter
    fun toLongMap(json: String?): Map<String, Long> =
        if (json.isNullOrBlank()) emptyMap() else (mapLongAdapter.fromJson(json) ?: emptyMap())
}

@Entity(tableName = "payment_settings")
data class PaymentSettingsEntity(
    @PrimaryKey val id: String = "default",
    val ibanNumber: String,
    val sadaPayNumber: String,
    val accountHolderName: String,
    val offlineNotice: String,
    val updatedAtMs: Long
) {
    fun toModel() = PaymentSettings(id, ibanNumber, sadaPayNumber, accountHolderName, offlineNotice, updatedAtMs)
    companion object {
        fun fromModel(m: PaymentSettings) = PaymentSettingsEntity(m.id, m.ibanNumber, m.sadaPayNumber, m.accountHolderName, m.offlineNotice, m.updatedAtMs)
    }
}

@Entity(tableName = "users")
data class UserProfileEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val displayName: String,
    val avatarUrl: String,
    val gender: String,
    val age: Long,
    val bio: String,
    val distanceKm: Double,
    val vipLevel: Long,
    val activeBadge: String,
    val badges: List<String>,
    val animatedAvatarFrame: String,
    val unlockedRoomBackgrounds: List<String>,
    val customVoicePackUrl: String,
    val relationshipStatus: String,
    val relationshipPartnerName: String,
    val online: Boolean,
    val banned: Boolean,
    val voiceVerified: Boolean,
    val coins: Long,
    val diamonds: Long,
    val followingCount: Long,
    val friendsCount: Long,
    val followersCount: Long,
    val visitorsCount: Long,
    val agencyId: String,
    val coverPhotos: List<String> = emptyList(),
    val privateAlbum: List<String> = emptyList(),
    val profileTags: List<String> = listOf("Romance"),
    val voiceIntroUrl: String = "",
    val heightCm: String = "",
    val weightKg: String = "",
    val fieldOfWork: String = "",
    val occupation: String = "",
    val nationality: String = "Pakistan",
    val currentAddress: String = "Pakistan",
    val birthday: String = "",
    val roomLevelBadge: Long = 1L,
    val honorPoints: Long = 0L,
    val createdAtMs: Long,
    val updatedAtMs: Long
) {
    fun toModel() = UserProfile(
        id, userId, displayName, avatarUrl, gender, age, bio, distanceKm, vipLevel,
        activeBadge, badges, animatedAvatarFrame, unlockedRoomBackgrounds, customVoicePackUrl,
        relationshipStatus, relationshipPartnerName, online, banned, voiceVerified,
        coins, diamonds, followingCount, friendsCount, followersCount, visitorsCount,
        agencyId, coverPhotos, privateAlbum, profileTags, voiceIntroUrl,
        heightCm, weightKg, fieldOfWork, occupation, nationality, currentAddress,
        birthday, roomLevelBadge, honorPoints, createdAtMs, updatedAtMs
    )
    companion object {
        fun fromModel(m: UserProfile) = UserProfileEntity(
            m.id, m.userId, m.displayName, m.avatarUrl, m.gender, m.age, m.bio, m.distanceKm, m.vipLevel,
            m.activeBadge, m.badges, m.animatedAvatarFrame, m.unlockedRoomBackgrounds, m.customVoicePackUrl,
            m.relationshipStatus, m.relationshipPartnerName, m.online, m.banned, m.voiceVerified,
            m.coins, m.diamonds, m.followingCount, m.friendsCount, m.followersCount, m.visitorsCount,
            m.agencyId, m.coverPhotos, m.privateAlbum, m.profileTags, m.voiceIntroUrl,
            m.heightCm, m.weightKg, m.fieldOfWork, m.occupation, m.nationality, m.currentAddress,
            m.birthday, m.roomLevelBadge, m.honorPoints, m.createdAtMs, m.updatedAtMs
        )
    }
}

@Entity(tableName = "moments")
data class MomentPostEntity(
    @PrimaryKey val id: String,
    val authorId: String,
    val authorName: String,
    val authorAvatar: String,
    val authorGender: String,
    val authorVipLevel: Long,
    val authorFrame: String,
    val authorBadge: String,
    val caption: String,
    val mediaUrl: String,
    val mediaType: String,
    val durationSec: Long,
    val distanceKm: Double,
    val likesCount: Long,
    val commentsCount: Long,
    val active: Boolean,
    val createdAtMs: Long,
    val updatedAtMs: Long
) {
    fun toModel() = MomentPost(
        id, authorId, authorName, authorAvatar, authorGender, authorVipLevel, authorFrame,
        authorBadge, caption, mediaUrl, mediaType, durationSec, distanceKm, likesCount,
        commentsCount, active, createdAtMs, updatedAtMs
    )
    companion object {
        fun fromModel(m: MomentPost) = MomentPostEntity(
            m.id, m.authorId, m.authorName, m.authorAvatar, m.authorGender, m.authorVipLevel,
            m.authorFrame, m.authorBadge, m.caption, m.mediaUrl, m.mediaType, m.durationSec,
            m.distanceKm, m.likesCount, m.commentsCount, m.active, m.createdAtMs, m.updatedAtMs
        )
    }
}

@Entity(tableName = "moment_comments")
data class MomentCommentEntity(
    @PrimaryKey val id: String,
    val momentId: String,
    val authorId: String,
    val authorName: String,
    val text: String,
    val createdAtMs: Long
) {
    fun toModel() = MomentComment(id, momentId, authorId, authorName, text, createdAtMs)
    companion object {
        fun fromModel(m: MomentComment) = MomentCommentEntity(m.id, m.momentId, m.authorId, m.authorName, m.text, m.createdAtMs)
    }
}

@Entity(tableName = "rooms")
data class VoiceRoomEntity(
    @PrimaryKey val id: String,
    val hostId: String,
    val hostName: String,
    val hostAvatar: String,
    val hostGender: String,
    val hostVipLevel: Long,
    val hostBadge: String,
    val hostFrame: String,
    val title: String,
    val hostBio: String,
    val category: String,
    val coverUrl: String,
    val roomLevel: Long,
    val listenerCount: Long,
    val backgroundTheme: String,
    val active: Boolean,
    val createdAtMs: Long,
    val updatedAtMs: Long
) {
    fun toModel() = VoiceRoom(
        id, hostId, hostName, hostAvatar, hostGender, hostVipLevel, hostBadge, hostFrame,
        title, hostBio, category, coverUrl, roomLevel, listenerCount, backgroundTheme,
        active, createdAtMs, updatedAtMs
    )
    companion object {
        fun fromModel(m: VoiceRoom) = VoiceRoomEntity(
            m.id, m.hostId, m.hostName, m.hostAvatar, m.hostGender, m.hostVipLevel, m.hostBadge,
            m.hostFrame, m.title, m.hostBio, m.category, m.coverUrl, m.roomLevel, m.listenerCount,
            m.backgroundTheme, m.active, m.createdAtMs, m.updatedAtMs
        )
    }
}

@Entity(tableName = "room_seats")
data class RoomSeatEntity(
    @PrimaryKey val id: String,
    val roomId: String,
    val seatIndex: Long,
    val occupantId: String,
    val occupantName: String,
    val occupantAvatar: String,
    val occupantVipLevel: Long,
    val occupantFrame: String,
    val occupantBadge: String,
    val muted: Boolean,
    val speaking: Boolean,
    val locked: Boolean,
    val updatedAtMs: Long
) {
    fun toModel() = RoomSeat(
        id, roomId, seatIndex, occupantId, occupantName, occupantAvatar, occupantVipLevel,
        occupantFrame, occupantBadge, muted, speaking, locked, updatedAtMs
    )
    companion object {
        fun fromModel(m: RoomSeat) = RoomSeatEntity(
            m.id, m.roomId, m.seatIndex, m.occupantId, m.occupantName, m.occupantAvatar,
            m.occupantVipLevel, m.occupantFrame, m.occupantBadge, m.muted, m.speaking, m.locked, m.updatedAtMs
        )
    }
}

@Entity(tableName = "room_messages")
data class RoomMessageEntity(
    @PrimaryKey val id: String,
    val roomId: String,
    val senderId: String,
    val senderName: String,
    val senderVipLevel: Long,
    val senderBadge: String,
    val senderFrame: String,
    val senderVoicePack: String,
    val text: String,
    val type: String,
    val giftName: String,
    val giftCoins: Long,
    val createdAtMs: Long
) {
    fun toModel() = RoomMessage(
        id, roomId, senderId, senderName, senderVipLevel, senderBadge, senderFrame,
        senderVoicePack, text, type, giftName, giftCoins, createdAtMs
    )
    companion object {
        fun fromModel(m: RoomMessage) = RoomMessageEntity(
            m.id, m.roomId, m.senderId, m.senderName, m.senderVipLevel, m.senderBadge,
            m.senderFrame, m.senderVoicePack, m.text, m.type, m.giftName, m.giftCoins, m.createdAtMs
        )
    }
}

@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey val id: String,
    val participantUids: List<String>,
    val participantNames: Map<String, String>,
    val participantAvatars: Map<String, String>,
    val favoriteBy: List<String>,
    val lastMessage: String,
    val lastSenderId: String,
    val unreadCounts: Map<String, Long>,
    val messageCount: Long,
    val createdAtMs: Long,
    val updatedAtMs: Long
) {
    fun toModel() = Conversation(
        id, participantUids, participantNames, participantAvatars, favoriteBy,
        lastMessage, lastSenderId, unreadCounts, messageCount, createdAtMs, updatedAtMs
    )
    companion object {
        fun fromModel(m: Conversation) = ConversationEntity(
            m.id, m.participantUids, m.participantNames, m.participantAvatars, m.favoriteBy,
            m.lastMessage, m.lastSenderId, m.unreadCounts, m.messageCount, m.createdAtMs, m.updatedAtMs
        )
    }
}

@Entity(tableName = "private_messages")
data class PrivateMessageEntity(
    @PrimaryKey val id: String,
    val conversationId: String,
    val participantUids: List<String>,
    val senderId: String,
    val senderName: String,
    val text: String,
    val type: String,
    val coinsSpent: Long,
    val createdAtMs: Long
) {
    fun toModel() = PrivateMessage(
        id, conversationId, participantUids, senderId, senderName, text, type, coinsSpent, createdAtMs
    )
    companion object {
        fun fromModel(m: PrivateMessage) = PrivateMessageEntity(
            m.id, m.conversationId, m.participantUids, m.senderId, m.senderName,
            m.text, m.type, m.coinsSpent, m.createdAtMs
        )
    }
}

@Entity(tableName = "matches")
data class UserMatchEntity(
    @PrimaryKey val id: String,
    val participantUids: List<String>,
    val userAId: String,
    val userAName: String,
    val userBId: String,
    val userBName: String,
    val status: String,
    val createdAtMs: Long,
    val updatedAtMs: Long
) {
    fun toModel() = UserMatch(
        id, participantUids, userAId, userAName, userBId, userBName, status, createdAtMs, updatedAtMs
    )
    companion object {
        fun fromModel(m: UserMatch) = UserMatchEntity(
            m.id, m.participantUids, m.userAId, m.userAName, m.userBId, m.userBName,
            m.status, m.createdAtMs, m.updatedAtMs
        )
    }
}

@Entity(tableName = "coin_packages")
data class CoinPackageEntity(
    @PrimaryKey val id: String,
    val coins: Long,
    val pricePkr: Long,
    val googleProductId: String,
    val badgeTag: String,
    val sortOrder: Long,
    val active: Boolean,
    val updatedAtMs: Long
) {
    fun toModel() = CoinPackage(id, coins, pricePkr, googleProductId, badgeTag, sortOrder, active, updatedAtMs)
    companion object {
        fun fromModel(m: CoinPackage) = CoinPackageEntity(
            m.id, m.coins, m.pricePkr, m.googleProductId, m.badgeTag, m.sortOrder, m.active, m.updatedAtMs
        )
    }
}

@Entity(tableName = "resellers")
data class ResellerEntity(
    @PrimaryKey val id: String,
    val resellerUserId: String,
    val displayName: String,
    val avatarUrl: String,
    val badgeLabel: String,
    val online: Boolean,
    val discountNote: String,
    val contactHandle: String,
    val ibanOverride: String,
    val sadaPayOverride: String,
    val active: Boolean,
    val updatedAtMs: Long
) {
    fun toModel() = Reseller(
        id, resellerUserId, displayName, avatarUrl, badgeLabel, online,
        discountNote, contactHandle, ibanOverride, sadaPayOverride, active, updatedAtMs
    )
    companion object {
        fun fromModel(m: Reseller) = ResellerEntity(
            m.id, m.resellerUserId, m.displayName, m.avatarUrl, m.badgeLabel, m.online,
            m.discountNote, m.contactHandle, m.ibanOverride, m.sadaPayOverride, m.active, m.updatedAtMs
        )
    }
}

@Entity(tableName = "topup_requests")
data class TopUpRequestEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val userName: String,
    val packageId: String,
    val coins: Long,
    val pricePkr: Long,
    val paymentMethod: String,
    val referenceCode: String,
    val ibanTarget: String,
    val sadaPayTarget: String,
    val status: String,
    val createdAtMs: Long,
    val updatedAtMs: Long
) {
    fun toModel() = TopUpRequest(
        id, userId, userName, packageId, coins, pricePkr, paymentMethod, referenceCode,
        ibanTarget, sadaPayTarget, status, createdAtMs, updatedAtMs
    )
    companion object {
        fun fromModel(m: TopUpRequest) = TopUpRequestEntity(
            m.id, m.userId, m.userName, m.packageId, m.coins, m.pricePkr, m.paymentMethod,
            m.referenceCode, m.ibanTarget, m.sadaPayTarget, m.status, m.createdAtMs, m.updatedAtMs
        )
    }
}

@Entity(tableName = "agencies")
data class AgencyEntity(
    @PrimaryKey val id: String,
    val name: String,
    val ownerId: String,
    val ownerName: String,
    val memberCount: Long,
    val totalDiamonds: Long,
    val active: Boolean,
    val createdAtMs: Long,
    val updatedAtMs: Long
) {
    fun toModel() = Agency(id, name, ownerId, ownerName, memberCount, totalDiamonds, active, createdAtMs, updatedAtMs)
    companion object {
        fun fromModel(m: Agency) = AgencyEntity(
            m.id, m.name, m.ownerId, m.ownerName, m.memberCount, m.totalDiamonds, m.active, m.createdAtMs, m.updatedAtMs
        )
    }
}

@Entity(tableName = "withdrawals")
data class WithdrawalRequestEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val userName: String,
    val agencyId: String,
    val diamonds: Long,
    val payoutPkr: Long,
    val payoutMethod: String,
    val accountInfo: String,
    val status: String,
    val createdAtMs: Long,
    val updatedAtMs: Long
) {
    fun toModel() = WithdrawalRequest(
        id, userId, userName, agencyId, diamonds, payoutPkr, payoutMethod, accountInfo, status, createdAtMs, updatedAtMs
    )
    companion object {
        fun fromModel(m: WithdrawalRequest) = WithdrawalRequestEntity(
            m.id, m.userId, m.userName, m.agencyId, m.diamonds, m.payoutPkr, m.payoutMethod,
            m.accountInfo, m.status, m.createdAtMs, m.updatedAtMs
        )
    }
}

@Entity(tableName = "voice_packs")
data class VoicePackEntity(
    @PrimaryKey val id: String,
    val targetType: String,
    val targetKey: String,
    val title: String,
    val assetFileName: String,
    val cloudAudioUrl: String,
    val active: Boolean,
    val updatedAtMs: Long
) {
    fun toModel() = VoicePack(id, targetType, targetKey, title, assetFileName, cloudAudioUrl, active, updatedAtMs)
    companion object {
        fun fromModel(m: VoicePack) = VoicePackEntity(
            m.id, m.targetType, m.targetKey, m.title, m.assetFileName, m.cloudAudioUrl, m.active, m.updatedAtMs
        )
    }
}

@Entity(tableName = "verification_logs")
data class VerificationLogEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val userName: String,
    val selectedGender: String,
    val detectedGender: String,
    val estimatedPitchHz: Double,
    val aiSummary: String,
    val passed: Boolean,
    val createdAtMs: Long
) {
    fun toModel() = VerificationLog(
        id, userId, userName, selectedGender, detectedGender, estimatedPitchHz, aiSummary, passed, createdAtMs
    )
    companion object {
        fun fromModel(m: VerificationLog) = VerificationLogEntity(
            m.id, m.userId, m.userName, m.selectedGender, m.detectedGender,
            m.estimatedPitchHz, m.aiSummary, m.passed, m.createdAtMs
        )
    }
}

@Entity(tableName = "visitors")
data class ProfileVisitorEntity(
    @PrimaryKey val id: String,
    val targetUserId: String,
    val visitorId: String,
    val visitorName: String,
    val visitorAvatar: String,
    val visitedAtMs: Long
) {
    fun toModel() = ProfileVisitor(id, targetUserId, visitorId, visitorName, visitorAvatar, visitedAtMs)
    companion object {
        fun fromModel(m: ProfileVisitor) = ProfileVisitorEntity(
            m.id, m.targetUserId, m.visitorId, m.visitorName, m.visitorAvatar, m.visitedAtMs
        )
    }
}

@Dao
interface LunaDao {
    // Payment Settings
    @Query("SELECT * FROM payment_settings WHERE id = 'default' LIMIT 1")
    fun observePaymentSettings(): Flow<PaymentSettingsEntity?>

    @Query("SELECT * FROM payment_settings WHERE id = 'default' LIMIT 1")
    suspend fun getPaymentSettingsSync(): PaymentSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPaymentSettings(item: PaymentSettingsEntity)

    // Users
    @Query("SELECT * FROM users ORDER BY updatedAtMs DESC")
    fun observeUsers(): Flow<List<UserProfileEntity>>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeUser(id: String): Flow<UserProfileEntity?>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserSync(id: String): UserProfileEntity?

    @Query("SELECT * FROM users")
    suspend fun getUsersSync(): List<UserProfileEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserProfileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUsers(users: List<UserProfileEntity>)

    // Moments
    @Query("SELECT * FROM moments WHERE active = 1 ORDER BY createdAtMs DESC")
    fun observeMoments(): Flow<List<MomentPostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMoment(item: MomentPostEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMoments(items: List<MomentPostEntity>)

    @Query("DELETE FROM moments WHERE id = :momentId")
    suspend fun deleteMoment(momentId: String)

    @Query("SELECT * FROM moment_comments WHERE momentId = :momentId ORDER BY createdAtMs ASC")
    fun observeMomentComments(momentId: String): Flow<List<MomentCommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMomentComments(items: List<MomentCommentEntity>)

    // Rooms
    @Query("SELECT * FROM rooms WHERE active = 1 ORDER BY listenerCount DESC")
    fun observeRooms(): Flow<List<VoiceRoomEntity>>

    @Query("SELECT * FROM rooms WHERE id = :roomId LIMIT 1")
    fun observeRoom(roomId: String): Flow<VoiceRoomEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoom(room: VoiceRoomEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRooms(rooms: List<VoiceRoomEntity>)

    @Query("SELECT * FROM room_seats WHERE roomId = :roomId ORDER BY seatIndex ASC")
    fun observeRoomSeats(roomId: String): Flow<List<RoomSeatEntity>>

    @Query("SELECT * FROM room_seats WHERE roomId = :roomId")
    suspend fun getRoomSeatsSync(roomId: String): List<RoomSeatEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoomSeat(seat: RoomSeatEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoomSeats(seats: List<RoomSeatEntity>)

    @Query("SELECT * FROM room_messages WHERE roomId = :roomId ORDER BY createdAtMs ASC")
    fun observeRoomMessages(roomId: String): Flow<List<RoomMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoomMessage(msg: RoomMessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoomMessages(msgs: List<RoomMessageEntity>)

    // Conversations & Private Messages
    @Query("SELECT * FROM conversations ORDER BY updatedAtMs DESC")
    fun observeConversations(): Flow<List<ConversationEntity>>

    @Query("SELECT * FROM conversations WHERE id = :id LIMIT 1")
    suspend fun getConversationSync(id: String): ConversationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConversation(c: ConversationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConversations(list: List<ConversationEntity>)

    @Query("SELECT * FROM private_messages WHERE conversationId = :conversationId ORDER BY createdAtMs ASC")
    fun observePrivateMessages(conversationId: String): Flow<List<PrivateMessageEntity>>

    @Query("SELECT * FROM private_messages WHERE conversationId = :conversationId ORDER BY createdAtMs DESC LIMIT 1")
    suspend fun getLastPrivateMessage(conversationId: String): PrivateMessageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPrivateMessage(m: PrivateMessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPrivateMessages(list: List<PrivateMessageEntity>)

    // Matches
    @Query("SELECT * FROM matches ORDER BY updatedAtMs DESC")
    fun observeMatches(): Flow<List<UserMatchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMatch(m: UserMatchEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMatches(list: List<UserMatchEntity>)

    // Coin Packages
    @Query("SELECT * FROM coin_packages WHERE active = 1 ORDER BY sortOrder ASC")
    fun observeCoinPackages(): Flow<List<CoinPackageEntity>>

    @Query("SELECT COUNT(*) FROM coin_packages")
    suspend fun countCoinPackages(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCoinPackage(pkg: CoinPackageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCoinPackages(list: List<CoinPackageEntity>)

    @Query("DELETE FROM coin_packages WHERE id = :id")
    suspend fun deleteCoinPackage(id: String)

    // Resellers
    @Query("SELECT * FROM resellers WHERE active = 1 ORDER BY displayName ASC")
    fun observeResellers(): Flow<List<ResellerEntity>>

    @Query("SELECT COUNT(*) FROM resellers")
    suspend fun countResellers(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReseller(r: ResellerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertResellers(list: List<ResellerEntity>)

    @Query("DELETE FROM resellers WHERE id = :id")
    suspend fun deleteReseller(id: String)

    // TopUp Requests
    @Query("SELECT * FROM topup_requests ORDER BY createdAtMs DESC")
    fun observeTopUpRequests(): Flow<List<TopUpRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTopUpRequest(r: TopUpRequestEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTopUpRequests(list: List<TopUpRequestEntity>)

    // Agencies
    @Query("SELECT * FROM agencies WHERE active = 1 ORDER BY totalDiamonds DESC")
    fun observeAgencies(): Flow<List<AgencyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAgency(a: AgencyEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAgencies(list: List<AgencyEntity>)

    // Withdrawals
    @Query("SELECT * FROM withdrawals ORDER BY createdAtMs DESC")
    fun observeWithdrawals(): Flow<List<WithdrawalRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWithdrawal(w: WithdrawalRequestEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWithdrawals(list: List<WithdrawalRequestEntity>)

    // Voice Packs
    @Query("SELECT * FROM voice_packs WHERE active = 1 ORDER BY targetType ASC")
    fun observeVoicePacks(): Flow<List<VoicePackEntity>>

    @Query("SELECT COUNT(*) FROM voice_packs")
    suspend fun countVoicePacks(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVoicePack(v: VoicePackEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVoicePacks(list: List<VoicePackEntity>)

    // Verification Logs
    @Query("SELECT * FROM verification_logs ORDER BY createdAtMs DESC")
    fun observeVerificationLogs(): Flow<List<VerificationLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVerificationLog(l: VerificationLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVerificationLogs(list: List<VerificationLogEntity>)

    // Visitors
    @Query("SELECT * FROM visitors WHERE targetUserId = :targetUserId ORDER BY visitedAtMs DESC")
    fun observeVisitors(targetUserId: String): Flow<List<ProfileVisitorEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVisitor(v: ProfileVisitorEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVisitors(list: List<ProfileVisitorEntity>)
}

@Database(
    entities = [
        PaymentSettingsEntity::class,
        UserProfileEntity::class,
        MomentPostEntity::class,
        MomentCommentEntity::class,
        VoiceRoomEntity::class,
        RoomSeatEntity::class,
        RoomMessageEntity::class,
        ConversationEntity::class,
        PrivateMessageEntity::class,
        UserMatchEntity::class,
        CoinPackageEntity::class,
        ResellerEntity::class,
        TopUpRequestEntity::class,
        AgencyEntity::class,
        WithdrawalRequestEntity::class,
        VoicePackEntity::class,
        VerificationLogEntity::class,
        ProfileVisitorEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(LunaTypeConverters::class)
abstract class LunaRoomDatabase : RoomDatabase() {
    abstract fun dao(): LunaDao

    companion object {
        @Volatile
        private var INSTANCE: LunaRoomDatabase? = null

        private val MIGRATION_1_2 = object : androidx.room.migration.Migration(1, 2) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE users ADD COLUMN coverPhotos TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE users ADD COLUMN privateAlbum TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE users ADD COLUMN profileTags TEXT NOT NULL DEFAULT '[\"Romance\"]'")
                db.execSQL("ALTER TABLE users ADD COLUMN voiceIntroUrl TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE users ADD COLUMN heightCm TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE users ADD COLUMN weightKg TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE users ADD COLUMN fieldOfWork TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE users ADD COLUMN occupation TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE users ADD COLUMN nationality TEXT NOT NULL DEFAULT 'Pakistan'")
                db.execSQL("ALTER TABLE users ADD COLUMN currentAddress TEXT NOT NULL DEFAULT 'Pakistan'")
                db.execSQL("ALTER TABLE users ADD COLUMN birthday TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE users ADD COLUMN roomLevelBadge INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE users ADD COLUMN honorPoints INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): LunaRoomDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LunaRoomDatabase::class.java,
                    "lunaparty_db"
                ).addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
