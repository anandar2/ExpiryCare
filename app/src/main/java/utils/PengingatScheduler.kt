package com.example.expirycare.utils

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.WorkManager
import java.util.Calendar

object PengingatScheduler {

    private const val REQUEST_CODE = 7001

    private fun buatPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, PengingatReceiver::class.java)
        return PendingIntent.getBroadcast(
            context, REQUEST_CODE, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    /** Apakah HP mengizinkan alarm tepat waktu (Android 12+ butuh izin khusus). */
    fun bisaTepatWaktu(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return am.canScheduleExactAlarms()
    }

    fun jadwalkan(context: Context) {
        val app = context.applicationContext

        // Matikan jadwal WorkManager lama agar tidak ada notifikasi ganda
        WorkManager.getInstance(app).cancelUniqueWork("pengingat_harian")

        val am = app.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = buatPendingIntent(app)
        val pengaturan = PengaturanManager(app)

        if (!pengaturan.isNotifAktif()) {
            am.cancel(pi)
            return
        }

        val sekarang = System.currentTimeMillis()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, pengaturan.getJam())
            set(Calendar.MINUTE, pengaturan.getMenit())
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= sekarang + 1000) add(Calendar.DAY_OF_MONTH, 1)
        }

        if (bisaTepatWaktu(app)) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, target.timeInMillis, pi)
        } else {
            // Tanpa izin: tetap jalan, tapi waktunya bisa bergeser
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, target.timeInMillis, pi)
        }
    }
}