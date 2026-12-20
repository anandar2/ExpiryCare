package com.example.expirycare.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

enum class StatusProduk(val label: String) {
    AMAN("Aman"),
    HAMPIR("Hampir Kedaluwarsa"),
    KEDALUWARSA("Kedaluwarsa")
}

object StatusUtil {

    /** Batas hari "hampir kedaluwarsa". Diatur dari Pengaturan, bawaan 14 hari. */
    var batasHampir: Int = 14

    /** Selisih hari antara hari ini dan tanggal kedaluwarsa (negatif = sudah lewat). */
    fun selisihHari(tanggal: String): Long {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val target = format.parse(tanggal) ?: return 0
        val hariIni = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time
        return TimeUnit.MILLISECONDS.toDays(target.time - hariIni.time)
    }

    fun hitungStatus(tanggal: String): StatusProduk {
        val selisih = selisihHari(tanggal)
        return when {
            selisih < 0 -> StatusProduk.KEDALUWARSA
            selisih <= batasHampir -> StatusProduk.HAMPIR
            else -> StatusProduk.AMAN
        }
    }

    fun teksSisa(tanggal: String): String {
        val s = selisihHari(tanggal)
        return when {
            s < 0 -> "Lewat ${-s} hari"
            s == 0L -> "Hari ini"
            else -> "$s hari lagi"
        }
    }
}