package com.example.tinnidrum.audio

enum class NoiseType(val displayName: String, val description: String) {
    WHITE_GAUSSIAN("White Gaussian", "Equal energy per Hz, normally distributed"),
    PINK("Pink (1/f)", "Balanced per octave, soothing waterfall-like"),
    BROWN("Brown (1/f²)", "Deep, warm rumbling sound")
}

enum class NoiseFilterMode(val displayName: String) {
    TUNED_BANDPASS("Tuned Band (Center Pitch)"),
    TUNED_PEAK("Tuned Peak (Pitch Accent)"),
    FULL_SPECTRUM("Full Spectrum")
}

enum class DrumStyle(val displayName: String, val description: String) {
    ACOUSTIC_KICK("Acoustic Drum", "Warm punch with natural pitch decay"),
    GENTLE_PULSE("Gentle Tone Burst", "Smooth sinusoidal pulse, non-intrusive"),
    HEARTBEAT("Heartbeat", "Calming double-pulse rhythm")
}

data class ToneState(
    val enabled: Boolean = true,
    val frequency: Float = 4000f, // 50 Hz .. 14000 Hz (default common tinnitus frequency)
    val volume: Float = 0.5f,     // 0.0 .. 1.0
    val pulseEnabled: Boolean = false,
    val pulseFrequencyHz: Float = 2.0f // 0.1 Hz .. 10.0 Hz
)

data class NoiseState(
    val enabled: Boolean = true,
    val type: NoiseType = NoiseType.WHITE_GAUSSIAN,
    val filterMode: NoiseFilterMode = NoiseFilterMode.TUNED_BANDPASS,
    val meanFrequency: Float = 4000f,   // Spectral mean / center pitch (50 Hz .. 14000 Hz)
    val statisticalMean: Float = 0.0f,  // Statistical mean (mu) of the distribution: -1.0 .. +1.0
    val statisticalStdDev: Float = 1.0f,// Standard deviation (sigma) of the distribution: 0.1 .. 2.0
    val bandwidthQ: Float = 2.0f,       // 0.3 (broad) .. 8.0 (narrow sharp pitch)
    val volume: Float = 0.5f,
    val stereoWidth: Float = 0.7f       // 0 = mono, 1 = wide stereo
)

data class DrumState(
    val enabled: Boolean = true,
    val pulseFrequencyHz: Float = 1.0f, // Pulse repetition rate (frequency of pulse): 0.1 Hz .. 10.0 Hz
    val pitchHz: Float = 120f,          // Base pitch of the pulse: 40 Hz .. 12000 Hz
    val style: DrumStyle = DrumStyle.ACOUSTIC_KICK,
    val decayMs: Float = 180f,          // Pulse slicer duration / gate length: 20 .. 500 ms
    val volume: Float = 0.5f
)

data class Preset(
    val name: String,
    val description: String = "",
    val tone: ToneState,
    val noise: NoiseState,
    val drum: DrumState,
    val isCustom: Boolean = false
)
