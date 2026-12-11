package com.lunaparty.shared.core

import android.content.Context
import android.media.MediaPlayer
import android.util.Log
import com.lunaparty.shared.data.UserProfile
import com.lunaparty.shared.data.VoicePack

class VoicePackAudioManager(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null

    fun resolveVoicePack(
        user: UserProfile,
        voicePacks: List<VoicePack>
    ): VoicePack? {
        // 1. User-specific custom voice URL on profile
        if (user.customVoicePackUrl.isNotBlank()) {
            return VoicePack(
                id = "profile_custom_${user.userId}",
                targetType = "USER",
                targetKey = user.userId,
                title = "${user.displayName} Custom Voice",
                assetFileName = "",
                cloudAudioUrl = user.customVoicePackUrl
            )
        }
        // 2. Admin-assigned USER override by userId or displayName
        val userMatch = voicePacks.firstOrNull {
            it.active && it.targetType.equals("USER", true) &&
                (it.targetKey.equals(user.userId, true) ||
                    (it.targetKey == "ammar_creator_override" &&
                        user.displayName.contains("AMMAR", ignoreCase = true)))
        }
        if (userMatch != null) return userMatch

        // 3. Badge-based voice packs
        val activeBadge = user.activeBadge.uppercase()
        if (activeBadge.isNotBlank()) {
            val badgePack = voicePacks.firstOrNull {
                it.active && it.targetType.equals("BADGE", true) && it.targetKey.equals(activeBadge, true)
            }
            if (badgePack != null) return badgePack
        }
        // 4. VIP 5+ voice pack
        if (user.vipLevel >= 5L) {
            return voicePacks.firstOrNull {
                it.active && it.targetType.equals("BADGE", true) && it.targetKey == "VIP5_PLUS"
            }
        }
        return null
    }

    fun playVoicePack(pack: VoicePack?) {
        if (pack == null) return
        stop()
        try {
            val player = MediaPlayer()
            if (pack.cloudAudioUrl.isNotBlank()) {
                player.setDataSource(pack.cloudAudioUrl)
                player.setOnPreparedListener { it.start() }
                player.prepareAsync()
            } else if (pack.assetFileName.isNotBlank()) {
                val afd = context.assets.openFd("voices/${pack.assetFileName}")
                player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                player.prepare()
                player.start()
            } else {
                player.release()
                return
            }
            player.setOnCompletionListener {
                it.release()
                if (mediaPlayer == it) mediaPlayer = null
            }
            mediaPlayer = player
        } catch (e: Exception) {
            Log.w("VoicePackAudio", "Could not play voice pack ${pack.title}: ${e.message}")
        }
    }

    fun stop() {
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }
}
