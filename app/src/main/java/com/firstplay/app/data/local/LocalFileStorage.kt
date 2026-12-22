package com.firstplay.app.data.local

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import java.io.File

/**
 * Pengelola penyimpanan file lokal (poster film, foto profil, bukti pembayaran)
 * menggunakan Internal Storage dan MediaStore tanpa database lokal (REQ-30).
 */
class LocalFileStorage(private val context: Context) {

    fun saveUriToInternalFile(
        uri: Uri,
        folderName: String,
        filePrefix: String
    ): String? {
        return try {
            val dir = File(context.filesDir, folderName).apply { if (!exists()) mkdirs() }
            val destFile = File(dir, "${filePrefix}_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return null
            destFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    fun saveTextReceiptToMediaStore(kodeBooking: String, content: String): String? {
        return try {
            val fileName = "FirstPlay_${kodeBooking}.txt"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "text/plain")
                    put(MediaStore.Downloads.RELATIVE_PATH, "Download/FirstPlay")
                }
                val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    context.contentResolver.openOutputStream(uri)?.use {
                        it.write(content.toByteArray(Charsets.UTF_8))
                    }
                    return "Download/FirstPlay/$fileName"
                }
            }
            val fallbackDir = File(context.filesDir, "receipts").apply { if (!exists()) mkdirs() }
            val file = File(fallbackDir, fileName)
            file.writeText(content)
            file.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    fun readLocalFileIfExists(path: String?): File? {
        if (path.isNullOrBlank()) return null
        val file = File(path)
        return if (file.exists() && file.canRead()) file else null
    }
}
