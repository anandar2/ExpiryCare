package com.example.expirycare.ui

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.expirycare.R
import com.example.expirycare.adapter.ProdukAdapter
import com.example.expirycare.database.DatabaseHelper
import com.example.expirycare.databinding.FragmentBerandaBinding
import com.example.expirycare.utils.SessionManager
import com.example.expirycare.utils.StatusProduk
import com.example.expirycare.utils.StatusUtil
import com.google.android.material.card.MaterialCardView

class BerandaFragment : Fragment() {

    private var _binding: FragmentBerandaBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: DatabaseHelper
    private lateinit var session: SessionManager

    // Status yang sedang ditampilkan di daftar. null = belum dipilih pengguna
    private var statusDipilih: StatusProduk? = null

    private val adapter = ProdukAdapter(onItemClick = { produk ->
        val intent = Intent(requireContext(), EditProdukActivity::class.java)
        intent.putExtra(EditProdukActivity.EXTRA_ID, produk.idProduk)
        startActivity(intent)
    })

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBerandaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = DatabaseHelper(requireContext())
        session = SessionManager(requireContext())

        binding.rvPrioritas.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPrioritas.adapter = adapter

        binding.cardAman.setOnClickListener { pilihStatus(StatusProduk.AMAN) }
        binding.cardHampir.setOnClickListener { pilihStatus(StatusProduk.HAMPIR) }
        binding.cardKedaluwarsa.setOnClickListener { pilihStatus(StatusProduk.KEDALUWARSA) }
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) {
            binding.tvSapaan.text = "Halo, ${session.getNama()}!"
            muatData()
        }
    }

    private fun pilihStatus(status: StatusProduk) {
        statusDipilih = status
        muatData()
    }

    private fun muatData() {
        val semua = db.getSemuaProduk(session.getId())
        val perStatus = semua.groupBy { StatusUtil.hitungStatus(it.tanggalKedaluwarsa) }

        val jumlahAman = perStatus[StatusProduk.AMAN]?.size ?: 0
        val jumlahHampir = perStatus[StatusProduk.HAMPIR]?.size ?: 0
        val jumlahKedaluwarsa = perStatus[StatusProduk.KEDALUWARSA]?.size ?: 0

        binding.tvTotal.text = semua.size.toString()
        binding.tvAman.text = jumlahAman.toString()
        binding.tvHampir.text = jumlahHampir.toString()
        binding.tvKedaluwarsa.text = jumlahKedaluwarsa.toString()

        // Pilihan awal: yang paling mendesak
        val aktif = statusDipilih ?: when {
            jumlahKedaluwarsa > 0 -> StatusProduk.KEDALUWARSA
            jumlahHampir > 0 -> StatusProduk.HAMPIR
            else -> StatusProduk.AMAN
        }

        val daftar = perStatus[aktif] ?: emptyList()
        adapter.setData(daftar)

        val namaStatus = when (aktif) {
            StatusProduk.AMAN -> "AMAN"
            StatusProduk.HAMPIR -> "HAMPIR KEDALUWARSA"
            StatusProduk.KEDALUWARSA -> "KEDALUWARSA"
        }
        binding.tvJudulDaftar.text = "$namaStatus (${daftar.size})"

        binding.tvKosong.text = when {
            semua.isEmpty() -> "Belum ada produk. Tambahkan lewat menu Tambah."
            else -> "Tidak ada produk berstatus ${namaStatus.lowercase()}"
        }
        binding.tvKosong.visibility = if (daftar.isEmpty()) View.VISIBLE else View.GONE

        tandaiKartu(binding.cardAman, R.color.status_aman, aktif == StatusProduk.AMAN)
        tandaiKartu(binding.cardHampir, R.color.status_hampir, aktif == StatusProduk.HAMPIR)
        tandaiKartu(binding.cardKedaluwarsa, R.color.status_kedaluwarsa, aktif == StatusProduk.KEDALUWARSA)
    }

    /** Kartu terpilih: bingkai lebih tebal dan latar berwarna lembut. */
    private fun tandaiKartu(kartu: MaterialCardView, warnaRes: Int, terpilih: Boolean) {
        val warna = ContextCompat.getColor(requireContext(), warnaRes)
        kartu.strokeWidth = if (terpilih) 6 else 3
        kartu.setCardBackgroundColor(
            if (terpilih) Color.argb(40, Color.red(warna), Color.green(warna), Color.blue(warna))
            else Color.TRANSPARENT
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}