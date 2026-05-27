package com.example.ui

import android.app.TimePickerDialog
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NoteEntity
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TaskTimingControlCenter(
    note: NoteEntity,
    viewModel: NoteViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    
    // Formatting Helpers
    fun formatStopwatch(ms: Long): String {
        val seconds = (ms / 1000) % 60
        val minutes = (ms / (1000 * 60)) % 60
        val hours = (ms / (1000 * 60 * 60)) % 24
        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }

    fun formatTimer(ms: Long): String {
        val seconds = (ms / 1000) % 60
        val minutes = (ms / (1000 * 60)) % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Header / Label
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Watch,
                    contentDescription = "Timing Tools",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "TASK CHRONOMETER HUB",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.sp
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
            Spacer(modifier = Modifier.height(10.dp))

            // 1. STOPWATCH PANEL
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Stopwatch",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = formatStopwatch(note.stopwatchElapsed),
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (note.isStopwatchRunning) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (note.isStopwatchRunning) {
                        IconButton(
                            onClick = { viewModel.pauseStopwatch(note) },
                            modifier = Modifier.background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(8.dp))
                        ) {
                            Icon(Icons.Default.Pause, contentDescription = "Pause Stopwatch", tint = MaterialTheme.colorScheme.onSecondaryContainer)
                        }
                    } else {
                        IconButton(
                            onClick = { viewModel.startStopwatch(note) },
                            modifier = Modifier.background(MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Start Stopwatch", tint = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                    
                    IconButton(
                        onClick = { viewModel.resetStopwatch(note) },
                        modifier = Modifier.background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp)),
                        enabled = note.stopwatchElapsed > 0
                    ) {
                        Icon(
                            Icons.Default.Refresh, 
                            contentDescription = "Reset Stopwatch",
                            tint = if (note.stopwatchElapsed > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.05f))
            Spacer(modifier = Modifier.height(12.dp))

            // 2. COUNTDOWN TIMER PANEL
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Countdown Timer",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = formatTimer(note.timerRemaining),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (note.isTimerRunning) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (note.timerDuration > 0 && note.timerRemaining > 0) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "of " + formatTimer(note.timerDuration),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (note.timerRemaining > 0) {
                            if (note.isTimerRunning) {
                                IconButton(
                                    onClick = { viewModel.pauseTimer(note) },
                                    modifier = Modifier.background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(8.dp))
                                ) {
                                    Icon(Icons.Default.Pause, contentDescription = "Pause Timer", tint = MaterialTheme.colorScheme.onSecondaryContainer)
                                }
                            } else {
                                IconButton(
                                    onClick = { viewModel.resumeTimer(note) },
                                    modifier = Modifier.background(MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = "Resume Timer", tint = MaterialTheme.colorScheme.onPrimary)
                                }
                            }
                        }
                        
                        IconButton(
                            onClick = { viewModel.resetTimer(note) },
                            modifier = Modifier.background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp)),
                            enabled = note.timerDuration > 0
                        ) {
                            Icon(
                                Icons.Default.Refresh, 
                                contentDescription = "Reset Timer",
                                tint = if (note.timerDuration > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                            )
                        }
                    }
                }

                if (note.timerRemaining == 0L) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Set Countdown Preset:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val presets = listOf(
                            "1 m" to 60 * 1000L,
                            "5 m" to 5 * 60 * 1000L,
                            "15 m" to 15 * 60 * 1000L,
                            "25 m" to 25 * 60 * 1000L
                        )
                        presets.forEach { (label, durationMs) ->
                            SuggestionChip(
                                onClick = { viewModel.startTimer(note, durationMs) },
                                label = { Text(label, fontSize = 11.sp) },
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                    }
                } else {
                    val progress = if (note.timerDuration > 0) {
                        note.timerRemaining.toFloat() / note.timerDuration.toFloat()
                    } else 0f
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.05f))
            Spacer(modifier = Modifier.height(12.dp))

            // 3. ALARM PANEL
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Alarm Scheduler",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    if (note.isAlarmEnabled && note.alarmTime != null) {
                        val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(note.alarmTime))
                        Text(
                            text = "Set for: $timeStr",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Text(
                            text = "Alarm Unset",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = {
                            val calendar = Calendar.getInstance()
                            TimePickerDialog(
                                context,
                                { _, hour, minute ->
                                    val target = Calendar.getInstance().apply {
                                        set(Calendar.HOUR_OF_DAY, hour)
                                        set(Calendar.MINUTE, minute)
                                        set(Calendar.SECOND, 0)
                                        set(Calendar.MILLISECOND, 0)
                                    }
                                    if (target.timeInMillis <= System.currentTimeMillis()) {
                                        target.add(Calendar.DAY_OF_YEAR, 1)
                                    }
                                    viewModel.setTaskAlarm(note, target.timeInMillis)
                                },
                                calendar.get(Calendar.HOUR_OF_DAY),
                                calendar.get(Calendar.MINUTE),
                                true
                            ).show()
                        },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Alarm, contentDescription = "Alarm Icon", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Set", fontSize = 12.sp)
                    }
                    
                    if (note.isAlarmEnabled) {
                        OutlinedButton(
                            onClick = { viewModel.disableTaskAlarm(note) },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Text("Off", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
