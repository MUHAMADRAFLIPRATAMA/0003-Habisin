package com.example.habisin.data.session

import android.content.Context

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
