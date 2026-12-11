package com.lunaparty.shared.core

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.sqrt

data class VoiceVerificationResult(
    val selectedGender: String,
    val detectedGender: String,
    val estimatedPitchHz: Double,
    val rmsAmplitude: Double,
    val passed: Boolean,
    val aiSummary: String
)

object VoiceGenderVerifier {
    private const val SAMPLE_RATE = 16000
    private const val RECORD_SECONDS = 3

    @SuppressLint("MissingPermission")
    suspend fun recordAndVerify(selectedGender: String): VoiceVerificationResult = withContext(Dispatchers.IO) {
        val totalSamples = SAMPLE_RATE * RECORD_SECONDS
        val minBuf = AudioRecord.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        val pcm = ShortArray(totalSamples)
        var recorded = 0

        val recorder = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            SAMPLE_RATE,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            minBuf * 2
        )

        try {
            if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                return@withContext VoiceVerificationResult(
                    selectedGender = selectedGender,
                    detectedGender = "ERROR",
                    estimatedPitchHz = 0.0,
                    rmsAmplitude = 0.0,
                    passed = false,
                    aiSummary = "Microphone could not initialize. Please grant audio permission and retry."
                )
            }
            recorder.startRecording()
            val chunk = ShortArray(minBuf / 2)
            while (recorded < totalSamples) {
                val read = recorder.read(chunk, 0, chunk.size.coerceAtMost(totalSamples - recorded))
                if (read > 0) {
                    System.arraycopy(chunk, 0, pcm, recorded, read)
                    recorded += read
                } else break
            }
            recorder.stop()
        } finally {
            recorder.release()
        }

        val samples = pcm.copyOf(recorded.coerceAtLeast(1))
        val rms = computeRms(samples)
        if (rms < 110.0) {
            return@withContext VoiceVerificationResult(
                selectedGender = selectedGender,
                detectedGender = "SILENT",
                estimatedPitchHz = 0.0,
                rmsAmplitude = rms,
                passed = false,
                aiSummary = "No clear speech detected (mic level too low). Speak the phrase aloud for 3 seconds."
            )
        }

        val pitchHz = estimateFundamentalFrequencyHz(samples, SAMPLE_RATE)
        if (pitchHz <= 0.0) {
            return@withContext VoiceVerificationResult(
                selectedGender = selectedGender,
                detectedGender = "UNCLEAR",
                estimatedPitchHz = 0.0,
                rmsAmplitude = rms,
                passed = false,
                aiSummary = "Unable to detect steady vocal pitch. Please speak clearly in a quiet room."
            )
        }

        val zcr = computeZeroCrossingRate(samples, SAMPLE_RATE)
        val detectedGender = when {
            pitchHz < 162.0 -> "MALE"
            pitchHz >= 172.0 -> "FEMALE"
            else -> if (zcr > 1350.0) "FEMALE" else "MALE"
        }

        val passed = detectedGender.equals(selectedGender, ignoreCase = true)
        val summary = if (passed) {
            "Vocal verification passed (${"%.1f".format(pitchHz)} Hz matched $selectedGender)."
        } else {
            "Account creation blocked: You selected $selectedGender, but vocal frequency (${"%.1f".format(pitchHz)} Hz) indicates $detectedGender."
        }

        VoiceVerificationResult(
            selectedGender = selectedGender.uppercase(),
            detectedGender = detectedGender,
            estimatedPitchHz = pitchHz,
            rmsAmplitude = rms,
            passed = passed,
            aiSummary = summary
        )
    }

    private fun computeRms(samples: ShortArray): Double {
        var sumSq = 0.0
        for (s in samples) {
            sumSq += s.toDouble() * s.toDouble()
        }
        return sqrt(sumSq / samples.size.coerceAtLeast(1))
    }

    private fun computeZeroCrossingRate(samples: ShortArray, sampleRate: Int): Double {
        var crossings = 0
        for (i in 1 until samples.size) {
            if ((samples[i - 1] >= 0 && samples[i] < 0) || (samples[i - 1] < 0 && samples[i] >= 0)) {
                crossings++
            }
        }
        val durationSec = samples.size.toDouble() / sampleRate.toDouble()
        return crossings / durationSec.coerceAtLeast(0.1)
    }

    private fun estimateFundamentalFrequencyHz(samples: ShortArray, sampleRate: Int): Double {
        val frameSize = 1024
        val hop = 512
        val minLag = sampleRate / 320 // ~320 Hz upper vocal pitch
        val maxLag = sampleRate / 75  // ~75 Hz lower vocal pitch
        val pitches = mutableListOf<Double>()

        var offset = 0
        while (offset + frameSize + maxLag < samples.size) {
            var frameEnergy = 0.0
            for (i in 0 until frameSize) {
                val v = samples[offset + i].toDouble()
                frameEnergy += v * v
            }
            val frameRms = sqrt(frameEnergy / frameSize)
            if (frameRms > 180.0) {
                var bestLag = -1
                var bestCorr = 0.0
                for (lag in minLag..maxLag) {
                    var sum = 0.0
                    var normA = 0.0
                    var normB = 0.0
                    for (i in 0 until frameSize) {
                        val a = samples[offset + i].toDouble()
                        val b = samples[offset + i + lag].toDouble()
                        sum += a * b
                        normA += a * a
                        normB += b * b
                    }
                    val denom = sqrt(normA * normB)
                    val normCorr = if (denom > 1e-6) sum / denom else 0.0
                    if (normCorr > bestCorr) {
                        bestCorr = normCorr
                        bestLag = lag
                    }
                }
                if (bestLag > 0 && bestCorr > 0.45) {
                    val hz = sampleRate.toDouble() / bestLag.toDouble()
                    if (hz in 75.0..320.0) {
                        pitches.add(hz)
                    }
                }
            }
            offset += hop
        }

        if (pitches.isEmpty()) return 0.0
        pitches.sort()
        val mid = pitches.size / 2
        return if (pitches.size % 2 == 0) {
            (pitches[mid - 1] + pitches[mid]) / 2.0
        } else {
            pitches[mid]
        }
    }
}
