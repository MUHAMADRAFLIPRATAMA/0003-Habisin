package com.example.habisin.viewmodel

import com.example.habisin.ui.util.UiText
import com.example.habisin.ui.util.Validation
import com.example.habisin.R
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.habisin.data.api.ApiClient
import com.example.habisin.data.api.ProductRequest
import com.example.habisin.data.model.Product
import com.example.habisin.data.storage.LocalFileStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ImageUpload(
    val fileName: String,
    val mimeType: String,
    val bytes: ByteArray,
)

class SellerViewModel(application: Application) : AndroidViewModel(application) {
    private val validation = Validation(application.resources)
    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products = _products.asStateFlow()
    private val _message = MutableStateFlow<UiText?>(null)
    val message = _message.asStateFlow()
    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()
    private val _orders = MutableStateFlow<List<com.example.habisin.data.api.OrderResponse>>(emptyList())
    val orders = _orders.asStateFlow()

    private val _productQuery = MutableStateFlow("")
    val productQuery = _productQuery.asStateFlow()

    fun setProductQuery(value: String) {
        _productQuery.value = value
    }

    fun visibleProducts(): List<Product> {
        val key = _productQuery.value.trim()
        if (key.isEmpty()) return _products.value
        return _products.value.filter {
            it.name.contains(key, ignoreCase = true) ||
                it.foodType.contains(key, ignoreCase = true)
        }
    }

    fun refresh() =
        request {
            _products.value = ApiClient.productApi.getMyProducts()
            runCatching { _orders.value = ApiClient.orderApi.all() }
        }

    fun updateOrderStatus(
        id: Long,
        status: String,
    ) {
        val validationResult = validation.id(id).let { idResult ->
            if (idResult.isValid) validation.orderStatus(status) else idResult
        }
        if (!validationResult.isValid) {
            _message.value = validationResult.message
            return
        }
        request {
            ApiClient.orderApi.updateStatus(id, status)
            _orders.value = ApiClient.orderApi.all()
        }
    }

    fun save(
        id: Long?,
        body: ProductRequest,
        image: ImageUpload? = null,
    ) {
        request {
            val validationResult = withContext(Dispatchers.IO) {
                val productResult = validation.product(
                    name = body.nama,
                    description = body.deskripsi,
                    normalPrice = body.harga_normal,
                    discountPrice = body.harga_diskon,
                    stock = body.stok,
                    foodType = body.jenis_makanan,
                    consumeBy = body.batas_konsumsi,
                    storage = body.cara_penyimpanan,
                )
                val imageResult = image?.let { validation.productImage(it.mimeType, it.bytes) }
                val idResult = id?.let(validation::id)
                listOf(productResult, imageResult, idResult)
                    .filterNotNull()
                    .firstOrNull { !it.isValid }
            }
            if (validationResult != null) {
                _message.value = validationResult.message
            } else {
                val normalizedBody = body.copy(batas_konsumsi = validation.normalizeExpiry(body.batas_konsumsi))
                val product = if (id == null) {
                    ApiClient.productApi.createProduct(normalizedBody)
                } else {
                    ApiClient.productApi.updateProduct(id, normalizedBody)
                }
                image?.let {
                    val requestBody = okhttp3.RequestBody.create(okhttp3.MediaType.parse(it.mimeType), it.bytes)
                    val part = okhttp3.MultipartBody.Part.createFormData("file", it.fileName, requestBody)
                    ApiClient.productApi.uploadImage(product.id, part)
                }
                _products.value = ApiClient.productApi.getMyProducts()
                _message.value = UiText.Res(R.string.msg_product_saved)
            }
        }
    }

    fun delete(id: Long) {
        val validationResult = validation.id(id)
        if (!validationResult.isValid) {
            _message.value = validationResult.message
            return
        }
        request {
            ApiClient.productApi.deleteProduct(id)
            _products.value = ApiClient.productApi.getMyProducts()
            _message.value = UiText.Res(R.string.msg_product_deleted)
        }
    }

