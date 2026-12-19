package com.example.habisin.data.dummy

import com.example.habisin.data.model.Product

/**
 * Data contoh katalog untuk pratinjau desain dan pengembangan UI.
 *
 * Dipakai oleh `@Preview` dan layar yang belum tersambung ke API. Saat
 * repository/API aktif, ganti pemakaian objek ini dengan data dari
 * `ProductApi` — bentuk datanya sudah sama ([Product]).
 */
object DummyProducts {
    val list: List<Product> = listOf(
        Product(
            id = 1,
            name = "Roti Gandum Utuh",
            description = "Roti gandum tanpa pengawet, dipanggang pagi ini. Cocok untuk sarapan.",
            normalPrice = 20000,
            discountPrice = 12000,
            stock = 4,
            foodType = "roti",
            consumeBy = "2026-11-22 20:00",
            storage = "suhu_ruang",
            sellerName = "Toko Roti Sari",
        ),
        Product(
            id = 2,
            name = "Nasi Ayam Geprek",
            description = "Nasi hangat dengan ayam geprek sambal bawang dan lalapan.",
            normalPrice = 25000,
            discountPrice = 15000,
            stock = 6,
            foodType = "makanan_berat",
            consumeBy = "2026-11-22 21:00",
            storage = "suhu_ruang",
            sellerName = "Warung Bu Tini",
        ),
        Product(
            id = 3,
            name = "Kotak Pastry Cokelat",
            description = "Isi 4 pastry cokelat, sisa display hari ini.",
            normalPrice = 35000,
            discountPrice = 18000,
            stock = 3,
            foodType = "roti",
            consumeBy = "2026-11-23 10:00",
            storage = "dingin",
            sellerName = "Toko Roti Sari",
        ),
        Product(
            id = 4,
            name = "Es Teh Manis Jumbo",
            description = "Es teh manis 500 ml, manisnya bisa dipilih.",
            normalPrice = 8000,
            discountPrice = 4000,
            stock = 12,
            foodType = "minuman",
            consumeBy = "2026-11-22 22:00",
            storage = "dingin",
            sellerName = "Warkop Susu",
        ),
        Product(
            id = 5,
            name = "Sop Iga Rumahan",
            description = "Sop iga kuah bening dengan sayur segar, porsi besar.",
            normalPrice = 30000,
            discountPrice = 17000,
            stock = 2,
            foodType = "makanan_berat",
            consumeBy = "2026-11-22 19:30",
            storage = "suhu_ruang",
            sellerName = "Warung Bu Tini",
        ),
        Product(
            id = 6,
            name = "Susu Kacang Ijo",
            description = "Susu kacang ijo segar tanpa pengawet, 350 ml.",
            normalPrice = 12000,
            discountPrice = 7000,
            stock = 8,
            foodType = "minuman",
            consumeBy = "2026-11-23 08:00",
            storage = "dingin",
            sellerName = "Warkop Susu",
        ),
    )

    val hematHariIni: List<Product> = list.take(4)

    fun byId(id: Long): Product? = list.firstOrNull { it.id == id }
}
