package com.example.habisin.data.api

import com.example.habisin.data.session.SessionEvents
import com.example.habisin.data.session.SessionStore
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val session: SessionStore,
    private val baseUrl: String,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val token = session.accessToken()
        val request =
            original
                .newBuilder()
                .apply {
                    if (!token.isNullOrBlank()) header("Authorization", "Bearer $token")
                }.build()
        val response = chain.proceed(request)
        if (response.code() != 401 || original.header("X-Token-Retry") != null) return response
        val refresh = session.refreshToken() ?: return response
        val refreshResponse = ApiClient.refreshAccess(refresh)
        if (refreshResponse == null) {
            session.clear()
            SessionEvents.notifyExpired()
            response.close()
            return chain.proceed(original.newBuilder().header("X-Token-Retry", "1").build())
        }
        response.close()
        session.save(refreshResponse.access_token, refreshResponse.refresh_token, refreshResponse.peran)
        return chain.proceed(
            original
                .newBuilder()
                .header("Authorization", "Bearer ${refreshResponse.access_token}")
                .header("X-Token-Retry", "1")
                .build(),
        )
    }
}
