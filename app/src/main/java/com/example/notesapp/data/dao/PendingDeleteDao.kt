package com.example.notesapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.notesapp.data.entity.PendingDeleteEntity

@Dao
interface PendingDeleteDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(item: PendingDeleteEntity)

    @Query("SELECT * FROM pending_deletes")
    suspend fun getAll(): List<PendingDeleteEntity>

    @Query("DELETE FROM pending_deletes WHERE serverId = :serverId")
    suspend fun remove(serverId: Long)
}
