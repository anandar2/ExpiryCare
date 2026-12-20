package com.example.expirycare.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.expirycare.adapter.ProdukAdapter
import com.example.expirycare.database.DatabaseHelper
import com.example.expirycare.databinding.FragmentDaftarProdukBinding
import com.example.expirycare.model.Produk
import com.example.expirycare.utils.SessionManager
import com.google.android.material.chip.Chip
import android.content.Intent

class DaftarProdukFragment : Fragment() {

    private var _binding: FragmentDaftarProdukBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: DatabaseHelper
    private lateinit var session: SessionManager
    private val adapter = ProdukAdapter(onItemClick = { produk ->
        val intent = Intent(requireContext(), EditProdukActivity::class.java)
        intent.putExtra(EditProdukActivity.EXTRA_ID, produk.idProduk)
        startActivity(intent)
    })

    private var semuaProduk: List<Produk> = emptyList()
    private var kategoriDipilih: Int = 0   // 0 = semua kategori

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDaftarProdukBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = DatabaseHelper(requireContext())
        session = SessionManager(requireContext())

        binding.rvProduk.layoutManager = LinearLayoutManager(requireContext())
        binding.rvProduk.adapter = adapter

        buatChipKategori()
        binding.etCari.doAfterTextChanged { terapkanFilter() }

        muatData()
    }

    private fun buatChipKategori() {
        val group = binding.chipGroup
        group.removeAllViews()

        fun tambahChip(label: String, idKategori: Int, terpilih: Boolean) {
            val chip = Chip(requireContext()).apply {
                text = label
                isCheckable = true
                isChecked = terpilih
                setOnClickListener {
                    kategoriDipilih = idKategori
                    terapkanFilter()
                }
            }
            group.addView(chip)
        }

        tambahChip("Semua", 0, true)
        db.getAllKategori().forEach { tambahChip(it.namaKategori, it.idKategori, false) }
    }

    private fun muatData() {
        semuaProduk = db.getSemuaProduk(session.getId())
        terapkanFilter()
    }

    private fun terapkanFilter() {
        val kata = binding.etCari.text.toString().trim().lowercase()
        val hasil = semuaProduk.filter {
            (kategoriDipilih == 0 || it.idKategori == kategoriDipilih) &&
                    it.namaProduk.lowercase().contains(kata)
        }
        adapter.setData(hasil)
        binding.tvKosong.visibility = if (hasil.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) muatData()
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}