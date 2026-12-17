package com.example.habisin.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.habisin.R

/**
 * Keluarga font Habisin.
 *
 * Desain memakai Montserrat ExtraBold untuk judul dan Inter untuk teks isi.
 * Berkas TTF yang tersedia di proyek masih Poppins, jadi kedua slot memakai
 * Poppins dengan bobot berbeda. Untuk mengganti ke font desain, cukup tambahkan
 * TTF ke `res/font` lalu ubah dua properti di bawah.
 */
object HabisinFonts {
    val Display = FontFamily(Font(R.font.poppins_regular, FontWeight.ExtraBold))
    val Body = FontFamily(Font(R.font.poppins_regular, FontWeight.Normal))

    /** Font monospace untuk isi struk. */
    val Mono = FontFamily.Monospace
}

/** Gaya teks isi struk (monospace, rata kiri). */
val StrukTextStyle = TextStyle(
    fontFamily = HabisinFonts.Mono,
    fontWeight = FontWeight.Normal,
    fontSize = 11.sp,
    lineHeight = 16.sp,
)

/**
 * Skala tipografi dari file desain: 24/23/21/19/17/14/13/12/11/10/9.
 * Composable memakai `MaterialTheme.typography.*`, bukan `fontSize` manual.
 */
@Composable
fun appTypography(): Typography {
    fun display(
        size: Int,
        weight: FontWeight,
        lineHeight: Int,
        letterSpacing: Double = 0.0,
    ) = TextStyle(
        fontFamily = HabisinFonts.Display,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        letterSpacing = letterSpacing.sp,
    )

    fun body(
        size: Int,
        weight: FontWeight,
        lineHeight: Int,
        letterSpacing: Double = 0.0,
    ) = TextStyle(
        fontFamily = HabisinFonts.Body,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        letterSpacing = letterSpacing.sp,
    )

    return Typography(
        displayLarge = display(34, FontWeight.ExtraBold, 41),
        displayMedium = display(30, FontWeight.ExtraBold, 37),
        displaySmall = display(24, FontWeight.ExtraBold, 29),
        headlineLarge = display(23, FontWeight.ExtraBold, 29, 0.2),
        headlineMedium = display(21, FontWeight.ExtraBold, 27, 0.2),
        headlineSmall = display(19, FontWeight.Bold, 25),
        titleLarge = display(17, FontWeight.Bold, 23),
        titleMedium = body(15, FontWeight.Bold, 20),
        titleSmall = body(13, FontWeight.Bold, 18),
        bodyLarge = body(14, FontWeight.Normal, 21),
        bodyMedium = body(13, FontWeight.Normal, 19),
        bodySmall = body(12, FontWeight.Normal, 18),
        labelLarge = body(12, FontWeight.Bold, 16, 0.2),
        labelMedium = body(11, FontWeight.Bold, 15, 0.3),
        labelSmall = body(10, FontWeight.Bold, 14, 0.4),
    )
}
