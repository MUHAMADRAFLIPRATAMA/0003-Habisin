package com.example.habisin.data.storage

import android.content.Context
import java.io.File

data class LocalFileInfo(
    val nama: String,
    val ukuran: Long,
    val diubahPada: Long,
)

/**
 * Penyimpanan file lokal aplikasi (filesDir). Dipakai untuk struk pesanan
 * dan salinan gambar produk, sehingga data tetap ada setelah aplikasi ditutup.
 */
class LocalFileStore(
    private val context: Context,
) {
    fun simpanTeks(
        folder: String,
        nama: String,
        isi: String,
    ): File {
        val target = file(folder, nama)
        target.parentFile?.mkdirs()
        target.writeText(isi)
        return target
    }

    fun bacaTeks(
        folder: String,
        nama: String,
    ): String? = file(folder, nama).takeIf { it.isFile }?.readText()

    fun simpanGambar(
        nama: String,
        bytes: ByteArray,
    ): File {
        val target = file(FOLDER_GAMBAR, nama)
        target.parentFile?.mkdirs()
        target.writeBytes(bytes)
        return target
    }

    fun bacaGambar(nama: String): ByteArray? = file(FOLDER_GAMBAR, nama).takeIf { it.isFile }?.readBytes()

    fun daftar(folder: String): List<LocalFileInfo> =
        folderFile(folder)
            .listFiles()
            ?.filter { it.isFile }
            ?.sortedByDescending { it.lastModified() }
            ?.map { LocalFileInfo(it.name, it.length(), it.lastModified()) }
            .orEmpty()

    fun hapus(
        folder: String,
        nama: String,
    ): Boolean = file(folder, nama).delete()

    private fun folderFile(folder: String): File =
        File(context.filesDir, folder).apply { if (!exists()) mkdirs() }

    private fun file(
        folder: String,
        nama: String,
    ): File = File(folderFile(folder), sanitasi(nama))

    private fun sanitasi(nama: String): String = nama.replace(Regex("[^A-Za-z0-9._-]"), "_")

    companion object {
        const val FOLDER_STRUK = "struk"
        const val FOLDER_GAMBAR = "gambar"
        const val FOLDER_LAPORAN = "laporan"
    }
}
