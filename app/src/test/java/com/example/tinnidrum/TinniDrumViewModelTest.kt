package com.example.tinnidrum

import com.example.tinnidrum.audio.AudioPresets
import com.example.tinnidrum.audio.DrumStyle
import com.example.tinnidrum.audio.NoiseFilterMode
import com.example.tinnidrum.audio.NoiseType
import com.example.tinnidrum.ui.TinniDrumViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TinniDrumViewModelTest {

    @Test
    fun testInitialState() {
        val vm = TinniDrumViewModel()
        assertFalse(vm.isPlaying.value)
        // Master Volume must default to a safe low level (25%)
        assertEquals(0.25f, vm.masterVolume.value, 0.01f)
        assertEquals(0.0f, vm.stereoBalance.value, 0.01f)
        assertTrue(vm.toneState.value.enabled)
        assertTrue(vm.noiseState.value.enabled)
        assertTrue(vm.drumState.value.enabled)
        assertEquals(4000f, vm.toneState.value.frequency, 1f)
    }

    @Test
    fun testMandatoryDisclaimerBlocksPlaybackUntilAccepted() {
        val vm = TinniDrumViewModel()
        assertFalse("Initially disclaimer is not accepted", vm.isDisclaimerAccepted.value)
        assertFalse("Initially not playing", vm.isPlaying.value)

        // Attempting to play before acceptance must be blocked and trigger disclaimer dialog
        vm.togglePlayPause()
        assertFalse("Playback must not start before disclaimer acceptance", vm.isPlaying.value)
        assertTrue("Disclaimer dialog must be shown", vm.showDisclaimerDialog.value)

        // Accept disclaimer
        vm.acceptDisclaimer()
        assertTrue("Disclaimer is now accepted", vm.isDisclaimerAccepted.value)
        assertFalse("Disclaimer dialog should be closed", vm.showDisclaimerDialog.value)

        // Now playback can toggle
        vm.togglePlayPause()
        assertTrue("Playback should now start", vm.isPlaying.value)
        vm.togglePlayPause()
        assertFalse("Playback should now pause", vm.isPlaying.value)
    }

    @Test
    fun testStereoBalanceControls() {
        val vm = TinniDrumViewModel()
        assertEquals(0.0f, vm.stereoBalance.value, 0.01f)

        // Full Right
        vm.setStereoBalance(1.0f)
        assertEquals(1.0f, vm.stereoBalance.value, 0.01f)

        // Full Left
        vm.setStereoBalance(-1.0f)
        assertEquals(-1.0f, vm.stereoBalance.value, 0.01f)

        // Clamp beyond bounds
        vm.setStereoBalance(1.5f)
        assertEquals(1.0f, vm.stereoBalance.value, 0.01f)
        vm.setStereoBalance(-2.0f)
        assertEquals(-1.0f, vm.stereoBalance.value, 0.01f)
    }

    @Test
    fun testSaveAndApplyCustomPreset() {
        val vm = TinniDrumViewModel()
        val initialCount = vm.presets.value.size

        // Customize some parameters
        vm.setToneFrequency(7500f)
        vm.setNoiseType(NoiseType.PINK)
        vm.setDrumPulseFrequency(3.0f)

        // Save custom preset
        val customTitle = "My 7.5k Relief"
        vm.saveCurrentAsPreset(customTitle)

        // Check it was added to presets
        assertEquals(initialCount + 1, vm.presets.value.size)
        val created = vm.presets.value.find { it.name == customTitle }
        assertTrue("Created preset must exist", created != null)
        assertTrue("Created preset must be custom", created!!.isCustom)
        assertEquals(7500f, created.tone.frequency, 0.1f)
        assertEquals(NoiseType.PINK, created.noise.type)
        assertEquals(3.0f, created.drum.pulseFrequencyHz, 0.01f)
        assertEquals(customTitle, vm.selectedPresetName.value)

        // Delete custom preset
        vm.deleteCustomPreset(created)
        assertEquals(initialCount, vm.presets.value.size)
        assertFalse("Preset must be removed after deletion", vm.presets.value.any { it.name == customTitle })
    }

    @Test
    fun testInfoDialogControls() {
        val vm = TinniDrumViewModel()
        assertFalse(vm.showInfoDialog.value)
        vm.openInfoDialog()
        assertTrue(vm.showInfoDialog.value)
        vm.closeInfoDialog()
        assertFalse(vm.showInfoDialog.value)
    }

    @Test
    fun testToneFrequencyAdjustment() {
        val vm = TinniDrumViewModel()
        vm.setToneFrequency(3000f)
        assertEquals(3000f, vm.toneState.value.frequency, 0.1f)

        vm.adjustToneFrequency(100f)
        assertEquals(3100f, vm.toneState.value.frequency, 0.1f)

        vm.adjustToneFrequency(-50f)
        assertEquals(3050f, vm.toneState.value.frequency, 0.1f)

        vm.setTonePulseEnabled(true)
        assertTrue(vm.toneState.value.pulseEnabled)
        vm.setTonePulseFrequency(4.0f)
        assertEquals(4.0f, vm.toneState.value.pulseFrequencyHz, 0.1f)
    }

    @Test
    fun testNoiseMeanFrequencyAndType() {
        val vm = TinniDrumViewModel()
        vm.setNoiseType(NoiseType.PINK)
        assertEquals(NoiseType.PINK, vm.noiseState.value.type)

        vm.setNoiseFilterMode(NoiseFilterMode.TUNED_BANDPASS)
        assertEquals(NoiseFilterMode.TUNED_BANDPASS, vm.noiseState.value.filterMode)

        vm.setNoiseMeanFrequency(6000f)
        assertEquals(6000f, vm.noiseState.value.meanFrequency, 0.1f)

        vm.adjustNoiseMeanFrequency(-500f)
        assertEquals(5500f, vm.noiseState.value.meanFrequency, 0.1f)

        // Statistical Mean (mu)
        vm.setNoiseStatisticalMean(0.35f)
        assertEquals(0.35f, vm.noiseState.value.statisticalMean, 0.001f)

        vm.adjustNoiseStatisticalMean(-0.1f)
        assertEquals(0.25f, vm.noiseState.value.statisticalMean, 0.001f)
    }

    @Test
    fun testDrumPulseFrequencyAndPitch() {
        val vm = TinniDrumViewModel()
        vm.setDrumPulseFrequency(2.5f)
        assertEquals(2.5f, vm.drumState.value.pulseFrequencyHz, 0.01f)

        vm.adjustDrumPulseFrequency(0.5f)
        assertEquals(3.0f, vm.drumState.value.pulseFrequencyHz, 0.01f)

        vm.setDrumPitch(180f)
        assertEquals(180f, vm.drumState.value.pitchHz, 0.1f)

        vm.adjustDrumPitch(100f)
        assertEquals(280f, vm.drumState.value.pitchHz, 0.1f)

        vm.setDrumDecay(250f)
        assertEquals(250f, vm.drumState.value.decayMs, 0.1f)

        vm.setDrumStyle(DrumStyle.HEARTBEAT)
        assertEquals(DrumStyle.HEARTBEAT, vm.drumState.value.style)
    }

    @Test
    fun testPresetApplication() {
        val vm = TinniDrumViewModel()
        val preset = AudioPresets.defaultPresets.first { it.name.contains("Deep Sleep") }
        vm.applyPreset(preset)

        assertFalse("Deep sleep preset should have tone disabled", vm.toneState.value.enabled)
        assertEquals(NoiseType.BROWN, vm.noiseState.value.type)
        assertEquals(DrumStyle.HEARTBEAT, vm.drumState.value.style)
        assertEquals(0.8f, vm.drumState.value.pulseFrequencyHz, 0.01f)
    }
}
