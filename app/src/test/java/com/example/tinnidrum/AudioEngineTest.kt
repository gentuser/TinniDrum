package com.example.tinnidrum

import com.example.tinnidrum.audio.BiquadFilter
import com.example.tinnidrum.audio.DrumPulseGenerator
import com.example.tinnidrum.audio.DrumState
import com.example.tinnidrum.audio.DrumStyle
import com.example.tinnidrum.audio.NoiseFilterMode
import com.example.tinnidrum.audio.NoiseGenerator
import com.example.tinnidrum.audio.NoiseState
import com.example.tinnidrum.audio.NoiseType
import com.example.tinnidrum.audio.ToneGenerator
import com.example.tinnidrum.audio.ToneState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class AudioEngineTest {

    @Test
    fun testToneGeneratorOutputsValidSamples() {
        val sampleRate = 48000
        val toneGen = ToneGenerator(sampleRate)
        val state = ToneState(enabled = true, frequency = 4000f, volume = 0.8f)

        var nonZeroCount = 0
        for (i in 0 until 500) {
            val sample = toneGen.renderSample(state)
            assertFalse("Sample should not be NaN", sample.isNaN())
            assertTrue("Sample within [-1, 1]", sample in -1.0f..1.0f)
            if (abs(sample) > 0.001f) {
                nonZeroCount++
            }
        }
        assertTrue("Tone generator should produce audio samples", nonZeroCount > 100)
    }

    @Test
    fun testToneGeneratorSilenceWhenDisabled() {
        val toneGen = ToneGenerator(48000)
        val state = ToneState(enabled = false, frequency = 1000f, volume = 0.5f)

        for (i in 0 until 100) {
            val sample = toneGen.renderSample(state)
            assertEquals("Should be silent when disabled", 0f, sample, 0.001f)
        }
    }

    @Test
    fun testNoiseGeneratorWhiteGaussianDistribution() {
        val noiseGen = NoiseGenerator(48000)
        val state = NoiseState(
            enabled = true,
            type = NoiseType.WHITE_GAUSSIAN,
            filterMode = NoiseFilterMode.FULL_SPECTRUM,
            volume = 1.0f,
            stereoWidth = 0.5f,
            statisticalMean = 0.0f
        )

        val stereo = FloatArray(2)
        var sumL = 0.0
        var sumSquaresL = 0.0
        val sampleCount = 4800

        for (i in 0 until sampleCount) {
            noiseGen.renderStereo(state, stereo)
            val l = stereo[0]
            val r = stereo[1]

            assertFalse("Noise Left should not be NaN", l.isNaN())
            assertFalse("Noise Right should not be NaN", r.isNaN())

            sumL += l
            sumSquaresL += l * l
        }

        val mean = sumL / sampleCount
        val variance = (sumSquaresL / sampleCount) - (mean * mean)

        // For Gaussian noise with zero mean, mean should be close to 0
        assertTrue("Gaussian noise mean should be near 0 (was $mean)", abs(mean) < 0.15)
        assertTrue("Gaussian noise should have non-zero variance (was $variance)", variance > 0.001)
    }

    @Test
    fun testNoiseGeneratorStatisticalMeanShift() {
        val noiseGen = NoiseGenerator(48000)
        val targetMean = 0.3f
        val state = NoiseState(
            enabled = true,
            type = NoiseType.WHITE_GAUSSIAN,
            filterMode = NoiseFilterMode.FULL_SPECTRUM,
            volume = 1.0f,
            stereoWidth = 0.0f, // mono
            statisticalMean = targetMean
        )

        val stereo = FloatArray(2)
        var sumL = 0.0
        val sampleCount = 4800

        for (i in 0 until sampleCount) {
            noiseGen.renderStereo(state, stereo)
            sumL += stereo[0]
        }

        val observedMean = sumL / sampleCount
        // The mean should have shifted towards targetMean
        assertTrue("Observed mean ($observedMean) should be shifted towards target $targetMean", abs(observedMean - targetMean) < 0.15)
    }

    @Test
    fun testNoiseGeneratorWithTunedPitchBiquad() {
        val noiseGen = NoiseGenerator(48000)
        val state = NoiseState(
            enabled = true,
            type = NoiseType.PINK,
            filterMode = NoiseFilterMode.TUNED_BANDPASS,
            meanFrequency = 8000f,
            bandwidthQ = 3.0f,
            volume = 0.8f
        )

        val stereo = FloatArray(2)
        for (i in 0 until 2000) {
            noiseGen.renderStereo(state, stereo)
            assertFalse("Filtered sample should not be NaN", stereo[0].isNaN() || stereo[1].isNaN())
            assertTrue("Sample within [-1, 1]", stereo[0] in -1.0f..1.0f && stereo[1] in -1.0f..1.0f)
        }
    }

    @Test
    fun testBiquadFilterStabilityAcrossFrequencies() {
        val filter = BiquadFilter(48000)
        val testFrequencies = listOf(60f, 250f, 1000f, 4000f, 8000f, 12000f, 16000f)

        for (freq in testFrequencies) {
            filter.configure(NoiseFilterMode.TUNED_BANDPASS, freq, 2.5f)
            for (i in 0 until 1000) {
                val input = ((i % 10) - 5) / 5.0f
                val outL = filter.processLeft(input)
                val outR = filter.processRight(input)
                assertFalse("Output should not be NaN at $freq Hz", outL.isNaN() || outR.isNaN())
                assertFalse("Output should not be Infinite at $freq Hz", outL.isInfinite() || outR.isInfinite())
            }
        }
    }

    @Test
    fun testDrumPulseGeneratorTriggerRateAndPitch() {
        val sampleRate = 48000
        val drumGen = DrumPulseGenerator(sampleRate)

        var triggerCount = 0
        drumGen.onPulseTriggered = {
            triggerCount++
        }

        // 2.0 Hz pulse rate = 2 pulses per second
        val state = DrumState(
            enabled = true,
            pulseFrequencyHz = 2.0f,
            pitchHz = 120f,
            style = DrumStyle.ACOUSTIC_KICK,
            volume = 0.8f
        )

        // Render 2 seconds = 96,000 samples
        val twoSecondsSamples = sampleRate * 2
        for (i in 0 until twoSecondsSamples) {
            val sample = drumGen.renderSample(state)
            assertFalse("Drum sample should not be NaN", sample.isNaN())
            assertTrue("Drum sample within bounds", sample in -1.0f..1.0f)
        }

        // At 2.0 Hz over 2 seconds, triggerCount should be 4
        assertEquals("Pulse frequency 2.0 Hz should trigger 4 times in 2 seconds", 4, triggerCount)
    }

    @Test
    fun testDrumGentlePulseAndHeartbeatStyles() {
        val sampleRate = 48000
        val drumGen = DrumPulseGenerator(sampleRate)

        val gentleState = DrumState(
            enabled = true,
            pulseFrequencyHz = 1.0f,
            pitchHz = 300f,
            style = DrumStyle.GENTLE_PULSE,
            volume = 0.7f
        )

        var hasSound = false
        for (i in 0 until 24000) {
            val sample = drumGen.renderSample(gentleState)
            if (abs(sample) > 0.05f) {
                hasSound = true
            }
        }
        assertTrue("Gentle pulse should generate audible tone bursts", hasSound)

        // Heartbeat
        val heartbeatState = DrumState(
            enabled = true,
            pulseFrequencyHz = 1.0f,
            pitchHz = 70f,
            style = DrumStyle.HEARTBEAT,
            volume = 0.7f
        )
        for (i in 0 until 24000) {
            val sample = drumGen.renderSample(heartbeatState)
            assertFalse("Heartbeat sample should not be NaN", sample.isNaN())
        }
    }
}
