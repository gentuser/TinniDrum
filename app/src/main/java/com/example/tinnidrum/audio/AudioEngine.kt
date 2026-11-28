package com.example.tinnidrum.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.math.tanh

/**
 * Real-time Audio Engine for TinniDrum.
 * Synthesizes pure tones, filtered statistical noise, and pulsing drums on a dedicated DSP thread.
 */
class AudioEngine(private val sampleRate: Int = 48000) {

    private val tag = "TinniDrumAudioEngine"

    private val toneGen = ToneGenerator(sampleRate)
    private val noiseGen = NoiseGenerator(sampleRate)
    private val drumGen = DrumPulseGenerator(sampleRate)

    @Volatile
    private var isPlaying = false

    @Volatile
    private var isEngineRunning = false

    @Volatile
    var toneState = ToneState()

    @Volatile
    var noiseState = NoiseState()

    @Volatile
    var drumState = DrumState()

    @Volatile
    var masterVolume = 0.8f

    @Volatile
    var stereoBalance = 0.0f // -1.0f (Full Left) .. +1.0f (Full Right)

    // Callbacks for UI updates
    var onVisualizerUpdate: ((amplitude: Float) -> Unit)? = null
    var onDrumPulseTriggered: (() -> Unit)? = null

    private var audioTrack: AudioTrack? = null
    private var audioThread: Thread? = null

    private val bufferFrames = 1024
    private val stereoChannels = 2
    private val bufferSizeFloats = bufferFrames * stereoChannels

    init {
        drumGen.onPulseTriggered = {
            onDrumPulseTriggered?.invoke()
        }
    }

    @Synchronized
    fun start() {
        if (isEngineRunning) {
            isPlaying = true
            return
        }

        try {
            val minBufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_STEREO,
                AudioFormat.ENCODING_PCM_FLOAT
            )

            val trackBufferSize = maxOf(minBufferSize, bufferSizeFloats * 4 * Float.SIZE_BYTES)

            audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_FLOAT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                        .build()
                )
                .setBufferSizeInBytes(trackBufferSize)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            audioTrack?.play()
            isEngineRunning = true
            isPlaying = true

            audioThread = Thread({ audioLoop() }, "TinniDrumAudioDSP").apply {
                priority = Thread.MAX_PRIORITY
                start()
            }
        } catch (e: Exception) {
            Log.e(tag, "Failed to start AudioEngine", e)
        }
    }

    @Synchronized
    fun pause() {
        isPlaying = false
    }

    @Synchronized
    fun resume() {
        if (!isEngineRunning) {
            start()
        } else {
            isPlaying = true
        }
    }

    @Synchronized
    fun stopAndRelease() {
        isEngineRunning = false
        isPlaying = false

        audioThread?.let {
            it.interrupt()
            try {
                it.join(500)
            } catch (_: InterruptedException) {
            }
        }
        audioThread = null

        try {
            audioTrack?.stop()
            audioTrack?.release()
        } catch (e: Exception) {
            Log.e(tag, "Error releasing AudioTrack", e)
        }
        audioTrack = null

        toneGen.reset()
        noiseGen.reset()
        drumGen.reset()
    }

    private fun audioLoop() {
        val floatBuffer = FloatArray(bufferSizeFloats)
        val noiseStereo = FloatArray(2)

        var lastUiUpdateTime = System.currentTimeMillis()

        while (isEngineRunning) {
            if (!isPlaying) {
                // When paused, write small silence chunks to keep pipeline clean
                floatBuffer.fill(0f)
                audioTrack?.write(floatBuffer, 0, floatBuffer.size, AudioTrack.WRITE_BLOCKING)
                try {
                    Thread.sleep(20)
                } catch (_: InterruptedException) {
                    break
                }
                continue
            }

            // Snapshot volatile states for this chunk
            val currentTone = toneState
            val currentNoise = noiseState
            val currentDrum = drumState
            val currentMaster = masterVolume
            val currentBalance = stereoBalance.coerceIn(-1.0f, 1.0f)
            val leftGain = if (currentBalance > 0f) (1.0f - currentBalance) else 1.0f
            val rightGain = if (currentBalance < 0f) (1.0f + currentBalance) else 1.0f

            var sumSquares = 0.0f

            var index = 0
            for (i in 0 until bufferFrames) {
                // 1. Render Tone
                val tone = toneGen.renderSample(currentTone)

                // 2. Render Noise
                noiseGen.renderStereo(currentNoise, noiseStereo)
                val noiseL = noiseStereo[0]
                val noiseR = noiseStereo[1]

                // 3. Render Drum
                val drum = drumGen.renderSample(currentDrum)

                // Mix components with stereo balance panning
                val rawL = (tone + noiseL + drum) * currentMaster * leftGain
                val rawR = (tone + noiseR + drum) * currentMaster * rightGain

                // Soft saturation limiter (tanh) prevents harsh digital clipping
                val sampleL = tanh(rawL.toDouble()).toFloat()
                val sampleR = tanh(rawR.toDouble()).toFloat()

                floatBuffer[index++] = sampleL
                floatBuffer[index++] = sampleR

                sumSquares += sampleL * sampleL + sampleR * sampleR
            }

            // Write to AudioTrack
            val written = audioTrack?.write(floatBuffer, 0, bufferSizeFloats, AudioTrack.WRITE_BLOCKING) ?: 0
            if (written < 0) {
                Log.w(tag, "AudioTrack write error: $written")
            }

            // Update UI visualizer at ~30 FPS
            val now = System.currentTimeMillis()
            if (now - lastUiUpdateTime >= 33) {
                lastUiUpdateTime = now
                val rms = sqrt(sumSquares / bufferSizeFloats)
                onVisualizerUpdate?.invoke(rms.coerceIn(0f, 1f))
            }
        }
    }
}
