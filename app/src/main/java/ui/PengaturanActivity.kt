package com.example.expirycare.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.expirycare.database.DatabaseHelper
import com.example.expirycare.databinding.ActivityPengaturanBinding
import com.example.expirycare.utils.BackupUtil
import com.example.expirycare.utils.NotifikasiHelper
import com.example.expirycare.utils.OpsiPilihan
import com.example.expirycare.utils.PengaturanManager
import com.example.expirycare.utils.PengingatScheduler
import com.example.expirycare.utils.SessionManager
import com.example.expirycare.utils.SheetUtil
import com.example.expirycare.utils.StatusProduk
import com.example.expirycare.utils.StatusUtil
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PengaturanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPengaturanBinding
    private lateinit var pengaturan: PengaturanManager

    private val buatCadangan =
        registerForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
            if (uri != null) {
                val berhasil = BackupUtil.tulisCadangan(this, uri)
                Toast.makeText(
                    this,
                    if (berhasil) "Cadangan berhasil disimpan" else "Gagal membuat cadangan",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    private val pilihCadangan =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) konfirmasiPulihkan(uri)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityPengaturanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        pengaturan = PengaturanManager(this)

        binding.swNotif.isChecked = pengaturan.isNotifAktif()
        binding.swDark.isChecked = pengaturan.isDarkMode()
        tampilkanWaktu()
        tampilkanBatas()

        binding.swNotif.setOnCheckedChangeListener { _, aktif ->
            pengaturan.setNotifAktif(aktif)
            PengingatScheduler.jadwalkan(this)
            if (aktif) periksaIzinAlarm()
        }

        binding.btnWaktu.setOnClickListener { pilihWaktu() }
        binding.btnBatas.setOnClickListener { pilihBatas() }

        binding.btnUjiHampir.setOnClickListener { ujiNotifikasi(StatusProduk.HAMPIR) }
        binding.btnUjiKedaluwarsa.setOnClickListener { ujiNotifikasi(StatusProduk.KEDALUWARSA) }

        binding.btnCadangkan.setOnClickListener {
            val tanggal = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            buatCadangan.launch("ExpiryCare_cadangan_$tanggal.zip")
        }
        binding.btnPulihkan.setOnClickListener { pilihCadangan.launch(arrayOf("*/*")) }

        binding.swDark.setOnCheckedChangeListener { _, aktif ->
            pengaturan.setDarkMode(aktif)
            AppCompatDelegate.setDefaultNightMode(
                if (aktif) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
        }
    }

    private fun konfirmasiPulihkan(uri: Uri) {
        AlertDialog.Builder(this)
            .setTitle("Pulihkan data?")
            .setMessage(
                "Semua akun, produk, dan riwayat saat ini akan DIGANTI dengan isi file cadangan. " +
                        "Tindakan ini tidak bisa dibatalkan."
            )
            .setNegativeButton("Batal", null)
            .setPositiveButton("Pulihkan") { _, _ ->
                if (BackupUtil.pulihkan(this, uri)) {
                    SessionManager(this).logout()
                    AlertDialog.Builder(this)
                        .setTitle("Data dipulihkan")
                        .setMessage("Silakan masuk dengan akun dari cadangan.")
                        .setCancelable(false)
                        .setPositiveButton("OK") { _, _ ->
                            val intent = Intent(this, LoginActivity::class.java)
                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            startActivity(intent)
                        }
                        .show()
                } else {
                    Toast.makeText(
                        this, "Gagal memulihkan. Pastikan file cadangan ExpiryCare yang benar.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
            .show()
    }

    // ---------- Batas hampir kedaluwarsa ----------
    private fun pilihBatas() {
        val hari = intArrayOf(3, 7, 14, 30)
        val keterangan = mapOf(
            3 to "Cocok untuk makanan segar yang cepat basi",
            7 to "Satu minggu sebelum tanggal kedaluwarsa",
            14 to "Dua minggu, pilihan bawaan yang seimbang",
            30 to "Sebulan, cocok untuk obat dan skincare"
        )
        val sekarang = pengaturan.getBatasHampir()

        SheetUtil.tampilkanPilihan(
            context = this,
            judul = "Batas hampir kedaluwarsa",
            sub = "Produk dianggap \"hampir kedaluwarsa\" jika sisa waktunya sama atau kurang dari:",
            opsi = hari.map { OpsiPilihan("$it hari", keterangan[it] ?: "", it == sekarang) },
            onPilih = { indeks ->
                pengaturan.setBatasHampir(hari[indeks])
                StatusUtil.batasHampir = hari[indeks]
                tampilkanBatas()
            }
        )
    }

    private fun tampilkanBatas() {
        binding.btnBatas.text = "${pengaturan.getBatasHampir()} hari"
    }

    // ---------- Waktu pengingat ----------
    private fun pilihWaktu() {
        val jam = listOf(
            Triple(6, 0, "Pagi sekali, sebelum beraktivitas"),
            Triple(8, 0, "Pagi, pilihan bawaan"),
            Triple(12, 0, "Siang, saat istirahat"),
            Triple(18, 0, "Sore, sepulang beraktivitas"),
            Triple(20, 0, "Malam, sebelum tidur")
        )
        val jamIni = pengaturan.getJam()
        val menitIni = pengaturan.getMenit()

        SheetUtil.tampilkanPilihan(
            context = this,
            judul = "Waktu pengingat harian",
            sub = "Pengingat dikirim setiap hari pada jam ini:",
            opsi = jam.map { (j, m, ket) ->
                OpsiPilihan("%02d:%02d".format(j, m), ket, j == jamIni && m == menitIni)
            },
            teksTombolLain = "Atur jam lain",
            onTombolLain = { pilihJamManual() },
            onPilih = { indeks ->
                val (j, m, _) = jam[indeks]
                simpanWaktu(j, m)
            }
        )
    }

    private fun pilihJamManual() {
        val picker = MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setHour(pengaturan.getJam())
            .setMinute(pengaturan.getMenit())
            .setTitleText("Waktu pengingat harian")
            .build()
        picker.addOnPositiveButtonClickListener { simpanWaktu(picker.hour, picker.minute) }
        picker.show(supportFragmentManager, "time_picker")
    }

    private fun simpanWaktu(jam: Int, menit: Int) {
        pengaturan.setWaktu(jam, menit)
        tampilkanWaktu()
        PengingatScheduler.jadwalkan(this)
        Toast.makeText(this, "Pengingat diatur ke ${binding.btnWaktu.text}", Toast.LENGTH_SHORT).show()
        periksaIzinAlarm()
    }

    private fun tampilkanWaktu() {
        binding.btnWaktu.text = "%02d:%02d".format(pengaturan.getJam(), pengaturan.getMenit())
    }

    private fun periksaIzinAlarm() {
        if (PengingatScheduler.bisaTepatWaktu(this)) return
        AlertDialog.Builder(this)
            .setTitle("Izinkan alarm tepat waktu")
            .setMessage(
                "Agar pengingat muncul tepat pada jam yang dipilih, aktifkan izin " +
                        "\"Alarm & pengingat\" untuk ExpiryCare, lalu kembali ke aplikasi."
            )
            .setNegativeButton("Nanti", null)
            .setPositiveButton("Buka pengaturan") { _, _ ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    startActivity(
                        Intent(
                            Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                            Uri.parse("package:$packageName")
                        )
                    )
                }
            }
            .show()
    }

    override fun onResume() {
        super.onResume()
        PengingatScheduler.jadwalkan(this)
    }

    private fun ujiNotifikasi(status: StatusProduk) {
        val produk = DatabaseHelper(this).getSemuaProduk(SessionManager(this).getId())
        val idNotif = if (status == StatusProduk.HAMPIR) 1002 else 1003

        if (NotifikasiHelper.kirimPengingat(this, idNotif, produk, status)) {
            Toast.makeText(this, "Notifikasi dikirim, lihat bilah notifikasi", Toast.LENGTH_SHORT).show()
        } else {
            val kata = if (status == StatusProduk.HAMPIR) "hampir kedaluwarsa" else "sudah kedaluwarsa"
            Toast.makeText(this, "Belum ada produk yang $kata", Toast.LENGTH_SHORT).show()
        }
    }
}