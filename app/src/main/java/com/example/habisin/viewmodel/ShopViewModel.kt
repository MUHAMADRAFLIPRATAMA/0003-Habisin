package com.example.habisin.viewmodel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habisin.data.api.ApiClient
import com.example.habisin.data.api.ShopResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ShopViewModel : ViewModel() {
    private val _shops = MutableStateFlow<List<ShopResponse>>(emptyList())
    val shops = _shops.asStateFlow()

    fun load() = viewModelScope.launch { runCatching { ApiClient.shopApi.shops() }.onSuccess { _shops.value = it } }
}
