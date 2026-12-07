package com.example.notesapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.notesapp.data.entity.NoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Insert
    suspend fun insert(note: NoteEntity): Long

    @Query("""
        UPDATE notes SET title = :title, content = :content, categoryId = :categoryId, updatedAt = :updatedAt, dirty = 1
        WHERE id = :noteId AND userId = :userId
    """)
    suspend fun updateNote(noteId: Long, userId: Long, title: String, content: String, categoryId: Long?, updatedAt: Long)

    @Query("UPDATE notes SET isFavorite = :isFavorite, dirty = 1 WHERE id = :noteId AND userId = :userId")
    suspend fun toggleFavorite(noteId: Long, userId: Long, isFavorite: Boolean)

    @Query("UPDATE notes SET isDeleted = :isDeleted, dirty = 1 WHERE id = :noteId AND userId = :userId")
    suspend fun setDeleted(noteId: Long, userId: Long, isDeleted: Boolean)

    @Query("DELETE FROM notes WHERE id = :noteId AND userId = :userId")
    suspend fun deleteNotePermanently(noteId: Long, userId: Long)

    @Query("SELECT * FROM notes WHERE id = :id LIMIT 1")
    suspend fun getRawById(id: Long): NoteEntity?

    @Query("SELECT * FROM notes WHERE serverId = :serverId AND userId = :userId LIMIT 1")
    suspend fun findByServerId(serverId: Long, userId: Long): NoteEntity?

    @Query("SELECT * FROM notes WHERE userId = :userId AND dirty = 1")
    suspend fun getDirty(userId: Long): List<NoteEntity>

    @Query("SELECT * FROM notes WHERE userId = :userId AND serverId IS NOT NULL")
    suspend fun getSynced(userId: Long): List<NoteEntity>

    @Query("UPDATE notes SET serverId = :serverId, dirty = 0 WHERE id = :id")
    suspend fun markSynced(id: Long, serverId: Long)

    @Query("""
        UPDATE notes SET categoryId = :categoryId, title = :title, content = :content, isFavorite = :isFavorite,
        isDeleted = :isDeleted, createdAt = :createdAt, updatedAt = :updatedAt, dirty = 0 WHERE id = :id
    """)
    suspend fun applyServerState(
        id: Long, categoryId: Long?, title: String, content: String,
        isFavorite: Boolean, isDeleted: Boolean, createdAt: Long, updatedAt: Long
    )

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM notes WHERE id = :id LIMIT 1")
    suspend fun getNoteById(id: Long): NoteEntity?

    @Query("SELECT * FROM notes WHERE userId = :userId ORDER BY updatedAt DESC, createdAt DESC")
    fun getAllNotesByUser(userId: Long): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE userId = :userId AND categoryId = :categoryId ORDER BY updatedAt DESC, createdAt DESC")
    fun getNotesByCategory(userId: Long, categoryId: Long): Flow<List<NoteEntity>>

    @Query("""
        SELECT * FROM notes
        WHERE notes.userId = :userId
        AND (:categoryId IS NULL OR notes.categoryId = :categoryId)
        AND (notes.title LIKE '%' || :query || '%' OR notes.content LIKE '%' || :query || '%')
        ORDER BY notes.updatedAt DESC, notes.createdAt DESC
    """)
    fun searchNotes(userId: Long, query: String, categoryId: Long?): Flow<List<NoteEntity>>
}
