package com.lunaparty.shared.core

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object MediaStorageHelper {
    fun persistPickedMedia(context: Context, uri: Uri, prefix: String): Pair<String, String> {
        val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull().orEmpty()
        val isVideo = mime.startsWith("video/", ignoreCase = true) ||
            uri.toString().contains("video", ignoreCase = true)
        val ext = when {
            mime.contains("mp4") -> "mp4"
            mime.contains("webm") -> "webm"
            mime.contains("png") -> "png"
            mime.contains("webp") -> "webp"
            isVideo -> "mp4"
            else -> "jpg"
        }
        val mediaType = if (isVideo) "VIDEO" else "PHOTO"

        val persisted = runCatching {
            val dir = File(context.filesDir, "media").apply { mkdirs() }
            val dest = File(dir, "${prefix}_${UUID.randomUUID().toString().take(8)}.$ext")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(dest).use { output ->
                    input.copyTo(output)
                }
            } ?: return@runCatching uri.toString()
            Uri.fromFile(dest).toString()
        }.getOrElse { uri.toString() }

        return persisted to mediaType
    }

    fun newVoiceIntroFile(context: Context, userId: String): File {
        val dir = File(context.filesDir, "voice_intro").apply { mkdirs() }
        return File(dir, "intro_${userId.take(10)}_${System.currentTimeMillis()}.m4a")
    }
}

class VoiceIntroManager {
    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private var currentOutputFile: File? = null

    fun startRecording(context: Context, userId: String): Result<File> = runCatching {
        stopRecording(discard = true)
        stopPlaying()
        val outFile = MediaStorageHelper.newVoiceIntroFile(context, userId)
        val r = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
        r.setAudioSource(MediaRecorder.AudioSource.MIC)
        r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
        r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
        r.setAudioSamplingRate(22050)
        r.setAudioEncodingBitRate(64000)
        r.setOutputFile(outFile.absolutePath)
        r.prepare()
        r.start()
        recorder = r
        currentOutputFile = outFile
        outFile
    }

    fun stopRecording(discard: Boolean = false): String? {
        val r = recorder
        val file = currentOutputFile
        recorder = null
        currentOutputFile = null
        if (r != null) {
            runCatching { r.stop() }
            runCatching { r.release() }
        }
        if (discard) {
            file?.delete()
            return null
        }
        return if (file != null && file.exists() && file.length() > 0L) {
            Uri.fromFile(file).toString()
        } else {
            null
        }
    }

    fun play(uriOrPath: String, onFinished: () -> Unit, onError: () -> Unit) {
        stopPlaying()
        if (uriOrPath.isBlank()) {
            onError()
            return
        }
        runCatching {
            val mp = MediaPlayer().apply {
                val path = if (uriOrPath.startsWith("file://")) {
                    Uri.parse(uriOrPath).path ?: uriOrPath
                } else uriOrPath
                setDataSource(path)
                setOnPreparedListener { it.start() }
                setOnCompletionListener {
                    stopPlaying()
                    onFinished()
                }
                setOnErrorListener { _, _, _ ->
                    stopPlaying()
                    onError()
                    true
                }
                prepareAsync()
            }
            player = mp
        }.onFailure {
            onError()
        }
    }

    fun stopPlaying() {
        player?.let { mp ->
            runCatching { if (mp.isPlaying) mp.stop() }
            runCatching { mp.release() }
        }
        player = null
    }

    fun release() {
        stopRecording(discard = true)
        stopPlaying()
    }
}
