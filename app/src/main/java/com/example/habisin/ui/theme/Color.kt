package com.example.habisin.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Token warna Habisin, diambil langsung dari file desain
 * `Habisin-App-Design2.figcraft` (nilai hex sama dengan layer di desain).
 *
 * Composable hanya boleh memakai [HabisinColor] atau
 * `MaterialTheme.colorScheme`, tidak menulis `Color(0xFF...)` sendiri.
 */
object HabisinColor {
    /** Hijau utama: tombol utama, judul, tab aktif. #2E7D32 */
    val Green = Color(0xFF2E7D32)

    /** Hijau lebih gelap untuk teks di atas latar hijau muda. #1E5C22 */
    val GreenDark = Color(0xFF1E5C22)

    /** Latar hijau sangat muda untuk kartu informasi. #E8F3E8 */
    val GreenSoft = Color(0xFFE8F3E8)

    /** Latar hijau paling tipis untuk baris terpilih. #F1F8F1 */
    val GreenTint = Color(0xFFF1F8F1)

    /** Aksen hijau muda untuk ikon sekunder. #65B891 */
    val Mint = Color(0xFF65B891)

    /** Oranye aksen: badge diskon, status menunggu. #F2994A */
    val Amber = Color(0xFFF2994A)

    /** Latar oranye lembut untuk badge. #FCEEE1 */
    val AmberSoft = Color(0xFFFCEEE1)

    /** Teks di atas latar oranye lembut. #A75B15 */
    val AmberInk = Color(0xFFA75B15)

    /** Latar aplikasi. #F7FAF5 */
    val Cream = Color(0xFFF7FAF5)

    /** Warna teks utama. #24342B */
    val Ink = Color(0xFF24342B)

    /** Teks sekunder kuat. #3E5046 */
    val Ink2 = Color(0xFF3E5046)

    /** Teks penjelas. #6B7A70 */
    val Muted = Color(0xFF6B7A70)

    /** Teks paling lembut / placeholder. #9BA9A0 */
    val Faint = Color(0xFF9BA9A0)

    /** Garis kartu dan input. #E4ECE4 */
    val Border = Color(0xFFE4ECE4)

    /** Garis pemisah di dalam kartu. #EFF4EF */
    val BorderSoft = Color(0xFFEFF4EF)

    /** Netral abu untuk garis netral. #D9D9D9 */
    val Neutral = Color(0xFFD9D9D9)

    /** Latar biru lembut untuk info netral. #EAF1FA */
    val BlueSoft = Color(0xFFEAF1FA)

    /** Latar lime lembut untuk status siap diambil. #EEF6E3 */
    val LimeSoft = Color(0xFFEEF6E3)

    /** Merah untuk hapus, keluar, dan kesalahan. #BF3B2C */
    val Red = Color(0xFFBF3B2C)

    /** Latar merah lembut. #FAE9E6 */
    val RedSoft = Color(0xFFFAE9E6)

    /** Permukaan kartu. #FFFFFF */
    val Surface = Color(0xFFFFFFFF)

    /** Gelembung chat pengguna di Habisin AI. #D5F0D8 */
    val ChatUser = Color(0xFFD5F0D8)

    /** Teks sekunder di atas latar hijau (GreenSoft 85%). */
    val OnGreenMuted = Color(0xD9E8F3E8)

    /** Lapisan pil transparan di atas latar hijau (GreenSoft 22%). */
    val OnGreenOverlay = Color(0x38E8F3E8)
}

// Warna seed Material 3 (dipakai skema gelap).
val Green80 = Color(0xFFB8F2C8)
val Mint80 = Color(0xFFA7E8D0)
val Orange80 = Color(0xFFFFD0A6)
val Green40 = Color(0xFF2E7D32)
val Mint40 = Color(0xFF65B891)
val Orange40 = Color(0xFFF2994A)
val Ink = Color(0xFF24342B)
val Cream = Color(0xFFF7FAF5)
val WastlessGreen = Color(0xFF3E8E55)
val WastlessSoft = Color(0xFFE8F3E8)
val WastlessYellow = Color(0xFFFFD66B)
