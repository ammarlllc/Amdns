package com.example.core

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.sqrt

data class VoiceVerificationResult(
    val passed: Boolean,
    val selectedGender: String,
    val detectedGender: String,
    val estimatedPitchHz: Double,
    val aiSummary: String
)

class VoiceGenderVerifier {

    private val verificationSchema = Schema.obj(
        properties = mapOf(
            "detectedGender" to Schema.enumeration(
                values = listOf("MALE", "FEMALE", "UNKNOWN"),
                description = "Detected speaker vocal gender based on pitch, timbre, and vocal resonance. Return UNKNOWN if audio is silent or unintelligible."
            ),
            "confidence" to Schema.double(description = "Confidence score between 0.0 and 1.0"),
            "speechDetected" to Schema.boolean(description = "True if clear human voice speech is present in the clip"),
            "summary" to Schema.string(description = "Concise one-sentence acoustic & AI verification summary")
        )
    )

    private fun buildModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = verificationSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        buildModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || Regex("\\b(?:400|401|403)\\b").containsMatchIn(msg)) return false
            return Regex("\\b(?:429|503|504)\\b").containsMatchIn(msg) ||
                listOf("unavailable", "overloaded", "high demand", "resource exhausted", "quota", "rate limit")
                    .any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(25_000L) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary verification model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary verification model hit transient error; falling back", e)
        }
        return withTimeout(35_000L) { block(fallbackModel) }
    }

    @SuppressLint("MissingPermission")
    suspend fun recordVoiceSample(
        durationMs: Long = 3200L,
        onAmplitude: (Float) -> Unit
    ): ShortArray = withContext(Dispatchers.IO) {
        val sampleRate = 16000
        val minBuf = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(2048)

        val recorder = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            minBuf * 2
        )

        check(recorder.state == AudioRecord.STATE_INITIALIZED) {
            "Microphone could not be initialized. Please grant microphone permission and retry."
        }

        val targetSamples = ((sampleRate * durationMs) / 1000L).toInt()
        val captured = ShortArray(targetSamples)
        var offset = 0
        val readBuf = ShortArray(1024)

        try {
            recorder.startRecording()
            while (offset < targetSamples) {
                currentCoroutineContext().ensureActive()
                val toRead = minOf(readBuf.size, targetSamples - offset)
                val read = recorder.read(readBuf, 0, toRead)
                if (read > 0) {
                    System.arraycopy(readBuf, 0, captured, offset, read)
                    offset += read

                    var sumSq = 0.0
                    for (i in 0 until read) {
                        val s = readBuf[i].toDouble()
                        sumSq += s * s
                    }
                    val rms = sqrt(sumSq / read).toFloat()
                    val normalized = (rms / 6000f).coerceIn(0f, 1f)
                    withContext(Dispatchers.Main) { onAmplitude(normalized) }
                }
            }
        } finally {
            try {
                recorder.stop()
            } catch (_: Exception) {}
            recorder.release()
        }
        captured.copyOf(offset)
    }

    suspend fun verifyVoiceGender(
        selectedGender: String,
        pcmSamples: ShortArray
    ): VoiceVerificationResult = withContext(Dispatchers.Default) {
        val rms = computeRms(pcmSamples)
        if (pcmSamples.isEmpty() || rms < 120.0) {
            return@withContext VoiceVerificationResult(
                passed = false,
                selectedGender = selectedGender,
                detectedGender = "UNKNOWN",
                estimatedPitchHz = 0.0,
                aiSummary = "No clear voice detected. Please speak the verification phrase clearly into your microphone."
            )
        }

        val estimatedPitchHz = estimateFundamentalPitchHz(pcmSamples, 16000)
        val wavBytes = encodePcmToWav(pcmSamples, 16000)

        val prompt = content {
            inlineData(wavBytes, "audio/wav")
            text(
                "Analyze this short live voice recording for anti-fake gender verification on a social voice-chat app. " +
                    "DSP fundamental pitch estimate is ${"%.1f".format(estimatedPitchHz)} Hz " +
                    "(typical adult male 85-155 Hz, typical adult female 165-255 Hz). " +
                    "Determine whether the speaker is MALE, FEMALE, or UNKNOWN (if noise/silence/synthetic). " +
                    "Respond strictly in JSON matching the schema."
            )
        }

        val jsonStr = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonStr.isBlank()) {
            throw IllegalStateException("AI verification service returned an empty response.")
        }

        val json = JSONObject(jsonStr)
        val detectedGender = json.optString("detectedGender", "UNKNOWN").uppercase()
        val speechDetected = json.optBoolean("speechDetected", false)
        val summary = json.optString("summary", "Voice frequency analyzed.")

        if (!speechDetected || detectedGender == "UNKNOWN") {
            return@withContext VoiceVerificationResult(
                passed = false,
                selectedGender = selectedGender,
                detectedGender = "UNKNOWN",
                estimatedPitchHz = estimatedPitchHz,
                aiSummary = "Could not verify human voice clearly ($summary). Please try recording again."
            )
        }

        val matches = detectedGender == selectedGender.uppercase()
        val finalSummary = if (matches) {
            "Verified $detectedGender voice (~${estimatedPitchHz.toInt()} Hz). $summary"
        } else {
            "Verification blocked: Selected $selectedGender, but vocal frequency (~${estimatedPitchHz.toInt()} Hz) & AI analysis detected $detectedGender."
        }

        VoiceVerificationResult(
            passed = matches,
            selectedGender = selectedGender.uppercase(),
            detectedGender = detectedGender,
            estimatedPitchHz = estimatedPitchHz,
            aiSummary = finalSummary
        )
    }

    private fun computeRms(samples: ShortArray): Double {
        if (samples.isEmpty()) return 0.0
        var sum = 0.0
        for (s in samples) {
            val d = s.toDouble()
            sum += d * d
        }
        return sqrt(sum / samples.size)
    }

    /**
     * Autocorrelation-based fundamental pitch (F0) estimator across voiced frames (75 Hz - 340 Hz).
     */
    private fun estimateFundamentalPitchHz(samples: ShortArray, sampleRate: Int): Double {
        val frameSize = 1024
        val minLag = sampleRate / 340
        val maxLag = sampleRate / 75
        if (samples.size < frameSize) return 0.0

        val pitches = mutableListOf<Double>()
        var start = 0
        while (start + frameSize <= samples.size) {
            var energy = 0.0
            for (i in start until start + frameSize) {
                val v = samples[i].toDouble()
                energy += v * v
            }
            val frameRms = sqrt(energy / frameSize)
            if (frameRms > 180.0) {
                var bestLag = -1
                var bestCorr = Double.MIN_VALUE
                for (lag in minLag..minOf(maxLag, frameSize / 2)) {
                    var corr = 0.0
                    var normA = 0.0
                    var normB = 0.0
                    for (i in 0 until frameSize - lag) {
                        val a = samples[start + i].toDouble()
                        val b = samples[start + i + lag].toDouble()
                        corr += a * b
                        normA += a * a
                        normB += b * b
                    }
                    val denom = sqrt(normA * normB)
                    val normalizedCorr = if (denom > 0.0) corr / denom else 0.0
                    if (normalizedCorr > bestCorr) {
                        bestCorr = normalizedCorr
                        bestLag = lag
                    }
                }
                if (bestLag > 0 && bestCorr > 0.45) {
                    pitches.add(sampleRate.toDouble() / bestLag.toDouble())
                }
            }
            start += frameSize / 2
        }
        if (pitches.isEmpty()) return 145.0
        val sorted = pitches.sorted()
        return sorted[sorted.size / 2]
    }

    private fun encodePcmToWav(samples: ShortArray, sampleRate: Int): ByteArray {
        val dataSize = samples.size * 2
        val out = ByteArrayOutputStream(44 + dataSize)
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
        header.put("RIFF".toByteArray(Charsets.US_ASCII))
        header.putInt(36 + dataSize)
        header.put("WAVE".toByteArray(Charsets.US_ASCII))
        header.put("fmt ".toByteArray(Charsets.US_ASCII))
        header.putInt(16) // PCM chunk size
        header.putShort(1) // AudioFormat = PCM
        header.putShort(1) // Mono
        header.putInt(sampleRate)
        header.putInt(sampleRate * 2) // ByteRate
        header.putShort(2) // BlockAlign
        header.putShort(16) // BitsPerSample
        header.put("data".toByteArray(Charsets.US_ASCII))
        header.putInt(dataSize)
        out.write(header.array())

        val pcmBuf = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
        for (s in samples) pcmBuf.putShort(s)
        out.write(pcmBuf.array())
        return out.toByteArray()
    }

    companion object {
        private const val TAG = "VoiceGenderVerifier"
    }
}
