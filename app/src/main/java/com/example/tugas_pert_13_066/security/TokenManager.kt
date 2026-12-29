package com.example.tugas_pert_13_066.security

import android.content.Context

class TokenManager(context: Context) {
    private val prefs = context.getSharedPreferences("auth_prefs_066", Context.MODE_PRIVATE)

    fun saveSession(token: String, username: String, role: String) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_USERNAME, username)
            .putString(KEY_ROLE, role)
            .apply()
    }

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)
    fun getUsername(): String? = prefs.getString(KEY_USERNAME, null)
    fun getRole(): String = prefs.getString(KEY_ROLE, "user") ?: "user"
    fun isLoggedIn(): Boolean = !getToken().isNullOrBlank()
    fun isAdmin(): Boolean = getRole() == "admin"

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val KEY_TOKEN = "jwt_token"
        private const val KEY_USERNAME = "username"
        private const val KEY_ROLE = "role"
    }
}