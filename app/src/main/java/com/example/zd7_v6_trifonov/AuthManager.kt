package com.example.zd7_v6_trifonov

import android.content.Context
import android.util.Patterns

class AuthManager(context: Context) {
    private val prefs = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    fun validateEmail(email: String): Boolean = Patterns.EMAIL_ADDRESS.matcher(email).matches()
    fun validateLogin(login: String): Boolean = login.trim().length >= 4
    fun validatePassword(password: String): Boolean = password.length >= 6

    fun saveUserSession(email: String, role: String) {
        prefs.edit().apply {
            putString("KEY_EMAIL", email)
            putString("KEY_ROLE", role)
            putBoolean("KEY_IS_LOGGED_IN", true)
            apply()
        }
    }

    fun getCurrentRole(): String? = prefs.getString("KEY_ROLE", null)
    fun isLoggedIn(): Boolean = prefs.getBoolean("KEY_IS_LOGGED_IN", false)
    fun logout() = prefs.edit().clear().apply()
}