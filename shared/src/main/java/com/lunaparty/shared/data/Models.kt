package com.lunaparty.shared.data

import com.squareup.moshi.JsonClass

data class AppRuntimeConfig(
    val supabaseUrl: String,
    val supabaseAnonKey: String,
    val googleWebClientId: String,
    val agoraAppId: String
) {
    val isSupabaseConfigured: Boolean
        get() = supabaseUrl.startsWith("https://") &&
            !supabaseUrl.contains("YOUR_SUPABASE_URL") &&
            supabaseAnonKey.isNotBlank() &&
            !supabaseAnonKey.contains("YOUR_SUPABASE_ANON_KEY")

    val isGoogleSignInConfigured: Boolean
        get() = googleWebClientId.isNotBlank() &&
            !googleWebClientId.contains("OPTIONAL_GOOGLE_WEB_CLIENT_ID")

    val isAgoraConfigured: Boolean
        get() = agoraAppId.isNotBlank() &&
            !agoraAppId.contains("OPTIONAL_AGORA_APP_ID")
}

@JsonClass(generateAdapter = true)
data class PaymentSettings(
    val id: String = "default",
    val ibanNumber: String = LunaConstants.OFFICIAL_IBAN,
    val sadaPayNumber: String = LunaConstants.OFFICIAL_SADAPAY,
    val accountHolderName: String = LunaConstants.OWNER_RESELLER_NAME,
    val offlineNotice: String = "Send via Bank IBAN or SadaPay to the official account below and share your receipt with our reseller.",
    val updatedAtMs: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class UserProfile(
    val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val avatarUrl: String = "",
    val gender: String = "FEMALE", // FEMALE, MALE, ADMIN
    val age: Long = 20L,
    val bio: String = "",
    val distanceKm: Double = 2.4,
    val vipLevel: Long = 0L,
    val activeBadge: String = "",
    val badges: List<String> = emptyList(),
    val animatedAvatarFrame: String = "",
    val unlockedRoomBackgrounds: List<String> = emptyList(),
    val customVoicePackUrl: String = "",
    val relationshipStatus: String = "",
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
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class MomentPost(
    val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorAvatar: String = "",
    val authorGender: String = "FEMALE",
    val authorVipLevel: Long = 0L,
    val authorFrame: String = "",
    val authorBadge: String = "",
    val caption: String = "",
    val mediaUrl: String = "",
    val mediaType: String = "TEXT",
    val durationSec: Long = 0L,
    val distanceKm: Double = 1.8,
    val likesCount: Long = 0L,
    val commentsCount: Long = 0L,
    val active: Boolean = true,
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class MomentComment(
    val id: String = "",
    val momentId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val text: String = "",
    val createdAtMs: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class VoiceRoom(
    val id: String = "",
    val hostId: String = "",
    val hostName: String = "",
    val hostAvatar: String = "",
    val hostGender: String = "FEMALE",
    val hostVipLevel: Long = 0L,
    val hostBadge: String = "",
    val hostFrame: String = "",
    val title: String = "",
    val hostBio: String = "",
    val category: String = "Chat",
    val coverUrl: String = "",
    val roomLevel: Long = 1L,
    val listenerCount: Long = 1L,
    val backgroundTheme: String = "DEFAULT",
    val active: Boolean = true,
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class RoomSeat(
    val id: String = "",
    val roomId: String = "",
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
    val updatedAtMs: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class RoomMessage(
    val id: String = "",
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
    val createdAtMs: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class Conversation(
    val id: String = "",
    val participantUids: List<String> = emptyList(),
    val participantNames: Map<String, String> = emptyMap(),
    val participantAvatars: Map<String, String> = emptyMap(),
    val favoriteBy: List<String> = emptyList(),
    val lastMessage: String = "",
    val lastSenderId: String = "",
    val unreadCounts: Map<String, Long> = emptyMap(),
    val messageCount: Long = 0L,
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class PrivateMessage(
    val id: String = "",
    val conversationId: String = "",
    val participantUids: List<String> = emptyList(),
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val type: String = "TEXT", // TEXT, GIFT, MATCH, PAYMENT_INFO
    val coinsSpent: Long = 0L,
    val createdAtMs: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class UserMatch(
    val id: String = "",
    val participantUids: List<String> = emptyList(),
    val userAId: String = "",
    val userAName: String = "",
    val userBId: String = "",
    val userBName: String = "",
    val status: String = "MATCHED",
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class CoinPackage(
    val id: String = "",
    val coins: Long = 600L,
    val pricePkr: Long = 350L,
    val googleProductId: String = "coins_600",
    val badgeTag: String = "",
    val sortOrder: Long = 0L,
    val active: Boolean = true,
    val updatedAtMs: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class Reseller(
    val id: String = "",
    val resellerUserId: String = "",
    val displayName: String = "",
    val avatarUrl: String = "",
    val badgeLabel: String = "Reseller",
    val online: Boolean = true,
    val discountNote: String = "",
    val contactHandle: String = "",
    val ibanOverride: String = "",
    val sadaPayOverride: String = "",
    val active: Boolean = true,
    val updatedAtMs: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class TopUpRequest(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val packageId: String = "",
    val coins: Long = 0L,
    val pricePkr: Long = 0L,
    val paymentMethod: String = "GOOGLE_PLAY", // GOOGLE_PLAY, OFFLINE_IBAN, ADMIN_TOPUP
    val referenceCode: String = "",
    val ibanTarget: String = "",
    val sadaPayTarget: String = "",
    val status: String = "COMPLETED", // COMPLETED, PENDING, REJECTED
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class Agency(
    val id: String = "",
    val name: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val memberCount: Long = 1L,
    val totalDiamonds: Long = 0L,
    val active: Boolean = true,
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class WithdrawalRequest(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val agencyId: String = "",
    val diamonds: Long = 0L,
    val payoutPkr: Long = 0L,
    val payoutMethod: String = "SADAPAY",
    val accountInfo: String = "",
    val status: String = "PENDING",
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class VoicePack(
    val id: String = "",
    val targetType: String = "BADGE", // BADGE, USER
    val targetKey: String = "",
    val title: String = "",
    val assetFileName: String = "",
    val cloudAudioUrl: String = "",
    val active: Boolean = true,
    val updatedAtMs: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class VerificationLog(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val selectedGender: String = "",
    val detectedGender: String = "",
    val estimatedPitchHz: Double = 0.0,
    val aiSummary: String = "",
    val passed: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class ProfileVisitor(
    val id: String = "",
    val targetUserId: String = "",
    val visitorId: String = "",
    val visitorName: String = "",
    val visitorAvatar: String = "",
    val visitedAtMs: Long = System.currentTimeMillis()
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
    const val OFFICIAL_SADAPAY = "03130051978"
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
        CoinPackage(id = "pkg_600", coins = 600L, pricePkr = 350L, googleProductId = "coins_600", badgeTag = "", sortOrder = 1L),
        CoinPackage(id = "pkg_1200", coins = 1200L, pricePkr = 680L, googleProductId = "coins_1200", badgeTag = "", sortOrder = 2L),
        CoinPackage(id = "pkg_2400", coins = 2400L, pricePkr = 1320L, googleProductId = "coins_2400", badgeTag = "", sortOrder = 3L),
        CoinPackage(id = "pkg_6250", coins = 6250L, pricePkr = 3250L, googleProductId = "coins_6250", badgeTag = "Best seller", sortOrder = 4L),
        CoinPackage(id = "pkg_12500", coins = 12500L, pricePkr = 6300L, googleProductId = "coins_12500", badgeTag = "", sortOrder = 5L),
        CoinPackage(id = "pkg_37500", coins = 37500L, pricePkr = 18500L, googleProductId = "coins_37500", badgeTag = "", sortOrder = 6L),
        CoinPackage(id = "pkg_65000", coins = 65000L, pricePkr = 31000L, googleProductId = "coins_65000", badgeTag = "", sortOrder = 7L),
        CoinPackage(id = "pkg_130000", coins = 130000L, pricePkr = 59500L, googleProductId = "coins_130000", badgeTag = "Best deal", sortOrder = 8L)
    )

    val DEFAULT_RESELLERS = listOf(
        Reseller(
            id = "reseller_ammar",
            resellerUserId = OWNER_RESELLER_ID,
            displayName = OWNER_RESELLER_NAME,
            avatarUrl = "",
            badgeLabel = "Reseller",
            online = true,
            discountNote = "Official Owner • Instant Top-Up • More Discounts",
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
