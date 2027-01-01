package com.example.habisin.viewmodel

import com.example.habisin.ui.util.UiText
import com.example.habisin.ui.util.Validation
import com.example.habisin.R
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.habisin.data.api.ApiClient
import com.example.habisin.data.api.LoginRequest
import com.example.habisin.data.api.RegisterRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

class AuthViewModel(
    application: android.app.Application,
) : AndroidViewModel(application) {
    private val session =
        com.example.habisin.data.session
            .SessionStore(application)
    private val validation = Validation(application.resources)
    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()
    private val _error = MutableStateFlow<UiText?>(null)
    val error = _error.asStateFlow()

    fun login(
        email: String,
        password: String,
        onSuccess: () -> Unit,
    ) {
        val validationResult = validation.login(email, password)
        if (!validationResult.isValid) {
            _error.value = validationResult.message
            return
        }
        request(isLogin = true) {
            ApiClient.authApi.login(LoginRequest(email.trim(), password)).also { session.save(it.access_token, it.refresh_token, it.peran) }
            onSuccess()
        }
    }

    fun register(
        name: String,
        email: String,
        password: String,
        confirmPassword: String,
        seller: Boolean,
        agreed: Boolean,
        sellerAddress: String? = null,
        sellerLat: Double? = null,
        sellerLng: Double? = null,
        onSuccess: () -> Unit,
    ) {
        val validationResult = validation.register(name, email, password, confirmPassword, agreed)
        if (!validationResult.isValid) {
            _error.value = validationResult.message
            return
        }
        request {
            ApiClient.authApi.register(RegisterRequest(name.trim(), email.trim(), password, if (seller) "penjual" else "pembeli", if (seller) sellerAddress?.takeIf { it.isNotBlank() } else null, if (seller) sellerLat else null, if (seller) sellerLng else null))
            session.clear()
            onSuccess()
        }
    }

    private fun request(isLogin: Boolean = false, action: suspend () -> Unit) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            runCatching { action() }.onFailure { error ->
                _error.value =
                    when (error) {
                        is HttpException -> {
                            when (error.code()) {
                                401 -> UiText.Res(R.string.msg_auth_wrong_credentials)
                                400, 403 -> if (isLogin) UiText.Res(R.string.msg_auth_wrong_credentials) else UiText.Res(R.string.msg_auth_rejected, listOf(error.code()))
                                409 -> UiText.Res(R.string.msg_auth_email_taken)
                                422 -> UiText.Res(R.string.msg_auth_invalid)
                                else -> UiText.Res(R.string.msg_auth_rejected, listOf(error.code()))
                            }
                        }

                        else -> {
                            error.message?.takeIf { it.isNotBlank() }?.let { UiText.Raw(it) }
                                ?: UiText.Res(R.string.msg_request_failed)
                        }
                    }
            }
            _loading.value = false
        }
    }
}

// Habisin: feat(authviewmodel): add state handling

// Habisin: feat(authviewmodel): add screen integration

// Habisin: feat(authviewmodel): refine error handling

// Habisin: feat(authviewmodel): refine loading state

// Habisin: feat(authviewmodel): complete feature wiring
