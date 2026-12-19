package com.example.habisin.data.dummy

/** Tahap pesanan yang dipakai StepperProgress (Dipesan - Dibuat - Siap - Selesai). */
enum class OrderStep(val index: Int) {
    Dipesan(0),
    Dibuat(1),
    Siap(2),
    Selesai(3),
}

/** Satu baris pesanan pada layar Pesanan pembeli. */
data class DummyOrder(
    val id: Long,
    val productName: String,
    val storeName: String,
    val quantity: Int,
    val totalPrice: Int,
    val step: OrderStep,
    val isPaid: Boolean,
    val orderedAt: String,
)

/** Pesanan yang masuk ke penjual (antrean dashboard). */
data class DummyIncomingOrder(
    val id: Long,
    val buyerName: String,
    val productName: String,
    val quantity: Int,
    val totalPrice: Int,
    val status: String,
    val receivedAt: String,
)

object DummyOrders {
    val list: List<DummyOrder> = listOf(
        DummyOrder(
            id = 1042,
            productName = "Roti Gandum Utuh",
            storeName = "Toko Roti Sari",
            quantity = 2,
            totalPrice = 24000,
            step = OrderStep.Siap,
            isPaid = true,
            orderedAt = "2026-11-22 16:05",
        ),
        DummyOrder(
            id = 1041,
            productName = "Nasi Ayam Geprek",
            storeName = "Warung Bu Tini",
            quantity = 1,
            totalPrice = 15000,
            step = OrderStep.Dibuat,
            isPaid = true,
            orderedAt = "2026-11-22 15:42",
        ),
        DummyOrder(
            id = 1038,
            productName = "Susu Kacang Ijo",
            storeName = "Warkop Susu",
            quantity = 3,
            totalPrice = 21000,
            step = OrderStep.Selesai,
            isPaid = true,
            orderedAt = "2026-11-21 09:12",
        ),
        DummyOrder(
            id = 1036,
            productName = "Kotak Pastry Cokelat",
            storeName = "Toko Roti Sari",
            quantity = 1,
            totalPrice = 18000,
            step = OrderStep.Selesai,
            isPaid = true,
            orderedAt = "2026-11-20 17:30",
        ),
    )

    val aktif: List<DummyOrder> = list.filter { it.step != OrderStep.Selesai }
    val selesai: List<DummyOrder> = list.filter { it.step == OrderStep.Selesai }

    val masuk: List<DummyIncomingOrder> = listOf(
        DummyIncomingOrder(
            id = 1045,
            buyerName = "Rafli",
            productName = "Roti Gandum Utuh",
            quantity = 2,
            totalPrice = 24000,
            status = "baru",
            receivedAt = "2 menit lalu",
        ),
        DummyIncomingOrder(
            id = 1044,
            buyerName = "Dinda",
            productName = "Kotak Pastry Cokelat",
            quantity = 1,
            totalPrice = 18000,
            status = "diproses",
            receivedAt = "12 menit lalu",
        ),
        DummyIncomingOrder(
            id = 1043,
            buyerName = "Bagas",
            productName = "Roti Sobek",
            quantity = 3,
            totalPrice = 27000,
            status = "siap_diambil",
            receivedAt = "35 menit lalu",
        ),
    )
}
