package com.example.tinnidrum.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeDown
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MoreTime
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.tinnidrum.audio.DrumState
import com.example.tinnidrum.audio.DrumStyle
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.roundToInt

@Composable
fun DrumControlCard(
    state: DrumState,
    onToggle: (Boolean) -> Unit,
    onPulseFrequencyChange: (Float) -> Unit,
    onPulseFrequencyAdjust: (Float) -> Unit,
    onPitchChange: (Float) -> Unit,
    onPitchAdjust: (Float) -> Unit,
    onStyleChange: (DrumStyle) -> Unit,
    onDecayChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val bpm = (state.pulseFrequencyHz * 60f).roundToInt()

    // Logarithmic slider mapping for Pitch (40 Hz .. 12,000 Hz)
    val minPitch = 40f
    val maxPitch = 12000f
    val logMinPitch = ln(minPitch.toDouble())
    val logMaxPitch = ln(maxPitch.toDouble())
    val pitchSliderProgress = ((ln(state.pitchHz.toDouble().coerceIn(minPitch.toDouble(), maxPitch.toDouble())) - logMinPitch) / (logMaxPitch - logMinPitch)).toFloat()

    val formattedPitch = NumberFormat.getNumberInstance(Locale.US).format(state.pitchHz.roundToInt())

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.padding(end = 8.dp),
                    )
                    Column {
                        Text(
                            text = "Pulsing Drum & Slicer",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Rhythmic acoustic pulse neuromodulation",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Switch(
                    checked = state.enabled,
                    onCheckedChange = onToggle,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Drum Style Selection
            Text(
                text = "Drum Sound Style",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                DrumStyle.entries.forEach { style ->
                    FilterChip(
                        selected = state.style == style,
                        onClick = { onStyleChange(style) },
                        enabled = state.enabled,
                        label = { Text(style.displayName) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ==========================================
            // 1. SLIDER: PULSE FREQUENCY (TEMPO / RATE)
            // ==========================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.Speed,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.padding(end = 4.dp),
                    )
                    Text(
                        text = "Pulse Frequency",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Text(
                    text = "${String.format(Locale.US, "%.1f", state.pulseFrequencyHz)} Hz ($bpm BPM)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.tertiary,
                    maxLines = 1,
                )
            }
            Text(
                text = "Controls how often pulses repeat per second (tempo)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Slider(
                value = state.pulseFrequencyHz,
                onValueChange = onPulseFrequencyChange,
                valueRange = 0.1f..10.0f,
                enabled = state.enabled,
                modifier = Modifier.fillMaxWidth(),
            )

            // Fine adjustments for pulse frequency
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilledTonalButton(
                    onClick = { onPulseFrequencyAdjust(-0.5f) },
                    enabled = state.enabled,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("-0.5", style = MaterialTheme.typography.labelSmall)
                }
                FilledTonalButton(
                    onClick = { onPulseFrequencyAdjust(-0.1f) },
                    enabled = state.enabled,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("-0.1", style = MaterialTheme.typography.labelSmall)
                }
                FilledTonalButton(
                    onClick = { onPulseFrequencyAdjust(0.1f) },
                    enabled = state.enabled,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("+0.1", style = MaterialTheme.typography.labelSmall)
                }
                FilledTonalButton(
                    onClick = { onPulseFrequencyAdjust(0.5f) },
                    enabled = state.enabled,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("+0.5", style = MaterialTheme.typography.labelSmall)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Quick Tempo Chips
            val quickTempos = listOf(
                Pair(0.5f, "0.5 Hz (30 BPM)"),
                Pair(1.0f, "1.0 Hz (60 BPM)"),
                Pair(1.5f, "1.5 Hz (90 BPM)"),
                Pair(2.0f, "2.0 Hz (120 BPM)"),
                Pair(4.0f, "4.0 Hz (240 BPM)"),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                quickTempos.forEach { (hz, label) ->
                    val isSelected = kotlin.math.abs(state.pulseFrequencyHz - hz) < 0.08f
                    FilterChip(
                        selected = isSelected,
                        onClick = { onPulseFrequencyChange(hz) },
                        enabled = state.enabled,
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // ==========================================
            // 2. SLIDER: PULSE PITCH (SOUND FREQUENCY)
            // ==========================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.GraphicEq,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.padding(end = 4.dp),
                    )
                    Text(
                        text = "Pulse Pitch",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                val pitchDesc = when {
                    state.pitchHz < 90f -> "Sub Kick"
                    state.pitchHz < 200f -> "Kick"
                    state.pitchHz < 500f -> "Tom"
                    state.pitchHz < 1500f -> "Wood"
                    state.pitchHz < 5000f -> "Mid Tone"
                    else -> "High Pip"
                }
                Text(
                    text = "$formattedPitch Hz ($pitchDesc)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.tertiary,
                    maxLines = 1,
                )
            }
            Text(
                text = "Controls the audio pitch of each drum/pulse hit (supports full 40 Hz – 12 kHz)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Slider(
                value = pitchSliderProgress,
                onValueChange = { progress ->
                    val newPitch = exp(logMinPitch + (progress * (logMaxPitch - logMinPitch))).toFloat()
                    onPitchChange(newPitch.roundToInt().toFloat())
                },
                enabled = state.enabled,
                modifier = Modifier.fillMaxWidth(),
            )

            // Fine adjustments for pitch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilledTonalButton(
                    onClick = { onPitchAdjust(-100f) },
                    enabled = state.enabled,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("-100", style = MaterialTheme.typography.labelSmall)
                }
                FilledTonalButton(
                    onClick = { onPitchAdjust(-10f) },
                    enabled = state.enabled,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("-10", style = MaterialTheme.typography.labelSmall)
                }
                FilledTonalButton(
                    onClick = { onPitchAdjust(10f) },
                    enabled = state.enabled,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("+10", style = MaterialTheme.typography.labelSmall)
                }
                FilledTonalButton(
                    onClick = { onPitchAdjust(100f) },
                    enabled = state.enabled,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("+100", style = MaterialTheme.typography.labelSmall)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Quick Pitch Chips
            val quickPitches = listOf(
                Pair(60f, "60 Hz (Sub)"),
                Pair(120f, "120 Hz (Kick)"),
                Pair(300f, "300 Hz (Tom)"),
                Pair(1000f, "1 kHz"),
                Pair(4000f, "4 kHz (Tinnitus)"),
                Pair(8000f, "8 kHz (Tinnitus)"),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                quickPitches.forEach { (pitch, label) ->
                    val isSelected = kotlin.math.abs(state.pitchHz - pitch) < (pitch * 0.1f)
                    FilterChip(
                        selected = isSelected,
                        onClick = { onPitchChange(pitch) },
                        enabled = state.enabled,
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // ==========================================
            // 3. SLIDER: PULSE SLICER DURATION (GATE LENGTH)
            // ==========================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreTime,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.padding(end = 4.dp),
                    )
                    Text(
                        text = "Pulse Duration (Decay)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = "${state.decayMs.roundToInt()} ms",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.tertiary,
                    maxLines = 1,
                )
            }
            Slider(
                value = state.decayMs,
                onValueChange = onDecayChange,
                valueRange = 20f..500f,
                enabled = state.enabled,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Volume Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Slider(
                    value = state.volume,
                    onValueChange = onVolumeChange,
                    enabled = state.enabled,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${(state.volume * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.width(36.dp),
                )
            }
        }
    }
}
