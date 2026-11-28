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
import com.example.tinnidrum.audio.ToneState
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.roundToInt

@Composable
fun ToneControlCard(
    state: ToneState,
    onToggle: (Boolean) -> Unit,
    onFrequencyChange: (Float) -> Unit,
    onFrequencyAdjust: (Float) -> Unit,
    onPulseToggle: (Boolean) -> Unit,
    onPulseFrequencyChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val minFreq = 50f
    val maxFreq = 14000f
    val logMin = ln(minFreq.toDouble())
    val logMax = ln(maxFreq.toDouble())

    // Convert frequency to 0..1 slider progress
    val sliderProgress = ((ln(state.frequency.toDouble().coerceIn(minFreq.toDouble(), maxFreq.toDouble())) - logMin) / (logMax - logMin)).toFloat()

    val formattedFreq = NumberFormat.getNumberInstance(Locale.US).format(state.frequency.roundToInt())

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
                        imageVector = Icons.Default.GraphicEq,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(end = 8.dp),
                    )
                    Column {
                        Text(
                            text = "Pure Tone Generator",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Pitch matching & notch masking",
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

            // Frequency Readout & Fine Tuning
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Pitch / Frequency",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                )
                Text(
                    text = "$formattedFreq Hz",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                )
            }

            // Frequency Logarithmic Slider
            Slider(
                value = sliderProgress,
                onValueChange = { progress ->
                    val newFreq = exp(logMin + (progress * (logMax - logMin))).toFloat()
                    onFrequencyChange(newFreq.roundToInt().toFloat())
                },
                enabled = state.enabled,
                modifier = Modifier.fillMaxWidth(),
            )

            // Fine Adjustment Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilledTonalButton(
                    onClick = { onFrequencyAdjust(-100f) },
                    enabled = state.enabled,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("-100", style = MaterialTheme.typography.labelSmall)
                }
                FilledTonalButton(
                    onClick = { onFrequencyAdjust(-10f) },
                    enabled = state.enabled,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("-10", style = MaterialTheme.typography.labelSmall)
                }
                FilledTonalButton(
                    onClick = { onFrequencyAdjust(10f) },
                    enabled = state.enabled,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("+10", style = MaterialTheme.typography.labelSmall)
                }
                FilledTonalButton(
                    onClick = { onFrequencyAdjust(100f) },
                    enabled = state.enabled,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("+100", style = MaterialTheme.typography.labelSmall)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quick Frequency Presets
            val quickFrequencies = listOf(500f, 1000f, 2000f, 4000f, 6000f, 8000f, 10000f, 12000f)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                quickFrequencies.forEach { freq ->
                    val isSelected = (state.frequency - freq).let { kotlin.math.abs(it) < 50f }
                    FilterChip(
                        selected = isSelected,
                        onClick = { onFrequencyChange(freq) },
                        enabled = state.enabled,
                        label = {
                            val label = if (freq >= 1000f) "${(freq / 1000).toInt()}k" else "${freq.toInt()}"
                            Text("$label Hz", style = MaterialTheme.typography.labelSmall)
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Optional Tone Pulse / Slicer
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
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(end = 4.dp),
                    )
                    Text(
                        text = "Pulse Tone (Slicer)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = state.pulseEnabled,
                    onCheckedChange = onPulseToggle,
                    enabled = state.enabled,
                )
            }

            if (state.pulseEnabled) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Tone Pulse Frequency",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                    )
                    Text(
                        text = "${String.format(Locale.US, "%.1f", state.pulseFrequencyHz)} Hz",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                    )
                }
                Slider(
                    value = state.pulseFrequencyHz,
                    onValueChange = onPulseFrequencyChange,
                    valueRange = 0.2f..10.0f,
                    enabled = state.enabled,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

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
