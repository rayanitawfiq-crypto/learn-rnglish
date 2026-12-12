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
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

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
                description = "List of specific mispronounced phonemes, syllables, or words heard in the audio (max 6). Empty if pronunciation is clear."
            ),
            "phoneticTip" to Schema.string(description = "Short IPA or sound comparison cue for the hardest sound."),
            "advice" to Schema.string(description = "Warm, actionable coaching feedback strictly in the requested learner language.")
        ),
        optionalProperties = listOf("phoneticTip")
    )

    private val systemPrompt = content {
        text(
            "You are an expert English pronunciation coach for Kurdish Badini, Kurdish Sorani, and Arabic speakers. " +
                "Always listen directly to the raw audio waveform to evaluate phoneme accuracy, vowel length, consonant articulation " +
                "(such as /p/ vs /b/, /θ/ vs /s/, /ð/ vs /z/, /v/ vs /w/, /ŋ/, word stress, and final consonants). " +
                "Never evaluate from text alone. Never mix Kurdish Badini with Kurdish Sorani."
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = speakingSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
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
                "Write the 'advice' field strictly in Kurdish Badini using Arabic script (Behdini dialect: ئەز، تو، بێژە، دەنگێ، گەلەک باشە). NEVER use Sorani words or Latin Kurdish script."
            NativeLanguage.SORANI ->
                "Write the 'advice' field strictly in Kurdish Sorani using Arabic script (Central Kurdish: من، تۆ، بڵێ، دەنگی، زۆر باشە). NEVER use Badini words or Latin Kurdish script."
            NativeLanguage.ARABIC ->
                "Write the 'advice' field strictly in clear Modern Standard Arabic."
        }

        val prompt = content {
            inlineData(bytes = audioWavBytes, mimeType = "audio/wav")
            text(
                "Listen carefully to the attached audio recording of a learner trying to say the English phrase:\n" +
                    "\"$targetPhrase\"\n\n" +
                    "Analyze the actual acoustic pronunciation in the audio:\n" +
                    "1. Score pronunciation accuracy from 0 to 100 (0-20 if silent/unintelligible or completely wrong words, 40-70 if understandable with noticeable phoneme errors, 75-100 if clear).\n" +
                    "2. Identify specific mispronounced sounds, phonemes, or words heard in the audio (up to 6 concise items, e.g. \"/θ/ in thank\", \"final -d in good\"). Return an empty list if pronunciation is accurate.\n" +
                    "3. Provide one short phoneticTip (max 80 chars).\n" +
                    "4. $languageInstruction Keep advice friendly, specific to what you heard in the audio, and under 300 characters."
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
