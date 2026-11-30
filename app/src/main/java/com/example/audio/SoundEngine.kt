package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null

    @Volatile
    private var enabled: Boolean = true

    @Volatile
    private var appInForeground: Boolean = true

    fun setEnabled(isEnabled: Boolean) {
        enabled = isEnabled
        if (enabled && appInForeground) {
            startBackgroundMusic()
        } else {
            stopBackgroundMusic()
        }
    }

    fun onForegroundChanged(inForeground: Boolean) {
        appInForeground = inForeground
        if (enabled && appInForeground) {
            startBackgroundMusic()
        } else {
            stopBackgroundMusic()
        }
    }

    fun playButtonClick() {
        if (!enabled) return
        playToneAsync(startFreq = 520.0, endFreq = 700.0, durationMs = 55, volume = 0.22)
    }

    fun playJump() {
        if (!enabled) return
        playToneAsync(startFreq = 310.0, endFreq = 610.0, durationMs = 115, volume = 0.24)
    }

    fun playElasticJump() {
        if (!enabled) return
        playToneAsync(startFreq = 360.0, endFreq = 920.0, durationMs = 165, volume = 0.28)
    }

    fun playMagicBoost() {
        if (!enabled) return
        scope.launch {
            val notes = listOf(523.25, 659.25, 783.99, 1046.50, 1318.51)
            for (note in notes) {
                playPcm(generateSineSweep(note, note * 1.04, 75, 0.24))
                delay(40)
            }
        }
    }

    fun playStarCollect() {
        if (!enabled) return
        scope.launch {
            playPcm(generateSineSweep(880.0, 987.77, 80, 0.24))
            delay(35)
            playPcm(generateSineSweep(1318.51, 1396.91, 110, 0.24))
        }
    }

    fun playCoinCollect() {
        if (!enabled) return
        scope.launch {
            playPcm(generateSineSweep(987.77, 987.77, 55, 0.22))
            delay(45)
            playPcm(generateSineSweep(1318.51, 1318.51, 100, 0.24))
        }
    }

    fun playSpecialCollect() {
        if (!enabled) return
        scope.launch {
            val chord = listOf(659.25, 783.99, 987.77, 1318.51)
            for (freq in chord) {
                playPcm(generateSineSweep(freq, freq * 1.02, 90, 0.22))
                delay(45)
            }
        }
    }

    fun playGameOver() {
        if (!enabled) return
        scope.launch {
            val melody = listOf(523.25, 440.0, 392.0, 329.63)
            for (freq in melody) {
                playPcm(generateSineSweep(freq, freq * 0.96, 150, 0.25))
                delay(125)
            }
        }
    }

    fun startBackgroundMusic() {
        if (!enabled || !appInForeground || musicJob?.isActive == true) return
        musicJob = scope.launch {
            // Cheerful soft music-box melody in C major / F major pentatonic
            val melodyHz = doubleArrayOf(
                523.25, 659.25, 783.99, 659.25,
                880.00, 783.99, 659.25, 523.25,
                587.33, 698.46, 880.00, 783.99,
                659.25, 587.33, 523.25, 0.0
            )
            var idx = 0
            while (isActive && enabled && appInForeground) {
                val freq = melodyHz[idx % melodyHz.size]
                if (freq > 0.0) {
                    playPcm(generateMusicBoxNote(freq, 260, 0.075))
                }
                idx++
                delay(320)
            }
        }
    }

    fun stopBackgroundMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    fun release() {
        stopBackgroundMusic()
    }

    private fun playToneAsync(
        startFreq: Double,
        endFreq: Double,
        durationMs: Int,
        volume: Double
    ) {
        scope.launch {
            playPcm(generateSineSweep(startFreq, endFreq, durationMs, volume))
        }
    }

    private fun generateSineSweep(
        startFreq: Double,
        endFreq: Double,
        durationMs: Int,
        volume: Double
    ): ShortArray {
        val count = (SAMPLE_RATE * durationMs / 1000).coerceAtLeast(1)
        val buffer = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = startFreq + (endFreq - startFreq) * t
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val attack = (i / (SAMPLE_RATE * 0.008)).coerceIn(0.0, 1.0)
            val release = ((count - i) / (SAMPLE_RATE * 0.025)).coerceIn(0.0, 1.0)
            val env = attack * release
            val sample = sin(phase) * volume * env
            buffer[i] = (sample * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buffer
    }

    private fun generateMusicBoxNote(
        freq: Double,
        durationMs: Int,
        volume: Double
    ): ShortArray {
        val count = (SAMPLE_RATE * durationMs / 1000).coerceAtLeast(1)
        val buffer = ShortArray(count)
        for (i in 0 until count) {
            val sec = i.toDouble() / SAMPLE_RATE
            val attack = (sec / 0.012).coerceIn(0.0, 1.0)
            val decay = exp(-sec * 9.0)
            val wave = sin(2.0 * PI * freq * sec) * 0.78 +
                sin(2.0 * PI * freq * 2.0 * sec) * 0.22
            val sample = wave * volume * attack * decay
            buffer[i] = (sample * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buffer
    }

    private fun playPcm(samples: ShortArray) {
        runCatching {
            val byteSize = samples.size * 2
            val minBuffer = AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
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
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(maxOf(byteSize, minBuffer))
                .build()

            track.write(samples, 0, samples.size)
            track.play()
            val durationMs = (samples.size * 1000L / SAMPLE_RATE) + 40L
            Thread.sleep(durationMs)
            track.stop()
            track.release()
        }
    }

    companion object {
        private const val SAMPLE_RATE = 22050
    }
}
