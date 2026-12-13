package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class HapticsAndSoundManager(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var hapticsEnabled: Boolean = true

    private val vibrator: Vibrator? by lazy {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        } catch (_: Exception) {
            null
        }
    }

    fun tap() {
        vibrateOneShot(durationMs = 28L, amplitude = 195)
        if (soundEnabled) playTone(listOf(660.0 to 34))
    }

    fun heavyButton() {
        vibrateOneShot(durationMs = 42L, amplitude = 235)
        if (soundEnabled) playTone(listOf(580.0 to 42))
    }

    fun choicePick() {
        vibrateOneShot(durationMs = 24L, amplitude = 170)
        if (soundEnabled) playTone(listOf(740.0 to 30))
    }

    fun success() {
        vibrateWaveform(
            timings = longArrayOf(0L, 34L, 46L, 56L),
            amplitudes = intArrayOf(0, 200, 0, 255)
        )
        if (soundEnabled) playTone(listOf(523.25 to 75, 659.25 to 85, 783.99 to 130))
    }

    fun error() {
        vibrateWaveform(
            timings = longArrayOf(0L, 48L, 42L, 70L),
            amplitudes = intArrayOf(0, 220, 0, 240)
        )
        if (soundEnabled) playTone(listOf(280.0 to 95, 220.0 to 130))
    }

    fun celebrate() {
        vibrateWaveform(
            timings = longArrayOf(0L, 36L, 45L, 44L, 45L, 78L),
            amplitudes = intArrayOf(0, 190, 0, 225, 0, 255)
        )
        if (soundEnabled) {
            playTone(
                listOf(
                    523.25 to 80,
                    659.25 to 80,
                    783.99 to 90,
                    1046.50 to 180
                )
            )
        }
    }

    private fun vibrateOneShot(durationMs: Long, amplitude: Int) {
        if (!hapticsEnabled) return
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val safeAmp = if (vib.hasAmplitudeControl()) {
                    amplitude.coerceIn(1, 255)
                } else {
                    VibrationEffect.DEFAULT_AMPLITUDE
                }
                val effect = VibrationEffect.createOneShot(durationMs, safeAmp)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val attrs = VibrationAttributes.Builder()
                        .setUsage(VibrationAttributes.USAGE_TOUCH)
                        .build()
                    vib.vibrate(effect, attrs)
                } else {
                    vib.vibrate(effect)
                }
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(durationMs)
            }
        } catch (_: Exception) {
        }
    }

    private fun vibrateWaveform(timings: LongArray, amplitudes: IntArray) {
        if (!hapticsEnabled) return
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = if (vib.hasAmplitudeControl()) {
                    VibrationEffect.createWaveform(timings, amplitudes, -1)
                } else {
                    VibrationEffect.createWaveform(timings, -1)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val attrs = VibrationAttributes.Builder()
                        .setUsage(VibrationAttributes.USAGE_TOUCH)
                        .build()
                    vib.vibrate(effect, attrs)
                } else {
                    vib.vibrate(effect)
                }
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(timings, -1)
            }
        } catch (_: Exception) {
        }
    }

    private fun playTone(notes: List<Pair<Double, Int>>) {
        scope.launch {
            var track: AudioTrack? = null
            try {
                val sampleRate = 22050
                val samples = ArrayList<Short>()
                for ((freq, durationMs) in notes) {
                    val count = (sampleRate * durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        val env = exp(-5.2 * i / count.coerceAtLeast(1))
                        val sample = (sin(2.0 * PI * freq * t) * 0.22 * env * Short.MAX_VALUE).toInt()
                        samples.add(sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort())
                    }
                }
                if (samples.isEmpty()) return@launch
                val pcm = samples.toShortArray()
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                val bufSize = maxOf(minBuf, pcm.size * 2)
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                val totalMs = notes.sumOf { it.second }.toLong() + 40L
                kotlinx.coroutines.delay(totalMs)
            } catch (_: Exception) {
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Exception) {
                }
            }
        }
    }
}

val LocalHaptics = staticCompositionLocalOf<HapticsAndSoundManager?> { null }

@Composable
fun rememberHapticsManager(): HapticsAndSoundManager {
    val existing = LocalHaptics.current
    if (existing != null) return existing
    val context = LocalContext.current
    return remember(context) { HapticsAndSoundManager(context) }
}
