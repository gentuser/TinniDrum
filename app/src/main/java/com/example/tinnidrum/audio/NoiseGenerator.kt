package com.example.tinnidrum.audio

import java.util.Random
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.sqrt

/**
 * Noise Generator with multiple statistical distributions:
 * - White Gaussian Noise (Normal distribution N(mu, sigma^2) via Box-Muller transform)
 * - Pink Noise (1/f spectral density)
 * - Brown Noise (1/f² Brownian random walk)
 *
 * Parameters include:
 * - Statistical Mean (mu): Center/bias of the probability density function.
 * - Statistical StdDev (sigma): Spread/variance of the distribution.
 * - Spectral Mean Frequency: Resonant center pitch of the noise spectrum.
 */
class NoiseGenerator(private val sampleRate: Int = 48000) {

    private val randomL = Random()
    private val randomR = Random()

    private val filter = BiquadFilter(sampleRate)

    // Pink noise filter state (Kellet's filter) for Left & Right
    private var b0L = 0.0f; private var b1L = 0.0f; private var b2L = 0.0f
    private var b3L = 0.0f; private var b4L = 0.0f; private var b5L = 0.0f; private var b6L = 0.0f

    private var b0R = 0.0f; private var b1R = 0.0f; private var b2R = 0.0f
    private var b3R = 0.0f; private var b4R = 0.0f; private var b5R = 0.0f; private var b6R = 0.0f

    // Brown noise state
    private var brownL = 0.0f
    private var brownR = 0.0f

    // Volume smoothing
    private var currentVolume = 0.0f

    // Cache to check if filter needs updating
    private var lastMode: NoiseFilterMode? = null
    private var lastMeanFreq: Float = -1f
    private var lastQ: Float = -1f

    /**
     * Generate Gaussian (normally distributed) random variable:
     * X ~ N(mu, sigma^2)
     * using Box-Muller transform with user-controlled mean and standard deviation.
     */
    private fun nextGaussian(rnd: Random, mean: Float, stdDev: Float): Float {
        var u1 = rnd.nextDouble()
        while (u1 <= 1e-15) {
            u1 = rnd.nextDouble()
        }
        val u2 = rnd.nextDouble()
        val z = sqrt(-2.0 * ln(u1)) * cos(2.0 * PI * u2)
        // Scaled standard normal plus user-controlled statistical mean (mu)
        val sample = (mean + (z * 0.33 * stdDev)).toFloat()
        return sample
    }

    private fun nextPink(white: Float, isLeft: Boolean): Float {
        if (isLeft) {
            b0L = 0.99886f * b0L + white * 0.0555179f
            b1L = 0.99332f * b1L + white * 0.0750759f
            b2L = 0.96900f * b2L + white * 0.1538520f
            b3L = 0.86650f * b3L + white * 0.3104856f
            b4L = 0.55000f * b4L + white * 0.5329522f
            b5L = -0.7616f * b5L - white * 0.0168980f
            val pink = b0L + b1L + b2L + b3L + b4L + b5L + b6L + white * 0.5362f
            b6L = white * 0.115926f
            return pink * 0.11f
        } else {
            b0R = 0.99886f * b0R + white * 0.0555179f
            b1R = 0.99332f * b1R + white * 0.0750759f
            b2R = 0.96900f * b2R + white * 0.1538520f
            b3R = 0.86650f * b3R + white * 0.3104856f
            b4R = 0.55000f * b4R + white * 0.5329522f
            b5R = -0.7616f * b5R - white * 0.0168980f
            val pink = b0R + b1R + b2R + b3R + b4R + b5R + b6R + white * 0.5362f
            b6R = white * 0.115926f
            return pink * 0.11f
        }
    }

    private fun nextBrown(white: Float, isLeft: Boolean): Float {
        if (isLeft) {
            brownL = (brownL + (0.02f * white)) / 1.02f
            return brownL * 3.5f
        } else {
            brownR = (brownR + (0.02f * white)) / 1.02f
            return brownR * 3.5f
        }
    }

    /**
     * Renders a stereo pair of noise samples [left, right] into the provided array.
     */
    fun renderStereo(state: NoiseState, out: FloatArray) {
        if (!state.enabled && currentVolume <= 0.0001f) {
            out[0] = 0.0f
            out[1] = 0.0f
            return
        }

        val targetVolume = if (state.enabled) state.volume else 0.0f
        currentVolume += (targetVolume - currentVolume) * 0.005f

        // Check and update filter if parameters changed
        if (state.filterMode != lastMode || state.meanFrequency != lastMeanFreq || state.bandwidthQ != lastQ) {
            filter.configure(state.filterMode, state.meanFrequency, state.bandwidthQ)
            lastMode = state.filterMode
            lastMeanFreq = state.meanFrequency
            lastQ = state.bandwidthQ
        }

        // Generate base statistical noise with user-customized statistical mean & stdDev
        val whiteL = nextGaussian(randomL, state.statisticalMean, state.statisticalStdDev)
        val whiteR = nextGaussian(randomR, state.statisticalMean, state.statisticalStdDev)

        val rawL: Float
        val rawR: Float
        when (state.type) {
            NoiseType.WHITE_GAUSSIAN -> {
                rawL = whiteL
                rawR = whiteR
            }
            NoiseType.PINK -> {
                rawL = nextPink(whiteL, isLeft = true) + state.statisticalMean
                rawR = nextPink(whiteR, isLeft = false) + state.statisticalMean
            }
            NoiseType.BROWN -> {
                rawL = nextBrown(whiteL, isLeft = true) + state.statisticalMean
                rawR = nextBrown(whiteR, isLeft = false) + state.statisticalMean
            }
        }

        // Apply frequency filtering (shaping the pitch / mean frequency of the noise spectrum)
        val filteredL = filter.processLeft(rawL)
        val filteredR = filter.processRight(rawR)

        // Apply stereo width mixing: mid + width * side
        val width = state.stereoWidth.coerceIn(0f, 1f)
        val mid = (filteredL + filteredR) * 0.5f
        val side = (filteredL - filteredR) * 0.5f

        val outL = (mid + side * width) * currentVolume
        val outR = (mid - side * width) * currentVolume

        out[0] = outL.coerceIn(-1.0f, 1.0f)
        out[1] = outR.coerceIn(-1.0f, 1.0f)
    }

    fun reset() {
        filter.reset()
        b0L = 0f; b1L = 0f; b2L = 0f; b3L = 0f; b4L = 0f; b5L = 0f; b6L = 0f
        b0R = 0f; b1R = 0f; b2R = 0f; b3R = 0f; b4R = 0f; b5R = 0f; b6R = 0f
        brownL = 0f; brownR = 0f
        currentVolume = 0.0f
    }
}
