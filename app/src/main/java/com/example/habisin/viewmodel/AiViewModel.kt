package com.example.habisin.viewmodel

import com.example.habisin.ui.util.UiText
import com.example.habisin.ui.util.Validation
import com.example.habisin.R
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.habisin.data.api.ApiClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AiChatMessage(
    val text: String,
    val fromUser: Boolean,
)

/** Membersihkan simbol markdown (`**`, `*`, `#`, `` ` ``, dsb.) agar jawaban AI terasa natural. */
fun cleanAiText(raw: String): String =
    raw
        .replace(Regex("\\*\\*|__|~~|`"), "")
        .replace(Regex("(?m)^\\s*#{1,6}\\s+"), "")
        .replace(Regex("(?m)^\\s*[-*•]\\s+"), "")
        .replace(Regex("(?m)\\*"), "")
        .replace(Regex("\\n{3,}"), "\n\n")
        .trim()

class AiViewModel(application: Application) : AndroidViewModel(application) {
    private val validation = Validation(application.resources)
    private val _messages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val messages = _messages.asStateFlow()
    private val _result = MutableStateFlow<String?>(null)
    val result = _result.asStateFlow()
    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()
    private val _error = MutableStateFlow<UiText?>(null)
    val error = _error.asStateFlow()
    private val _products = MutableStateFlow<List<com.example.habisin.data.model.Product>>(emptyList())
    val products = _products.asStateFlow()
    private val _answer = MutableStateFlow<String?>(null)
    val answer = _answer.asStateFlow()
    private val _chatAnswer = MutableStateFlow<String?>(null)
    val chatAnswer = _chatAnswer.asStateFlow()
    private val _chatProducts = MutableStateFlow<List<com.example.habisin.data.api.ChatProduct>>(emptyList())
    val chatProducts = _chatProducts.asStateFlow()

    fun chat(
        text: String,
        productContext: String? = null,
    ) = viewModelScope.launch {
        val validationResult = validation.aiMessage(text)
        if (!validationResult.isValid) {
            _error.value = validationResult.message
            return@launch
        }
        val clean = text.trim()
        val requestText =
            if (productContext.isNullOrBlank()) {
                clean
            } else {
                getApplication<Application>().getString(
                    R.string.ai_product_context_prompt,
                    productContext,
                    clean,
                )
            }
        _messages.value = _messages.value + AiChatMessage(clean, true)
        _chatProducts.value = emptyList()
        _loading.value = true
        _error.value = null
        runCatching {
            ApiClient.aiApi.chat(
                com.example.habisin.data.api
                    .ChatRequest(requestText),
            )
        }.onSuccess { response ->
            val cleaned = cleanAiText(response.jawaban)
            _messages.value = _messages.value + AiChatMessage(cleaned, false)
            _chatAnswer.value = cleaned
            _chatProducts.value =
                if (productContext.isNullOrBlank()) {
                    response.produk
                } else {
                    response.produk.filter {
                        it.nama.equals(
                            productContext,
                            ignoreCase = true,
                        )
                    }
                }
        }.onFailure { _error.value = UiText.Res(R.string.msg_ai_unavailable) }
        _loading.value = false
    }

    fun askProduct(
        productId: Long,
        question: String,
    ) = viewModelScope.launch {
        val validationResult = validation.id(productId).let { idResult ->
            if (idResult.isValid) validation.aiMessage(question) else idResult
        }
        if (!validationResult.isValid) {
            _error.value = validationResult.message
            return@launch
        }
        _loading.value = true
        _error.value = null
        runCatching {
            ApiClient.aiApi.askProduct(
                com.example.habisin.data.api
                    .AskProductRequest(productId, question),
            )
        }.onSuccess { _answer.value = cleanAiText(it.jawaban + "\n\n" + it.catatan) }
            .onFailure { _error.value = UiText.Res(R.string.msg_ai_unavailable) }
        _loading.value = false
    }

    fun smartSearch(text: String) =
        viewModelScope.launch {
            val validationResult = validation.aiMessage(text)
            if (!validationResult.isValid) {
                _error.value = validationResult.message
                return@launch
            }
            _loading.value = true
            _error.value = null
            runCatching {
                ApiClient.aiApi.smartSearch(
                    com.example.habisin.data.api
                        .SmartSearchRequest(text.trim()),
                )
            }.onSuccess { response ->
                val app = getApplication<Application>()
                _products.value = response.produk
                val names = response.produk.joinToString(app.getString(R.string.list_separator)) { it.name }
                _result.value =
                    if (names.isEmpty()) {
                        app.getString(R.string.ai_smart_search_empty, response.kata_kunci)
                    } else {
                        app.getString(R.string.ai_smart_search_result, response.kata_kunci, response.produk.size, names)
                    }
            }.onFailure { _error.value = UiText.Res(R.string.msg_ai_unavailable) }
            _loading.value = false
        }

    fun impact() =
        viewModelScope.launch {
            _loading.value = true
            runCatching {
                ApiClient.aiApi.myImpact()
            }.onSuccess { _result.value = cleanAiText(it.ringkasan) }.onFailure { _error.value = UiText.Res(R.string.msg_ai_unavailable) }
            _loading.value = false
        }

    fun summary() =
        viewModelScope.launch {
            _loading.value = true
            runCatching { ApiClient.aiApi.salesSummary() }.onSuccess { _result.value = cleanAiText(it.ringkasan) }.onFailure {
                _error.value =
                    UiText.Res(R.string.msg_ai_unavailable)
            }
            _loading.value = false
        }

    fun clear() {
        _result.value = null
        _error.value = null
    }
}
