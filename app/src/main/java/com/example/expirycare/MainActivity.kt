package com.example.expirycare

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.expirycare.databinding.ActivityMainBinding
import com.example.expirycare.ui.BerandaFragment
import com.example.expirycare.ui.DaftarProdukFragment
import com.example.expirycare.ui.ProfilFragment
import com.example.expirycare.ui.RiwayatFragment
import com.example.expirycare.ui.TambahProdukFragment
import com.example.expirycare.utils.PengingatScheduler

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val mintaIzinNotif =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_beranda -> tampilkan(BerandaFragment())
                R.id.nav_produk -> tampilkan(DaftarProdukFragment())
                R.id.nav_tambah -> tampilkan(TambahProdukFragment())
                R.id.nav_riwayat -> tampilkan(RiwayatFragment())
                R.id.nav_profil -> tampilkan(ProfilFragment())
                else -> return@setOnItemSelectedListener false
            }
            true
        }

        if (savedInstanceState == null) {
            binding.bottomNav.selectedItemId = R.id.nav_beranda
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            mintaIzinNotif.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        PengingatScheduler.jadwalkan(this)
    }

    private fun tampilkan(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}