package com.example.notesapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** A note that was deleted permanently on the device but not yet on the server. */
@Entity(tableName = "pending_deletes")
data class PendingDeleteEntity(
    @PrimaryKey val serverId: Long
)
