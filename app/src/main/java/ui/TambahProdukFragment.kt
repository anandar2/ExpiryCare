package com.example.expirycare.ui

import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.example.expirycare.R
import com.example.expirycare.database.DatabaseHelper
import com.example.expirycare.databinding.FragmentTambahProdukBinding
import com.example.expirycare.model.Kategori
import com.example.expirycare.model.Produk
import com.example.expirycare.utils.FotoUtil
import com.example.expirycare.utils.SessionManager
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.datepicker.MaterialDatePicker
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class TambahProdukFragment : Fragment() {

    private var _binding: FragmentTambahProdukBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: DatabaseHelper
    private lateinit var session: SessionManager
    private var daftarKategori: List<Kategori> = emptyList()

    private var kategoriDipilih: Kategori? = null
    private var tanggalDipilih: String? = null   // format yyyy-MM-dd
    private var fotoUri: Uri? = null

    private val pilihFoto =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                fotoUri = uri
                Glide.with(this).load(uri).centerCrop().into(binding.ivFoto)
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTambahProdukBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = DatabaseHelper(requireContext())
        session = SessionManager(requireContext())

        // Dropdown kategori
        daftarKategori = db.getAllKategori()
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_list_item_1,
            daftarKategori.map { it.namaKategori }
        )
        binding.actKategori.setAdapter(adapter)
        binding.actKategori.setOnItemClickListener { _, _, position, _ ->
            kategoriDipilih = daftarKategori[position]
            binding.tilKategori.error = null
        }

        binding.btnPilihFoto.setOnClickListener { pilihFoto.launch("image/*") }
        binding.etTanggal.setOnClickListener { tampilkanKalender() }
        binding.btnSimpan.setOnClickListener { simpan() }
    }

    private fun tampilkanKalender() {
        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Tanggal kedaluwarsa")
            .build()
        picker.addOnPositiveButtonClickListener { millis ->
            // MaterialDatePicker memakai UTC
            val format = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            format.timeZone = TimeZone.getTimeZone("UTC")
            tanggalDipilih = format.format(Date(millis))
            binding.etTanggal.setText(tanggalDipilih)
            binding.tilTanggal.error = null
        }
        picker.show(parentFragmentManager, "date_picker")
    }

    private fun simpan() {
        val nama = binding.etNamaProduk.text.toString().trim()
        val jumlah = binding.etJumlah.text.toString().toIntOrNull() ?: 0
        val lokasi = binding.etLokasi.text.toString().trim()

        if (nama.isEmpty()) {
            binding.etNamaProduk.error = "Nama produk wajib diisi"
            return
        }
        if (kategoriDipilih == null) {
            binding.tilKategori.error = "Pilih kategori"
            return
        }
        if (tanggalDipilih == null) {
            binding.tilTanggal.error = "Pilih tanggal kedaluwarsa"
            return
        }
        if (jumlah < 1) {
            binding.etJumlah.error = "Jumlah minimal 1"
            return
        }

        val pathFoto = fotoUri?.let { FotoUtil.salinKeInternal(requireContext(), it) }
        val hasil = db.tambahProduk(
            Produk(
                idPengguna = session.getId(),
                idKategori = kategoriDipilih!!.idKategori,
                namaProduk = nama,
                fotoProduk = pathFoto,
                tanggalKedaluwarsa = tanggalDipilih!!,
                jumlah = jumlah,
                lokasiPenyimpanan = lokasi
            )
        )

        if (hasil == -1L) {
            Toast.makeText(requireContext(), "Gagal menyimpan produk", Toast.LENGTH_SHORT).show()
            return
        }

        Toast.makeText(requireContext(), "Produk disimpan", Toast.LENGTH_SHORT).show()
        Log.d("DB_TEST", "Produk: ${db.getSemuaProduk(session.getId()).map { it.namaProduk }}")
        val status = com.example.expirycare.utils.StatusUtil.hitungStatus(tanggalDipilih!!)
        if (status != com.example.expirycare.utils.StatusProduk.AMAN) {
            val sisa = com.example.expirycare.utils.StatusUtil.teksSisa(tanggalDipilih!!)
            val kata = if (status == com.example.expirycare.utils.StatusProduk.HAMPIR)
                "hampir kedaluwarsa ($sisa)" else "sudah kedaluwarsa ($sisa)"
            com.example.expirycare.utils.NotifikasiHelper.kirim(
                requireContext(), 2000 + hasil.toInt() % 1000,
                "Pengingat ExpiryCare", "$nama $kata."
            )
        }
        requireActivity().findViewById<BottomNavigationView>(R.id.bottomNav)
            .selectedItemId = R.id.nav_produk
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}