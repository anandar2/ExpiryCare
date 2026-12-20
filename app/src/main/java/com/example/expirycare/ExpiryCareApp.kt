package com.example.expirycare

import android.app.Application
import android.app.NotificationManager
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import com.example.expirycare.utils.PengaturanManager
import com.example.expirycare.utils.StatusUtil

class ExpiryCareApp : Application() {
    override fun onCreate() {
        super.onCreate()

        val pengaturan = PengaturanManager(this)

        AppCompatDelegate.setDefaultNightMode(
            if (pengaturan.isDarkMode()) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )

        StatusUtil.batasHampir = pengaturan.getBatasHampir()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java)
            nm.deleteNotificationChannel("uji_awal")
            nm.deleteNotificationChannel("uji_langsung")
        }
    }
}