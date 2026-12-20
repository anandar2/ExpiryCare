package com.example.expirycare.utils

import android.content.Context
import com.example.expirycare.model.Pengguna

class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences("expirycare_session", Context.MODE_PRIVATE)

    fun saveLogin(p: Pengguna) {
        prefs.edit()
            .putBoolean("logged_in", true)
            .putInt("id", p.idPengguna)
            .putString("nama", p.nama)
            .putString("email", p.email)
            .apply()
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean("logged_in", false)
    fun getId(): Int = prefs.getInt("id", 0)
    fun getNama(): String = prefs.getString("nama", "") ?: ""
    fun getEmail(): String = prefs.getString("email", "") ?: ""

    fun updateNama(namaBaru: String) {
        prefs.edit().putString("nama", namaBaru).apply()
    }

    fun logout() {
        prefs.edit().clear().apply()
    }
}