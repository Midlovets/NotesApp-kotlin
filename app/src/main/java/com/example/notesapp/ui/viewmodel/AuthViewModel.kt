package com.example.notesapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notesapp.data.entity.UserEntity
import com.example.notesapp.data.repository.NotesRepository
import com.example.notesapp.util.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val message: String? = null,
    val loggedIn: Boolean = false
)

class AuthViewModel(
    private val repository: NotesRepository,
    private val session: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val currentUserName: String get() = session.userName
    val currentUserId: Long get() = session.userId

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            repository.login(email.trim(), password)
                .onSuccess { user: UserEntity ->
                    session.login(user.id, user.name)
                    _uiState.value = AuthUiState(
                        isLoading = false,
                        message = "Ви успішно увійшли, ${user.name}!",
                        loggedIn = true
                    )
                }
                .onFailure { e ->
                    _uiState.value = AuthUiState(isLoading = false, message = e.message, loggedIn = false)
                }
        }
    }

    fun register(name: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            repository.register(name.trim(), email.trim(), password)
                .onSuccess {
                    _uiState.value = AuthUiState(
                        isLoading = false,
                        message = "Реєстрація успішна! Ви можете увійти на сайт.",
                        loggedIn = false
                    )
                }
                .onFailure { e ->
                    _uiState.value = AuthUiState(isLoading = false, message = e.message, loggedIn = false)
                }
        }
    }

    fun logout() {
        session.logout()
        _uiState.value = AuthUiState()
    }

    fun updateName(newName: String, onDone: (String?) -> Unit) {
        viewModelScope.launch {
            repository.updateProfileName(session.userId, newName.trim())
                .onSuccess {
                    session.userName = newName.trim()
                    onDone("Профіль успішно оновлено!")
                }
                .onFailure { onDone(it.message) }
        }
    }

    fun changePassword(current: String, new: String, onDone: (String?) -> Unit) {
        viewModelScope.launch {
            repository.changePassword(session.userId, current, new)
                .onSuccess { onDone("Пароль успішно змінено.") }
                .onFailure { onDone(it.message) }
        }
    }
}
