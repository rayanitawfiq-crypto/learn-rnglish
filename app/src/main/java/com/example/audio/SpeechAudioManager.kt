package com.example.audio

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale
import kotlin.math.sqrt

private const val TAG = "SpeechAudioManager"
private const val SAMPLE_RATE = 16000
private const val CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_MONO
private const val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT

private enum class SpeechMode {
    STANDARD,
    WOMAN_TUTOR,
    PHONICS
}

private data class PendingSpeech(
    val text: String,
    val slow: Boolean,
    val mode: SpeechMode
)

class SpeechAudioManager(context: Context) {

    private var tts: TextToSpeech? = null
    @Volatile
    private var ttsReady = false
    @Volatile
    private var isReleased = false
    @Volatile
    private var pendingSpeech: PendingSpeech? = null

    private var audioRecord: AudioRecord? = null
    private var recordingJob: Job? = null
    private var pcmBuffer = ByteArrayOutputStream()

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _amplitude = MutableStateFlow(0f)
    val amplitude: StateFlow<Float> = _amplitude.asStateFlow()

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (isReleased) return@TextToSpeech
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts ?: return@TextToSpeech
                runCatching {
                    engine.setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                }
                val langResult = engine.setLanguage(Locale.US)
                ttsReady = langResult != TextToSpeech.LANG_MISSING_DATA &&
                    langResult != TextToSpeech.LANG_NOT_SUPPORTED
                if (!ttsReady) {
                    engine.setLanguage(Locale.ENGLISH)
                    ttsReady = true
                }
                selectClearestEnglishVoice(engine)
                engine.setPitch(1.02f)
                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                    }

                    override fun onDone(utteranceId: String?) {
                        _isSpeaking.value = false
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _isSpeaking.value = false
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        _isSpeaking.value = false
                    }
                })
                pendingSpeech?.let { queued ->
                    pendingSpeech = null
                    when (queued.mode) {
                        SpeechMode.STANDARD -> speak(queued.text, queued.slow)
                        SpeechMode.WOMAN_TUTOR -> speakAsWomanTutor(queued.text, queued.slow)
                        SpeechMode.PHONICS -> speakPhonicsWord(queued.text)
                    }
                }
            } else {
                Log.w(TAG, "TextToSpeech init failed with status=$status")
            }
        }
    }

    private fun selectClearestEnglishVoice(engine: TextToSpeech) {
        try {
            val voices = engine.voices ?: return
            val bestVoice = voices
                .filter { it.locale.language == "en" }
                .sortedWith(
                    compareByDescending<Voice> { it.locale == Locale.US }
                        .thenByDescending { !it.isNetworkConnectionRequired }
                        .thenByDescending { it.quality }
                )
                .firstOrNull()
            if (bestVoice != null) {
                engine.voice = bestVoice
            }
        } catch (e: Exception) {
            Log.w(TAG, "Could not select preferred TTS voice", e)
        }
    }

    private fun selectNaturalFemaleEnglishVoice(engine: TextToSpeech) {
        try {
            val voices = engine.voices ?: return
            val highRealismFemaleIds = listOf(
                "en-us-x-sfg", "en-us-x-tpf", "en-us-x-iob", "en-gb-x-gba",
                "en-gb-x-gbc", "samantha", "karen", "serena", "victoria",
                "female", "natural", "neural", "wavenet", "f00", "f01", "tpd-f"
            )
            val maleKeywords = listOf(
                "male", "en-us-x-iom", "en-us-x-iol", "en-us-x-tpd", "en-gb-x-gbd",
                "daniel", "arthur", "m00", "rjs", "gbd"
            )

            val bestFemaleVoice = voices
                .filter { it.locale.language == "en" }
                .sortedWith(
                    compareByDescending<Voice> { voice ->
                        val name = voice.name.lowercase()
                        highRealismFemaleIds.any { it in name }
                    }
                        .thenByDescending { voice ->
                            val name = voice.name.lowercase()
                            maleKeywords.none { it in name }
                        }
                        .thenByDescending { it.quality >= Voice.QUALITY_HIGH }
                        .thenByDescending { it.locale == Locale.US }
                        .thenByDescending { it.quality }
                        .thenByDescending { !it.isNetworkConnectionRequired }
                )
                .firstOrNull()
            if (bestFemaleVoice != null) {
                engine.voice = bestFemaleVoice
            }
        } catch (e: Exception) {
            Log.w(TAG, "Could not select female TTS voice", e)
        }
    }

    /**
     * Reads English clearly and simply for learners.
     * In slow mode, words/clauses are spaced gently so beginners catch every sound.
     */
    fun speak(text: String, slow: Boolean = false) {
        if (isReleased || text.isBlank()) return
        if (!ttsReady) {
            pendingSpeech = PendingSpeech(text, slow, SpeechMode.STANDARD)
            return
        }
        val engine = tts ?: return
        selectClearestEnglishVoice(engine)
        engine.setPitch(1.00f)
        engine.setSpeechRate(if (slow) 0.56f else 0.86f)
        val spokenText = if (slow) {
            text.trim()
                .replace(",", " , ")
                .replace("?", " ?")
                .split(Regex("\\s+"))
                .joinToString(", ")
        } else {
            text.trim()
        }
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        }
        engine.speak(spokenText, TextToSpeech.QUEUE_FLUSH, params, "fp_${System.currentTimeMillis()}")
    }

    /**
     * Speaks like a natural, warm, lifelike female English teacher for Aria.
     */
    fun speakAsWomanTutor(text: String, slow: Boolean = false) {
        if (isReleased || text.isBlank()) return
        if (!ttsReady) {
            pendingSpeech = PendingSpeech(text, slow, SpeechMode.WOMAN_TUTOR)
            return
        }
        val engine = tts ?: return
        selectNaturalFemaleEnglishVoice(engine)
        // Natural studio vocal pitch (avoids synthetic high-pitch artifacts)
        engine.setPitch(0.99f)
        engine.setSpeechRate(if (slow) 0.65f else 0.95f)
        val spokenText = text.trim()
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        }
        engine.speak(spokenText, TextToSpeech.QUEUE_FLUSH, params, "fp_vip_${System.currentTimeMillis()}")
    }

    fun stopSpeaking() {
        pendingSpeech = null
        _isSpeaking.value = false
        tts?.stop()
    }

    /**
     * Speaks a phonics example word cleanly and slightly slowly for sound recognition.
     */
    fun speakPhonicsWord(exampleWord: String) {
        if (isReleased || exampleWord.isBlank()) return
        if (!ttsReady) {
            pendingSpeech = PendingSpeech(exampleWord, true, SpeechMode.PHONICS)
            return
        }
        val engine = tts ?: return
        selectClearestEnglishVoice(engine)
        engine.setPitch(1.04f)
        engine.setSpeechRate(0.76f)
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        }
        engine.speak(exampleWord.trim(), TextToSpeech.QUEUE_FLUSH, params, "fp_ph_${System.currentTimeMillis()}")
    }

    @SuppressLint("MissingPermission")
    fun startRecording(scope: CoroutineScope): Boolean {
        if (_isRecording.value) return true
        val minBufSize = AudioRecord.getMinBufferSize(SAMPLE_RATE, CHANNEL_CONFIG, AUDIO_FORMAT)
        if (minBufSize <= 0) {
            Log.e(TAG, "Invalid AudioRecord minBufferSize: $minBufSize")
            return false
        }
        val bufferSize = maxOf(minBufSize * 2, SAMPLE_RATE / 2)
        val recorder = try {
            AudioRecord(
                MediaRecorder.AudioSource.MIC,
                SAMPLE_RATE,
                CHANNEL_CONFIG,
                AUDIO_FORMAT,
                bufferSize
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize AudioRecord", e)
            return false
        }

        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            Log.e(TAG, "AudioRecord not initialized")
            recorder.release()
            return false
        }

        pcmBuffer = ByteArrayOutputStream()
        audioRecord = recorder
        recorder.startRecording()
        _isRecording.value = true

        recordingJob = scope.launch(Dispatchers.IO) {
            val readBuffer = ShortArray(bufferSize / 2)
            val byteBuffer = ByteArray(readBuffer.size * 2)
            while (isActive && _isRecording.value) {
                val readCount = recorder.read(readBuffer, 0, readBuffer.size)
                if (readCount > 0) {
                    var sumSquares = 0.0
                    for (i in 0 until readCount) {
                        val sample = readBuffer[i]
                        sumSquares += sample.toDouble() * sample.toDouble()
                        byteBuffer[i * 2] = (sample.toInt() and 0xFF).toByte()
                        byteBuffer[i * 2 + 1] = ((sample.toInt() shr 8) and 0xFF).toByte()
                    }
                    synchronized(pcmBuffer) {
                        pcmBuffer.write(byteBuffer, 0, readCount * 2)
                    }
                    val rms = sqrt(sumSquares / readCount)
                    val normalized = (rms / 6000.0).toFloat().coerceIn(0f, 1f)
                    _amplitude.value = normalized
                }
            }
        }
        return true
    }

    fun stopRecordingAndGetWav(): ByteArray {
        _isRecording.value = false
        _amplitude.value = 0f
        recordingJob?.cancel()
        recordingJob = null

        try {
            audioRecord?.stop()
        } catch (e: Exception) {
            Log.w(TAG, "Error stopping AudioRecord", e)
        }
        try {
            audioRecord?.release()
        } catch (e: Exception) {
            Log.w(TAG, "Error releasing AudioRecord", e)
        }
        audioRecord = null

        val pcmData = synchronized(pcmBuffer) { pcmBuffer.toByteArray() }
        if (pcmData.size < 6400) {
            return ByteArray(0)
        }
        return wrapPcmAsWav(pcmData)
    }

    fun release() {
        if (_isRecording.value) {
            stopRecordingAndGetWav()
        }
        _isSpeaking.value = false
        tts?.stop()
        tts?.shutdown()
        tts = null
    }

    private fun wrapPcmAsWav(pcmData: ByteArray): ByteArray {
        val totalDataLen = pcmData.size + 36
        val byteRate = SAMPLE_RATE * 1 * 16 / 8
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(totalDataLen)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16)
            putShort(1.toShort())
            putShort(1.toShort())
            putInt(SAMPLE_RATE)
            putInt(byteRate)
            putShort(2.toShort())
            putShort(16.toShort())
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(pcmData.size)
        }.array()

        return ByteArray(header.size + pcmData.size).apply {
            System.arraycopy(header, 0, this, 0, header.size)
            System.arraycopy(pcmData, 0, this, header.size, pcmData.size)
        }
    }
}
