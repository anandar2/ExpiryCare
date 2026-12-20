package com.example.expirycare.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.expirycare.MainActivity
import com.example.expirycare.R
import com.example.expirycare.utils.SessionManager

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val session = SessionManager(this)
        Handler(Looper.getMainLooper()).postDelayed({
            val tujuan = if (session.isLoggedIn()) MainActivity::class.java
            else LoginActivity::class.java
            startActivity(Intent(this, tujuan))
            finish()
        }, 2000)
    }
}