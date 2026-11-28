package com.example.tinnidrum.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.sin

@Composable
fun VisualizerCard(
    isPlaying: Boolean,
    amplitude: Float,
    pulseTrigger: Long,
    modifier: Modifier = Modifier
) {
    // Pulse ring animation when a drum hit occurs
    val pulseAnim = remember { Animatable(0f) }
    LaunchedEffect(pulseTrigger) {
        if (pulseTrigger > 0L) {
            pulseAnim.snapTo(1f)
            pulseAnim.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 350, easing = LinearEasing)
            )
        }
    }

    // Continuous wave animation when playing
    val infiniteTransition = rememberInfiniteTransition(label = "waveAnim")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val surfaceColor = MaterialTheme.colorScheme.surfaceVariant

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(110.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(surfaceColor)
            .padding(8.dp)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val width = size.width
            val height = size.height
            val centerY = height / 2f
            val centerX = width / 2f

            // 1. Draw pulsing concentric circles on drum beat
            val pulseVal = pulseAnim.value
            if (pulseVal > 0.01f) {
                val maxRadius = minOf(width, height) * 0.7f
                val radius = maxRadius * (1f - pulseVal)
                val alpha = (pulseVal * 0.7f).coerceIn(0f, 1f)
                drawCircle(
                    color = tertiaryColor.copy(alpha = alpha),
                    radius = radius,
                    center = Offset(centerX, centerY),
                    style = Stroke(width = 3.dp.toPx() * pulseVal)
                )
            }

            // 2. Draw smooth soothing waveform
            val effectiveAmp = if (isPlaying) maxOf(0.08f, amplitude) else 0.02f
            val maxWaveHeight = (height * 0.38f) * effectiveAmp.coerceIn(0.02f, 1.0f)

            val path = Path()
            path.moveTo(0f, centerY)

            val step = 4f
            var x = 0f
            while (x <= width) {
                val normX = x / width
                // Windowing so edges taper to zero
                val window = sin(normX * Math.PI).toFloat()
                val wave1 = sin((normX * 12f) + wavePhase)
                val wave2 = sin((normX * 24f) - wavePhase * 1.5f) * 0.5f
                val y = centerY + (wave1 + wave2).toFloat() * maxWaveHeight * window
                path.lineTo(x, y)
                x += step
            }

            drawPath(
                path = path,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = 0.3f),
                        primaryColor,
                        secondaryColor,
                        primaryColor.copy(alpha = 0.3f)
                    )
                ),
                style = Stroke(width = 2.5.dp.toPx())
            )
        }
    }
}
