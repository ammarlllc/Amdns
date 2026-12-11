package com.example.core

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import com.example.data.UserProfile
import com.example.data.VoicePack

class VoicePackAudioManager(context: Context) {
    private val appContext = context.applicationContext
    private var mediaPlayer: MediaPlayer? = null

    data class ResolvedVoicePack(
        val label: String,
        val assetFileName: String?,
        val cloudUrl: String?
    )

    /**
     * Resolves which MP3 voiceover to play when a user enters a live Voice Room:
     * 1. User-Specific Override (Highest Priority): customVoicePackUrl on user profile or Admin USER voice pack
     *    (including built-in override for App Creator AMMAR H4CK3R -> app_creator_ammar.mp3)
     * 2. Badge-Based Voice Packs (including dynamic Admin-added badge packs):
     *    OFFICIAL -> official.mp3, CREATOR -> creator.mp3, PARTNER -> partner.mp3,
     *    RESELLER -> reseller.mp3, PRO -> pro.mp3, VIP 5+ -> vip5_plus.mp3
     */
    fun resolveEntryVoicePack(
        user: UserProfile,
        cloudPacks: List<VoicePack>
    ): ResolvedVoicePack? {
        // 1. User-specific override from cloud VoicePack table
        val userCloudPack = cloudPacks.firstOrNull {
            it.active && it.targetType == "USER" && it.targetKey == user.userId
        }
        if (userCloudPack != null) {
            return ResolvedVoicePack(
                label = userCloudPack.title,
                assetFileName = userCloudPack.assetFileName.takeIf { it.isNotBlank() },
                cloudUrl = userCloudPack.cloudAudioUrl.takeIf { it.isNotBlank() }
            )
        }

        // 1b. User-specific override stored directly on user profile
        if (user.customVoicePackUrl.isNotBlank()) {
            val isUrl = user.customVoicePackUrl.startsWith("http://") || user.customVoicePackUrl.startsWith("https://")
            return ResolvedVoicePack(
                label = "${user.displayName} Custom Entry",
                assetFileName = if (isUrl) null else user.customVoicePackUrl.removePrefix("voices/"),
                cloudUrl = if (isUrl) user.customVoicePackUrl else null
            )
        }

        // 1c. App Creator special override
        if (user.displayName.equals("AMMAR H4CK3R", ignoreCase = true)) {
            return ResolvedVoicePack(
                label = "App Developer Entrance",
                assetFileName = "app_creator_ammar.mp3",
                cloudUrl = null
            )
        }

        // 2. Badge-based voice packs (check dynamic Admin packs first, then built-in mapping)
        val badgeKey = when {
            user.activeBadge.isNotBlank() -> user.activeBadge.uppercase()
            user.vipLevel >= 5 -> "VIP5_PLUS"
            else -> ""
        }
        if (badgeKey.isBlank()) return null

        val cloudBadgePack = cloudPacks.firstOrNull {
            it.active && it.targetType == "BADGE" && it.targetKey.equals(badgeKey, ignoreCase = true)
        }
        if (cloudBadgePack != null) {
            return ResolvedVoicePack(
                label = cloudBadgePack.title,
                assetFileName = cloudBadgePack.assetFileName.takeIf { it.isNotBlank() },
                cloudUrl = cloudBadgePack.cloudAudioUrl.takeIf { it.isNotBlank() }
            )
        }

        val defaultAsset = when (badgeKey) {
            "OFFICIAL" -> "official.mp3"
            "CREATOR" -> "creator.mp3"
            "PARTNER" -> "partner.mp3"
            "RESELLER" -> "reseller.mp3"
            "PRO" -> "pro.mp3"
            "VIP5_PLUS", "VIP", "SVIP", "ARISTOCRACY" -> if (user.vipLevel >= 5 || badgeKey == "VIP5_PLUS") "vip5_plus.mp3" else null
            else -> null
        } ?: return null

        return ResolvedVoicePack(
            label = "$badgeKey Voice Pack",
            assetFileName = defaultAsset,
            cloudUrl = null
        )
    }

    fun playVoicePack(resolved: ResolvedVoicePack, onStatus: (String) -> Unit = {}) {
        stop()
        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
            }
            mediaPlayer = player

            if (!resolved.cloudUrl.isNullOrBlank()) {
                player.setDataSource(resolved.cloudUrl)
                player.setOnPreparedListener {
                    it.start()
                    onStatus("Playing ${resolved.label}")
                }
                player.setOnCompletionListener { releasePlayer() }
                player.setOnErrorListener { _, _, _ ->
                    // Fallback to bundled asset if cloud URL is unreachable
                    val fallback = resolved.assetFileName
                    if (!fallback.isNullOrBlank()) {
                        playBundledAsset(fallback, resolved.label, onStatus)
                    } else {
                        releasePlayer()
                    }
                    true
                }
                player.prepareAsync()
            } else if (!resolved.assetFileName.isNullOrBlank()) {
                playBundledAsset(resolved.assetFileName, resolved.label, onStatus)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to play voice pack ${resolved.label}", e)
            releasePlayer()
        }
    }

    private fun playBundledAsset(fileName: String, label: String, onStatus: (String) -> Unit) {
        stop()
        try {
            val assetPath = "voices/${fileName.removePrefix("voices/")}"
            val afd = appContext.assets.openFd(assetPath)
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                setOnCompletionListener { releasePlayer() }
                prepare()
                start()
            }
            mediaPlayer = player
            onStatus("Playing $label ($fileName)")
        } catch (e: Exception) {
            Log.e(TAG, "Could not load bundled asset voices/$fileName", e)
            releasePlayer()
        }
    }

    fun stop() {
        releasePlayer()
    }

    private fun releasePlayer() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {}
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {}
        mediaPlayer = null
    }

    companion object {
        private const val TAG = "VoicePackAudioManager"
    }
}
