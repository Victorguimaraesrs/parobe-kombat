package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

enum class SfxType {
    PUNCH,
    KICK,
    BLOCK,
    SPECIAL,
    JUMP,
    TAUNT,
    ROUND_BELL,
    KO,
    VICTORY,
    BUTTON
}

class SoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050
    private val cache = mutableMapOf<SfxType, ShortArray>()

    @Volatile
    var isMuted: Boolean = false

    init {
        scope.launch {
            SfxType.entries.forEach { type ->
                cache[type] = generateWave(type)
            }
        }
    }

    fun play(type: SfxType) {
        if (isMuted) return
        scope.launch {
            val pcm = cache[type] ?: generateWave(type).also { cache[type] = it }
            runCatching {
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
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                val durationMs = (pcm.size * 1000L) / sampleRate + 60L
                kotlinx.coroutines.delay(durationMs)
                track.release()
            }
        }
    }

    private fun generateWave(type: SfxType): ShortArray {
        return when (type) {
            SfxType.PUNCH -> synthBurst(0.11f) { t, p ->
                val env = (1f - p) * (1f - p)
                val tone = sin(2.0 * PI * (260.0 - 180.0 * p) * t)
                val noise = (Random.nextDouble() * 2.0 - 1.0) * 0.55
                (tone * 0.6 + noise * 0.4) * env * 0.75
            }
            SfxType.KICK -> synthBurst(0.16f) { t, p ->
                val env = (1f - p) * (1f - p)
                val tone = sin(2.0 * PI * (180.0 - 120.0 * p) * t)
                val crack = (Random.nextDouble() * 2.0 - 1.0) * (1f - p).coerceAtLeast(0f) * 0.65
                (tone * 0.7 + crack * 0.5) * env * 0.85
            }
            SfxType.BLOCK -> synthBurst(0.09f) { t, p ->
                val env = 1f - p
                (sin(2.0 * PI * 680.0 * t) * 0.5 + sin(2.0 * PI * 1020.0 * t) * 0.5) * env * 0.5
            }
            SfxType.SPECIAL -> synthBurst(0.36f) { t, p ->
                val env = if (p < 0.1f) p / 0.1f else (1f - p)
                val freq = 220.0 + 760.0 * p + sin(2.0 * PI * 28.0 * t) * 45.0
                val sq = if (sin(2.0 * PI * freq * t) >= 0) 0.5 else -0.5
                (sq * 0.55 + sin(2.0 * PI * freq * 0.5 * t) * 0.45) * env * 0.68
            }
            SfxType.JUMP -> synthBurst(0.14f) { t, p ->
                val env = 1f - p
                val freq = 260.0 + 420.0 * p
                sin(2.0 * PI * freq * t) * env * 0.45
            }
            SfxType.TAUNT -> synthBurst(0.32f) { t, p ->
                val env = if (p < 0.08f) p / 0.08f else (1f - p * 0.8f)
                val freq = when {
                    p < 0.33f -> 392.0
                    p < 0.66f -> 523.25
                    else -> 659.25
                }
                (if (sin(2.0 * PI * freq * t) > 0) 0.4 else -0.4) * env * 0.55
            }
            SfxType.ROUND_BELL -> synthBurst(0.45f) { t, p ->
                val env = (1f - p) * (1f - p)
                (sin(2.0 * PI * 880.0 * t) * 0.5 +
                    sin(2.0 * PI * 1760.0 * t) * 0.3 +
                    sin(2.0 * PI * 2440.0 * t) * 0.2) * env * 0.65
            }
            SfxType.KO -> synthBurst(0.65f) { t, p ->
                val env = (1f - p)
                val boom = sin(2.0 * PI * (120.0 - 85.0 * p) * t) * 0.85
                val rumble = (Random.nextDouble() * 2.0 - 1.0) * (1f - p) * 0.45
                (boom + rumble) * env * 0.85
            }
            SfxType.VICTORY -> synthBurst(0.55f) { t, p ->
                val freq = when {
                    p < 0.22f -> 523.25
                    p < 0.44f -> 659.25
                    p < 0.66f -> 783.99
                    else -> 1046.50
                }
                val env = if (p < 0.85f) 0.85f else (1f - p) / 0.15f
                (sin(2.0 * PI * freq * t) * 0.6 + sin(2.0 * PI * freq * 1.5 * t) * 0.25) * env * 0.6
            }
            SfxType.BUTTON -> synthBurst(0.05f) { t, p ->
                sin(2.0 * PI * (540.0 + 180.0 * p) * t) * (1f - p) * 0.35
            }
        }
    }

    private inline fun synthBurst(
        durationSeconds: Float,
        crossinline sampleFn: (t: Double, progress: Float) -> Double
    ): ShortArray {
        val count = (sampleRate * durationSeconds).toInt().coerceAtLeast(1)
        return ShortArray(count) { i ->
            val progress = i.toFloat() / count.toFloat()
            val t = i.toDouble() / sampleRate.toDouble()
            val v = sampleFn(t, progress).coerceIn(-1.0, 1.0)
            (v * Short.MAX_VALUE).toInt().toShort()
        }
    }
}
