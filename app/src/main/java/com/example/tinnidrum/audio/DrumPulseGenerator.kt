package com.example.tinnidrum.audio

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Pulsing Drum Generator for Neuromodulation and Rhythmic Masking.
 *
 * Parameters:
 * - Pulse Frequency (Hz): Repetition rate (tempo) of the drum pulse (e.g., 0.1 Hz to 10.0 Hz).
 * - Pulse Pitch (Hz): Base sound frequency of the drum strike (e.g., 40 Hz to 12,000 Hz).
 * - Slicer Duration (ms): Length/decay of each pulse hit (20 ms to 500 ms).
 * - Drum Style: Acoustic Kick, Gentle Tone Burst, or Heartbeat.
 */
class DrumPulseGenerator(private val sampleRate: Int = 48000) {

    // Initialize to Long.MAX_VALUE so the first pulse triggers immediately on startup
    private var sampleTimer: Long = Long.MAX_VALUE
    private var phase: Double = 0.0
    private val twoPi = 2.0 * PI

    // Active drum hit state
    private var isHitActive = false
    private var hitSampleIndex = 0
    private var currentVolume = 0.0f

    // Heartbeat second beat state
    private var isSecondaryHitActive = false
    private var secondaryHitSampleIndex = 0

    // Callback invoked when a pulse triggers (used for UI visualization)
    var onPulseTriggered: (() -> Unit)? = null

    fun renderSample(state: DrumState): Float {
        if (!state.enabled && currentVolume <= 0.0001f) {
            return 0.0f
        }

        val targetVolume = if (state.enabled) state.volume else 0.0f
        currentVolume += (targetVolume - currentVolume) * 0.005f

        val safePulseFreq = state.pulseFrequencyHz.coerceIn(0.1f, 20.0f)
        val periodSamples = (sampleRate / safePulseFreq).toLong().coerceAtLeast(100L)

        // Trigger new pulse
        if (sampleTimer >= periodSamples) {
            sampleTimer = 0L
            isHitActive = true
            hitSampleIndex = 0
            if (state.style == DrumStyle.HEARTBEAT) {
                isSecondaryHitActive = false
            }
            onPulseTriggered?.invoke()
        }
        sampleTimer++

        // Heartbeat has a second beat ~280ms after the first
        if (state.style == DrumStyle.HEARTBEAT && !isSecondaryHitActive) {
            val secondBeatDelaySamples = (0.28 * sampleRate).toLong()
            if (sampleTimer == secondBeatDelaySamples) {
                isSecondaryHitActive = true
                secondaryHitSampleIndex = 0
            }
        }

        var sample = 0.0f

        if (isHitActive) {
            val tSec = hitSampleIndex.toDouble() / sampleRate
            val hitTotalSamples = ((state.decayMs / 1000f) * sampleRate).toInt().coerceAtLeast(100)
            val safePitch = state.pitchHz.coerceIn(20f, (sampleRate * 0.45f))

            when (state.style) {
                DrumStyle.ACOUSTIC_KICK -> {
                    // Exponential pitch sweep down to base pitch
                    val pitchDecayTau = 0.035 // 35 ms pitch drop
                    val sweepFactor = if (safePitch > 1000f) 0.15f else 1.2f
                    val instantFreq = (safePitch + (safePitch * sweepFactor) * exp(-tSec / pitchDecayTau).toFloat())
                        .coerceIn(20f, (sampleRate * 0.45f))
                    val phaseIncrement = twoPi * instantFreq / sampleRate
                    phase += phaseIncrement

                    // Exponential amplitude decay
                    val ampTau = (state.decayMs / 1000f) / 3.0
                    val amp = exp(-tSec / ampTau).toFloat()

                    // Transient click during first 2ms (only for low kick pitch)
                    val click = if (hitSampleIndex < (sampleRate * 0.002) && safePitch < 800f) 0.2f else 0.0f
                    sample += (sin(phase).toFloat() * amp + click)
                }

                DrumStyle.GENTLE_PULSE -> {
                    // Smooth tone burst: Hann window envelope around exact pitch
                    val phaseIncrement = twoPi * safePitch / sampleRate
                    phase += phaseIncrement

                    // Hann window envelope over decay duration
                    val progress = (hitSampleIndex.toDouble() / hitTotalSamples).coerceIn(0.0, 1.0)
                    val amp = 0.5 * (1.0 - kotlin.math.cos(twoPi * progress))
                    sample += (sin(phase) * amp).toFloat()
                }

                DrumStyle.HEARTBEAT -> {
                    // Softer low thump
                    val instantFreq = (safePitch * (1.0f + 0.5f * exp(-tSec / 0.04).toFloat()))
                        .coerceIn(20f, (sampleRate * 0.45f))
                    phase += twoPi * instantFreq / sampleRate
                    val amp = exp(-tSec / 0.06).toFloat()
                    sample += (sin(phase) * amp).toFloat()
                }
            }

            if (phase >= twoPi) phase %= twoPi

            hitSampleIndex++
            if (hitSampleIndex >= hitTotalSamples) {
                isHitActive = false
            }
        }

        if (isSecondaryHitActive && state.style == DrumStyle.HEARTBEAT) {
            val tSec = secondaryHitSampleIndex.toDouble() / sampleRate
            val safePitch = state.pitchHz.coerceIn(20f, (sampleRate * 0.45f))
            val instantFreq = (safePitch * 1.15f * (1.0f + 0.3f * exp(-tSec / 0.03).toFloat()))
                .coerceIn(20f, (sampleRate * 0.45f))
            val amp = 0.65f * exp(-tSec / 0.05).toFloat()
            sample += (sin(tSec * twoPi * instantFreq) * amp).toFloat()

            secondaryHitSampleIndex++
            if (secondaryHitSampleIndex >= (0.25 * sampleRate).toInt()) {
                isSecondaryHitActive = false
            }
        }

        return (sample * currentVolume).coerceIn(-1.0f, 1.0f)
    }

    fun reset() {
        sampleTimer = Long.MAX_VALUE
        phase = 0.0
        isHitActive = false
        hitSampleIndex = 0
        isSecondaryHitActive = false
        secondaryHitSampleIndex = 0
        currentVolume = 0.0f
    }
}
