package com.example.expirycare.utils

import android.content.Context
import android.net.Uri
import java.io.File

object FotoUtil {
    fun salinKeInternal(context: Context, uri: Uri): String? {
        return try {
            val file = File(context.filesDir, "produk_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                file.outputStream().use { output -> input.copyTo(output) }
            }
            file.absolutePath
        } catch (e: Exception) {
            null
        }
    }
}