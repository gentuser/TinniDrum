package com.example.tinnidrum.audio

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/**
 * High-performance 2nd-order IIR Biquad Filter (Audio EQ Cookbook).
 * Supports Band-Pass and Peaking modes for tuning noise to a specific mean pitch.
 */
class BiquadFilter(private val sampleRate: Int = 48000) {

    // Normalized coefficients (divided by a0)
    private var b0 = 1.0f
    private var b1 = 0.0f
    private var b2 = 0.0f
    private var a1 = 0.0f
    private var a2 = 0.0f

    // State memory for stereo channels
    private var x1L = 0.0f
    private var x2L = 0.0f
    private var y1L = 0.0f
    private var y2L = 0.0f

    private var x1R = 0.0f
    private var x2R = 0.0f
    private var y1R = 0.0f
    private var y2R = 0.0f

    private var currentMode: NoiseFilterMode = NoiseFilterMode.TUNED_BANDPASS
    private var currentFreq: Float = 4000f
    private var currentQ: Float = 2.0f

    init {
        configure(NoiseFilterMode.TUNED_BANDPASS, 4000f, 2.0f)
    }

    fun configure(mode: NoiseFilterMode, centerFreq: Float, q: Float) {
        currentMode = mode
        currentFreq = centerFreq
        currentQ = q

        if (mode == NoiseFilterMode.FULL_SPECTRUM) {
            b0 = 1.0f
            b1 = 0.0f
            b2 = 0.0f
            a1 = 0.0f
            a2 = 0.0f
            return
        }

        // Clamp center frequency to safe Nyquist limits
        val safeFreq = centerFreq.coerceIn(20f, (sampleRate * 0.46f))
        val safeQ = q.coerceIn(0.2f, 20f)

        val omega = (2.0 * PI * safeFreq / sampleRate).toFloat()
        val cosOmega = cos(omega)
        val sinOmega = sin(omega)
        val alpha = sinOmega / (2.0f * safeQ)

        when (mode) {
            NoiseFilterMode.TUNED_BANDPASS -> {
                // Bandpass with peak gain = Q (resonant) or constant skirt gain.
                // Using constant peak gain (0 dB at center frequency):
                val rawB0 = alpha
                val rawB1 = 0.0f
                val rawB2 = -alpha
                val rawA0 = 1.0f + alpha
                val rawA1 = -2.0f * cosOmega
                val rawA2 = 1.0f - alpha

                val invA0 = 1.0f / rawA0
                b0 = rawB0 * invA0
                b1 = rawB1 * invA0
                b2 = rawB2 * invA0
                a1 = rawA1 * invA0
                a2 = rawA2 * invA0
            }
            NoiseFilterMode.TUNED_PEAK -> {
                // Peaking EQ: boost around mean pitch by +12 dB
                val gainDb = 12.0f
                val aGain = 10.0.pow((gainDb / 40.0)).toFloat()

                val rawB0 = 1.0f + alpha * aGain
                val rawB1 = -2.0f * cosOmega
                val rawB2 = 1.0f - alpha * aGain
                val rawA0 = 1.0f + alpha / aGain
                val rawA1 = -2.0f * cosOmega
                val rawA2 = 1.0f - alpha / aGain

                val invA0 = 1.0f / rawA0
                b0 = rawB0 * invA0
                b1 = rawB1 * invA0
                b2 = rawB2 * invA0
                a1 = rawA1 * invA0
                a2 = rawA2 * invA0
            }
            NoiseFilterMode.FULL_SPECTRUM -> {
                b0 = 1.0f
                b1 = 0.0f
                b2 = 0.0f
                a1 = 0.0f
                a2 = 0.0f
            }
        }
    }

    /**
     * Process a mono sample for the left channel
     */
    fun processLeft(input: Float): Float {
        if (currentMode == NoiseFilterMode.FULL_SPECTRUM) return input

        var out = b0 * input + b1 * x1L + b2 * x2L - a1 * y1L - a2 * y2L
        if (out.isNaN() || out.isInfinite()) {
            out = 0.0f
            reset()
        }
        x2L = x1L
        x1L = input
        y2L = y1L
        y1L = out
        return out
    }

    /**
     * Process a mono sample for the right channel
     */
    fun processRight(input: Float): Float {
        if (currentMode == NoiseFilterMode.FULL_SPECTRUM) return input

        var out = b0 * input + b1 * x1R + b2 * x2R - a1 * y1R - a2 * y2R
        if (out.isNaN() || out.isInfinite()) {
            out = 0.0f
            reset()
        }
        x2R = x1R
        x1R = input
        y2R = y1R
        y1R = out
        return out
    }

    fun reset() {
        x1L = 0f; x2L = 0f; y1L = 0f; y2L = 0f
        x1R = 0f; x2R = 0f; y1R = 0f; y2R = 0f
    }
}
