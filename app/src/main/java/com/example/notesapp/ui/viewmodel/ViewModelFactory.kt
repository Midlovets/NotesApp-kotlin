package com.example.notesapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.notesapp.data.repository.NotesRepository
import com.example.notesapp.data.repository.ReferenceRepository
import com.example.notesapp.util.SessionManager

class ViewModelFactory(
    private val repository: NotesRepository,
    private val referenceRepository: ReferenceRepository,
    private val session: SessionManager
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) ->
                AuthViewModel(repository, session) as T
            modelClass.isAssignableFrom(NotesViewModel::class.java) ->
                NotesViewModel(repository, referenceRepository, session) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
