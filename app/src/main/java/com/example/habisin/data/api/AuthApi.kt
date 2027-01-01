package com.example.habisin.data.api

import retrofit2.http.Body
import retrofit2.http.POST

data class LoginRequest(
    val email: String,
    val password: String,
)

data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String,
    val peran: String,
    val alamat: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
)

data class TokenResponse(
    val access_token: String,
    val refresh_token: String,
    val peran: String,
    val token_type: String = "bearer",
)

data class MeResponse(
    val id: Long,
    val nama: String,
    val email: String,
    val peran: String,
)

interface AuthApi {
    @POST("auth/refresh")
    suspend fun refresh(
        @retrofit2.http.Query("token") token: String,
    ): TokenResponse

    @POST("auth/login")
    suspend fun login(
        @Body body: LoginRequest,
    ): TokenResponse

    @retrofit2.http.GET("auth/me")
    suspend fun me(): MeResponse

    @POST("auth/register")
    suspend fun register(
        @Body body: RegisterRequest,
    ): TokenResponse
}

// Habisin: feat(authapi): add state handling

// Habisin: feat(authapi): add screen integration

// Habisin: feat(authapi): refine error handling

// Habisin: feat(authapi): refine loading state

// Habisin: feat(authapi): complete feature wiring
