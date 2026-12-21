package com.example.habisin.data.api
import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Streaming

interface ReportApi {
    @Streaming
    @GET("pesanan/export.csv")
    suspend fun exportOrders(): ResponseBody
}
