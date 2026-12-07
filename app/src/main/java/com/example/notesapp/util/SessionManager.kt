package com.example.notesapp.util

import android.content.Context

class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("notes_session", Context.MODE_PRIVATE)

    var userId: Long
        get() = prefs.getLong(KEY_USER_ID, -1L)
        set(value) = prefs.edit().putLong(KEY_USER_ID, value).apply()

    var userName: String
        get() = prefs.getString(KEY_USER_NAME, "") ?: ""
        set(value) = prefs.edit().putString(KEY_USER_NAME, value).apply()

    /** JWT issued by the server; null while the user works offline. */
    var token: String?
        get() = prefs.getString(KEY_TOKEN, null)
        set(value) = prefs.edit().apply { if (value == null) remove(KEY_TOKEN) else putString(KEY_TOKEN, value) }.apply()

    var hasCompletedOnboarding: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDING, false)
        set(value) = prefs.edit().putBoolean(KEY_ONBOARDING, value).apply()

    val isLoggedIn: Boolean
        get() = userId != -1L

    fun login(userId: Long, userName: String) {
        this.userId = userId
        this.userName = userName
    }

    fun logout() {
        // the onboarding flag must survive logging out
        prefs.edit().remove(KEY_USER_ID).remove(KEY_USER_NAME).remove(KEY_TOKEN).apply()
    }

    companion object {
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_TOKEN = "access_token"
        private const val KEY_ONBOARDING = "has_completed_onboarding"
    }
}
