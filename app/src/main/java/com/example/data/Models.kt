package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val avatarUrl: String = "",
    val gender: String = "FEMALE", // FEMALE, MALE, ADMIN
    val age: Long = 20L,
    val bio: String = "",
    val distanceKm: Double = 2.4,
    val vipLevel: Long = 0L,
    val activeBadge: String = "", // OFFICIAL, CREATOR, PARTNER, RESELLER, PRO, VIP, SVIP, ARISTOCRACY
    val badges: List<String> = emptyList(),
    val animatedAvatarFrame: String = "", // GOLD_SPARKLE, ROSE_CRYSTAL, ROYAL_AURA, CYBER_NEON
    val unlockedRoomBackgrounds: List<String> = emptyList(),
    val customVoicePackUrl: String = "",
    val relationshipStatus: String = "", // COUPLE, BESTIE, CP
    val relationshipPartnerName: String = "",
    val online: Boolean = true,
    val banned: Boolean = false,
    val voiceVerified: Boolean = false,
    val coins: Long = 0L,
    val diamonds: Long = 0L,
    val followingCount: Long = 0L,
    val friendsCount: Long = 0L,
    val followersCount: Long = 0L,
    val visitorsCount: Long = 0L,
    val agencyId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MomentPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorAvatar: String = "",
    val authorGender: String = "FEMALE",
    val authorVipLevel: Long = 0L,
    val authorFrame: String = "",
    val authorBadge: String = "",
    val caption: String = "",
    val mediaUrl: String = "",
    val mediaType: String = "TEXT", // TEXT, PHOTO, VIDEO
    val durationSec: Long = 0L,
    val distanceKm: Double = 1.8,
    val likesCount: Long = 0L,
    val commentsCount: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MomentComment(
    @DocumentId val id: String = "",
    val momentId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VoiceRoom(
    @DocumentId val id: String = "",
    val hostId: String = "",
    val hostName: String = "",
    val hostAvatar: String = "",
    val hostGender: String = "FEMALE",
    val hostVipLevel: Long = 0L,
    val hostBadge: String = "",
    val hostFrame: String = "",
    val title: String = "",
    val hostBio: String = "",
    val category: String = "Chat", // Chat, Families, Friendship, Trending, Video
    val coverUrl: String = "",
    val roomLevel: Long = 1L,
    val listenerCount: Long = 1L,
    val backgroundTheme: String = "DEFAULT", // DEFAULT, ROSE_GALAXY, GOLDEN_PALACE, AURORA_DREAM, NEON_CLUB
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RoomSeat(
    @DocumentId val id: String = "",
    val seatIndex: Long = 0L,
    val occupantId: String = "",
    val occupantName: String = "",
    val occupantAvatar: String = "",
    val occupantVipLevel: Long = 0L,
    val occupantFrame: String = "",
    val occupantBadge: String = "",
    val muted: Boolean = false,
    val speaking: Boolean = false,
    val locked: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RoomMessage(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderVipLevel: Long = 0L,
    val senderBadge: String = "",
    val senderFrame: String = "",
    val senderVoicePack: String = "",
    val text: String = "",
    val type: String = "CHAT", // CHAT, ENTRY, GIFT, GAME
    val giftName: String = "",
    val giftCoins: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Conversation(
    @DocumentId val id: String = "",
    val participantUids: List<String> = emptyList(),
    val participantNames: Map<String, String> = emptyMap(),
    val participantAvatars: Map<String, String> = emptyMap(),
    val favoriteBy: List<String> = emptyList(),
    val lastMessage: String = "",
    val lastSenderId: String = "",
    val unreadCounts: Map<String, Long> = emptyMap(),
    val messageCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PrivateMessage(
    @DocumentId val id: String = "",
    val conversationId: String = "",
    val participantUids: List<String> = emptyList(),
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val type: String = "TEXT", // TEXT, GIFT, MATCH
    val coinsSpent: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserMatch(
    @DocumentId val id: String = "",
    val participantUids: List<String> = emptyList(),
    val userAId: String = "",
    val userAName: String = "",
    val userBId: String = "",
    val userBName: String = "",
    val status: String = "MATCHED", // MATCHED, COUPLE, BESTIE, CP
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CoinPackage(
    @DocumentId val id: String = "",
    val coins: Long = 600L,
    val pricePkr: Long = 350L,
    val badgeTag: String = "",
    val sortOrder: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Reseller(
    @DocumentId val id: String = "",
    val resellerUserId: String = "",
    val displayName: String = "",
    val avatarUrl: String = "",
    val badgeLabel: String = "Reseller",
    val online: Boolean = true,
    val discountNote: String = "",
    val contactHandle: String = "",
    val active: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TopUpRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val packageId: String = "",
    val coins: Long = 0L,
    val pricePkr: Long = 0L,
    val paymentMethod: String = "CARD", // CARD, EASYPAISA, IBAN, ADMIN_TOPUP
    val referenceCode: String = "",
    val ibanTarget: String = "",
    val status: String = "COMPLETED", // COMPLETED, PENDING, REJECTED
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Agency(
    @DocumentId val id: String = "",
    val name: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val memberCount: Long = 1L,
    val totalDiamonds: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WithdrawalRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val agencyId: String = "",
    val diamonds: Long = 0L,
    val payoutPkr: Long = 0L,
    val payoutMethod: String = "EASYPAISA",
    val accountInfo: String = "",
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VoicePack(
    @DocumentId val id: String = "",
    val targetType: String = "BADGE", // BADGE, USER
    val targetKey: String = "",
    val title: String = "",
    val assetFileName: String = "",
    val cloudAudioUrl: String = "",
    val active: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VerificationLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val selectedGender: String = "",
    val detectedGender: String = "",
    val estimatedPitchHz: Double = 0.0,
    val aiSummary: String = "",
    val passed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ProfileVisitor(
    @DocumentId val id: String = "",
    val visitorId: String = "",
    val visitorName: String = "",
    val visitorAvatar: String = "",
    @ServerTimestamp val visitedAt: Timestamp? = null
)

data class GiftCatalogItem(
    val id: String,
    val name: String,
    val coins: Long,
    val diamondsEarned: Long,
    val emoji: String
)

object LunaConstants {
    const val PRIVATE_MESSAGE_COIN_COST = 30L
    const val OFFICIAL_IBAN = "PK87SADA0000003130051978"
    const val OWNER_RESELLER_NAME = "AMMAR H4CK3R"
    const val OWNER_RESELLER_ID = "ammar_reseller_01"
    const val ADMIN_EMAIL = "nk3577850@gmail.com"

    val AVAILABLE_BADGES = listOf(
        "OFFICIAL", "CREATOR", "PARTNER", "RESELLER", "PRO", "VIP", "SVIP", "ARISTOCRACY"
    )

    val AVATAR_FRAMES = listOf(
        "", "GOLD_SPARKLE", "ROSE_CRYSTAL", "ROYAL_AURA", "CYBER_NEON"
    )

    val ROOM_BACKGROUNDS = listOf(
        "DEFAULT", "ROSE_GALAXY", "GOLDEN_PALACE", "AURORA_DREAM", "NEON_CLUB"
    )

    val GIFT_CATALOG = listOf(
        GiftCatalogItem("rose", "Crystal Rose", 50L, 35L, "🌹"),
        GiftCatalogItem("heart", "Pastel Heart", 150L, 105L, "💖"),
        GiftCatalogItem("crown", "VIP Crown", 500L, 350L, "👑"),
        GiftCatalogItem("castle", "Dream Castle", 2000L, 1400L, "🏰"),
        GiftCatalogItem("yacht", "Royal Yacht", 5000L, 3500L, "🛥️")
    )

    val DEFAULT_COIN_PACKAGES = listOf(
        CoinPackage(id = "pkg_600", coins = 600L, pricePkr = 350L, badgeTag = "", sortOrder = 1L),
        CoinPackage(id = "pkg_1200", coins = 1200L, pricePkr = 680L, badgeTag = "", sortOrder = 2L),
        CoinPackage(id = "pkg_2400", coins = 2400L, pricePkr = 1320L, badgeTag = "", sortOrder = 3L),
        CoinPackage(id = "pkg_6250", coins = 6250L, pricePkr = 3250L, badgeTag = "Best seller", sortOrder = 4L),
        CoinPackage(id = "pkg_12500", coins = 12500L, pricePkr = 6300L, badgeTag = "", sortOrder = 5L),
        CoinPackage(id = "pkg_37500", coins = 37500L, pricePkr = 18500L, badgeTag = "", sortOrder = 6L),
        CoinPackage(id = "pkg_65000", coins = 65000L, pricePkr = 31000L, badgeTag = "", sortOrder = 7L),
        CoinPackage(id = "pkg_130000", coins = 130000L, pricePkr = 59500L, badgeTag = "Best deal", sortOrder = 8L)
    )

    val DEFAULT_RESELLERS = listOf(
        Reseller(
            id = "reseller_ammar",
            resellerUserId = OWNER_RESELLER_ID,
            displayName = OWNER_RESELLER_NAME,
            avatarUrl = "",
            badgeLabel = "Reseller",
            online = true,
            discountNote = "Official Owner • Instant Top-Up • Up to 15% Off",
            contactHandle = "ID: $OWNER_RESELLER_ID"
        )
    )

    val DEFAULT_VOICE_PACKS = listOf(
        VoicePack(id = "vp_official", targetType = "BADGE", targetKey = "OFFICIAL", title = "Official Badge Entry", assetFileName = "official.mp3"),
        VoicePack(id = "vp_creator", targetType = "BADGE", targetKey = "CREATOR", title = "Creator Badge Entry", assetFileName = "creator.mp3"),
        VoicePack(id = "vp_partner", targetType = "BADGE", targetKey = "PARTNER", title = "Partner Badge Entry", assetFileName = "partner.mp3"),
        VoicePack(id = "vp_reseller", targetType = "BADGE", targetKey = "RESELLER", title = "Reseller Badge Entry", assetFileName = "reseller.mp3"),
        VoicePack(id = "vp_pro", targetType = "BADGE", targetKey = "PRO", title = "Pro Badge Entry", assetFileName = "pro.mp3"),
        VoicePack(id = "vp_vip5", targetType = "BADGE", targetKey = "VIP5_PLUS", title = "VIP 5+ Crystal Entry", assetFileName = "vip5_plus.mp3"),
        VoicePack(id = "vp_ammar", targetType = "USER", targetKey = "ammar_creator_override", title = "App Creator AMMAR H4CK3R", assetFileName = "app_creator_ammar.mp3")
    )
}
