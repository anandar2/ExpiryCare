package com.example.expirycare.model

data class Pengguna(
    val idPengguna: Int = 0,
    val nama: String,
    val email: String,
    val password: String,
    val foto: String? = null
)

data class Kategori(
    val idKategori: Int,
    val namaKategori: String,
    val ikon: String? = null
)

data class Produk(
    val idProduk: Int = 0,
    val idPengguna: Int,
    val idKategori: Int,
    val namaProduk: String,
    val fotoProduk: String? = null,
    val tanggalKedaluwarsa: String,   // format yyyy-MM-dd
    val jumlah: Int,
    val lokasiPenyimpanan: String,
    val namaKategori: String = ""     // hasil JOIN, untuk ditampilkan
)

data class RiwayatProduk(
    val idRiwayat: Int = 0,
    val idPengguna: Int,
    val idProduk: Int? = null,
    val namaProduk: String,
    val fotoProduk: String? = null,
    val jenis: String,                // "DIGUNAKAN" atau "DIBUANG"
    val keterangan: String? = null,
    val tanggal: String = "",
    // Data lengkap produk, dipakai untuk "Kembalikan ke daftar"
    val idKategori: Int? = null,
    val tanggalKedaluwarsa: String? = null,
    val jumlah: Int? = null,
    val lokasiPenyimpanan: String? = null
)