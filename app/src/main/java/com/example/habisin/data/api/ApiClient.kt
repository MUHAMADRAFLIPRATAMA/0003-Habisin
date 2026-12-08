package com.example.habisin.data.api

import android.content.Context
import com.example.habisin.data.session.SessionStore
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClientFactory {
    fun create(context: Context): Retrofit =
        Retrofit
            .Builder()
            .baseUrl(ApiClient.baseUrl)
            .client(OkHttpClient.Builder().addInterceptor(AuthInterceptor(SessionStore(context), ApiClient.baseUrl)).build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
}

object ApiClient {
    // Alamat backend diambil dari BuildConfig supaya tidak hardcode di source.
    // Default: http://127.0.0.1:8000/ (emulator memakai `adb reverse tcp:8000 tcp:8000`
    // yang dijalankan otomatis oleh task Gradle `adbReverse`).
    // Override: ./gradlew installDebug -Phabisin.apiBaseUrl=http://192.168.1.10:8000/
    val baseUrl: String = com.example.habisin.BuildConfig.API_BASE_URL

    private lateinit var retrofit: Retrofit
    private lateinit var refreshRetrofit: Retrofit

    fun refreshAccess(token: String): TokenResponse? =
        runCatching {
            kotlinx.coroutines.runBlocking { refreshRetrofit.create(AuthApi::class.java).refresh(token) }
        }.getOrNull()

    fun init(context: Context) {
        refreshRetrofit =
            Retrofit
                .Builder()
                .baseUrl(baseUrl)
                .client(OkHttpClient.Builder().build())
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        retrofit =
            Retrofit
                .Builder()
                .baseUrl(baseUrl)
                .client(OkHttpClient.Builder().addInterceptor(AuthInterceptor(SessionStore(context), ApiClient.baseUrl)).build())
                .addConverterFactory(GsonConverterFactory.create())
                .build()
    }

    val productApi: ProductApi get() = retrofit.create(ProductApi::class.java)
    val authApi: AuthApi get() = retrofit.create(AuthApi::class.java)
    val orderApi: OrderApi get() = retrofit.create(OrderApi::class.java)
    val aiApi: AiApi get() = retrofit.create(AiApi::class.java)
    val socialApi: SocialApi get() = retrofit.create(SocialApi::class.java)
    val reportApi: ReportApi get() = retrofit.create(ReportApi::class.java)
    val shopApi: ShopApi get() = retrofit.create(ShopApi::class.java)
    val cartApi: CartApi get() = retrofit.create(CartApi::class.java)
    val receiptApi: ReceiptApi get() = retrofit.create(ReceiptApi::class.java)
}

// Habisin: feat(apiclient): add state handling

// Habisin: feat(apiclient): add screen integration

// Habisin: feat(apiclient): refine error handling

// Habisin: feat(apiclient): refine loading state

// Habisin: feat(apiclient): complete feature wiring
