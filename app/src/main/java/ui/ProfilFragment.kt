package com.example.expirycare.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.expirycare.database.DatabaseHelper
import com.example.expirycare.databinding.FragmentProfilBinding
import com.example.expirycare.utils.SessionManager

class ProfilFragment : Fragment() {

    private var _binding: FragmentProfilBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: DatabaseHelper
    private lateinit var session: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfilBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = DatabaseHelper(requireContext())
        session = SessionManager(requireContext())

        tampilkanData()

        binding.btnEditNama.setOnClickListener { dialogEditNama() }
        binding.btnPengaturan.setOnClickListener {
            startActivity(Intent(requireContext(), PengaturanActivity::class.java))
        }
        binding.btnTentang.setOnClickListener { dialogTentang() }
        binding.btnLogout.setOnClickListener { konfirmasiLogout() }
    }

    private fun tampilkanData() {
        val nama = session.getNama()
        binding.tvNama.text = nama
        binding.tvEmail.text = session.getEmail()
        binding.tvInisial.text = nama.firstOrNull()?.uppercase() ?: "?"
    }

    private fun dialogEditNama() {
        val input = EditText(requireContext()).apply {
            setText(session.getNama())
            setSelection(text.length)
        }
        AlertDialog.Builder(requireContext())
            .setTitle("Edit Nama")
            .setView(input)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan") { _, _ ->
                val baru = input.text.toString().trim()
                if (baru.isEmpty()) {
                    Toast.makeText(requireContext(), "Nama tidak boleh kosong", Toast.LENGTH_SHORT).show()
                } else {
                    db.updateNama(session.getId(), baru)
                    session.updateNama(baru)
                    tampilkanData()
                    Toast.makeText(requireContext(), "Nama diperbarui", Toast.LENGTH_SHORT).show()
                }
            }
            .show()
    }

    private fun dialogTentang() {
        AlertDialog.Builder(requireContext())
            .setTitle("ExpiryCare")
            .setMessage(
                "Aplikasi pengingat kedaluwarsa produk.\n\n" +
                        "Versi 1.0\n" +
                        "Dibuat untuk tugas Pemrograman Mobile\n" +
                        "Universitas Muhammadiyah Kotabumi"
            )
            .setPositiveButton("Tutup", null)
            .show()
    }

    private fun konfirmasiLogout() {
        AlertDialog.Builder(requireContext())
            .setTitle("Logout?")
            .setMessage("Kamu akan keluar dari akun ini.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Logout") { _, _ ->
                session.logout()
                val intent = Intent(requireContext(), LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}