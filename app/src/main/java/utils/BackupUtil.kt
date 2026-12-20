package com.example.expirycare.utils

import android.content.Context
import android.net.Uri
import com.example.expirycare.database.DatabaseHelper
import org.json.JSONObject
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

object BackupUtil {

    private const val NAMA_DATA = "data.json"
    private const val FOLDER_FOTO = "foto/"

    /** Menulis cadangan (data.json + foto) sebagai zip ke [uri] pilihan pengguna. */
    fun tulisCadangan(context: Context, uri: Uri): Boolean {
        return try {
            val db = DatabaseHelper(context)
            val pengguna = db.eksporTabel("pengguna")
            val produk = db.eksporTabel("produk")
            val riwayat = db.eksporTabel("riwayat_produk")

            // Simpan hanya nama file foto, path lengkap berbeda di tiap HP
            val daftarFoto = mutableSetOf<File>()
            for (arr in listOf(produk, riwayat)) {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    if (o.isNull("foto_produk")) continue
                    val f = File(o.getString("foto_produk"))
                    if (f.exists()) {
                        daftarFoto.add(f)
                        o.put("foto_produk", f.name)
                    } else {
                        o.put("foto_produk", JSONObject.NULL)
                    }
                }
            }

            val root = JSONObject()
            root.put("aplikasi", "ExpiryCare")
            root.put("versi", 1)
            root.put("pengguna", pengguna)
            root.put("produk", produk)
            root.put("riwayat_produk", riwayat)

            val stream = context.contentResolver.openOutputStream(uri) ?: return false
            ZipOutputStream(stream).use { zip ->
                zip.putNextEntry(ZipEntry(NAMA_DATA))
                zip.write(root.toString().toByteArray(Charsets.UTF_8))
                zip.closeEntry()

                daftarFoto.forEach { f ->
                    zip.putNextEntry(ZipEntry(FOLDER_FOTO + f.name))
                    f.inputStream().use { it.copyTo(zip) }
                    zip.closeEntry()
                }
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    /** Mengganti seluruh data aplikasi dengan isi file cadangan. */
    fun pulihkan(context: Context, uri: Uri): Boolean {
        return try {
            var teksJson: String? = null

            val stream = context.contentResolver.openInputStream(uri) ?: return false
            ZipInputStream(stream).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    val nama = entry.name
                    if (nama == NAMA_DATA) {
                        teksJson = zip.readBytes().toString(Charsets.UTF_8)
                    } else if (nama.startsWith(FOLDER_FOTO) && !entry.isDirectory) {
                        val target = File(context.filesDir, File(nama).name)
                        target.outputStream().use { out -> zip.copyTo(out) }
                    }
                    zip.closeEntry()
                    entry = zip.nextEntry
                }
            }

            val teks = teksJson ?: return false
            val root = JSONObject(teks)
            if (root.optString("aplikasi") != "ExpiryCare") return false

            val pengguna = root.getJSONArray("pengguna")
            val produk = root.getJSONArray("produk")
            val riwayat = root.getJSONArray("riwayat_produk")

            // Arahkan path foto ke folder aplikasi di HP ini
            for (arr in listOf(produk, riwayat)) {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    if (!o.isNull("foto_produk")) {
                        o.put(
                            "foto_produk",
                            File(context.filesDir, o.getString("foto_produk")).absolutePath
                        )
                    }
                }
            }

            DatabaseHelper(context).pulihkanData(pengguna, produk, riwayat)
        } catch (e: Exception) {
            false
        }
    }
}