package com.example.habisin.data.api

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

// Kontrak layanan Habisin AI: percakapan, saran harga, pencarian, dan isi keranjang.
interface AiApi {
    @POST("ai/chat")
    // Percakapan asisten belanja untuk pembeli.
    suspend fun chat(
        @Body body: ChatRequest,
    ): ChatResponse

    @POST("ai/saran-harga")
    // Saran harga diskon bagi penjual yang menyiapkan produk surplus.
    suspend fun suggestPrice(
        @Body body: PriceAiRequest,
    ): PriceAiResponse

    @POST("ai/deskripsi-produk")
    // Draf deskripsi produk yang bisa disunting penjual.
    suspend fun productDescription(
        @Body body: DescriptionAiRequest,
    ): DescriptionAiResponse

    @GET("ai/ringkasan-penjualan")
    // Ringkasan penjualan penjual: omzet, jumlah pesanan, dan produk terlaris.
    suspend fun salesSummary(): SalesSummaryResponse

    @POST("ai/cari")
    // Pencarian cerdas dari kalimat bebas pembeli.
    suspend fun smartSearch(
        @Body body: SmartSearchRequest,
    ): SmartSearchResponse

    @GET("ai/dampakku")
    // Dampak penyelamatan makanan yang sudah dilakukan pembeli.
    suspend fun myImpact(): ImpactResponse

    @POST("ai/tanya-produk")
    // Tanya jawab tentang satu produk tertentu.
    suspend fun askProduct(
        @Body body: AskProductRequest,
    ): AskProductResponse

    @GET("ai/keranjang")
    // Ringkasan isi keranjang dari sisi server.
    suspend fun cartInsight(): CartInsightResponse

    @POST("ai/tanya-keranjang")
    // Tanya jawab yang jawabannya diambil dari isi keranjang pengguna.
    suspend fun askCart(
        @Body body: CartQuestionRequest,
    ): CartAnswerResponse
}

data class ChatRequest(
    val pesan: String,
)

data class ChatResponse(
    val jawaban: String,
    val dari_gemini: Boolean,
    val produk: List<ChatProduct> = emptyList(),
)

data class ChatProduct(
    val id: Long,
    val nama: String,
    val deskripsi: String? = null,
    val harga_diskon: Int,
    val stok: Int,
    val jenis_makanan: String? = null,
)

data class PriceAiRequest(
    val nama: String,
    val harga_normal: Int,
    val batas_konsumsi: String? = null,
)

data class PriceAiResponse(
    val harga_saran: Int,
    val alasan: String,
)

data class DescriptionAiRequest(
    val nama: String,
    val jenis_makanan: String,
)

data class DescriptionAiResponse(
    val deskripsi: String,
)

data class SalesSummaryResponse(
    val jumlah_pesanan: Int,
    val jumlah_porsi: Int,
    val pendapatan: Int,
    val ringkasan: String,
)

data class SmartSearchRequest(
    val pertanyaan: String,
)

data class SmartSearchResponse(
    val kata_kunci: String,
    val produk: List<com.example.habisin.data.model.Product>,
)

data class ImpactResponse(
    val pesanan_selesai: Int,
    val porsi_terselamatkan: Int,
    val total_belanja: Int,
    val ringkasan: String,
)

data class AskProductRequest(
    val produk_id: Long,
    val pertanyaan: String,
)

data class AskProductResponse(
    val produk_id: Long,
    val sisa_waktu: String,
    val jawaban: String,
    val catatan: String,
)

data class CartQuestionRequest(
    val pertanyaan: String,
)

data class CartAiItem(
    val cart_id: Long,
    val produk_id: Long,
    val nama: String,
    val jumlah: Int,
    val harga: Int,
    val harga_normal: Int,
    val subtotal: Int,
    val stok: Int,
    val jenis_makanan: String? = null,
    val batas_konsumsi: String? = null,
    val sisa_jam: Int? = null,
)

data class CartAiRingkasan(
    val jumlah_item: Int,
    val jenis_produk: Int,
    val total: Int,
    val hemat: Int,
    val segera_kedaluwarsa: List<String> = emptyList(),
)

data class CartInsightResponse(
    val item: List<CartAiItem> = emptyList(),
    val ringkasan: CartAiRingkasan,
    val dari_gemini: Boolean = false,
    val model_tersedia: Boolean = false,
)

data class CartAnswerResponse(
    val pertanyaan: String = "",
    val jawaban: String,
    val item: List<CartAiItem> = emptyList(),
    val ringkasan: CartAiRingkasan? = null,
    val dari_gemini: Boolean = false,
)
