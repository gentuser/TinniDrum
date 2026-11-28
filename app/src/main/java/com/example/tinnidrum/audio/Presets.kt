package com.example.tinnidrum.audio

object AudioPresets {
    val defaultPresets = listOf(
        Preset(
            name = "High Ringing (8 kHz)",
            description = "High-pitched masking with tuned pink noise and grounding pulse",
            tone = ToneState(enabled = true, frequency = 8000f, volume = 0.4f),
            noise = NoiseState(
                enabled = true,
                type = NoiseType.PINK,
                filterMode = NoiseFilterMode.TUNED_BANDPASS,
                meanFrequency = 8000f,
                bandwidthQ = 3.0f,
                volume = 0.5f,
                stereoWidth = 0.8f
            ),
            drum = DrumState(
                enabled = true,
                pulseFrequencyHz = 1.0f,
                pitchHz = 100f,
                style = DrumStyle.ACOUSTIC_KICK,
                decayMs = 200f,
                volume = 0.35f
            )
        ),
        Preset(
            name = "Mid Whistle (4 kHz)",
            description = "Standard tinnitus frequency matching with Gaussian noise",
            tone = ToneState(enabled = true, frequency = 4000f, volume = 0.45f),
            noise = NoiseState(
                enabled = true,
                type = NoiseType.WHITE_GAUSSIAN,
                filterMode = NoiseFilterMode.TUNED_BANDPASS,
                meanFrequency = 4000f,
                bandwidthQ = 2.0f,
                volume = 0.5f,
                stereoWidth = 0.7f
            ),
            drum = DrumState(
                enabled = true,
                pulseFrequencyHz = 1.2f,
                pitchHz = 120f,
                style = DrumStyle.ACOUSTIC_KICK,
                decayMs = 180f,
                volume = 0.4f
            )
        ),
        Preset(
            name = "Deep Sleep Soother",
            description = "Deep brown noise with calming 0.8 Hz heartbeat pulse",
            tone = ToneState(enabled = false, frequency = 1000f, volume = 0.0f),
            noise = NoiseState(
                enabled = true,
                type = NoiseType.BROWN,
                filterMode = NoiseFilterMode.FULL_SPECTRUM,
                meanFrequency = 500f,
                bandwidthQ = 1.0f,
                volume = 0.65f,
                stereoWidth = 0.9f
            ),
            drum = DrumState(
                enabled = true,
                pulseFrequencyHz = 0.8f,
                pitchHz = 75f,
                style = DrumStyle.HEARTBEAT,
                decayMs = 220f,
                volume = 0.45f
            )
        ),
        Preset(
            name = "Neuromodulation Pulse",
            description = "Gentle acoustic tone bursts to disrupt synchronous tinnitus firing",
            tone = ToneState(enabled = false, frequency = 6000f, volume = 0.2f),
            noise = NoiseState(
                enabled = true,
                type = NoiseType.PINK,
                filterMode = NoiseFilterMode.TUNED_PEAK,
                meanFrequency = 6000f,
                bandwidthQ = 2.5f,
                volume = 0.4f,
                stereoWidth = 0.8f
            ),
            drum = DrumState(
                enabled = true,
                pulseFrequencyHz = 2.5f,
                pitchHz = 350f,
                style = DrumStyle.GENTLE_PULSE,
                decayMs = 150f,
                volume = 0.6f
            )
        )
    )
}
