package com.example.expirycare.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.expirycare.database.DatabaseHelper

class PengingatReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val session = SessionManager(context)
        val pengaturan = PengaturanManager(context)

        if (session.isLoggedIn() && pengaturan.isNotifAktif()) {
            val produk = DatabaseHelper(context).getSemuaProduk(session.getId())
            NotifikasiHelper.kirimPengingat(context, 1001, produk)
        }

        // Jadwalkan untuk hari berikutnya
        PengingatScheduler.jadwalkan(context)
    }
}