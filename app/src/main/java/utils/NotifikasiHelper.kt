package com.example.expirycare.utils

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.expirycare.MainActivity
import com.example.expirycare.model.Produk

object NotifikasiHelper {

    const val CHANNEL_ID = "expirycare_pengingat_v2"
    private const val MAKS_NAMA = 6

    /**
     * Mengirim pengingat berisi nama produk.
     * [hanya] = null berarti kedaluwarsa dan hampir kedaluwarsa digabung.
     * Mengembalikan false kalau tidak ada produk yang perlu diingatkan.
     */
    fun kirimPengingat(
        context: Context,
        idNotif: Int,
        produk: List<Produk>,
        hanya: StatusProduk? = null
    ): Boolean {
        val kedaluwarsa = if (hanya == null || hanya == StatusProduk.KEDALUWARSA)
            produk.filter { StatusUtil.hitungStatus(it.tanggalKedaluwarsa) == StatusProduk.KEDALUWARSA }
        else emptyList()
        val hampir = if (hanya == null || hanya == StatusProduk.HAMPIR)
            produk.filter { StatusUtil.hitungStatus(it.tanggalKedaluwarsa) == StatusProduk.HAMPIR }
        else emptyList()

        if (kedaluwarsa.isEmpty() && hampir.isEmpty()) return false

        val ringkas = buildString {
            if (kedaluwarsa.isNotEmpty()) append("${kedaluwarsa.size} sudah kedaluwarsa. ")
            if (hampir.isNotEmpty()) append("${hampir.size} hampir kedaluwarsa.")
        }.trim()

        val urut = kedaluwarsa + hampir
        val detail = buildString {
            urut.take(MAKS_NAMA).forEachIndexed { i, p ->
                if (i > 0) append("\n")
                append("• ${p.namaProduk}: ${StatusUtil.teksSisa(p.tanggalKedaluwarsa)}")
            }
            if (urut.size > MAKS_NAMA) append("\n+${urut.size - MAKS_NAMA} produk lainnya")
        }

        kirim(context, idNotif, "Pengingat ExpiryCare", ringkas, detail)
        return true
    }

    fun kirim(
        context: Context,
        idNotif: Int,
        judul: String,
        isi: String,
        detail: String = isi
    ) {
        buatChannel(context)

        val punyaIzin = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    context, Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
        if (!punyaIzin) return

        val pending = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(judul)
            .setContentText(isi)
            .setStyle(NotificationCompat.BigTextStyle().bigText(detail))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(idNotif, notif)
        } catch (e: SecurityException) {
            // izin ditolak, abaikan
        }
    }

    private fun buatChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "Pengingat Kedaluwarsa", NotificationManager.IMPORTANCE_HIGH
            ).apply { description = "Pengingat produk yang hampir atau sudah kedaluwarsa" }
            context.getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }
}