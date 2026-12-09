package com.example.habisin.viewmodel

import com.example.habisin.ui.util.UiText
import com.example.habisin.R
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habisin.data.api.ApiClient
import com.example.habisin.data.model.Product
import com.example.habisin.data.repository.NetworkProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {
    private val repository = NetworkProductRepository(ApiClient.productApi)
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()
    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products.asStateFlow()
    private val _foodType = MutableStateFlow<String?>(null)
    private val _sort = MutableStateFlow("terbaru")
    val sort: StateFlow<String> = _sort.asStateFlow()
    val foodType: StateFlow<String?> = _foodType.asStateFlow()
    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()
    private val _error = MutableStateFlow<UiText?>(null)
    val error: StateFlow<UiText?> = _error.asStateFlow()

    init {
        search("")
    }

    fun search(
        value: String,
        foodType: String? = _foodType.value,
        sort: String = _sort.value,
    ) {
        _sort.value = sort
        _query.value = value
        _foodType.value = foodType
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            repository
                .search(value, foodType, sort)
                .onSuccess { _products.value = it }
                .onFailure { error ->
                    val detail = error.message.orEmpty()
                    _error.value =
                        if (detail.isBlank()) {
                            UiText.Res(R.string.msg_home_load_failed, listOf(UiText.Res(R.string.msg_check_connection)))
                        } else {
                            UiText.Res(R.string.msg_home_load_failed, listOf(detail))
                        }
                }
            _loading.value = false
        }
    }
}

// Habisin: feat(homeviewmodel): add state handling

// Habisin: feat(homeviewmodel): add screen integration

// Habisin: feat(homeviewmodel): refine error handling

// Habisin: feat(homeviewmodel): refine loading state

// Habisin: feat(homeviewmodel): complete feature wiring
