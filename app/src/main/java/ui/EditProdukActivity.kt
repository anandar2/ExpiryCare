package com.example.expirycare.ui

import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.example.expirycare.database.DatabaseHelper
import com.example.expirycare.databinding.ActivityEditProdukBinding
import com.example.expirycare.model.Kategori
import com.example.expirycare.model.Produk
import com.example.expirycare.utils.FotoUtil
import com.google.android.material.datepicker.MaterialDatePicker
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class EditProdukActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "id_produk"
    }

    private lateinit var binding: ActivityEditProdukBinding
    private lateinit var db: DatabaseHelper
    private lateinit var produk: Produk
    private var daftarKategori: List<Kategori> = emptyList()

    private var kategoriDipilih: Kategori? = null
    private var tanggalDipilih: String = ""
    private var fotoBaruUri: Uri? = null

    private val pilihFoto =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                fotoBaruUri = uri
                Glide.with(this).load(uri).centerCrop().into(binding.ivFoto)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityEditProdukBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        db = DatabaseHelper(this)

        val id = intent.getIntExtra(EXTRA_ID, -1)
        val hasil = db.getProdukById(id)
        if (hasil == null) {
            Toast.makeText(this, "Produk tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        produk = hasil

        isiForm()

        binding.btnPilihFoto.setOnClickListener { pilihFoto.launch("image/*") }
        binding.etTanggal.setOnClickListener { tampilkanKalender() }
        binding.btnSimpan.setOnClickListener { simpan() }
        binding.btnHapus.setOnClickListener { konfirmasiHapus() }
        binding.btnDigunakan.setOnClickListener { selesaikan("DIGUNAKAN", "digunakan") }
        binding.btnDibuang.setOnClickListener { selesaikan("DIBUANG", "dibuang") }
    }

    private fun isiForm() {
        binding.etNamaProduk.setText(produk.namaProduk)
        binding.etJumlah.setText(produk.jumlah.toString())
        binding.etLokasi.setText(produk.lokasiPenyimpanan)

        tanggalDipilih = produk.tanggalKedaluwarsa
        binding.etTanggal.setText(tanggalDipilih)

        if (produk.fotoProduk != null) {
            Glide.with(this).load(produk.fotoProduk).centerCrop().into(binding.ivFoto)
        }

        daftarKategori = db.getAllKategori()
        kategoriDipilih = daftarKategori.firstOrNull { it.idKategori == produk.idKategori }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            daftarKategori.map { it.namaKategori }
        )
        binding.actKategori.setText(produk.namaKategori, false)
        binding.actKategori.setAdapter(adapter)
        binding.actKategori.setOnItemClickListener { _, _, position, _ ->
            kategoriDipilih = daftarKategori[position]
        }
    }

    private fun tampilkanKalender() {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        format.timeZone = TimeZone.getTimeZone("UTC")

        val awal = try {
            format.parse(tanggalDipilih)?.time
        } catch (e: Exception) {
            null
        }

        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Tanggal kedaluwarsa")
            .setSelection(awal ?: MaterialDatePicker.todayInUtcMilliseconds())
            .build()
        picker.addOnPositiveButtonClickListener { millis ->
            tanggalDipilih = format.format(Date(millis))
            binding.etTanggal.setText(tanggalDipilih)
        }
        picker.show(supportFragmentManager, "date_picker")
    }

    private fun simpan() {
        val nama = binding.etNamaProduk.text.toString().trim()
        val jumlah = binding.etJumlah.text.toString().toIntOrNull() ?: 0
        val lokasi = binding.etLokasi.text.toString().trim()

        if (nama.isEmpty()) {
            binding.etNamaProduk.error = "Nama produk wajib diisi"
            return
        }
        if (jumlah < 1) {
            binding.etJumlah.error = "Jumlah minimal 1"
            return
        }

        val pathFoto = fotoBaruUri?.let { FotoUtil.salinKeInternal(this, it) } ?: produk.fotoProduk

        val diperbarui = produk.copy(
            idKategori = kategoriDipilih?.idKategori ?: produk.idKategori,
            namaProduk = nama,
            fotoProduk = pathFoto,
            tanggalKedaluwarsa = tanggalDipilih,
            jumlah = jumlah,
            lokasiPenyimpanan = lokasi
        )

        if (db.updateProduk(diperbarui) > 0) {
            Toast.makeText(this, "Perubahan disimpan", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Gagal menyimpan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun konfirmasiHapus() {
        AlertDialog.Builder(this)
            .setTitle("Hapus produk?")
            .setMessage("${produk.namaProduk} akan dihapus dari daftar.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                db.hapusProduk(produk.idProduk)
                Toast.makeText(this, "Produk dihapus", Toast.LENGTH_SHORT).show()
                finish()
            }
            .show()
    }

    private fun selesaikan(jenis: String, kataKerja: String) {
        AlertDialog.Builder(this)
            .setTitle("Tandai $kataKerja?")
            .setMessage("${produk.namaProduk} akan dipindahkan ke Riwayat.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Ya") { _, _ ->
                if (db.selesaikanProduk(produk, jenis)) {
                    Toast.makeText(this, "Dipindahkan ke Riwayat", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "Gagal memproses", Toast.LENGTH_SHORT).show()
                }
            }
            .show()
    }
}