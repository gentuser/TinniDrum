package com.example.tinnidrum.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeDown
import androidx.compose.material.icons.automirrored.filled.VolumeMute
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.tinnidrum.ui.components.AppInfoDialog
import com.example.tinnidrum.ui.components.DisclaimerDialog
import com.example.tinnidrum.ui.components.DrumControlCard
import com.example.tinnidrum.ui.components.NoiseControlCard
import com.example.tinnidrum.ui.components.PresetsRow
import com.example.tinnidrum.ui.components.SavePresetDialog
import com.example.tinnidrum.ui.components.ToneControlCard
import com.example.tinnidrum.ui.components.VisualizerCard
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TinniDrumScreen(
    viewModel: TinniDrumViewModel,
    modifier: Modifier = Modifier,
) {
    val isPlaying by viewModel.isPlaying.collectAsState()
    val toneState by viewModel.toneState.collectAsState()
    val noiseState by viewModel.noiseState.collectAsState()
    val drumState by viewModel.drumState.collectAsState()
    val masterVolume by viewModel.masterVolume.collectAsState()
    val stereoBalance by viewModel.stereoBalance.collectAsState()
    val liveRms by viewModel.liveRmsAmplitude.collectAsState()
    val pulseTrigger by viewModel.pulseTrigger.collectAsState()

    val presets by viewModel.presets.collectAsState()
    val selectedPresetName by viewModel.selectedPresetName.collectAsState()

    val isDisclaimerAccepted by viewModel.isDisclaimerAccepted.collectAsState()
    val showDisclaimerDialog by viewModel.showDisclaimerDialog.collectAsState()
    val showInfoDialog by viewModel.showInfoDialog.collectAsState()

    var showSavePresetDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "TinniDrum",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "Tinnitus Relief & Neuromodulation",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.openInfoDialog() }) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "About Tinnitus Relief & Legal Disclaimer",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        bottomBar = {
            // Master Controls Bar with Navigation Bars padding to avoid overlapping the Android system menu/buttons
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 8.dp),
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Big Play/Pause Button
                        FloatingActionButton(
                            onClick = { viewModel.togglePlayPause() },
                            containerColor = if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (isPlaying) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            shape = CircleShape,
                            modifier = Modifier.size(52.dp),
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                modifier = Modifier.size(28.dp),
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        // Master Volume Slider & Stereo Directionality Slider
                        Column(modifier = Modifier.weight(1f)) {
                            // 1. Master Volume
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Master Volume (Safe Start)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 4.dp),
                                    maxLines = 1,
                                )
                                Text(
                                    text = "${(masterVolume * 100).roundToInt()}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { viewModel.setMasterVolume(0f) },
                                    modifier = Modifier.size(24.dp),
                                ) {
                                    Icon(
                                        imageVector = if (masterVolume > 0f) Icons.AutoMirrored.Filled.VolumeDown else Icons.AutoMirrored.Filled.VolumeMute,
                                        contentDescription = "Mute",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                Slider(
                                    value = masterVolume,
                                    onValueChange = { viewModel.setMasterVolume(it) },
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                IconButton(
                                    onClick = { viewModel.setMasterVolume(1f) },
                                    modifier = Modifier.size(24.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Max Volume",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // 2. Stereo Balance / Direzionalità L / R
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Stereo Balance (L / R)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 4.dp),
                                    maxLines = 1,
                                )
                                val balanceText = when {
                                    stereoBalance == 0f -> "Center (L 100% | R 100%)"
                                    stereoBalance > 0f -> {
                                        val leftPercent = ((1f - stereoBalance) * 100).roundToInt()
                                        if (stereoBalance >= 0.98f) "Right Only (L 0%)" else "Right (L $leftPercent%)"
                                    }
                                    else -> {
                                        val rightPercent = ((1f + stereoBalance) * 100).roundToInt()
                                        if (stereoBalance <= -0.98f) "Left Only (R 0%)" else "Left (R $rightPercent%)"
                                    }
                                }
                                Text(
                                    text = balanceText,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary,
                                    maxLines = 1,
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                FilledTonalButton(
                                    onClick = { viewModel.setStereoBalance(-1.0f) },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                    modifier = Modifier.height(28.dp),
                                ) {
                                    Text("L", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                Slider(
                                    value = stereoBalance,
                                    onValueChange = { newValue ->
                                        // Snap to center when near 0
                                        val snapped = if (kotlin.math.abs(newValue) < 0.04f) 0.0f else newValue
                                        viewModel.setStereoBalance(snapped)
                                    },
                                    valueRange = -1.0f..1.0f,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                FilledTonalButton(
                                    onClick = { viewModel.setStereoBalance(1.0f) },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                    modifier = Modifier.height(28.dp),
                                ) {
                                    Text("R", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Visualizer & Pulse Beat display
            item {
                VisualizerCard(
                    isPlaying = isPlaying,
                    amplitude = liveRms,
                    pulseTrigger = pulseTrigger,
                )
            }

            // Presets Row
            item {
                PresetsRow(
                    presets = presets,
                    selectedPresetName = selectedPresetName,
                    onSelectPreset = { preset ->
                        viewModel.selectPreset(preset)
                    },
                    onSaveCurrentClick = {
                        showSavePresetDialog = true
                    },
                    onDeletePreset = { preset ->
                        viewModel.deleteCustomPreset(preset)
                    },
                )
            }

            // 1. Pure Tone Generator
            item {
                ToneControlCard(
                    state = toneState,
                    onToggle = { viewModel.toggleTone(it) },
                    onFrequencyChange = { viewModel.setToneFrequency(it) },
                    onFrequencyAdjust = { viewModel.adjustToneFrequency(it) },
                    onPulseToggle = { viewModel.setTonePulseEnabled(it) },
                    onPulseFrequencyChange = { viewModel.setTonePulseFrequency(it) },
                    onVolumeChange = { viewModel.setToneVolume(it) },
                )
            }

            // 2. Statistical Noise Generator
            item {
                NoiseControlCard(
                    state = noiseState,
                    onToggle = { viewModel.toggleNoise(it) },
                    onTypeChange = { viewModel.setNoiseType(it) },
                    onFilterModeChange = { viewModel.setNoiseFilterMode(it) },
                    onStatisticalMeanChange = { viewModel.setNoiseStatisticalMean(it) },
                    onStatisticalMeanAdjust = { viewModel.adjustNoiseStatisticalMean(it) },
                    onStatisticalStdDevChange = { viewModel.setNoiseStatisticalStdDev(it) },
                    onMeanFrequencyChange = { viewModel.setNoiseMeanFrequency(it) },
                    onMeanFrequencyAdjust = { viewModel.adjustNoiseMeanFrequency(it) },
                    onBandwidthQChange = { viewModel.setNoiseBandwidthQ(it) },
                    onStereoWidthChange = { viewModel.setNoiseStereoWidth(it) },
                    onVolumeChange = { viewModel.setNoiseVolume(it) },
                )
            }

            // 3. Pulsing Drum Generator & Slicer
            item {
                DrumControlCard(
                    state = drumState,
                    onToggle = { viewModel.toggleDrum(it) },
                    onPulseFrequencyChange = { viewModel.setDrumPulseFrequency(it) },
                    onPulseFrequencyAdjust = { viewModel.adjustDrumPulseFrequency(it) },
                    onPitchChange = { viewModel.setDrumPitch(it) },
                    onPitchAdjust = { viewModel.adjustDrumPitch(it) },
                    onStyleChange = { viewModel.setDrumStyle(it) },
                    onDecayChange = { viewModel.setDrumDecay(it) },
                    onVolumeChange = { viewModel.setDrumVolume(it) },
                )
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    // Save Preset Dialog
    if (showSavePresetDialog) {
        SavePresetDialog(
            onSave = { title ->
                viewModel.saveCurrentAsPreset(title)
                showSavePresetDialog = false
            },
            onDismiss = {
                showSavePresetDialog = false
            },
        )
    }

    // Mandatory Legal & Hearing Safety Disclaimer Dialog
    if (showDisclaimerDialog) {
        DisclaimerDialog(
            isMandatoryFirstLaunch = !isDisclaimerAccepted,
            onAccept = {
                viewModel.acceptDisclaimer()
            },
            onDismiss = {
                viewModel.closeDisclaimerDialog()
            },
        )
    }

    // App Information, Safe-Volume Reminder & Full Legal Notice Dialog
    if (showInfoDialog) {
        AppInfoDialog(
            appVersion = "1.0",
            onOpenFullDisclaimer = {
                viewModel.openDisclaimerDialog()
            },
            onDismiss = {
                viewModel.closeInfoDialog()
            },
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, widthDp = 380, heightDp = 900)
@Composable
fun TinniDrumScreenPreview() {
    com.example.tinnidrum.ui.theme.TinniDrumTheme(darkTheme = true) {
        TinniDrumScreen(viewModel = TinniDrumViewModel())
    }
}
