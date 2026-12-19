package com.example.habisin.data.dummy

/** Ulasan pembeli untuk layar "Ulasan saya" dan pratinjau detail produk. */
data class DummyReview(
    val id: Long,
    val productName: String,
    val storeName: String,
    val rating: Int,
    val comment: String,
    val createdAt: String,
)

object DummyReviews {
    val list: List<DummyReview> = listOf(
        DummyReview(
            id = 1,
            productName = "Roti Gandum Utuh",
            storeName = "Toko Roti Sari",
            rating = 5,
            comment = "Masih lembut walau harga surplus, worth it.",
            createdAt = "2026-11-21 18:20",
        ),
        DummyReview(
            id = 2,
            productName = "Nasi Ayam Geprek",
            storeName = "Warung Bu Tini",
            rating = 4,
            comment = "Sambalnya mantap, porsinya pas untuk makan malam.",
            createdAt = "2026-11-20 19:05",
        ),
        DummyReview(
            id = 3,
            productName = "Susu Kacang Ijo",
            storeName = "Warkop Susu",
            rating = 5,
            comment = "Segar dan tidak terlalu manis.",
            createdAt = "2026-11-19 08:40",
        ),
    )

    fun byRating(rating: Int?): List<DummyReview> =
        if (rating == null) list else list.filter { it.rating == rating }
}
