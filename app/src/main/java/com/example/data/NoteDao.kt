package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY timestamp DESC")
    fun getAllNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getNoteById(id: Long): NoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity): Long

    @Delete
    suspend fun deleteNote(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNoteById(id: Long)

    @Query("SELECT * FROM mind_map_nodes WHERE noteId = :noteId ORDER BY nodeNumber ASC")
    fun getMindMapNodes(noteId: Long): Flow<List<MindMapNodeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMindMapNode(node: MindMapNodeEntity): Long

    @Delete
    suspend fun deleteMindMapNode(node: MindMapNodeEntity)

    @Query("DELETE FROM mind_map_nodes WHERE noteId = :noteId")
    suspend fun deleteMindMapNodesByNoteId(noteId: Long)
}
