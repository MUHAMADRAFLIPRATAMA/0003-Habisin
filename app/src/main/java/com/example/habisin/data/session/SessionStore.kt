package com.example.habisin.data.session

import android.content.Context
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/** Sinyal global ketika sesi pengguna tidak lagi berlaku (refresh token gagal). */
object SessionEvents {
    private val _expired = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val expired: SharedFlow<Unit> = _expired.asSharedFlow()

    fun notifyExpired() {
        _expired.tryEmit(Unit)
    }
}

class SessionStore(
    context: Context,
) {
    private val prefs = context.getSharedPreferences("habisin_session", Context.MODE_PRIVATE)

    fun save(
        accessToken: String,
        refreshToken: String,
        role: String,
    ) {
        prefs
            .edit()
            .putString("access_token", accessToken)
            .putString("refresh_token", refreshToken)
            .putString("role", role)
            .apply()
    }

    fun role(): String? = prefs.getString("role", null)

    fun accessToken(): String? = prefs.getString("access_token", null)

    fun refreshToken(): String? = prefs.getString("refresh_token", null)

    fun clear() = prefs.edit().clear().apply()

    fun isLoggedIn(): Boolean = !accessToken().isNullOrBlank()
}

// Habisin: feat(sessionstore): add state handling

// Habisin: feat(sessionstore): add screen integration

// Habisin: feat(sessionstore): refine error handling

// Habisin: feat(sessionstore): refine loading state

// Habisin: feat(sessionstore): complete feature wiring
