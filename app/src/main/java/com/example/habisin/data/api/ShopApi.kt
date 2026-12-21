package com.example.habisin.data.api
import com.example.habisin.data.model.Product
import retrofit2.http.GET

data class ShopResponse(
    val id: Long,
    val nama: String,
    val produk: List<Product>,
)

interface ShopApi {
    @GET("toko")
    suspend fun shops(): List<ShopResponse>
}
