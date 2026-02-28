package com.example.belajarandroid

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("myaqur_prefs", Context.MODE_PRIVATE)

    fun saveLoginStatus(isLoggedIn: Boolean) {
        prefs.edit().putBoolean("is_logged_in", isLoggedIn).apply()
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean("is_logged_in", false)

    fun markPopupShown(shown: Boolean) {
        prefs.edit().putBoolean("is_popup_shown", shown).apply()
    }

    fun isPopupShown(): Boolean = prefs.getBoolean("is_popup_shown", false)

    fun saveUser(username: String, level: String) {
        prefs.edit().putString("username", username).apply()
        prefs.edit().putString("level", level).apply()
    }

    fun getUsername(): String = prefs.getString("username", "") ?: ""

    fun getLevel(): String = prefs.getString("level", "") ?: ""

    fun logout() {
        // Gunakan clear agar semua data (login status, username, popup) terhapus
        prefs.edit().clear().apply()
    }
}