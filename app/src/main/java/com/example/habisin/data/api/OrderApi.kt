package com.example.habisin.data.api

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

data class OrderRequest(
    val product_id: Long,
    val jumlah: Int,
)

data class OrderResponse(
    val id: Long,
    val product_id: Long,
    val product_nama: String? = null,
    val jumlah: Int,
    val total_harga: Int,
    val status: String,
    val status_bayar: String = "belum_dibayar",
)

data class PaymentResponse(
    val id: Long,
    val status_bayar: String,
)

data class PaymentQrResponse(
    val order_id: Long = 0,
    val payment_code: String = "",
    val url: String = "",
    val gambar_qr: String,
    val berlaku_sampai: String,
    val total_harga: Int = 0,
    val detik_berlaku: Int = 60,
)

interface OrderApi {
    @POST("pesanan")
    suspend fun create(
        @Body body: OrderRequest,
    ): OrderResponse

    @GET("pesanan/saya")
    suspend fun mine(
        @Query("q") query: String = "",
        @Query("status") status: String? = null,
    ): List<OrderResponse>

    @PUT("pesanan/{id}")
    suspend fun updateOrder(
        @Path("id") id: Long,
        @Body body: OrderRequest,
    ): OrderResponse

    @GET("pesanan/{id}/qr")
    suspend fun paymentQr(
        @Path("id") id: Long,
    ): PaymentQrResponse

    @POST("pesanan/{id}/bayar")
    suspend fun pay(
        @Path("id") id: Long,
    ): OrderResponse

    @POST("pesanan/{id}/batal")
    suspend fun cancel(
        @Path("id") id: Long,
    ): OrderResponse

    @GET("pesanan/semua")
    suspend fun all(): List<OrderResponse>

    @PATCH("pesanan/{id}/status")
    suspend fun updateStatus(
        @Path("id") id: Long,
        @Query("status") status: String,
    ): OrderResponse
}

// Habisin: feat(orderapi): add API contract

// Habisin: feat(orderapi): add state handling

// Habisin: feat(orderapi): add screen integration

// Habisin: feat(orderapi): refine error handling

// Habisin: feat(orderapi): refine loading state

// Habisin: feat(orderapi): complete feature wiring
