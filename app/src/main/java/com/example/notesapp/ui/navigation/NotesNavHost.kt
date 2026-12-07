package com.example.notesapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.notesapp.ui.screens.HomeScreen
import com.example.notesapp.ui.screens.LoginScreen
import com.example.notesapp.ui.screens.NoteEditScreen
import com.example.notesapp.ui.screens.OnboardingScreen
import com.example.notesapp.ui.screens.ProfileScreen
import com.example.notesapp.ui.screens.RegisterScreen
import com.example.notesapp.ui.viewmodel.AuthViewModel
import com.example.notesapp.ui.viewmodel.NotesViewModel
import com.example.notesapp.ui.viewmodel.ViewModelFactory
import com.example.notesapp.util.SessionManager

object Routes {
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val PROFILE = "profile"
    const val NOTE_EDIT = "note_edit/{noteId}"
    fun noteEdit(noteId: Long) = "note_edit/$noteId"
    const val NEW_NOTE_ID = -1L
}

@Composable
fun NotesNavHost(
    factory: ViewModelFactory,
    sessionManager: SessionManager
) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel(factory = factory)
    val notesViewModel: NotesViewModel = viewModel(factory = factory)

    val startDestination = when {
        !sessionManager.hasCompletedOnboarding -> Routes.ONBOARDING
        sessionManager.isLoggedIn -> Routes.HOME
        else -> Routes.LOGIN
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onFinishOnboarding = {
                    sessionManager.hasCompletedOnboarding = true
                    val destination = if (sessionManager.isLoggedIn) Routes.HOME else Routes.LOGIN
                    navController.navigate(destination) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.LOGIN) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoggedIn = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
            )
        }
        composable(Routes.REGISTER) {
            RegisterScreen(
                authViewModel = authViewModel,
                onRegistered = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.HOME) {
            HomeScreen(
                notesViewModel = notesViewModel,
                userName = authViewModel.currentUserName,
                onOpenNote = { noteId -> navController.navigate(Routes.noteEdit(noteId)) },
                onAddNote = { navController.navigate(Routes.noteEdit(Routes.NEW_NOTE_ID)) },
                onOpenProfile = { navController.navigate(Routes.PROFILE) }
            )
        }
        composable(
            route = Routes.NOTE_EDIT,
            arguments = listOf(navArgument("noteId") { type = NavType.LongType })
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getLong("noteId") ?: Routes.NEW_NOTE_ID
            NoteEditScreen(
                noteId = if (noteId == Routes.NEW_NOTE_ID) null else noteId,
                notesViewModel = notesViewModel,
                onDone = { navController.popBackStack() }
            )
        }
        composable(Routes.PROFILE) {
            ProfileScreen(
                authViewModel = authViewModel,
                onLoggedOut = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
