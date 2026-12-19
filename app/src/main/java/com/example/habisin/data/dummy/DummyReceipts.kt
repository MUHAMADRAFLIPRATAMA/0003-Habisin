package com.example.habisin.data.dummy

/** Struk tersimpan pada layar "Struk tersimpan" dan dialog isi struk. */
data class DummyReceipt(
    val id: Long,
    val fileName: String,
    val orderId: Long,
    val totalPrice: Int,
    val savedAt: String,
    val body: String,
)

object DummyReceipts {
    val list: List<DummyReceipt> = listOf(
        DummyReceipt(
            id = 1,
            fileName = "struk-1042.txt",
            orderId = 1042,
            totalPrice = 24000,
            savedAt = "22 Nov 2026 16:10",
            body = """
                HABISIN
                ================================
                No. pesanan  : 1042
                Produk       : Roti Gandum Utuh
                Jumlah       : 2
                Total        : Rp 24.000
                Status bayar : Sudah dibayar
                Disimpan     : 22 Nov 2026 16:10
                ================================
                Terima kasih sudah menyelamatkan makanan.
            """.trimIndent(),
        ),
        DummyReceipt(
            id = 2,
            fileName = "struk-1038.txt",
            orderId = 1038,
            totalPrice = 21000,
            savedAt = "21 Nov 2026 09:20",
            body = """
                HABISIN
                ================================
                No. pesanan  : 1038
                Produk       : Susu Kacang Ijo
                Jumlah       : 3
                Total        : Rp 21.000
                Status bayar : Sudah dibayar
                Disimpan     : 21 Nov 2026 09:20
                ================================
                Terima kasih sudah menyelamatkan makanan.
            """.trimIndent(),
        ),
    )
}

/** Angka ringkas untuk kartu statistik dashboard penjual. */
data class SellerStat(
    val labelKey: String,
    val value: String,
)

object DummySellerStats {
    val hariIni: List<SellerStat> = listOf(
        SellerStat("pendapatan", "Rp 386.000"),
        SellerStat("pesanan", "12"),
        SellerStat("produk_aktif", "8"),
        SellerStat("rating", "4.8"),
    )

    val antrean: Int = 3
    val saranHarga: String = "Turunkan harga Roti Sobek 10% agar habis sebelum 20.00."
}
