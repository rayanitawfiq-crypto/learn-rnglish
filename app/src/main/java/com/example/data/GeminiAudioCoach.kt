package com.example.data

import android.util.Log
import com.example.model.NativeLanguage
import com.example.model.SpeakingFeedback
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
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiAudioCoach"
private const val PRIMARY_TIMEOUT_MS = 14_000L
private const val FALLBACK_TIMEOUT_MS = 28_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class GeminiAudioCoach {

    private val speakingSchema = Schema.obj(
        properties = mapOf(
            "score" to Schema.integer(description = "Pronunciation score from 0 to 100 based directly on the audio."),
            "mispronouncedSounds" to Schema.array(
                items = Schema.string(),
                description = "Specific mispronounced phonemes or words heard (max 5). Empty if pronunciation is clear and accurate."
            ),
            "phoneticTip" to Schema.string(description = "Short IPA cue for the hardest sound."),
            "advice" to Schema.string(description = "Warm, concise coaching feedback strictly in the requested learner language.")
        ),
        optionalProperties = listOf("phoneticTip")
    )

    private val systemPrompt = content {
        text(
            "You are an accurate, encouraging English pronunciation coach for Kurdish Badini, Kurdish Sorani, and Arabic speakers. " +
                "Judge directly from the audio waveform. Never evaluate from text alone. Never mix Kurdish Badini with Kurdish Sorani, and never write Kurdish in Latin script."
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = speakingSchema
        maxOutputTokens = 1024
        temperature = 0.2f
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun evaluatePronunciation(
        targetPhrase: String,
        audioWavBytes: ByteArray,
        language: NativeLanguage
    ): SpeakingFeedback {
        require(audioWavBytes.isNotEmpty()) { "Audio recording is empty." }
        require(audioWavBytes.size < 18 * 1024 * 1024) { "Audio file exceeds size limit." }

        val languageInstruction = when (language) {
            NativeLanguage.BADINI ->
                "Write 'advice' strictly in Kurdish Badini using Arabic script (Behdini: ئەز، تو، بێژە، دەنگێ، گەلەک باشە). NEVER Sorani or Latin script."
            NativeLanguage.SORANI ->
                "Write 'advice' strictly in Kurdish Sorani using Arabic script (من، تۆ، بڵێ، دەنگی، زۆر باشە). NEVER Badini or Latin script."
            NativeLanguage.ARABIC ->
                "Write 'advice' strictly in clear Modern Standard Arabic."
        }

        val prompt = content {
            inlineData(bytes = audioWavBytes, mimeType = "audio/wav")
            text(
                "Evaluate the learner's spoken pronunciation of: \"$targetPhrase\".\n" +
                    "Scoring rubric (calibrate fairly, do NOT default to 85):\n" +
                    "- 96 to 100 (award 100 when every word is spoken clearly and understandably; mild non-native accent still earns 96-100 with mispronouncedSounds = []).\n" +
                    "- 80 to 94 only if 1-2 specific sounds or endings are noticeably off.\n" +
                    "- 45 to 79 if words are missing or hard to understand.\n" +
                    "- 0 to 25 if silent or wrong phrase.\n" +
                    "List up to 5 mispronouncedSounds if score < 96, otherwise []. Provide a short phoneticTip. $languageInstruction (max 220 chars)."
            )
        }

        val rawJson = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("Gemini returned an empty evaluation response.")
        }

        val json = JSONObject(rawJson)
        val score = json.optInt("score", 0).coerceIn(0, 100)
        val soundsArray = json.optJSONArray("mispronouncedSounds")
        val mispronounced = buildList {
            if (soundsArray != null) {
                for (i in 0 until minOf(soundsArray.length(), 12)) {
                    val item = soundsArray.optString(i).trim()
                    if (item.isNotBlank()) add(item)
                }
            }
        }
        val phoneticTip = json.optString("phoneticTip", "").trim()
        val advice = json.optString("advice", "").trim().take(600)
            .ifBlank { Translations.uiText("no_mispronounced", language) }

        return SpeakingFeedback(
            score = score,
            mispronouncedSounds = mispronounced,
            phoneticTip = phoneticTip,
            advice = advice
        )
    }
}
