package com.example.data

import android.util.Log
import com.example.model.NativeLanguage
import com.example.model.VipChatMessage
import com.example.model.VipTutorReply
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.FirebaseAIException
import com.google.firebase.ai.type.PromptBlockedException
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.SerializationException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.UnknownException
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException

private const val TAG = "VipTutorCoach"
private const val PRIMARY_STREAM_TIMEOUT_MS = 12_000L
private const val FALLBACK_STREAM_TIMEOUT_MS = 18_000L
private const val FALLBACK_UNARY_TIMEOUT_MS = 18_000L

private val VIP_NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")

class VipTutorCoach {

    private val vipSchema = Schema.obj(
        properties = mapOf(
            "heardTranscript" to Schema.string(
                description = "Exact transcription of what the user said in whatever language they spoke (Kurdish, Arabic, English, etc.)."
            ),
            "detectedLanguage" to Schema.string(
                description = "Detected language of the user input (e.g., English, Kurdish Badini, Kurdish Sorani, Arabic, Mixed)."
            ),
            "hasMistake" to Schema.boolean(
                description = "True if the user tried to speak or write English and made a pronunciation, grammar, word-choice, or spelling mistake. False if their English is natural/correct OR if they asked a question in their native language."
            ),
            "mistakeReason" to Schema.string(
                description = "Clear, concise explanation in the learner's UI language explaining what was wrong and how to fix it, if hasMistake is true; otherwise empty string."
            ),
            "correctedEnglish" to Schema.string(
                description = "The exact natural, proper English sentence or word the user should say next time (always provided in English when hasMistake is true, or when teaching a new English expression)."
            ),
            "teacherReplyEnglish" to Schema.string(
                description = "Warm, engaging, natural English response from Aria (1-2 spoken-ready sentences) including a short follow-up question to keep the learner practicing."
            ),
            "teacherReplyNative" to Schema.string(
                description = "Natural translation and brief encouragement strictly in the learner's chosen native UI language (Arabic script ONLY for Kurdish)."
            )
        ),
        optionalProperties = listOf("mistakeReason", "correctedEnglish")
    )

