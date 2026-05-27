package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String, // supports markdown
    val type: String, // "NOTE", "TASK", "EVENT"
    val timestamp: Long = System.currentTimeMillis(),
    
    // Tasks or Events specifics
    val dueDate: Long? = null,
    val priority: String = "Medium", // "Low", "Medium", "High"
    val isCompleted: Boolean = false,
    
    // Media attachments
    val imagePath: String? = null,
    val audioPath: String? = null,
    val videoPath: String? = null,
    val transcription: String? = null,
    
    // Calendar Integration
    val calendarEventId: Long? = null, // associated phone calendar event ID
    
    // Synchronization & Collaboration details
    val isSynced: Boolean = false,
    val lastEditedBy: String = "Me",
    val encryptionKey: String? = null, // key label or simulated E2E marker

    // Timing Hub properties for TASK type
    val alarmTime: Long? = null,
    val isAlarmEnabled: Boolean = false,
    val timerDuration: Long = 0L, // set duration in ms
    val timerRemaining: Long = 0L, // remaining duration in ms
    val isTimerRunning: Boolean = false,
    val stopwatchElapsed: Long = 0L, // elapsed time in ms
    val isStopwatchRunning: Boolean = false
)
