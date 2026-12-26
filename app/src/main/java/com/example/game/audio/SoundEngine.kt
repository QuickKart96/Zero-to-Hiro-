package com.example.game.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

/**
 * Lightweight procedural sound effects synthesizer using AudioTrack.
 * Requires zero external media files and respects mute state.
 */
class SoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile
    var enabled: Boolean = true

    fun playCoin() = playTones(listOf(880f to 65, 1320f to 110), 0.14f)
    fun playHarvest() = playTones(listOf(440f to 55, 587f to 80, 740f to 90), 0.12f)
    fun playSplash() = playNoiseBurst(120, 0.10f)
    fun playClick() = playTones(listOf(620f to 35), 0.08f)
    fun playError() = playTones(listOf(240f to 90, 190f to 120), 0.12f)
    fun playRallyDrum() = playTones(listOf(130f to 85, 165f to 60), 0.22f)
    fun playLevelUp() = playTones(
        listOf(523f to 100, 659f to 100, 784f to 110, 1046f to 240),
        0.18f
    )
    fun playVictory() = playTones(
        listOf(523f to 110, 659f to 110, 784f to 110, 1046f to 180, 987f to 100, 1318f to 320),
        0.20f
    )

    private fun playTones(notes: List<Pair<Float, Int>>, volume: Float) {
        if (!enabled) return
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val totalSamples = notes.sumOf { (sampleRate * it.second) / 1000 }
                val buffer = ShortArray(totalSamples)
                var offset = 0
                for ((freq, durationMs) in notes) {
                    val count = (sampleRate * durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        val env = when {
                            i < count * 0.1 -> i / (count * 0.1)
                            i > count * 0.7 -> (count - i) / (count * 0.3)
                            else -> 1.0
                        }
                        val wave = sin(2.0 * PI * freq * t) * 0.75 + sin(4.0 * PI * freq * t) * 0.25
                        buffer[offset + i] = (wave * env * volume * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    }
                    offset += count
                }
                emitBuffer(buffer, sampleRate)
            }
        }
    }

    private fun playNoiseBurst(durationMs: Int, volume: Float) {
        if (!enabled) return
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val count = (sampleRate * durationMs) / 1000
                val buffer = ShortArray(count)
                var last = 0.0
                for (i in 0 until count) {
                    val env = 1.0 - (i.toDouble() / count)
                    val white = Math.random() * 2.0 - 1.0
                    last = last * 0.65 + white * 0.35
                    buffer[i] = (last * env * volume * Short.MAX_VALUE).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                emitBuffer(buffer, sampleRate)
            }
        }
    }

    private fun emitBuffer(buffer: ShortArray, sampleRate: Int) {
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
            .setBufferSizeInBytes(buffer.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        track.write(buffer, 0, buffer.size)
        track.play()
        val sleepMs = (buffer.size * 1000L) / sampleRate + 60L
        Thread.sleep(sleepMs)
        track.release()
    }
}
