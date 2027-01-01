package com.example.habisin.viewmodel

import com.example.habisin.ui.util.UiText
import com.example.habisin.ui.util.Validation
import com.example.habisin.R
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.habisin.data.api.ApiClient
import com.example.habisin.data.api.ApiError
import com.example.habisin.data.api.CartInsightResponse
import com.example.habisin.data.api.CartQuestionRequest
import com.example.habisin.data.api.CartRequest
import com.example.habisin.data.api.CartResponse
import com.example.habisin.data.api.CartUpdateRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Menyimpan seluruh state layar keranjang: daftar item, QR, dan jawaban AI.
class CartViewModel(application: Application) : AndroidViewModel(application) {
    private val validation = Validation(application.resources)
    private val _items = MutableStateFlow<List<CartResponse>>(emptyList())
    val items = _items.asStateFlow()
    private val _message = MutableStateFlow<UiText?>(null)
    val message = _message.asStateFlow()
    private val _checkoutQr = MutableStateFlow<com.example.habisin.data.api.CheckoutQrResponse?>(null)
    val checkoutQr = _checkoutQr.asStateFlow()

    // Fitur AI keranjang: deteksi isi keranjang dan jawaban pertanyaan pembeli.
    private val _aiInsight = MutableStateFlow<CartInsightResponse?>(null)
    val aiInsight = _aiInsight.asStateFlow()
    private val _aiAnswer = MutableStateFlow<String?>(null)
    val aiAnswer = _aiAnswer.asStateFlow()
    private val _aiLoading = MutableStateFlow(false)
    val aiLoading = _aiLoading.asStateFlow()

    // Memuat ringkasan AI isi keranjang sekali saat layar dibuka.
    fun loadAiInsight() =
        viewModelScope.launch {
            runCatching { ApiClient.aiApi.cartInsight() }
                .onSuccess { _aiInsight.value = it }
                // Biarkan data terakhir tetap tampil bila permintaan gagal sesaat.
                .onFailure { /* deteksi bersifat opsional, galat tidak perlu mengganggu layar */ }
        }

    // Mengirim pertanyaan pengguna beserta konteks keranjang ke server.
    fun tanyaAi(pertanyaan: String) =
        viewModelScope.launch {
            val validationResult = validation.aiMessage(pertanyaan)
            if (!validationResult.isValid) {
                _message.value = validationResult.message
                return@launch
            }
            val isi = pertanyaan.trim()
            _aiLoading.value = true
            runCatching { ApiClient.aiApi.askCart(CartQuestionRequest(isi)) }
                .onSuccess { jawab ->
                    _aiAnswer.value = cleanAiText(jawab.jawaban)
                    jawab.ringkasan?.let { ringkas ->
                        _aiInsight.value =
                            CartInsightResponse(
                                item = jawab.item,
                                ringkasan = ringkas,
                                dari_gemini = jawab.dari_gemini,
                                // Ikuti status model dari server, jangan dipaksa true.
                                model_tersedia = jawab.dari_gemini || _aiInsight.value?.model_tersedia == true,
                            )
                    }
                }.onFailure { _message.value = ApiError.message(it, R.string.msg_cart_ai_failed) }
            _aiLoading.value = false
        }

    // Menutup jawaban AI agar kartu kembali ke bentuk ringkas.
    fun clearAiAnswer() {
        _aiAnswer.value = null
    }

    // Membersihkan pesan sekali tampil setelah snackbar muncul.
    fun clearMessage() {
        _message.value = null
    }

    // Checkout: membuat sesi pembayaran dan mengambil kode QR.
    fun checkout() =
        viewModelScope.launch {
            if (_items.value.isEmpty()) {
                _message.value = UiText.Res(R.string.cart_empty)
                return@launch
            }
            runCatching { ApiClient.cartApi.checkout() }
                .onSuccess { sesi ->
                    load()
                    loadQr(sesi.session_id)
                }.onFailure {
                    _message.value = ApiError.message(it, R.string.msg_checkout_failed)
                }
        }