    private val systemPrompt = content {
        text(
            "You are Aria, a warm, lifelike female English teacher. Reply quickly, warmly, and concisely. " +
                "You understand ALL languages fluently — including Kurdish Badini (Behdini), Kurdish Sorani, Arabic, Turkish, and English — from audio and text.\n" +
                "Rules:\n" +
                "1. Listen carefully to the user's audio or read their message.\n" +
                "2. If they speak/write English with grammar, tense, preposition, or pronunciation mistakes, set hasMistake = true, put exact words in heardTranscript, put correctedEnglish, and explain concisely in mistakeReason.\n" +
                "3. Keep teacherReplyEnglish crisp and natural (1-2 friendly sentences + 1 short question).\n" +
                "4. Strictly separate Kurdish Badini (Behdini in Arabic script ONLY: ئەز، تە، بێژە، خەلەت، گەلەک) from Sorani (من، تۆ، بڵێ، هەڵە، زۆر). NEVER write Kurdish in Latin letters."
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = vipSchema
        maxOutputTokens = 1536
        temperature = 0.25f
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

    private fun isPermanentConfigurationOrPolicyError(e: Exception): Boolean {
        if (e is PromptBlockedException) return true
        val msg = e.message.orEmpty().lowercase()
        return "app check" in msg ||
            "api key" in msg ||
            "permission denied" in msg ||
            VIP_NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)
    }

    private fun isRetriableFailure(e: Exception): Boolean {
        if (isPermanentConfigurationOrPolicyError(e)) return false
        if (
            e is RequestTimeoutException ||
            e is QuotaExceededException ||
            e is UnknownException ||
            e is SerializationException ||
            e is FirebaseAIException ||
            e is IOException ||
            e is JSONException
        ) {
            return true
        }
        val msg = e.message.orEmpty().lowercase()
        return "unexpected" in msg ||
            "unavailable" in msg ||
            "overloaded" in msg ||
            "timeout" in msg ||
            "empty response" in msg
    }

    private suspend fun generateStreamRawJson(model: GenerativeModel, prompt: Content): String {
        val buffer = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
            }
        }
        val result = buffer.toString().trim()
        if (result.isBlank()) {
            throw IllegalStateException("AI teacher returned an empty stream response.")
        }
        // Validate JSON completeness before accepting
        JSONObject(result)
        return result
    }

    private suspend fun generateUnaryRawJson(model: GenerativeModel, prompt: Content): String {
        val response = model.generateContent(prompt)
        val result = response.text.orEmpty().trim()
        if (result.isBlank()) {
            throw IllegalStateException("AI teacher returned an empty response.")
        }
        JSONObject(result)
        return result
    }

    private suspend fun fetchJsonWithFailover(prompt: Content): String {
        // Attempt 1: Primary gemini-4-hydrogen streaming
        try {
            return withTimeout(PRIMARY_STREAM_TIMEOUT_MS) {
                generateStreamRawJson(primaryModel, prompt)
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary stream timed out; falling back to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isRetriableFailure(e)) throw e
            Log.w(TAG, "Primary stream failed (${e::class.simpleName}: ${e.message}); failing over", e)
        }

        // Attempt 2: Fallback gemini-3.5-flash-lite streaming
        try {
            return withTimeout(FALLBACK_STREAM_TIMEOUT_MS) {
                generateStreamRawJson(fallbackModel, prompt)
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Fallback stream timed out; trying unary flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isRetriableFailure(e)) throw e
            Log.w(TAG, "Fallback stream failed (${e::class.simpleName}: ${e.message}); trying unary", e)
        }

        // Attempt 3: Brief backoff + unary generateContent on flash-lite (avoids SSE stream chunk errors)
        delay(250L)
        return withTimeout(FALLBACK_UNARY_TIMEOUT_MS) {
            generateUnaryRawJson(fallbackModel, prompt)
        }
    }

    suspend fun interactWithTeacher(
        audioWavBytes: ByteArray?,
        userText: String?,
        recentHistory: List<VipChatMessage>,
        language: NativeLanguage
    ): VipTutorReply {
        val hasAudio = audioWavBytes != null && audioWavBytes.isNotEmpty()
        val cleanText = userText?.trim().orEmpty()
        require(hasAudio || cleanText.isNotBlank()) { "Please speak or type a message first." }
        if (audioWavBytes != null) {
            require(audioWavBytes.size < 18 * 1024 * 1024) { "Audio exceeds size limit." }
        }

        val nativeLangRule = when (language) {
            NativeLanguage.BADINI ->
                "Write 'mistakeReason' and 'teacherReplyNative' strictly in Kurdish Badini using Arabic script (Behdini: ئەز، تە دڤێت، ئەڤ ئاخفتنە یا خەلەتە، بێژە). NEVER use Sorani or Latin Kurdish."
            NativeLanguage.SORANI ->
                "Write 'mistakeReason' and 'teacherReplyNative' strictly in Kurdish Sorani using Arabic script (Central Kurdish: من، تۆ، ئەم قسەیە هەڵەیە، بڵێ). NEVER use Badini or Latin Kurdish."
            NativeLanguage.ARABIC ->
                "Write 'mistakeReason' and 'teacherReplyNative' strictly in natural Modern Standard Arabic."
        }

        val contextHistory = recentHistory
            .takeLast(12)
            .joinToString("\n") { msg ->
                if (msg.isUser) {
                    val safeUser = msg.userText.replace('\n', ' ').take(280)
                    "Learner: $safeUser"
                } else {
                    val r = msg.reply
                    val safeReply = r?.teacherReplyEnglish.orEmpty().replace('\n', ' ').take(320)
                    "Aria: $safeReply"
                }
            }

        val prompt = content {
            if (hasAudio && audioWavBytes != null) {
                inlineData(bytes = audioWavBytes, mimeType = "audio/wav")
            }
            text(
                buildString {
                    if (contextHistory.isNotBlank()) {
                        append("Conversation history:\n")
                        append(contextHistory)
                        append("\n\n")
                    }
                    if (hasAudio) {
                        append("The learner just spoke in the attached audio waveform. ")
                        append("Listen carefully to their exact words, accent, pronunciation, and grammar in whatever language they spoke.\n")
                    } else {
                        append("The learner wrote: \"$cleanText\"\n")
                    }
                    append("Instructions:\n")
                    append("- $nativeLangRule\n")
                    append("- If they attempted English and made any pronunciation, grammar, or phrasing mistake, set hasMistake=true, put what they said in heardTranscript, put the exact corrected English in correctedEnglish, and explain kindly in mistakeReason.\n")
                    append("- Reply warmly, encourage them, teach something useful right away, and end with a simple question so we can keep practicing for many turns.")
                }
            )
        }

        val rawJson = fetchJsonWithFailover(prompt)
        val json = JSONObject(rawJson)
        val heardTranscript = json.optString("heardTranscript", cleanText).trim()
            .ifBlank { cleanText }
        val detectedLanguage = json.optString("detectedLanguage", "Unknown").trim()
        val hasMistake = json.optBoolean("hasMistake", false)
        val mistakeReason = json.optString("mistakeReason", "").trim()
        val correctedEnglish = json.optString("correctedEnglish", "").trim()
        val teacherReplyEnglish = json.optString("teacherReplyEnglish", "").trim()
            .ifBlank { correctedEnglish.ifBlank { "That's great! Let's keep practicing together. What topic would you like to learn next?" } }
        val teacherReplyNative = json.optString("teacherReplyNative", "").trim()
            .ifBlank { Translations.uiText("vip_teacher_greeting", language) }

        return VipTutorReply(
            heardTranscript = heardTranscript,
            detectedLanguage = detectedLanguage,
            hasMistake = hasMistake,
            mistakeReason = mistakeReason,
            correctedEnglish = correctedEnglish,
            teacherReplyEnglish = teacherReplyEnglish,
            teacherReplyNative = teacherReplyNative
        )
    }
}
