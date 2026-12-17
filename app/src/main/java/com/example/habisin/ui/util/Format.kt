package com.example.habisin.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.habisin.R
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val angkaFormat: NumberFormat = NumberFormat.getNumberInstance(Locale("id", "ID"))

/**
 * Angka tanpa satuan, mis. "12.000". Untuk perhitungan atau isi berkas,
 * bukan untuk teks UI.
 */
fun formatAngka(value: Int): String = angkaFormat.format(value)

fun formatAngka(value: Long): String = angkaFormat.format(value)

/**
 * Harga siap tampil, mis. "Rp 12.000".
 *
 * Awalan "Rp" berasal dari `strings.xml` (`currency_format`), jadi tidak ada
 * teks mata uang yang ditulis di Kotlin.
 */
@Composable
fun rupiah(value: Int): String = stringResource(R.string.currency_format, formatAngka(value))

@Composable
fun rupiah(value: Long): String = stringResource(R.string.currency_format, formatAngka(value))

fun discountPercent(normalPrice: Int, discountPrice: Int): Int {
    if (normalPrice <= 0 || discountPrice >= normalPrice) return 0
    return ((normalPrice - discountPrice) * 100) / normalPrice
}

/** Persentase siap tampil, mis. "40%". */
@Composable
fun formatPersen(value: Int): String = stringResource(R.string.percent_format, value)

/** Rating satu desimal, mis. "4,8". */
fun formatRating(value: Double): String = String.format(Locale("id", "ID"), "%.1f", value)

/** Jumlah sebagai angka; kata satuannya diambil dari `strings.xml` di UI. */
fun formatJumlah(value: Int): String = formatAngka(value)

/** Tanggal-waktu ringkas dari ISO backend, mis. "22 Nov 2026 13:57". */
fun formatTanggalJam(iso: String): String {
    val bersih = iso.replace("T", " ").take(16)
    return if (bersih.isBlank()) {
        SimpleDateFormat("dd MMM yyyy HH:mm", Locale("id", "ID")).format(Date())
    } else {
        bersih
    }
}

/** Detik menjadi label hitung mundur, mis. "00:59". */
fun formatHitungMundur(detik: Int): String {
    val aman = detik.coerceAtLeast(0)
    return String.format(Locale("id", "ID"), "%02d:%02d", aman / 60, aman % 60)
}

/** Jarak dalam km dengan satu desimal dan koma Indonesia, mis. "0,8". */
fun formatJarak(km: Double): String = String.format(Locale("id", "ID"), "%.1f", km)
