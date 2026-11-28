package com.example.tinnidrum.audio

import kotlin.math.PI
import kotlin.math.sin

/**
 * Pure Tone Generator for Tinnitus Matching & Masking.
 * Maintains phase continuity across frequency changes to prevent clicks.
 * Supports optional pulse modulation (slicer).
 */
class ToneGenerator(private val sampleRate: Int = 48000) {

    private var phase: Double = 0.0
    private var pulsePhase: Double = 0.0
    private var currentVolume: Float = 0.0f
    private val twoPi = 2.0 * PI

    fun renderSample(state: ToneState): Float {
        if (!state.enabled && currentVolume <= 0.0001f) {
            return 0.0f
        }

        val targetVolume = if (state.enabled) state.volume else 0.0f
        // Smooth exponential volume smoothing (approx 20ms time constant)
        currentVolume += (targetVolume - currentVolume) * 0.005f

        val safeFreq = state.frequency.coerceIn(20f, (sampleRate * 0.45f))
        val phaseIncrement = twoPi * safeFreq / sampleRate

        var sample = (sin(phase) * currentVolume).toFloat()

        phase += phaseIncrement
        if (phase >= twoPi) {
            phase -= twoPi
        }

        // Optional tone pulse slicer
        if (state.pulseEnabled) {
            val pulseFreq = state.pulseFrequencyHz.coerceIn(0.1f, 20f)
            val pulseInc = twoPi * pulseFreq / sampleRate
            pulsePhase += pulseInc
            if (pulsePhase >= twoPi) {
                pulsePhase -= twoPi
            }
            // Smooth half-sinusoid gate window
            val gate = (0.5 * (1.0 + sin(pulsePhase))).toFloat()
            sample *= gate
        }

        return sample
    }

    fun reset() {
        phase = 0.0
        pulsePhase = 0.0
        currentVolume = 0.0f
    }
}
