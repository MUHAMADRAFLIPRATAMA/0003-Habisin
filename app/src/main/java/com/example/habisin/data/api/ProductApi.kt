package com.example.habisin.data.api

import com.example.habisin.data.model.Product
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

data class ProductRequest(
    val nama: String,
    val deskripsi: String = "",
    val harga_normal: Int,
    val harga_diskon: Int,
    val stok: Int,
    val jenis_makanan: String = "lainnya",
    val batas_konsumsi: String? = null,
    val cara_penyimpanan: String = "suhu_ruang",
)

interface ProductApi {
    @GET("produk/penjual")
    suspend fun getMyProducts(): List<Product>

    @GET("produk")
    suspend fun getProducts(
        @Query("q") query: String = "",
        @Query("jenis_makanan") foodType: String? = null,
        @Query("sort") sort: String = "terbaru",
    ): List<Product>

    @retrofit2.http.POST("produk")
    suspend fun createProduct(
        @Body body: ProductRequest,
    ): Product

    @retrofit2.http.PUT("produk/{id}")
    suspend fun updateProduct(
        @retrofit2.http.Path("id") id: Long,
        @Body body: ProductRequest,
    ): Product

    @retrofit2.http.DELETE("produk/{id}")
    suspend fun deleteProduct(
        @retrofit2.http.Path("id") id: Long,
    ): Product

    @Multipart
    @POST("produk/{id}/gambar")
    suspend fun uploadImage(
        @Path("id") id: Long,
        @Part file: MultipartBody.Part,
    ): ImageUploadResponse
}

data class ImageUploadResponse(
    val gambar_url: String,
)

// Habisin: feat(productapi): add state handling

// Habisin: feat(productapi): add screen integration

// Habisin: feat(productapi): refine error handling

// Habisin: feat(productapi): refine loading state

// Habisin: feat(productapi): complete feature wiring
