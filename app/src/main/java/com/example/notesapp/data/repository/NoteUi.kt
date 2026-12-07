package com.example.notesapp.data.repository

data class NoteUi(
    val id: Long,
    val categoryId: Long?,
    val title: String,
    val content: String,
    val isFavorite: Boolean = false,
    val isDeleted: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long
)
