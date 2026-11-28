package com.example.tinnidrum.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.tinnidrum.audio.AudioEngine
import com.example.tinnidrum.audio.AudioPresets
import com.example.tinnidrum.audio.DrumState
import com.example.tinnidrum.audio.DrumStyle
import com.example.tinnidrum.audio.NoiseFilterMode
import com.example.tinnidrum.audio.NoiseState
import com.example.tinnidrum.audio.NoiseType
import com.example.tinnidrum.audio.Preset
import com.example.tinnidrum.audio.ToneState
import com.example.tinnidrum.data.PreferencesManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TinniDrumViewModel(
    private val audioEngine: AudioEngine = AudioEngine(),
    private var preferencesManager: PreferencesManager? = null
) : ViewModel() {

    private val _isDisclaimerAccepted = MutableStateFlow(preferencesManager?.isDisclaimerAccepted ?: false)
    val isDisclaimerAccepted: StateFlow<Boolean> = _isDisclaimerAccepted.asStateFlow()

    private val _showDisclaimerDialog = MutableStateFlow(false)
    val showDisclaimerDialog: StateFlow<Boolean> = _showDisclaimerDialog.asStateFlow()

    private val _showInfoDialog = MutableStateFlow(false)
    val showInfoDialog: StateFlow<Boolean> = _showInfoDialog.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _toneState = MutableStateFlow(ToneState())
    val toneState: StateFlow<ToneState> = _toneState.asStateFlow()

    private val _noiseState = MutableStateFlow(NoiseState())
    val noiseState: StateFlow<NoiseState> = _noiseState.asStateFlow()

    private val _drumState = MutableStateFlow(DrumState())
    val drumState: StateFlow<DrumState> = _drumState.asStateFlow()

    // Defaults to safe low startup level (25%)
    private val _masterVolume = MutableStateFlow(0.25f)
    val masterVolume: StateFlow<Float> = _masterVolume.asStateFlow()

    // Stereo Balance: -1.0f (Full Left) .. 0.0f (Center) .. +1.0f (Full Right)
    private val _stereoBalance = MutableStateFlow(0.0f)
    val stereoBalance: StateFlow<Float> = _stereoBalance.asStateFlow()

    private val _liveRmsAmplitude = MutableStateFlow(0.0f)
    val liveRmsAmplitude: StateFlow<Float> = _liveRmsAmplitude.asStateFlow()

    private val _pulseTrigger = MutableStateFlow(0L)
    val pulseTrigger: StateFlow<Long> = _pulseTrigger.asStateFlow()

    private val _presets = MutableStateFlow<List<Preset>>(AudioPresets.defaultPresets)
    val presets: StateFlow<List<Preset>> = _presets.asStateFlow()

    private val _selectedPresetName = MutableStateFlow<String?>("Mid Whistle (4 kHz)")
    val selectedPresetName: StateFlow<String?> = _selectedPresetName.asStateFlow()

    init {
        audioEngine.toneState = _toneState.value
        audioEngine.noiseState = _noiseState.value
        audioEngine.drumState = _drumState.value
        audioEngine.masterVolume = _masterVolume.value
        audioEngine.stereoBalance = _stereoBalance.value

        audioEngine.onVisualizerUpdate = { rms ->
            _liveRmsAmplitude.value = rms
        }

        audioEngine.onDrumPulseTriggered = {
            _pulseTrigger.value = System.currentTimeMillis()
        }

        if (preferencesManager != null && !preferencesManager!!.isDisclaimerAccepted) {
            _showDisclaimerDialog.value = true
        }

        loadPresets()
    }

    fun initPreferences(context: Context) {
        if (preferencesManager == null) {
            val pm = PreferencesManager(context)
            preferencesManager = pm
            val accepted = pm.isDisclaimerAccepted
            _isDisclaimerAccepted.value = accepted
            if (!accepted) {
                _showDisclaimerDialog.value = true
            }
            loadPresets()
        }
    }

    private fun loadPresets() {
        val customPresets = preferencesManager?.getCustomPresets() ?: emptyList()
        _presets.value = AudioPresets.defaultPresets + customPresets
    }

    fun saveCurrentAsPreset(title: String) {
        val newPreset = Preset(
            name = title,
            description = "Custom relief preset",
            tone = _toneState.value,
            noise = _noiseState.value,
            drum = _drumState.value,
            isCustom = true
        )
        val existing = preferencesManager?.getCustomPresets()?.toMutableList() ?: mutableListOf()
        existing.removeAll { it.name.equals(title, ignoreCase = true) }
        existing.add(newPreset)
        preferencesManager?.saveCustomPresets(existing)
        _presets.value = AudioPresets.defaultPresets + existing
        _selectedPresetName.value = newPreset.name
    }

    fun deleteCustomPreset(preset: Preset) {
        if (!preset.isCustom) return
        val existing = preferencesManager?.getCustomPresets()?.toMutableList() ?: mutableListOf()
        existing.removeAll { it.name == preset.name }
        preferencesManager?.saveCustomPresets(existing)
        _presets.value = AudioPresets.defaultPresets + existing
        if (_selectedPresetName.value == preset.name) {
            _selectedPresetName.value = null
        }
    }

    fun selectPreset(preset: Preset) {
        _selectedPresetName.value = preset.name
        applyPreset(preset)
    }

    fun acceptDisclaimer() {
        preferencesManager?.isDisclaimerAccepted = true
        _isDisclaimerAccepted.value = true
        _showDisclaimerDialog.value = false
    }

    fun openInfoDialog() {
        _showInfoDialog.value = true
    }

    fun closeInfoDialog() {
        _showInfoDialog.value = false
    }

    fun openDisclaimerDialog() {
        _showDisclaimerDialog.value = true
    }

    fun closeDisclaimerDialog() {
        if (_isDisclaimerAccepted.value) {
            _showDisclaimerDialog.value = false
        }
    }

    fun togglePlayPause() {
        // Enforce mandatory acceptance before any audio playback
        if (!_isDisclaimerAccepted.value) {
            _showDisclaimerDialog.value = true
            return
        }

        val willPlay = !_isPlaying.value
        _isPlaying.value = willPlay
        if (willPlay) {
            audioEngine.start()
        } else {
            audioEngine.pause()
        }
    }

    fun setMasterVolume(vol: Float) {
        val clamped = vol.coerceIn(0f, 1f)
        _masterVolume.value = clamped
        audioEngine.masterVolume = clamped
    }

    fun setStereoBalance(balance: Float) {
        val clamped = balance.coerceIn(-1.0f, 1.0f)
        _stereoBalance.value = clamped
        audioEngine.stereoBalance = clamped
    }

    // Tone controls
    fun toggleTone(enabled: Boolean) {
        _toneState.value = _toneState.value.copy(enabled = enabled)
        audioEngine.toneState = _toneState.value
    }

    fun setToneFrequency(freq: Float) {
        val clamped = freq.coerceIn(50f, 14000f)
        _toneState.value = _toneState.value.copy(frequency = clamped)
        audioEngine.toneState = _toneState.value
    }

    fun adjustToneFrequency(delta: Float) {
        setToneFrequency(_toneState.value.frequency + delta)
    }

    fun setTonePulseEnabled(enabled: Boolean) {
        _toneState.value = _toneState.value.copy(pulseEnabled = enabled)
        audioEngine.toneState = _toneState.value
    }

    fun setTonePulseFrequency(pulseHz: Float) {
        val clamped = pulseHz.coerceIn(0.1f, 10.0f)
        _toneState.value = _toneState.value.copy(pulseFrequencyHz = clamped)
        audioEngine.toneState = _toneState.value
    }

    fun setToneVolume(volume: Float) {
        _toneState.value = _toneState.value.copy(volume = volume.coerceIn(0f, 1f))
        audioEngine.toneState = _toneState.value
    }

    // Noise controls
    fun toggleNoise(enabled: Boolean) {
        _noiseState.value = _noiseState.value.copy(enabled = enabled)
        audioEngine.noiseState = _noiseState.value
    }

    fun setNoiseType(type: NoiseType) {
        _noiseState.value = _noiseState.value.copy(type = type)
        audioEngine.noiseState = _noiseState.value
    }

    fun setNoiseFilterMode(mode: NoiseFilterMode) {
        _noiseState.value = _noiseState.value.copy(filterMode = mode)
        audioEngine.noiseState = _noiseState.value
    }

    fun setNoiseMeanFrequency(freq: Float) {
        val clamped = freq.coerceIn(50f, 14000f)
        _noiseState.value = _noiseState.value.copy(meanFrequency = clamped)
        audioEngine.noiseState = _noiseState.value
    }

    fun adjustNoiseMeanFrequency(delta: Float) {
        setNoiseMeanFrequency(_noiseState.value.meanFrequency + delta)
    }

    fun setNoiseStatisticalMean(mean: Float) {
        val clamped = mean.coerceIn(-1.0f, 1.0f)
        _noiseState.value = _noiseState.value.copy(statisticalMean = clamped)
        audioEngine.noiseState = _noiseState.value
    }

    fun adjustNoiseStatisticalMean(delta: Float) {
        setNoiseStatisticalMean(_noiseState.value.statisticalMean + delta)
    }

    fun setNoiseStatisticalStdDev(stdDev: Float) {
        val clamped = stdDev.coerceIn(0.1f, 3.0f)
        _noiseState.value = _noiseState.value.copy(statisticalStdDev = clamped)
        audioEngine.noiseState = _noiseState.value
    }

    fun setNoiseBandwidthQ(q: Float) {
        val clamped = q.coerceIn(0.3f, 8.0f)
        _noiseState.value = _noiseState.value.copy(bandwidthQ = clamped)
        audioEngine.noiseState = _noiseState.value
    }

    fun setNoiseVolume(volume: Float) {
        _noiseState.value = _noiseState.value.copy(volume = volume.coerceIn(0f, 1f))
        audioEngine.noiseState = _noiseState.value
    }

    fun setNoiseStereoWidth(width: Float) {
        _noiseState.value = _noiseState.value.copy(stereoWidth = width.coerceIn(0f, 1f))
        audioEngine.noiseState = _noiseState.value
    }

    // Drum controls
    fun toggleDrum(enabled: Boolean) {
        _drumState.value = _drumState.value.copy(enabled = enabled)
        audioEngine.drumState = _drumState.value
    }

    fun setDrumPulseFrequency(pulseHz: Float) {
        val clamped = pulseHz.coerceIn(0.1f, 10.0f)
        _drumState.value = _drumState.value.copy(pulseFrequencyHz = clamped)
        audioEngine.drumState = _drumState.value
    }

    fun adjustDrumPulseFrequency(delta: Float) {
        setDrumPulseFrequency(_drumState.value.pulseFrequencyHz + delta)
    }

    fun setDrumPitch(pitchHz: Float) {
        val clamped = pitchHz.coerceIn(40f, 12000f)
        _drumState.value = _drumState.value.copy(pitchHz = clamped)
        audioEngine.drumState = _drumState.value
    }

    fun adjustDrumPitch(delta: Float) {
        setDrumPitch(_drumState.value.pitchHz + delta)
    }

    fun setDrumStyle(style: DrumStyle) {
        _drumState.value = _drumState.value.copy(style = style)
        audioEngine.drumState = _drumState.value
    }

    fun setDrumDecay(decayMs: Float) {
        _drumState.value = _drumState.value.copy(decayMs = decayMs.coerceIn(20f, 500f))
        audioEngine.drumState = _drumState.value
    }

    fun setDrumVolume(volume: Float) {
        _drumState.value = _drumState.value.copy(volume = volume.coerceIn(0f, 1f))
        audioEngine.drumState = _drumState.value
    }

    // Preset application
    fun applyPreset(preset: Preset) {
        _toneState.value = preset.tone
        _noiseState.value = preset.noise
        _drumState.value = preset.drum

        audioEngine.toneState = preset.tone
        audioEngine.noiseState = preset.noise
        audioEngine.drumState = preset.drum
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.stopAndRelease()
    }
}
