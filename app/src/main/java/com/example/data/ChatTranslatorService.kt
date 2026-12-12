package com.example.data

import android.util.Log
import com.example.model.NativeLanguage
import com.example.model.TranslationTarget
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
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException

private const val TAG = "ChatTranslatorService"
private const val PRIMARY_TIMEOUT_MS = 18_000L
private const val FALLBACK_TIMEOUT_MS = 18_000L
private const val UNARY_TIMEOUT_MS = 18_000L

private val TRANS_NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")

class ChatTranslatorService {

    private val translationSchema = Schema.obj(
        properties = mapOf(
            "translatedText" to Schema.string(
                description = "Natural, accurate translation of the message into the exact requested target language."
            )
        )
    )

    private val systemPrompt = content {
        text(
            "You are a precise multilingual translator for chat messages. " +
                "Translate naturally and accurately into the requested language. " +
                "When translating to Kurdish Badini, use ONLY authentic Badini (Behdini) in Arabic script and NEVER Sorani. " +
                "When translating to Kurdish Sorani, use ONLY authentic Sorani (Central Kurdish) in Arabic script and NEVER Badini."
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = translationSchema
        maxOutputTokens = 2048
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

    private fun isRetriable(e: Exception): Boolean {
        if (e is PromptBlockedException) return false
        val msg = e.message.orEmpty().lowercase()
        if ("app check" in msg || "api key" in msg || TRANS_NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) {
            return false
        }
        return e is RequestTimeoutException ||
            e is QuotaExceededException ||
            e is UnknownException ||
            e is SerializationException ||
            e is FirebaseAIException ||
            e is IOException ||
            e is JSONException ||
            "unexpected" in msg ||
            "unavailable" in msg ||
            "overloaded" in msg
    }

    private suspend fun runStreamJson(model: GenerativeModel, prompt: Content): String {
        val buf = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
            chunk.text?.let { buf.append(it) }
        }
        val raw = buf.toString().trim()
        if (raw.isBlank()) throw IllegalStateException("Empty translation stream")
        JSONObject(raw)
        return raw
    }

    private suspend fun runWithFallback(prompt: Content): String {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { runStreamJson(primaryModel, prompt) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary translation timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isRetriable(e)) throw e
            Log.w(TAG, "Primary translation failed; falling back", e)
        }
        try {
            return withTimeout(FALLBACK_TIMEOUT_MS) { runStreamJson(fallbackModel, prompt) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Fallback translation stream timed out; trying unary", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isRetriable(e)) throw e
            Log.w(TAG, "Fallback translation stream failed; trying unary", e)
        }
        return withTimeout(UNARY_TIMEOUT_MS) {
            val raw = fallbackModel.generateContent(prompt).text.orEmpty().trim()
            if (raw.isBlank()) throw IllegalStateException("Empty unary translation response")
            JSONObject(raw)
            raw
        }
    }

    suspend fun translateMessage(
        text: String,
        target: TranslationTarget,
        userKurdishDialect: NativeLanguage
    ): String {
        val clean = text.trim()
        require(clean.isNotBlank()) { "Nothing to translate." }

        val targetDescription = when (target) {
            TranslationTarget.ENGLISH -> "natural everyday English"
            TranslationTarget.ARABIC -> "natural Modern Standard Arabic"
            TranslationTarget.TURKISH -> "natural everyday Turkish"
            TranslationTarget.KURDISH -> if (userKurdishDialect == NativeLanguage.SORANI) {
                "Kurdish Sorani in Arabic script ONLY (Central Kurdish; do NOT mix Badini words)"
            } else {
                "Kurdish Badini in Arabic script ONLY (Behdini dialect; do NOT mix Sorani words)"
            }
        }

        val prompt = content {
            text(
                "Translate the following chat message accurately into $targetDescription.\n" +
                    "Return ONLY the translated text inside JSON field translatedText.\n" +
                    "Message: \"$clean\""
            )
        }

        val rawJson = runWithFallback(prompt)
        val translated = JSONObject(rawJson).optString("translatedText", "").trim()
        if (translated.isBlank()) {
            throw IllegalStateException("Translation returned empty text.")
        }
        return translated
    }
}
