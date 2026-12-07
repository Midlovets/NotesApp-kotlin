package com.example.notesapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notesapp.data.entity.CategoryEntity
import com.example.notesapp.data.repository.NoteUi
import com.example.notesapp.data.repository.NotesRepository
import com.example.notesapp.data.repository.ReferenceRepository
import com.example.notesapp.data.repository.ReferenceResult
import com.example.notesapp.util.SessionManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NotesFilterState(
    val selectedCategoryId: Long? = null,
    val query: String = ""
)

class NotesViewModel(
    private val repository: NotesRepository,
    private val referenceRepository: ReferenceRepository,
    private val session: SessionManager
) : ViewModel() {

    private val userId: Long get() = session.userId

    private val _filter = MutableStateFlow(NotesFilterState())
    val filter: StateFlow<NotesFilterState> = _filter.asStateFlow()

    val categories: StateFlow<List<CategoryEntity>> = repository.getAllCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val notes: StateFlow<List<NoteUi>> = _filter
        .flatMapLatest { state ->
            if (state.query.isNotBlank()) {
                repository.searchNotes(userId, state.query.trim(), state.selectedCategoryId)
            } else if (state.selectedCategoryId != null) {
                repository.getNotesByCategory(userId, state.selectedCategoryId)
            } else {
                repository.getAllNotes(userId)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Uploads pending local changes and downloads the server state (no-op while offline). */
    fun sync() {
        viewModelScope.launch { repository.syncWithServer(userId) }
    }

    fun deleteCategory(categoryId: Long) {
        viewModelScope.launch { repository.deleteCategory(categoryId) }
    }

    fun selectCategory(categoryId: Long?) {
        _filter.value = _filter.value.copy(selectedCategoryId = categoryId)
    }

    fun setQuery(query: String) {
        _filter.value = _filter.value.copy(query = query)
    }

    /** Looks up a short Wikipedia summary for [query] (the note title); never blocks the UI. */
    fun lookupReference(query: String, onResult: (ReferenceResult) -> Unit) {
        viewModelScope.launch { onResult(referenceRepository.lookup(query)) }
    }

    fun addCategory(name: String, onDone: (String?) -> Unit) {
        viewModelScope.launch {
            repository.addCategory(name).onSuccess { onDone(null) }.onFailure { onDone(it.message) }
        }
    }

    suspend fun getNote(noteId: Long): NoteUi? = repository.getNote(noteId)

    fun saveNote(
        noteId: Long?,
        title: String,
        content: String,
        categoryId: Long?,
        onDone: (String?) -> Unit
    ) {
        viewModelScope.launch {
            val result = if (noteId == null) {
                repository.addNote(userId, title, content, categoryId).map { }
            } else {
                repository.updateNote(noteId, userId, title, content, categoryId)
            }
            result.onSuccess { onDone(null) }.onFailure { onDone(it.message) }
        }
    }

    fun toggleFavorite(noteId: Long, currentStatus: Boolean) {
        viewModelScope.launch {
            repository.toggleFavorite(noteId, userId, !currentStatus)
        }
    }

    fun moveToTrash(noteId: Long) {
        viewModelScope.launch {
            repository.setDeleted(noteId, userId, true)
        }
    }

    fun restoreFromTrash(noteId: Long) {
        viewModelScope.launch {
            repository.setDeleted(noteId, userId, false)
        }
    }

    fun deletePermanently(noteId: Long) {
        viewModelScope.launch {
            repository.deleteNotePermanently(noteId, userId)
        }
    }
}