    private val _aiText = MutableStateFlow<String?>(null)
    val aiText = _aiText.asStateFlow()
    private val _aiPrice = MutableStateFlow<Int?>(null)
    val aiPrice = _aiPrice.asStateFlow()
    private val _aiDescription = MutableStateFlow<String?>(null)
    val aiDescription = _aiDescription.asStateFlow()
    private val _salesSummary = MutableStateFlow<String?>(null)
    val salesSummary = _salesSummary.asStateFlow()
    private val _summaryLoading = MutableStateFlow(false)
    val summaryLoading = _summaryLoading.asStateFlow()

    fun loadSalesSummary() =
        viewModelScope.launch {
            _summaryLoading.value = true
            runCatching { ApiClient.aiApi.salesSummary() }
                .onSuccess { _salesSummary.value = cleanAiText(it.ringkasan) }
                .onFailure { _message.value = UiText.Res(R.string.msg_ai_unavailable) }
            _summaryLoading.value = false
        }

    fun exportOrdersCsv() =
        viewModelScope.launch {
            _loading.value = true
            runCatching {
                val csv =
                    withContext(Dispatchers.IO) {
                        ApiClient.reportApi.exportOrders().string()
                    }
                val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                val fileName = "laporan_pesanan_$stamp.csv"
                withContext(Dispatchers.IO) {
                    LocalFileStore(getApplication()).simpanTeks(LocalFileStore.FOLDER_LAPORAN, fileName, csv)
                }
            }.onSuccess { file ->
                _message.value = UiText.Res(R.string.msg_export_csv_saved, listOf(file.name))
            }.onFailure {
                _message.value = UiText.Res(R.string.msg_export_csv_failed)
            }
            _loading.value = false
        }

    fun suggestPrice(
        name: String,
        normal: Int,
        expiry: String? = null,
    ) = viewModelScope.launch {
        val validationResult = validation.priceSuggestion(name, normal, expiry)
        if (!validationResult.isValid) {
            _message.value = validationResult.message
            return@launch
        }
        _loading.value = true
        runCatching {
            ApiClient.aiApi.suggestPrice(
                com.example.habisin.data.api
                    .PriceAiRequest(name.trim(), normal, validation.normalizeExpiry(expiry)),
            )
        }.onSuccess {
            _aiPrice.value =
                it.harga_saran
            ; _aiText.value = cleanAiText(it.alasan)
        }.onFailure {
            _aiText.value = getApplication<Application>().getString(R.string.msg_ai_unavailable)
        }
        _loading.value = false
    }

    fun suggestDescription(
        name: String,
        type: String,
    ) = viewModelScope.launch {
        val validationResult = validation.productDescription(name, type)
        if (!validationResult.isValid) {
            _message.value = validationResult.message
            return@launch
        }
        _loading.value = true
        val result =
            runCatching {
                ApiClient.aiApi.productDescription(
                    com.example.habisin.data.api
                        .DescriptionAiRequest(name.trim(), type),
                )
            }
        result
            .onSuccess { response ->
                val cleaned = cleanAiText(response.deskripsi)
                _aiDescription.value = cleaned
                _aiText.value = cleaned
            }.onFailure {
                _aiDescription.value = null
                _aiText.value = getApplication<Application>().getString(R.string.msg_ai_unavailable)
            }
        _loading.value = false
    }

    fun clearMessage() {
        _message.value = null
        _aiText.value = null
    }

    private fun request(action: suspend () -> Unit) =
        viewModelScope.launch {
            _loading.value = true
            _message.value = null
            runCatching { action() }.onFailure { error ->
                _message.value =
                    error.message?.takeIf { it.isNotBlank() }?.let { UiText.Raw(it) }
                        ?: UiText.Res(R.string.msg_operation_failed)
            }
            _loading.value = false
        }
}
