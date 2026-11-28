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
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.Tune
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
import com.example.tinnidrum.audio.NoiseFilterMode
import com.example.tinnidrum.audio.NoiseState
import com.example.tinnidrum.audio.NoiseType
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.roundToInt

@Composable
fun NoiseControlCard(
    state: NoiseState,
    onToggle: (Boolean) -> Unit,
    onTypeChange: (NoiseType) -> Unit,
    onFilterModeChange: (NoiseFilterMode) -> Unit,
    onStatisticalMeanChange: (Float) -> Unit,
    onStatisticalMeanAdjust: (Float) -> Unit,
    onStatisticalStdDevChange: (Float) -> Unit,
    onMeanFrequencyChange: (Float) -> Unit,
    onMeanFrequencyAdjust: (Float) -> Unit,
    onBandwidthQChange: (Float) -> Unit,
    onStereoWidthChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val minFreq = 50f
    val maxFreq = 14000f
    val logMin = ln(minFreq.toDouble())
    val logMax = ln(maxFreq.toDouble())

    val freqSliderProgress = ((ln(state.meanFrequency.toDouble().coerceIn(minFreq.toDouble(), maxFreq.toDouble())) - logMin) / (logMax - logMin)).toFloat()
    val formattedFreq = NumberFormat.getNumberInstance(Locale.US).format(state.meanFrequency.roundToInt())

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
                        imageVector = Icons.Default.Hearing,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(end = 8.dp),
                    )
                    Column {
                        Text(
                            text = "Statistical Noise Generator",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = state.type.description,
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

            // Noise Statistics Selection (Horizontally scrollable to prevent vertical wrapping)
            Text(
                text = "Noise Statistics",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                NoiseType.entries.forEach { type ->
                    FilterChip(
                        selected = state.type == type,
                        onClick = { onTypeChange(type) },
                        enabled = state.enabled,
                        label = { Text(type.displayName) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ==========================================
            // 1. STATISTICAL MEAN (mu) SLIDER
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
                        imageVector = Icons.Default.Analytics,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(end = 4.dp),
                    )
                    Text(
                        text = "Statistical Mean (μ)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                val meanSign = if (state.statisticalMean > 0f) "+" else ""
                Text(
                    text = "$meanSign${String.format(Locale.US, "%.2f", state.statisticalMean)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            Text(
                text = "Directly modifies the probability distribution mean (center of Gaussian curve)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Slider(
                value = state.statisticalMean,
                onValueChange = onStatisticalMeanChange,
                valueRange = -1.0f..1.0f,
                enabled = state.enabled,
                modifier = Modifier.fillMaxWidth(),
            )

            // Quick adjustment buttons for statistical mean
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilledTonalButton(
                    onClick = { onStatisticalMeanAdjust(-0.1f) },
                    enabled = state.enabled,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("-0.1", style = MaterialTheme.typography.labelSmall)
                }
                FilledTonalButton(
                    onClick = { onStatisticalMeanChange(0.0f) },
                    enabled = state.enabled,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("0.0 (Zero)", style = MaterialTheme.typography.labelSmall)
                }
                FilledTonalButton(
                    onClick = { onStatisticalMeanAdjust(0.1f) },
                    enabled = state.enabled,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("+0.1", style = MaterialTheme.typography.labelSmall)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Statistical StdDev (sigma)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Statistical Spread / StdDev (σ)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                )
                Text(
                    text = "σ = ${String.format(Locale.US, "%.2f", state.statisticalStdDev)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Slider(
                value = state.statisticalStdDev,
                onValueChange = onStatisticalStdDevChange,
                valueRange = 0.2f..2.5f,
                enabled = state.enabled,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(14.dp))

            // ==========================================
            // 2. NOISE PITCH / MEAN FREQUENCY (mu_freq) SLIDER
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
                        imageVector = Icons.Default.Tune,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(end = 4.dp),
                    )
                    Text(
                        text = "Noise Pitch",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Text(
                    text = "$formattedFreq Hz",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            Text(
                text = "Tunes the center pitch of the noise around your tinnitus frequency",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Slider(
                value = freqSliderProgress,
                onValueChange = { progress ->
                    val newFreq = exp(logMin + (progress * (logMax - logMin))).toFloat()
                    onMeanFrequencyChange(newFreq.roundToInt().toFloat())
                },
                enabled = state.enabled,
                modifier = Modifier.fillMaxWidth(),
            )

            // Fine adjust buttons for noise pitch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilledTonalButton(
                    onClick = { onMeanFrequencyAdjust(-100f) },
                    enabled = state.enabled,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("-100", style = MaterialTheme.typography.labelSmall)
                }
                FilledTonalButton(
                    onClick = { onMeanFrequencyAdjust(-10f) },
                    enabled = state.enabled,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("-10", style = MaterialTheme.typography.labelSmall)
                }
                FilledTonalButton(
                    onClick = { onMeanFrequencyAdjust(10f) },
                    enabled = state.enabled,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("+10", style = MaterialTheme.typography.labelSmall)
                }
                FilledTonalButton(
                    onClick = { onMeanFrequencyAdjust(100f) },
                    enabled = state.enabled,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("+100", style = MaterialTheme.typography.labelSmall)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quick Pitch Chips
            val quickFrequencies = listOf(500f, 1000f, 2000f, 4000f, 6000f, 8000f, 10000f, 12000f)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                quickFrequencies.forEach { freq ->
                    val isSelected = kotlin.math.abs(state.meanFrequency - freq) < 50f
                    FilterChip(
                        selected = isSelected,
                        onClick = { onMeanFrequencyChange(freq) },
                        enabled = state.enabled,
                        label = {
                            val label = if (freq >= 1000f) "${(freq / 1000).toInt()}k" else "${freq.toInt()}"
                            Text("$label Hz", style = MaterialTheme.typography.labelSmall)
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Filter Shaping Mode
            Text(
                text = "Resonant Filter Mode",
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
                NoiseFilterMode.entries.forEach { mode ->
                    FilterChip(
                        selected = state.filterMode == mode,
                        onClick = { onFilterModeChange(mode) },
                        enabled = state.enabled,
                        label = { Text(mode.displayName) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Bandwidth / Resonance (Q)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Filter Bandwidth (Q factor)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                )
                val qDesc = if (state.bandwidthQ > 4f) "Sharp Peak" else if (state.bandwidthQ > 1.5f) "Balanced" else "Wide Band"
                Text(
                    text = "Q = ${String.format(Locale.US, "%.1f", state.bandwidthQ)} ($qDesc)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Slider(
                value = state.bandwidthQ,
                onValueChange = onBandwidthQChange,
                valueRange = 0.3f..8.0f,
                enabled = state.enabled,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Stereo Width
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Binaural Stereo Field",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                )
                Text(
                    text = "${(state.stereoWidth * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Slider(
                value = state.stereoWidth,
                onValueChange = onStereoWidthChange,
                enabled = state.enabled,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(6.dp))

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
