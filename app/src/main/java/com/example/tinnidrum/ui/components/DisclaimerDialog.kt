package com.example.tinnidrum.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties

@Composable
fun DisclaimerDialog(
    isMandatoryFirstLaunch: Boolean,
    onAccept: () -> Unit,
    onDismiss: () -> Unit,
) {
    var isChecked by remember { mutableStateOf(value = false) }
    val scrollState = rememberScrollState()

    AlertDialog(
        onDismissRequest = {
            if (!isMandatoryFirstLaunch) {
                onDismiss()
            }
        },
        properties = DialogProperties(
            dismissOnBackPress = !isMandatoryFirstLaunch,
            dismissOnClickOutside = !isMandatoryFirstLaunch,
            usePlatformDefaultWidth = false,
        ),
        modifier = Modifier
            .fillMaxWidth(0.94f)
            .padding(vertical = 20.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Warning",
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier
                        .size(32.dp)
                        .padding(end = 8.dp),
                )
                Column {
                    Text(
                        text = "Legal & Hearing Safety Notice",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Mandatory acknowledgment before audio playback",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
            ) {
                // Scrollable Legal and Safety Sections
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(scrollState)
                        .padding(end = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Section 1: Experimental / Non-Medical Tool
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        ),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "1. Experimental & Non-Medical Tool",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "• TinniDrum is an experimental acoustic tool provided solely for personal exploration, acoustic stimulation, and educational purposes.\n" +
                                        "• NOT A MEDICAL DEVICE: This software is NOT a certified medical device, has NOT been evaluated or approved by the FDA, EMA, or any health authority, and is NOT intended to diagnose, treat, cure, or prevent tinnitus, hearing loss, or any medical condition.\n" +
                                        "• Do NOT substitute this app for professional medical advice, diagnosis, or treatment. Always consult an Ear, Nose, and Throat (ENT) specialist or certified audiologist regarding persistent or pulsatile tinnitus.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    // Section 2: Hearing Damage Warning
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
                        ),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "2. Hearing Damage Warning (High Frequencies & Headphones)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "• DANGER OF ACOUSTIC TRAUMA: Listening to sounds—especially pure high-frequency sine tones (up to 14,000 Hz) or loud statistical noise—at high volumes can cause irreversible cochlear hair cell damage, permanent hearing loss, or exacerbate tinnitus.\n" +
                                        "• HEADPHONE USE: In-ear earphones and closed-back headphones direct concentrated sound energy straight into the auditory canal. Always exercise extreme caution with headphones.\n" +
                                        "• SAFE VOLUME REQUIREMENT: Master Volume is intentionally restricted to 25% on launch. Always keep volume as low as possible. Never turn volume up to drown out or overpower loud tinnitus. Cease use immediately if you experience pain, dizziness, or increased ringing.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    // Section 3: 'AS IS' & Limitation of Liability
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        ),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "3. 'AS IS' Disclaimer & Limitation of Liability",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.tertiary,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "• PROVIDED 'AS IS': This application is provided on an 'AS IS' and 'AS AVAILABLE' basis without warranties of any kind, whether express, implied, statutory, or otherwise, including implied warranties of merchantability, fitness for a particular purpose, and non-infringement.\n" +
                                        "• LIMITATION OF LIABILITY: Under no circumstances and under no legal theory (contract, tort, negligence, or strict liability) shall the authors, developers, or distributors be liable for any direct, indirect, incidental, special, consequential, or punitive damages—including, but not limited to, hearing impairment, worsened tinnitus, acoustic trauma, physical injury, or emotional distress—arising from the use or inability to use this application.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Checkbox row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(8.dp),
                        )
                        .padding(8.dp),
                ) {
                    Checkbox(
                        checked = isChecked,
                        onCheckedChange = { isChecked = it },
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "I understand the risks and accept",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onAccept,
                enabled = isChecked,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                ),
            ) {
                Text(
                    text = "Continue",
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        dismissButton = {
            if (!isMandatoryFirstLaunch) {
                TextButton(onClick = onDismiss) {
                    Text("Close")
                }
            }
        },
    )
}
