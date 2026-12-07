package com.example.notesapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.notesapp.ui.navigation.NotesNavHost
import com.example.notesapp.ui.theme.NotesAppTheme
import com.example.notesapp.ui.viewmodel.ViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as NotesApp
        val factory = ViewModelFactory(app.repository, app.referenceRepository, app.sessionManager)

        setContent {
            NotesAppTheme {
                NotesNavHost(
                    factory = factory,
                    sessionManager = app.sessionManager
                )
            }
        }
    }
}
