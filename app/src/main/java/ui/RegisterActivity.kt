package com.example.expirycare.ui

import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.expirycare.database.DatabaseHelper
import com.example.expirycare.databinding.ActivityRegisterBinding
import com.example.expirycare.model.Pengguna
import com.example.expirycare.utils.HashUtil

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var db: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DatabaseHelper(this)

        binding.btnDaftar.setOnClickListener { prosesRegistrasi() }
        binding.tvKeLogin.setOnClickListener { finish() }
    }

    private fun prosesRegistrasi() {
        val nama = binding.etNama.text.toString().trim()
        val email = binding.etEmail.text.toString().trim().lowercase()
        val password = binding.etPassword.text.toString()
        val konfirmasi = binding.etKonfirmasi.text.toString()

        binding.tilNama.error = null
        binding.tilEmail.error = null
        binding.tilPassword.error = null
        binding.tilKonfirmasi.error = null

        if (nama.isEmpty()) {
            binding.tilNama.error = "Nama wajib diisi"
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Format email tidak valid"
            return
        }
        if (password.length < 6) {
            binding.tilPassword.error = "Minimal 6 karakter"
            return
        }
        if (password != konfirmasi) {
            binding.tilKonfirmasi.error = "Kata sandi tidak sama"
            return
        }

        val hasil = db.registrasi(
            Pengguna(nama = nama, email = email, password = HashUtil.sha256(password))
        )
        if (hasil == -1L) {
            binding.tilEmail.error = "Email sudah terdaftar"
        } else {
            Toast.makeText(this, "Registrasi berhasil, silakan login", Toast.LENGTH_SHORT).show()
            finish()   // kembali ke halaman login
        }
    }
}