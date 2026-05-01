package com.example.glamzy.utilis

import android.content.Context

class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("glamzy_session", Context.MODE_PRIVATE)

    fun saveSession(userId: Int, userName: String, userRole: String) {
        prefs.edit().apply {
            putInt("USER_ID", userId)
            putString("USER_NAME", userName)
            putString("USER_ROLE", userRole)
            putBoolean("IS_LOGGED_IN", true)
            apply()
        }
    }

    fun getUserId(): Int = prefs.getInt("USER_ID", -1)
    fun getUserName(): String = prefs.getString("USER_NAME", "Guest") ?: "Guest"
    fun getUserRole(): String = prefs.getString("USER_ROLE", "customer") ?: "customer"
    fun isLoggedIn(): Boolean = prefs.getBoolean("IS_LOGGED_IN", false)
    fun clearSession() = prefs.edit().clear().apply()
}