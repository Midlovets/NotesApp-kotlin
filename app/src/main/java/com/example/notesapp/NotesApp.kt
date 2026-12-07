package com.example.notesapp

import android.app.Application
import com.example.notesapp.data.AppDatabase
import com.example.notesapp.data.remote.RetrofitClient
import com.example.notesapp.data.repository.NotesRepository
import com.example.notesapp.data.repository.ReferenceRepository
import com.example.notesapp.util.SessionManager

class NotesApp : Application() {

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }

    val sessionManager: SessionManager by lazy { SessionManager(this) }

    val repository: NotesRepository by lazy {
        NotesRepository(
            userDao = database.userDao(),
            categoryDao = database.categoryDao(),
            noteDao = database.noteDao(),
            pendingDeleteDao = database.pendingDeleteDao(),
            session = sessionManager
        )
    }

    val referenceRepository: ReferenceRepository by lazy { ReferenceRepository() }

    override fun onCreate() {
        super.onCreate()
        RetrofitClient.tokenProvider = { sessionManager.token }
    }
}
