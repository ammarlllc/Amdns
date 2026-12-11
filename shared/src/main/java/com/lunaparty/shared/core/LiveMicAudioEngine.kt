package com.lunaparty.shared.core

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.sqrt

class LiveMicAudioEngine {
    private val _isMicActive = MutableStateFlow(false)
    val isMicActive: StateFlow<Boolean> = _isMicActive.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _rmsLevel = MutableStateFlow(0f)
    val rmsLevel: StateFlow<Float> = _rmsLevel.asStateFlow()

    private var job: Job? = null

    @SuppressLint("MissingPermission")
    fun startMicCapture(scope: CoroutineScope, onSpeakingStateChanged: (Boolean) -> Unit) {
        stopMicCapture()
        _isMicActive.value = true
        job = scope.launch(Dispatchers.IO) {
            val sampleRate = 16000
            val minBuf = AudioRecord.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(2048)

            val recorder = AudioRecord(
                MediaRecorder.AudioSource.VOICE_COMMUNICATION,
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                minBuf * 2
            )
            if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                _isMicActive.value = false
                recorder.release()
                return@launch
            }
            val buffer = ShortArray(minBuf / 2)
            var lastSpeaking = false
            try {
                recorder.startRecording()
                while (isActive && _isMicActive.value) {
                    val read = recorder.read(buffer, 0, buffer.size)
                    if (read > 0) {
                        var sum = 0.0
                        for (i in 0 until read) {
                            sum += buffer[i].toDouble() * buffer[i].toDouble()
                        }
                        val rms = sqrt(sum / read).toFloat()
                        _rmsLevel.value = (rms / 3500f).coerceIn(0f, 1f)
                        val speakingNow = rms > 220f
                        _isSpeaking.value = speakingNow
                        if (speakingNow != lastSpeaking) {
                            lastSpeaking = speakingNow
                            onSpeakingStateChanged(speakingNow)
                        }
                    }
                    delay(80L)
                }
            } finally {
                runCatching { recorder.stop() }
                recorder.release()
                _isSpeaking.value = false
                _rmsLevel.value = 0f
            }
        }
    }

    fun stopMicCapture() {
        _isMicActive.value = false
        job?.cancel()
        job = null
        _isSpeaking.value = false
        _rmsLevel.value = 0f
    }
}
