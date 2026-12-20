package com.example.expirycare.utils

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import androidx.core.content.ContextCompat
import com.example.expirycare.databinding.ItemPilihanBinding
import com.example.expirycare.databinding.SheetPilihanBinding
import com.google.android.material.bottomsheet.BottomSheetDialog

data class OpsiPilihan(val nama: String, val keterangan: String, val aktif: Boolean)

object SheetUtil {

    /**
     * Menampilkan panel berisi daftar pilihan.
     * [teksTombolLain] bila diisi memunculkan tombol tambahan di bawah daftar.
     */
    fun tampilkanPilihan(
        context: Context,
        judul: String,
        sub: String,
        opsi: List<OpsiPilihan>,
        teksTombolLain: String? = null,
        onTombolLain: () -> Unit = {},
        onPilih: (Int) -> Unit
    ) {
        val sheet = BottomSheetDialog(context)
        val b = SheetPilihanBinding.inflate(LayoutInflater.from(context))
        b.tvPilihanJudul.text = judul
        b.tvPilihanSub.text = sub

        val primer = com.google.android.material.color.MaterialColors.getColor(
            b.root, androidx.appcompat.R.attr.colorPrimary
        )

        opsi.forEachIndexed { indeks, o ->
            val item = ItemPilihanBinding.inflate(LayoutInflater.from(context), b.wadahPilihan, false)
            item.tvPilihanNama.text = o.nama
            item.tvPilihanKet.text = o.keterangan
            if (o.aktif) {
                item.tvPilihanTanda.visibility = android.view.View.VISIBLE
                item.kartuPilihan.strokeColor = primer
                item.kartuPilihan.strokeWidth = 4
                item.kartuPilihan.setCardBackgroundColor(
                    Color.argb(30, Color.red(primer), Color.green(primer), Color.blue(primer))
                )
            }
            item.kartuPilihan.setOnClickListener {
                onPilih(indeks)
                sheet.dismiss()
            }
            b.wadahPilihan.addView(item.root)
        }

        if (teksTombolLain != null) {
            b.btnPilihanLain.visibility = android.view.View.VISIBLE
            b.btnPilihanLain.text = teksTombolLain
            b.btnPilihanLain.setOnClickListener {
                sheet.dismiss()
                onTombolLain()
            }
        }

        sheet.setContentView(b.root)
        sheet.show()
    }
}