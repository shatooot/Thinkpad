package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mind_map_nodes")
data class MindMapNodeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val noteId: Long, // associated note ID
    val nodeNumber: Int, // Auto-dating & Numbering (Node #1, Node #2, etc.)
    val text: String,
    val imagePath: String? = null,
    val voicePath: String? = null,
    val transcription: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val posX: Float = 150f, // position on mind map Canvas
    val posY: Float = 150f,
    val connectedToIds: String = "" // comma-separated mind map node IDs it links to
)
