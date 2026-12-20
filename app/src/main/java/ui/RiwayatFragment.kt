package com.example.expirycare.ui

import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.expirycare.R
import com.example.expirycare.adapter.RiwayatAdapter
import com.example.expirycare.database.DatabaseHelper
import com.example.expirycare.databinding.FragmentRiwayatBinding
import com.example.expirycare.databinding.SheetRiwayatBinding
import com.example.expirycare.model.RiwayatProduk
import com.example.expirycare.utils.SessionManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import java.io.File
import kotlin.math.roundToInt

class RiwayatFragment : Fragment() {

    private var _binding: FragmentRiwayatBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: DatabaseHelper
    private lateinit var session: SessionManager

    private var semua: List<RiwayatProduk> = emptyList()
    private var filterJenis: String? = null   // null = semua

    private val adapter = RiwayatAdapter(onItemClick = { r -> tampilkanPilihan(r) })

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRiwayatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = DatabaseHelper(requireContext())
        session = SessionManager(requireContext())

        binding.rvRiwayat.layoutManager = LinearLayoutManager(requireContext())
        binding.rvRiwayat.adapter = adapter

        binding.chipGroupRiwayat.setOnCheckedStateChangeListener { _, ids ->
            filterJenis = when (ids.firstOrNull()) {
                R.id.chipDigunakan -> "DIGUNAKAN"
                R.id.chipDibuang -> "DIBUANG"
                else -> null
            }
            terapkanFilter()
        }
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) muatData()
    }

    private fun muatData() {
        semua = db.getRiwayat(session.getId())

        val digunakan = semua.count { it.jenis == "DIGUNAKAN" }
        val dibuang = semua.count { it.jenis == "DIBUANG" }
        val total = semua.size
        val persen = if (total == 0) 0 else (dibuang * 100f / total).roundToInt()

        binding.tvJumlahDigunakan.text = digunakan.toString()
        binding.tvJumlahDibuang.text = dibuang.toString()
        binding.tvPersenBuang.text = "$persen%"

        terapkanFilter()
    }

    private fun terapkanFilter() {
        val hasil = if (filterJenis == null) semua else semua.filter { it.jenis == filterJenis }
        adapter.setData(hasil)
        binding.tvKosong.visibility = if (hasil.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun tampilkanPilihan(r: RiwayatProduk) {
        val ctx = requireContext()
        val sheet = BottomSheetDialog(ctx)
        val b = SheetRiwayatBinding.inflate(layoutInflater)

        b.tvSheetNama.text = r.namaProduk
        b.tvSheetInfo.text = r.tanggal

        val digunakan = r.jenis == "DIGUNAKAN"
        b.tvSheetJenis.text = if (digunakan) "Digunakan" else "Dibuang"
        b.tvSheetJenis.background = GradientDrawable().apply {
            cornerRadius = 40f
            setColor(
                ContextCompat.getColor(
                    ctx, if (digunakan) R.color.status_aman else R.color.status_hampir
                )
            )
        }

        val adaFoto = r.fotoProduk != null && File(r.fotoProduk).exists()
        if (adaFoto) {
            b.ivSheetFoto.scaleType = ImageView.ScaleType.CENTER_CROP
            Glide.with(ctx).load(r.fotoProduk).centerCrop().into(b.ivSheetFoto)
        } else {
            b.ivSheetFoto.scaleType = ImageView.ScaleType.CENTER
            b.ivSheetFoto.setImageResource(R.drawable.ic_field_produk)
        }

        b.btnSheetKembalikan.setOnClickListener {
            sheet.dismiss()
            kembalikan(r)
        }
        b.btnSheetHapus.setOnClickListener {
            sheet.dismiss()
            konfirmasiHapus(r)
        }

        sheet.setContentView(b.root)
        sheet.show()
    }

    private fun kembalikan(r: RiwayatProduk) {
        if (db.kembalikanKeDaftar(r)) {
            Toast.makeText(requireContext(), "Produk dikembalikan ke daftar", Toast.LENGTH_SHORT).show()
            muatData()
        } else {
            Toast.makeText(
                requireContext(), "Data produk tidak lengkap, tidak bisa dikembalikan",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun konfirmasiHapus(r: RiwayatProduk) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus catatan?")
            .setMessage("Catatan riwayat ${r.namaProduk} akan dihapus.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                db.hapusRiwayat(r.idRiwayat)
                Toast.makeText(requireContext(), "Catatan dihapus", Toast.LENGTH_SHORT).show()
                muatData()
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}