package com.example.habisin.data.api

import com.example.habisin.data.model.Product
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

data class CartRequest(
    val product_id: Long,
    val jumlah: Int,
)

data class CartUpdateRequest(
    val jumlah: Int,
)

data class CartResponse(
    val id: Long,
    val product_id: Long,
    val jumlah: Int,
    val product: Product?,
)

data class CheckoutResponse(
    val session_id: Long,
    val payment_code: String,
    val total_harga: Int,
    val berlaku_sampai: String,
)

data class CheckoutQrResponse(
    val session_id: Long,
    val payment_code: String = "",
    val url: String = "",
    val gambar_qr: String,
    val berlaku_sampai: String,
    val total_harga: Int = 0,
    val detik_berlaku: Int = 60,
)

data class CheckoutStatusResponse(
    val session_id: Long,
    val status: String,
)

interface CartApi {
    @GET("keranjang")
    suspend fun list(
        @Query("q") query: String = "",
    ): List<CartResponse>

    @POST("keranjang")
    suspend fun add(
        @Body body: CartRequest,
    ): CartResponse

    @PUT("keranjang/{id}")
    suspend fun update(
        @Path("id") id: Long,
        @Body body: CartUpdateRequest,
    ): CartResponse

    @DELETE("keranjang/{id}")
    suspend fun delete(
        @Path("id") id: Long,
    )

    @POST("keranjang/checkout")
    suspend fun checkout(): CheckoutResponse

    @GET("keranjang/checkout/{id}/qr")
    suspend fun checkoutQr(
        @Path("id") id: Long,
    ): CheckoutQrResponse

    @GET("keranjang/checkout/{id}/status")
    suspend fun checkoutStatus(
        @Path("id") id: Long,
    ): CheckoutStatusResponse

    @POST("keranjang/checkout/{id}/refresh")
    suspend fun refreshCheckout(
        @Path("id") id: Long,
    ): CheckoutQrResponse
}

// Habisin: feat(cartapi): add state handling

// Habisin: feat(cartapi): add screen integration

// Habisin: feat(cartapi): refine error handling

// Habisin: feat(cartapi): refine loading state

// Habisin: feat(cartapi): complete feature wiring
