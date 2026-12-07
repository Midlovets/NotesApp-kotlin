package com.example.notesapp.data.repository

import com.example.notesapp.data.dao.CategoryDao
import com.example.notesapp.data.dao.NoteDao
import com.example.notesapp.data.dao.PendingDeleteDao
import com.example.notesapp.data.dao.UserDao
import com.example.notesapp.data.entity.CategoryEntity
import com.example.notesapp.data.entity.NoteEntity
import com.example.notesapp.data.entity.PendingDeleteEntity
import com.example.notesapp.data.entity.UserEntity
import com.example.notesapp.data.remote.CategoryRequest
import com.example.notesapp.data.remote.LoginRequest
import com.example.notesapp.data.remote.NoteDto
import com.example.notesapp.data.remote.NoteRequest
import com.example.notesapp.data.remote.PasswordChangeRequest
import com.example.notesapp.data.remote.ProfileRequest
import com.example.notesapp.data.remote.RegisterRequest
import com.example.notesapp.data.remote.RetrofitClient
import com.example.notesapp.util.PasswordHasher
import com.example.notesapp.util.SessionManager
import com.google.gson.JsonParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException

class NotesRepository(
    private val userDao: UserDao,
    private val categoryDao: CategoryDao,
    private val noteDao: NoteDao,
    private val pendingDeleteDao: PendingDeleteDao,
    private val session: SessionManager
) {
    private val api get() = RetrofitClient.apiService

    // Network work never blocks the UI: it runs in this scope and one sync at a time (syncMutex).
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val syncMutex = Mutex()

    // ---------- Sync with the FastAPI server ----------

    /**
     * Full two-way synchronisation: categories, pending permanent deletions, locally changed notes
     * (marked `dirty`), then the server state. Does nothing without a token (offline-only account).
     * A failure leaves the local changes marked dirty, so the next call sends them again.
     */
    suspend fun syncWithServer(userId: Long) {
        if (userId <= 0 || session.token == null) return
        syncMutex.withLock {
            guarded {
                syncCategories()
                pushPendingDeletes()
                noteDao.getDirty(userId).forEach { pushNote(it) }
                pullNotes(userId)
            }
        }
    }

    private suspend fun guarded(block: suspend () -> Unit) {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            if (e.code() == 401) session.token = null // token expired: continue offline until next login
        } catch (e: Exception) {
            // server unreachable: local data stays valid and keeps its dirty flags
        }
    }

    private suspend fun syncCategories() {
        val remote = api.getCategories()
        for (r in remote) {
            val local = categoryDao.findByServerId(r.id) ?: categoryDao.findByName(r.name)
            if (local == null) {
                categoryDao.insert(CategoryEntity(name = r.name, serverId = r.id))
            } else if (local.serverId != r.id) {
                categoryDao.setServerId(local.id, r.id)
            }
        }
        val remoteNames = remote.map { it.name }.toSet()
        for (c in categoryDao.getAll()) {
            if (c.serverId == null && c.name !in remoteNames) {
                categoryDao.setServerId(c.id, api.createCategory(CategoryRequest(c.name)).id)
            }
        }
    }

    private suspend fun pushPendingDeletes() {
        for (p in pendingDeleteDao.getAll()) {
            val response = api.deleteNote(p.serverId)
            if (response.isSuccessful || response.code() == 404) pendingDeleteDao.remove(p.serverId)
        }
    }

    /** Sends one locally changed note: POST when it has no server id yet, otherwise PUT. */
    private suspend fun pushNote(note: NoteEntity) {
        val serverCategory = note.categoryId?.let { categoryDao.findById(it)?.serverId }
        if (note.categoryId != null && serverCategory == null) return // category not uploaded yet
        val request = NoteRequest(
            categoryId = serverCategory,
            title = note.title,
            content = note.content,
            isFavorite = note.isFavorite,
            isDeleted = note.isDeleted,
            createdAt = note.createdAt,
            updatedAt = note.updatedAt
        )
        val serverId = note.serverId
        if (serverId == null) {
            noteDao.markSynced(note.id, api.createNote(request).id)
        } else {
            try {
                api.updateNote(serverId, request)
                noteDao.markSynced(note.id, serverId)
            } catch (e: HttpException) {
                if (e.code() != 404) throw e
                // the note was deleted on another device: upload it again
                noteDao.markSynced(note.id, api.createNote(request).id)
            }
        }
    }

    private suspend fun pullNotes(userId: Long) {
        val remote = api.getNotes(includeDeleted = true)
        val remoteIds = HashSet<Long>()
        for (r in remote) {
            remoteIds.add(r.id)
            val localCategory = r.categoryId?.let { categoryDao.findByServerId(it)?.id }
            val local = noteDao.findByServerId(r.id, userId)
            if (local == null) {
                noteDao.insert(r.toEntity(userId, localCategory))
            } else if (!local.dirty && local.differsFrom(r, localCategory)) {
                noteDao.applyServerState(
                    local.id, localCategory, r.title, r.content,
                    r.isFavorite, r.isDeleted, r.createdAt, r.updatedAt
                )
            }
        }
        // notes removed on another device disappear here too (unless they have unsent changes)
        for (n in noteDao.getSynced(userId)) {
            if (n.serverId !in remoteIds && !n.dirty) noteDao.deleteById(n.id)
        }
    }

    private fun NoteDto.toEntity(userId: Long, categoryId: Long?) = NoteEntity(
        userId = userId, categoryId = categoryId, title = title, content = content,
        isFavorite = isFavorite, isDeleted = isDeleted, createdAt = createdAt, updatedAt = updatedAt,
        serverId = id, dirty = false
    )

    private fun NoteEntity.differsFrom(r: NoteDto, localCategory: Long?) =
        categoryId != localCategory || title != r.title || content != r.content ||
            isFavorite != r.isFavorite || isDeleted != r.isDeleted ||
            createdAt != r.createdAt || updatedAt != r.updatedAt

    /** Background push of one note right after a local change. */
    private fun pushLater(noteId: Long) {
        if (session.token == null) return
        scope.launch {
            syncMutex.withLock {
                guarded {
                    val note = noteDao.getRawById(noteId) ?: return@guarded
                    if (note.dirty) pushNote(note)
                }
            }
        }
    }

    private fun syncCategoriesLater() {
        if (session.token == null) return
        scope.launch { syncMutex.withLock { guarded { syncCategories() } } }
    }

    /** Text of the server error ("detail"), or null if the response has no readable one. */
    @Suppress("DEPRECATION")
    private fun serverMessage(e: HttpException): String? = try {
        val detail = JsonParser().parse(e.response()?.errorBody()?.string() ?: "")
            .asJsonObject.get("detail")
        when {
            detail == null -> null
            detail.isJsonPrimitive -> detail.asString
            detail.isJsonArray -> detail.asJsonArray.firstOrNull()?.asJsonObject?.get("msg")?.asString
            else -> null
        }
    } catch (ex: Exception) {
        null
    }

    // ---------- Users ----------

    /** Creates or refreshes the local copy of an account (the hash allows offline login). */
    private suspend fun upsertLocalUser(name: String, email: String, password: String): Long {
        val existing = userDao.findByEmail(email)
        return if (existing == null) {
            userDao.insert(UserEntity(name = name, email = email, passwordHash = PasswordHasher.hash(password)))
        } else {
            userDao.updateName(existing.id, name)
            userDao.updatePasswordHash(existing.id, PasswordHasher.hash(password))
            existing.id
        }
    }

    suspend fun register(name: String, email: String, password: String): Result<Long> {
        val cleanEmail = email.trim().lowercase()
        if (name.isBlank() || cleanEmail.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Всі поля є обов'язковими."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Пароль має містити щонайменше 6 символів."))
        }
        return try {
            api.register(RegisterRequest(name.trim(), cleanEmail, password))
            Result.success(upsertLocalUser(name.trim(), cleanEmail, password))
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            // the server answered and refused: do not create a second, local-only account
            Result.failure(IllegalArgumentException(serverMessage(e) ?: "Сервер відхилив реєстрацію (${e.code()})."))
        } catch (e: Exception) {
            // server unreachable: offline account, uploaded on the first successful online login
            if (userDao.findByEmail(cleanEmail) != null) {
                Result.failure(IllegalArgumentException("Користувач з таким email вже існує."))
            } else {
                Result.success(upsertLocalUser(name.trim(), cleanEmail, password))
            }
        }
    }

    suspend fun login(email: String, password: String): Result<UserEntity> {
        val cleanEmail = email.trim().lowercase()
        return try {
            val res = api.login(LoginRequest(cleanEmail, password))
            session.token = res.accessToken
            val localId = upsertLocalUser(res.name, res.email, password)
            val user = userDao.findById(localId)!!
            scope.launch { syncWithServer(user.id) }
            Result.success(user)
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            if (e.code() == 401) {
                val local = userDao.findByEmail(cleanEmail)
                if (local != null && PasswordHasher.verify(password, local.passwordHash)) {
                    promoteOfflineAccount(local, password)
                    Result.success(local)
                } else {
                    Result.failure(IllegalArgumentException("Невірний email або пароль!"))
                }
            } else {
                Result.failure(IllegalArgumentException(serverMessage(e) ?: "Помилка сервера (${e.code()})."))
            }
        } catch (e: Exception) {
            val user = userDao.findByEmail(cleanEmail)
                ?: return Result.failure(IllegalArgumentException("Невірний email, пароль або сервер недоступний!"))
            if (PasswordHasher.verify(password, user.passwordHash)) {
                Result.success(user)
            } else {
                Result.failure(IllegalArgumentException("Невірний email або пароль!"))
            }
        }
    }

    /** An account created offline is registered on the server once the server is reachable. */
    private suspend fun promoteOfflineAccount(user: UserEntity, password: String) {
        try {
            api.register(RegisterRequest(user.name, user.email, password))
            session.token = api.login(LoginRequest(user.email, password)).accessToken
            scope.launch { syncWithServer(user.id) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // email already taken with another password, or server unreachable: stay offline
        }
    }

    suspend fun getUser(id: Long): UserEntity? = userDao.findById(id)

    suspend fun updateProfileName(userId: Long, newName: String): Result<Unit> {
        if (newName.isBlank()) {
            return Result.failure(IllegalArgumentException("Ім'я користувача не може бути порожнім."))
        }
        userDao.updateName(userId, newName)
        if (session.token != null) {
            try {
                api.updateProfile(ProfileRequest(newName))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // offline: the name is changed on this device only
            }
        }
        return Result.success(Unit)
    }

    suspend fun changePassword(userId: Long, currentPassword: String, newPassword: String): Result<Unit> {
        val user = userDao.findById(userId)
            ?: return Result.failure(IllegalArgumentException("Користувача не знайдено."))
        if (!PasswordHasher.verify(currentPassword, user.passwordHash)) {
            return Result.failure(IllegalArgumentException("Неправильний поточний пароль."))
        }
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("Пароль має містити щонайменше 6 символів."))
        }
        if (session.token != null) {
            try {
                val response = api.changePassword(PasswordChangeRequest(currentPassword, newPassword))
                if (!response.isSuccessful) {
                    return Result.failure(IllegalArgumentException("Сервер не прийняв новий пароль (${response.code()})."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                return Result.failure(IllegalArgumentException(serverMessage(e) ?: "Сервер не прийняв новий пароль."))
            } catch (e: Exception) {
                // offline: changed on this device only
            }
        }
        userDao.updatePasswordHash(userId, PasswordHasher.hash(newPassword))
        return Result.success(Unit)
    }

    // ---------- Categories ----------

    fun getAllCategories(): Flow<List<CategoryEntity>> = categoryDao.getAllCategories()

    suspend fun addCategory(name: String): Result<Unit> {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return Result.failure(IllegalArgumentException("Назва категорії не може бути порожньою."))
        if (categoryDao.findByName(trimmed) == null) {
            categoryDao.insert(CategoryEntity(name = trimmed))
            syncCategoriesLater()
        }
        return Result.success(Unit)
    }

    suspend fun deleteCategory(categoryId: Long) {
        val category = categoryDao.findById(categoryId) ?: return
        categoryDao.delete(categoryId) // notes of the category keep existing: FK SET_NULL
        val serverId = category.serverId
        if (serverId != null && session.token != null) {
            scope.launch { guarded { api.deleteCategory(serverId) } }
        }
    }

    // ---------- Notes ----------

    fun getAllNotes(userId: Long): Flow<List<NoteUi>> =
        noteDao.getAllNotesByUser(userId).map { list -> list.map { it.toUi() } }

    fun getNotesByCategory(userId: Long, categoryId: Long): Flow<List<NoteUi>> =
        noteDao.getNotesByCategory(userId, categoryId).map { list -> list.map { it.toUi() } }

    fun searchNotes(userId: Long, query: String, categoryId: Long?): Flow<List<NoteUi>> =
        noteDao.searchNotes(userId, query, categoryId).map { list -> list.map { it.toUi() } }

    suspend fun getNote(noteId: Long): NoteUi? = noteDao.getNoteById(noteId)?.toUi()

    suspend fun addNote(
        userId: Long,
        title: String,
        content: String,
        categoryId: Long?
    ): Result<Long> {
        val actualTitle = if (title.isBlank()) "Нова нотатка" else title.trim()
        val now = System.currentTimeMillis()

        return try {
            var targetUserId = userId
            if (targetUserId == -1L || userDao.findById(targetUserId) == null) {
                targetUserId = userDao.insert(
                    UserEntity(
                        name = "Користувач",
                        email = "user_${System.currentTimeMillis()}@notes.app",
                        passwordHash = "pass"
                    )
                )
            }

            val noteId = noteDao.insert(
                NoteEntity(
                    userId = targetUserId,
                    categoryId = categoryId,
                    title = actualTitle,
                    content = content,
                    isFavorite = false,
                    isDeleted = false,
                    createdAt = now,
                    updatedAt = now,
                    dirty = true
                )
            )
            pushLater(noteId)
            Result.success(noteId)
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("Не вдалося зберегти нотатку: ${e.message}"))
        }
    }

    suspend fun updateNote(
        noteId: Long,
        userId: Long,
        title: String,
        content: String,
        categoryId: Long?
    ): Result<Unit> {
        val actualTitle = if (title.isBlank()) "Без заголовка" else title.trim()
        val now = System.currentTimeMillis()

        return try {
            noteDao.updateNote(noteId, userId, actualTitle, content, categoryId, now) // also sets dirty
            pushLater(noteId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("Не вдалося оновити нотатку: ${e.message}"))
        }
    }

    suspend fun toggleFavorite(noteId: Long, userId: Long, isFavorite: Boolean) {
        noteDao.toggleFavorite(noteId, userId, isFavorite)
        pushLater(noteId)
    }

    suspend fun setDeleted(noteId: Long, userId: Long, isDeleted: Boolean) {
        noteDao.setDeleted(noteId, userId, isDeleted)
        pushLater(noteId)
    }

    suspend fun deleteNotePermanently(noteId: Long, userId: Long) {
        val serverId = noteDao.getRawById(noteId)?.serverId
        noteDao.deleteNotePermanently(noteId, userId)
        if (serverId != null) {
            pendingDeleteDao.insert(PendingDeleteEntity(serverId))
            if (session.token != null) {
                scope.launch { syncMutex.withLock { guarded { pushPendingDeletes() } } }
            }
        }
    }

    private fun NoteEntity.toUi() = NoteUi(
        id = id,
        categoryId = categoryId,
        title = title,
        content = content,
        isFavorite = isFavorite,
        isDeleted = isDeleted,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}
