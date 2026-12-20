package com.example.expirycare.ui

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.expirycare.MainActivity
import com.example.expirycare.database.DatabaseHelper
import com.example.expirycare.databinding.ActivityLoginBinding
import com.example.expirycare.utils.HashUtil
import com.example.expirycare.utils.SessionManager

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var db: DatabaseHelper
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DatabaseHelper(this)
        session = SessionManager(this)

        binding.btnLogin.setOnClickListener { prosesLogin() }
        binding.tvKeRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun prosesLogin() {
        val email = binding.etEmail.text.toString().trim().lowercase()
        val password = binding.etPassword.text.toString()

        binding.tilEmail.error = null
        binding.tilPassword.error = null

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Format email tidak valid"
            return
        }
        if (password.isEmpty()) {
            binding.tilPassword.error = "Kata sandi wajib diisi"
            return
        }

        val user = db.login(email, HashUtil.sha256(password))
        if (user != null) {
            session.saveLogin(user)
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        } else {
            Toast.makeText(this, "Email atau kata sandi salah", Toast.LENGTH_SHORT).show()
        }
    }
}