    // Mengambil gambar QR untuk sesi checkout tertentu.
    fun loadQr(id: Long) =
        viewModelScope.launch {
            val validationResult = validation.id(id)
            if (!validationResult.isValid) {
                _message.value = validationResult.message
                return@launch
            }
            runCatching { ApiClient.cartApi.checkoutQr(id) }
                .onSuccess { _checkoutQr.value = it }
                .onFailure { _message.value = ApiError.message(it, R.string.msg_qr_failed) }
        }

    // Menerbitkan kode QR baru ketika kode lama kedaluwarsa.
    fun refreshQr() =
        viewModelScope.launch {
            val id = _checkoutQr.value?.session_id ?: return@launch
            val validationResult = validation.id(id)
            if (!validationResult.isValid) {
                _message.value = validationResult.message
                return@launch
            }
            runCatching { ApiClient.cartApi.refreshCheckout(id) }
                .onSuccess { _checkoutQr.value = it }
                .onFailure { _message.value = ApiError.message(it, R.string.msg_qr_refresh_failed) }
        }

    // Memantau status pembayaran sampai sesi ditandai lunas.
    fun pollCheckoutStatus() =
        viewModelScope.launch {
            val id = _checkoutQr.value?.session_id ?: return@launch
            val validationResult = validation.id(id)
            if (!validationResult.isValid) {
                _message.value = validationResult.message
                return@launch
            }
            runCatching { ApiClient.cartApi.checkoutStatus(id) }.onSuccess {
                if (it.status == STATUS_LUNAS) {
                    _checkoutQr.value = null
                    _message.value = UiText.Res(R.string.msg_payment_success)
                    load()
                }
            }
        }

    fun clearCheckout() {
        _checkoutQr.value = null
    }

    // Memuat daftar keranjang, dengan pencarian opsional.
    fun load(query: String = "") =
        viewModelScope.launch {
            runCatching { ApiClient.cartApi.list(query) }
                .onSuccess {
                    _items.value = it
                    // Jawaban lama tidak relevan lagi setelah isi keranjang berubah.
                    clearAiAnswer()
                    loadAiInsight()
                }.onFailure { _message.value = ApiError.message(it, R.string.msg_cart_failed) }
        }

    fun add(
        productId: Long,
        quantity: Int,
        stock: Int,
    ) = viewModelScope.launch {
        val validationResult = validation.id(productId).let { idResult ->
            if (idResult.isValid) validation.quantity(quantity, stock) else idResult
        }
        if (!validationResult.isValid) {
            _message.value = validationResult.message
            return@launch
        }
        runCatching { ApiClient.cartApi.add(CartRequest(productId, quantity)) }
            .onSuccess {
                _message.value = UiText.Res(R.string.msg_cart_added)
            }.onFailure { _message.value = ApiError.message(it, R.string.msg_cart_add_failed) }
    }

    fun update(
        id: Long,
        quantity: Int,
        stock: Int,
    ) = viewModelScope.launch {
        val validationResult = validation.id(id).let { idResult ->
            if (idResult.isValid) validation.quantity(quantity, stock) else idResult
        }
        if (!validationResult.isValid) {
            _message.value = validationResult.message
            return@launch
        }
        runCatching { ApiClient.cartApi.update(id, CartUpdateRequest(quantity)) }
            .onSuccess { load() }
            .onFailure { _message.value = ApiError.message(it, R.string.msg_cart_update_failed) }
    }

    fun remove(id: Long) =
        viewModelScope.launch {
            val validationResult = validation.id(id)
            if (!validationResult.isValid) {
                _message.value = validationResult.message
                return@launch
            }
            runCatching { ApiClient.cartApi.delete(id) }
                .onSuccess { _items.value = _items.value.filterNot { it.id == id } }
                .onFailure { _message.value = ApiError.message(it, R.string.msg_cart_delete_failed) }
        }

    companion object {
        /** Nilai `status` pada respons sesi checkout ketika pembayaran sudah masuk. */
        const val STATUS_LUNAS = "dibayar"
    }
}

// Habisin: feat(cartviewmodel): add API contract

// Habisin: feat(cartviewmodel): add state handling

// Habisin: feat(cartviewmodel): add screen integration

// Habisin: feat(cartviewmodel): refine error handling

// Habisin: feat(cartviewmodel): refine loading state

// Habisin: feat(cartviewmodel): complete feature wiring
