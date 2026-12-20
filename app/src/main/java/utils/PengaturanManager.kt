package com.example.expirycare.utils

import android.content.Context

class PengaturanManager(context: Context) {

    private val prefs = context.getSharedPreferences("expirycare_pengaturan", Context.MODE_PRIVATE)

    fun isNotifAktif(): Boolean = prefs.getBoolean("notif_aktif", true)
    fun setNotifAktif(aktif: Boolean) = prefs.edit().putBoolean("notif_aktif", aktif).apply()

    fun getJam(): Int = prefs.getInt("jam", 8)
    fun getMenit(): Int = prefs.getInt("menit", 0)
    fun setWaktu(jam: Int, menit: Int) =
        prefs.edit().putInt("jam", jam).putInt("menit", menit).apply()

    fun isDarkMode(): Boolean = prefs.getBoolean("dark_mode", false)
    fun setDarkMode(aktif: Boolean) = prefs.edit().putBoolean("dark_mode", aktif).apply()

    fun getBatasHampir(): Int = prefs.getInt("batas_hampir", 14)
    fun setBatasHampir(hari: Int) = prefs.edit().putInt("batas_hampir", hari).apply()
}