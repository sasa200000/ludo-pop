package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Tiny zero-asset procedural sound synthesizer + haptic helper for tactile arcade game feel.
 */
class GameFeedback(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            appContext.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    fun playDiceTick(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (soundEnabled) {
            playTone(freqStart = 520.0, freqEnd = 340.0, durationMs = 45, volume = 0.22f)
        }
        if (hapticsEnabled) vibrate(16L, 70)
    }

    fun playDiceLand(isSix: Boolean, soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (soundEnabled) {
            if (isSix) {
                playSequence(listOf(523.0 to 70, 659.0 to 70, 784.0 to 130), volume = 0.32f)
            } else {
                playTone(freqStart = 420.0, freqEnd = 220.0, durationMs = 70, volume = 0.28f)
            }
        }
        if (hapticsEnabled) vibrate(if (isSix) 55L else 28L, if (isSix) 190 else 110)
    }

    fun playStepHop(stepNum: Int, soundEnabled: Boolean) {
        if (!soundEnabled) return
        val base = 360.0 + (stepNum % 6) * 48.0
        playTone(freqStart = base, freqEnd = base * 1.18, durationMs = 48, volume = 0.2f)
    }

    fun playCapture(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (soundEnabled) {
            playSequence(listOf(280.0 to 65, 560.0 to 80, 880.0 to 150), volume = 0.38f)
        }
        if (hapticsEnabled) vibrate(90L, 255)
    }

    fun playGoal(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (soundEnabled) {
            playSequence(listOf(587.0 to 75, 784.0 to 75, 1046.0 to 180), volume = 0.36f)
        }
        if (hapticsEnabled) vibrate(70L, 210)
    }

    fun playSafe(soundEnabled: Boolean) {
        if (soundEnabled) {
            playTone(freqStart = 720.0, freqEnd = 920.0, durationMs = 80, volume = 0.22f)
        }
    }

    fun playForfeit(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (soundEnabled) {
            playSequence(listOf(340.0 to 90, 230.0 to 150), volume = 0.3f)
        }
        if (hapticsEnabled) vibrate(60L, 140)
    }

    fun playVictory(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (soundEnabled) {
            playSequence(
                listOf(523.0 to 100, 659.0 to 100, 784.0 to 110, 1046.0 to 260),
                volume = 0.38f
            )
        }
        if (hapticsEnabled) vibrate(130L, 255)
    }

    fun playTap(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (soundEnabled) {
            playTone(freqStart = 600.0, freqEnd = 480.0, durationMs = 30, volume = 0.14f)
        }
        if (hapticsEnabled) vibrate(12L, 60)
    }

    private fun vibrate(durationMs: Long, amplitude: Int) {
        try {
            val vib = vibrator ?: return
            if (!vib.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(durationMs)
            }
        } catch (_: Throwable) {
            // Safe no-op on restricted devices
        }
    }

    private fun playSequence(notes: List<Pair<Double, Int>>, volume: Float) {
        scope.launch {
            val sampleRate = 22050
            val totalSamples = notes.sumOf { (sampleRate * it.second) / 1000 }
            val pcm = ShortArray(totalSamples)
            var offset = 0
            notes.forEach { (freq, durMs) ->
                val count = (sampleRate * durMs) / 1000
                for (i in 0 until count) {
                    val t = i.toDouble() / sampleRate
                    val env = exp(-5.0 * i.toDouble() / count.coerceAtLeast(1))
                    val sample = sin(2.0 * PI * freq * t) * env * volume
                    pcm[offset + i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                offset += count
            }
            writePcm(pcm, sampleRate)
        }
    }

    private fun playTone(freqStart: Double, freqEnd: Double, durationMs: Int, volume: Float) {
        scope.launch {
            val sampleRate = 22050
            val count = (sampleRate * durationMs) / 1000
            val pcm = ShortArray(count)
            var phase = 0.0
            for (i in 0 until count) {
                val progress = i.toDouble() / count.coerceAtLeast(1)
                val freq = freqStart + (freqEnd - freqStart) * progress
                phase += 2.0 * PI * freq / sampleRate
                val env = (1.0 - progress) * exp(-2.5 * progress)
                val sample = sin(phase) * env * volume
                pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            writePcm(pcm, sampleRate)
        }
    }

    private fun writePcm(pcm: ShortArray, sampleRate: Int) {
        try {
            val bufferSize = (pcm.size * 2).coerceAtLeast(
                AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
            )
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep(((pcm.size * 1000L) / sampleRate) + 40L)
            track.release()
        } catch (_: Throwable) {
            // Ignore audio hardware failures gracefully
        }
    }
}
