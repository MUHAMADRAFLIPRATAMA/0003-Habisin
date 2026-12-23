package com.example.habisin.viewmodel

import com.example.habisin.ui.util.UiText
import com.example.habisin.ui.util.Validation
import com.example.habisin.R
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.habisin.data.api.ApiClient
import com.example.habisin.data.api.ApiError
import com.example.habisin.data.api.OrderRequest
import com.example.habisin.data.api.OrderResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class OrderViewModel(application: Application) : AndroidViewModel(application) {
    private val validation = Validation(application.resources)
    private val _orders = MutableStateFlow<List<OrderResponse>>(emptyList())
    val orders = _orders.asStateFlow()
    private val _message = MutableStateFlow<UiText?>(null)
    val message = _message.asStateFlow()
    private val _paymentQr = MutableStateFlow<com.example.habisin.data.api.PaymentQrResponse?>(null)
    val paymentQr = _paymentQr.asStateFlow()

    fun clearMessage() {
        _message.value = null
    }

    fun loadPaymentQr(id: Long) =
        viewModelScope.launch {
            val validationResult = validation.id(id)
            if (!validationResult.isValid) {
                _message.value = validationResult.message
                return@launch
            }
            runCatching { ApiClient.orderApi.paymentQr(id) }
                .onSuccess { _paymentQr.value = it }
                .onFailure { _message.value = ApiError.message(it, R.string.msg_qr_failed) }
        }

    fun clearPaymentQr() {
        _paymentQr.value = null
    }

    fun refreshAfterQr() = loadMine()

    fun create(
        productId: Long,
        quantity: Int,
        stock: Int,
        onSuccess: () -> Unit = {},
    ) = viewModelScope.launch {
        val validationResult = validation.id(productId).let { idResult ->
            if (idResult.isValid) validation.quantity(quantity, stock) else idResult
        }
        if (!validationResult.isValid) {
            _message.value = validationResult.message
            return@launch
        }
        runCatching { ApiClient.orderApi.create(OrderRequest(productId, quantity)) }
            .onSuccess {
                _message.value = UiText.Res(R.string.msg_order_created)
                onSuccess()
            }.onFailure { _message.value = UiText.Res(R.string.msg_order_create_failed) }
    }

    fun loadMine() =
        viewModelScope.launch {
            runCatching { ApiClient.orderApi.mine(_query.value.trim()) }.onSuccess { _orders.value = it }
        }

    private val _query = MutableStateFlow("")
    val query = _query.asStateFlow()

    fun setQuery(value: String) {
        _query.value = value
        loadMine()
    }

    fun pay(id: Long) =
        viewModelScope.launch {
            val validationResult = validation.id(id)
            if (!validationResult.isValid) {
                _message.value = validationResult.message
                return@launch
            }
            runCatching { ApiClient.orderApi.pay(id) }
                .onSuccess {
                    _message.value = UiText.Res(R.string.msg_order_paid)
                    loadMine()
                }.onFailure { _message.value = UiText.Res(R.string.msg_order_pay_failed) }
        }

    fun cancel(id: Long) =
        viewModelScope.launch {
            val validationResult = validation.id(id)
            if (!validationResult.isValid) {
                _message.value = validationResult.message
                return@launch
            }
            runCatching { ApiClient.orderApi.cancel(id) }
                .onSuccess {
                    _message.value = UiText.Res(R.string.msg_order_cancelled)
                    loadMine()
                }.onFailure { _message.value = UiText.Res(R.string.msg_order_cancel_failed) }
        }
}
