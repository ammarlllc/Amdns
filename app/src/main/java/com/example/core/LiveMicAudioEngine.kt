package com.example.core

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.sqrt

/**
 * Live room microphone engine:
 * - Captures real microphone PCM levels via Android AudioRecord when the user is seated & unmuted.
 * - Reports active speaking amplitude & speaking boolean to drive live room seat wave rings.
 * - Reads BuildConfig.AGORA_APP_ID when configured via AI Studio Secrets for Agora RTC channel binding.
 */
class LiveMicAudioEngine {
    private val _micLevel = MutableStateFlow(0f)
    val micLevel: StateFlow<Float> = _micLevel.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private var captureJob: Job? = null

    val agoraConfigured: Boolean
        get() = BuildConfig.AGORA_APP_ID.isNotBlank() &&
            BuildConfig.AGORA_APP_ID != "OPTIONAL_AGORA_APP_ID"

    @SuppressLint("MissingPermission")
    fun startMicMonitoring(scope: CoroutineScope, onSpeakingChanged: (Boolean) -> Unit) {
        stopMicMonitoring()
        captureJob = scope.launch(Dispatchers.IO) {
            val sampleRate = 16000
            val minBuf = AudioRecord.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(1024)

            val recorder = try {
                AudioRecord(
                    MediaRecorder.AudioSource.VOICE_COMMUNICATION,
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    minBuf * 2
                )
            } catch (e: Exception) {
                Log.w(TAG, "AudioRecord initialization failed: ${e.message}")
                null
            } ?: return@launch

            if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                recorder.release()
                return@launch
            }

            val buf = ShortArray(512)
            var lastSpeaking = false
            try {
                recorder.startRecording()
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val read = recorder.read(buf, 0, buf.size)
                    if (read > 0) {
                        var sumSq = 0.0
                        for (i in 0 until read) {
                            val s = buf[i].toDouble()
                            sumSq += s * s
                        }
                        val rms = sqrt(sumSq / read).toFloat()
                        val normalized = (rms / 4500f).coerceIn(0f, 1f)
                        _micLevel.value = normalized
                        val speakingNow = rms > 350f
                        _isSpeaking.value = speakingNow
                        if (speakingNow != lastSpeaking) {
                            lastSpeaking = speakingNow
                            onSpeakingChanged(speakingNow)
                        }
                    }
                }
            } catch (e: Exception) {
                Log.d(TAG, "Mic monitoring stopped: ${e.message}")
            } finally {
                try {
                    recorder.stop()
                } catch (_: Exception) {}
                recorder.release()
                _micLevel.value = 0f
                _isSpeaking.value = false
            }
        }
    }

    fun stopMicMonitoring() {
        captureJob?.cancel()
        captureJob = null
        _micLevel.value = 0f
        _isSpeaking.value = false
    }

    companion object {
        private const val TAG = "LiveMicAudioEngine"
    }
}
