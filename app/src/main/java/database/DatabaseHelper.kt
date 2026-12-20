package com.example.expirycare.database

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.expirycare.model.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        const val DB_NAME = "expirycare.db"
        const val DB_VERSION = 4

        private const val SQL_RIWAYAT = """
            CREATE TABLE riwayat_produk (
                id_riwayat INTEGER PRIMARY KEY AUTOINCREMENT,
                id_pengguna INTEGER NOT NULL,
                id_produk INTEGER,
                nama_produk TEXT NOT NULL,
                foto_produk TEXT,
                id_kategori INTEGER,
                tanggal_kedaluwarsa TEXT,
                jumlah INTEGER,
                lokasi_penyimpanan TEXT,
                jenis TEXT NOT NULL,
                keterangan TEXT,
                tanggal TEXT DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna) ON DELETE CASCADE
            )
        """
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE pengguna (
                id_pengguna INTEGER PRIMARY KEY AUTOINCREMENT,
                nama TEXT NOT NULL,
                email TEXT NOT NULL UNIQUE,
                password TEXT NOT NULL,
                foto TEXT,
                tgl_daftar TEXT DEFAULT CURRENT_TIMESTAMP
            )
        """)
        db.execSQL("""
            CREATE TABLE kategori (
                id_kategori INTEGER PRIMARY KEY AUTOINCREMENT,
                nama_kategori TEXT NOT NULL,
                ikon TEXT
            )
        """)
        db.execSQL("""
            CREATE TABLE produk (
                id_produk INTEGER PRIMARY KEY AUTOINCREMENT,
                id_pengguna INTEGER NOT NULL,
                id_kategori INTEGER NOT NULL,
                nama_produk TEXT NOT NULL,
                foto_produk TEXT,
                tanggal_kedaluwarsa TEXT NOT NULL,
                jumlah INTEGER NOT NULL,
                lokasi_penyimpanan TEXT,
                created_at TEXT DEFAULT CURRENT_TIMESTAMP,
                updated_at TEXT DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna) ON DELETE CASCADE,
                FOREIGN KEY (id_kategori) REFERENCES kategori(id_kategori)
            )
        """)
        db.execSQL(SQL_RIWAYAT)

        listOf("Makanan", "Minuman", "Obat-obatan", "Perawatan Tubuh", "Lainnya")
            .forEach { nama ->
                val cv = ContentValues().apply { put("nama_kategori", nama) }
                db.insert("kategori", null, cv)
            }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("DROP TABLE IF EXISTS riwayat_produk")
            db.execSQL(SQL_RIWAYAT)
        } else {
            if (oldVersion < 3) {
                db.execSQL("ALTER TABLE riwayat_produk ADD COLUMN foto_produk TEXT")
            }
            if (oldVersion < 4) {
                db.execSQL("ALTER TABLE riwayat_produk ADD COLUMN id_kategori INTEGER")
                db.execSQL("ALTER TABLE riwayat_produk ADD COLUMN tanggal_kedaluwarsa TEXT")
                db.execSQL("ALTER TABLE riwayat_produk ADD COLUMN jumlah INTEGER")
                db.execSQL("ALTER TABLE riwayat_produk ADD COLUMN lokasi_penyimpanan TEXT")
            }
        }
    }

    private fun Cursor.intOrNull(nama: String): Int? {
        val i = getColumnIndexOrThrow(nama)
        return if (isNull(i)) null else getInt(i)
    }

    // ---------- PENGGUNA ----------
    fun registrasi(p: Pengguna): Long {
        val cv = ContentValues().apply {
            put("nama", p.nama)
            put("email", p.email)
            put("password", p.password)
        }
        return writableDatabase.insert("pengguna", null, cv)
    }

    fun login(email: String, passwordHash: String): Pengguna? {
        val c = readableDatabase.rawQuery(
            "SELECT * FROM pengguna WHERE email = ? AND password = ?",
            arrayOf(email, passwordHash)
        )
        c.use {
            if (it.moveToFirst()) {
                return Pengguna(
                    idPengguna = it.getInt(it.getColumnIndexOrThrow("id_pengguna")),
                    nama = it.getString(it.getColumnIndexOrThrow("nama")),
                    email = it.getString(it.getColumnIndexOrThrow("email")),
                    password = it.getString(it.getColumnIndexOrThrow("password")),
                    foto = it.getString(it.getColumnIndexOrThrow("foto"))
                )
            }
        }
        return null
    }

    fun updateNama(idPengguna: Int, namaBaru: String): Int {
        val cv = ContentValues().apply { put("nama", namaBaru) }
        return writableDatabase.update(
            "pengguna", cv, "id_pengguna = ?", arrayOf(idPengguna.toString())
        )
    }

    // ---------- KATEGORI ----------
    fun getAllKategori(): List<Kategori> {
        val list = mutableListOf<Kategori>()
        readableDatabase.rawQuery("SELECT * FROM kategori", null).use {
            while (it.moveToNext()) {
                list.add(
                    Kategori(
                        it.getInt(it.getColumnIndexOrThrow("id_kategori")),
                        it.getString(it.getColumnIndexOrThrow("nama_kategori")),
                        it.getString(it.getColumnIndexOrThrow("ikon"))
                    )
                )
            }
        }
        return list
    }

    // ---------- PRODUK ----------
    fun tambahProduk(p: Produk): Long {
        val cv = ContentValues().apply {
            put("id_pengguna", p.idPengguna)
            put("id_kategori", p.idKategori)
            put("nama_produk", p.namaProduk)
            put("foto_produk", p.fotoProduk)
            put("tanggal_kedaluwarsa", p.tanggalKedaluwarsa)
            put("jumlah", p.jumlah)
            put("lokasi_penyimpanan", p.lokasiPenyimpanan)
        }
        return writableDatabase.insert("produk", null, cv)
    }

    fun getSemuaProduk(idPengguna: Int): List<Produk> {
        val list = mutableListOf<Produk>()
        val sql = """
            SELECT p.*, k.nama_kategori
            FROM produk p
            JOIN kategori k ON p.id_kategori = k.id_kategori
            WHERE p.id_pengguna = ?
            ORDER BY p.tanggal_kedaluwarsa ASC
        """
        readableDatabase.rawQuery(sql, arrayOf(idPengguna.toString())).use {
            while (it.moveToNext()) {
                list.add(
                    Produk(
                        idProduk = it.getInt(it.getColumnIndexOrThrow("id_produk")),
                        idPengguna = it.getInt(it.getColumnIndexOrThrow("id_pengguna")),
                        idKategori = it.getInt(it.getColumnIndexOrThrow("id_kategori")),
                        namaProduk = it.getString(it.getColumnIndexOrThrow("nama_produk")),
                        fotoProduk = it.getString(it.getColumnIndexOrThrow("foto_produk")),
                        tanggalKedaluwarsa = it.getString(it.getColumnIndexOrThrow("tanggal_kedaluwarsa")),
                        jumlah = it.getInt(it.getColumnIndexOrThrow("jumlah")),
                        lokasiPenyimpanan = it.getString(it.getColumnIndexOrThrow("lokasi_penyimpanan")) ?: "",
                        namaKategori = it.getString(it.getColumnIndexOrThrow("nama_kategori"))
                    )
                )
            }
        }
        return list
    }

    fun getProdukById(id: Int): Produk? {
        val sql = """
            SELECT p.*, k.nama_kategori
            FROM produk p
            JOIN kategori k ON p.id_kategori = k.id_kategori
            WHERE p.id_produk = ?
        """
        readableDatabase.rawQuery(sql, arrayOf(id.toString())).use {
            if (it.moveToFirst()) {
                return Produk(
                    idProduk = it.getInt(it.getColumnIndexOrThrow("id_produk")),
                    idPengguna = it.getInt(it.getColumnIndexOrThrow("id_pengguna")),
                    idKategori = it.getInt(it.getColumnIndexOrThrow("id_kategori")),
                    namaProduk = it.getString(it.getColumnIndexOrThrow("nama_produk")),
                    fotoProduk = it.getString(it.getColumnIndexOrThrow("foto_produk")),
                    tanggalKedaluwarsa = it.getString(it.getColumnIndexOrThrow("tanggal_kedaluwarsa")),
                    jumlah = it.getInt(it.getColumnIndexOrThrow("jumlah")),
                    lokasiPenyimpanan = it.getString(it.getColumnIndexOrThrow("lokasi_penyimpanan")) ?: "",
                    namaKategori = it.getString(it.getColumnIndexOrThrow("nama_kategori"))
                )
            }
        }
        return null
    }

    fun updateProduk(p: Produk): Int {
        val cv = ContentValues().apply {
            put("id_kategori", p.idKategori)
            put("nama_produk", p.namaProduk)
            put("foto_produk", p.fotoProduk)
            put("tanggal_kedaluwarsa", p.tanggalKedaluwarsa)
            put("jumlah", p.jumlah)
            put("lokasi_penyimpanan", p.lokasiPenyimpanan)
        }
        return writableDatabase.update(
            "produk", cv, "id_produk = ?", arrayOf(p.idProduk.toString())
        )
    }

    fun hapusProduk(id: Int): Int {
        return writableDatabase.delete("produk", "id_produk = ?", arrayOf(id.toString()))
    }

    // ---------- RIWAYAT ----------
    fun selesaikanProduk(p: Produk, jenis: String): Boolean {
        val d = writableDatabase
        d.beginTransaction()
        try {
            val cv = ContentValues().apply {
                put("id_pengguna", p.idPengguna)
                put("id_produk", p.idProduk)
                put("nama_produk", p.namaProduk)
                put("foto_produk", p.fotoProduk)
                put("id_kategori", p.idKategori)
                put("tanggal_kedaluwarsa", p.tanggalKedaluwarsa)
                put("jumlah", p.jumlah)
                put("lokasi_penyimpanan", p.lokasiPenyimpanan)
                put("jenis", jenis)
                put("keterangan", "Jumlah: ${p.jumlah}, tanggal kedaluwarsa: ${p.tanggalKedaluwarsa}")
                put(
                    "tanggal",
                    java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US)
                        .format(java.util.Date())
                )
            }
            d.insert("riwayat_produk", null, cv)
            d.delete("produk", "id_produk = ?", arrayOf(p.idProduk.toString()))
            d.setTransactionSuccessful()
            return true
        } catch (e: Exception) {
            return false
        } finally {
            d.endTransaction()
        }
    }

    fun getRiwayat(idPengguna: Int): List<RiwayatProduk> {
        val list = mutableListOf<RiwayatProduk>()
        readableDatabase.rawQuery(
            "SELECT * FROM riwayat_produk WHERE id_pengguna = ? ORDER BY id_riwayat DESC",
            arrayOf(idPengguna.toString())
        ).use {
            while (it.moveToNext()) {
                list.add(
                    RiwayatProduk(
                        idRiwayat = it.getInt(it.getColumnIndexOrThrow("id_riwayat")),
                        idPengguna = it.getInt(it.getColumnIndexOrThrow("id_pengguna")),
                        namaProduk = it.getString(it.getColumnIndexOrThrow("nama_produk")),
                        fotoProduk = it.getString(it.getColumnIndexOrThrow("foto_produk")),
                        jenis = it.getString(it.getColumnIndexOrThrow("jenis")),
                        keterangan = it.getString(it.getColumnIndexOrThrow("keterangan")),
                        tanggal = it.getString(it.getColumnIndexOrThrow("tanggal")) ?: "",
                        idKategori = it.intOrNull("id_kategori"),
                        tanggalKedaluwarsa = it.getString(it.getColumnIndexOrThrow("tanggal_kedaluwarsa")),
                        jumlah = it.intOrNull("jumlah"),
                        lokasiPenyimpanan = it.getString(it.getColumnIndexOrThrow("lokasi_penyimpanan"))
                    )
                )
            }
        }
        return list
    }

    fun hapusRiwayat(idRiwayat: Int): Int {
        return writableDatabase.delete(
            "riwayat_produk", "id_riwayat = ?", arrayOf(idRiwayat.toString())
        )
    }

    /** Mengembalikan catatan riwayat menjadi produk aktif lagi. */
    fun kembalikanKeDaftar(r: RiwayatProduk): Boolean {
        // Catatan lama belum punya kolom lengkap, ambil dari teks keterangan
        val hasil = Regex("Jumlah: (\\d+), tanggal kedaluwarsa: (\\d{4}-\\d{2}-\\d{2})")
            .find(r.keterangan ?: "")
        val tanggal = r.tanggalKedaluwarsa ?: hasil?.groupValues?.get(2) ?: return false
        val jumlah = r.jumlah ?: hasil?.groupValues?.get(1)?.toIntOrNull() ?: return false

        val idKategori = r.idKategori ?: readableDatabase.rawQuery(
            "SELECT id_kategori FROM kategori WHERE nama_kategori = 'Lainnya'", null
        ).use { if (it.moveToFirst()) it.getInt(0) else 1 }

        val foto = r.fotoProduk?.takeIf { File(it).exists() }

        val d = writableDatabase
        d.beginTransaction()
        try {
            val cv = ContentValues().apply {
                put("id_pengguna", r.idPengguna)
                put("id_kategori", idKategori)
                put("nama_produk", r.namaProduk)
                put("foto_produk", foto)
                put("tanggal_kedaluwarsa", tanggal)
                put("jumlah", jumlah)
                put("lokasi_penyimpanan", r.lokasiPenyimpanan ?: "")
            }
            d.insertOrThrow("produk", null, cv)
            d.delete("riwayat_produk", "id_riwayat = ?", arrayOf(r.idRiwayat.toString()))
            d.setTransactionSuccessful()
            return true
        } catch (e: Exception) {
            return false
        } finally {
            d.endTransaction()
        }
    }

    // ---------- CADANGAN ----------
    fun eksporTabel(tabel: String): JSONArray {
        val arr = JSONArray()
        readableDatabase.rawQuery("SELECT * FROM $tabel", null).use { c ->
            while (c.moveToNext()) {
                val o = JSONObject()
                for (i in 0 until c.columnCount) {
                    val nama = c.getColumnName(i)
                    when (c.getType(i)) {
                        Cursor.FIELD_TYPE_NULL -> o.put(nama, JSONObject.NULL)
                        Cursor.FIELD_TYPE_INTEGER -> o.put(nama, c.getLong(i))
                        Cursor.FIELD_TYPE_FLOAT -> o.put(nama, c.getDouble(i))
                        else -> o.put(nama, c.getString(i))
                    }
                }
                arr.put(o)
            }
        }
        return arr
    }

    /** Mengganti semua data pengguna, produk, dan riwayat. Semua atau tidak sama sekali. */
    fun pulihkanData(pengguna: JSONArray, produk: JSONArray, riwayat: JSONArray): Boolean {
        val d = writableDatabase
        d.beginTransaction()
        try {
            d.delete("riwayat_produk", null, null)
            d.delete("produk", null, null)
            d.delete("pengguna", null, null)
            masukkan(d, "pengguna", pengguna)
            masukkan(d, "produk", produk)
            masukkan(d, "riwayat_produk", riwayat)
            d.setTransactionSuccessful()
            return true
        } catch (e: Exception) {
            return false
        } finally {
            d.endTransaction()
        }
    }

    private fun masukkan(d: SQLiteDatabase, tabel: String, arr: JSONArray) {
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val cv = ContentValues()
            val kunci = o.keys()
            while (kunci.hasNext()) {
                val k = kunci.next()
                if (o.isNull(k)) {
                    cv.putNull(k)
                } else {
                    when (val v = o.get(k)) {
                        is Double -> cv.put(k, v)
                        is Number -> cv.put(k, v.toLong())
                        else -> cv.put(k, v.toString())
                    }
                }
            }
            d.insertOrThrow(tabel, null, cv)
        }
    }
}w