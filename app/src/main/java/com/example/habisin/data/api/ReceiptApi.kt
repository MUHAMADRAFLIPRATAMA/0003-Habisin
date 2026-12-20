package com.example.habisin.data.api

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

data class StrukRequest(
    val order_id: Long,
)

data class StrukResponse(
    val id: Long,
    val order_id: Long,
    val nama_berkas: String,
    val total_harga: Int = 0,
    val dibuat_pada: String = "",
    val isi: String? = null,
)

interface ReceiptApi {
    @POST("struk")
    suspend fun simpan(
        @Body body: StrukRequest,
    ): StrukResponse

    @GET("struk")
    suspend fun list(
        @Query("q") query: String = "",
    ): List<StrukResponse>

    @GET("struk/{id}")
    suspend fun detail(
        @Path("id") id: Long,
    ): StrukResponse

    @DELETE("struk/{id}")
    suspend fun hapus(
        @Path("id") id: Long,
    )
}
