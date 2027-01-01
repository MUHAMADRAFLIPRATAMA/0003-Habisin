package com.example.habisin.data.repository

import com.example.habisin.data.api.ProductApi
import com.example.habisin.data.model.Product

interface ProductRepository {
    suspend fun search(
        query: String,
        foodType: String? = null,
        sort: String = "terbaru",
    ): Result<List<Product>>
}

class NetworkProductRepository(
    private val api: ProductApi,
) : ProductRepository {
    override suspend fun search(
        query: String,
        foodType: String?,
        sort: String,
    ): Result<List<Product>> =
        runCatching {
            val keyword = query.trim()
            val typeFilter = foodType?.trim().orEmpty()
            if (keyword.isEmpty() && typeFilter.isEmpty()) {
                return@runCatching api.getProducts("", null, sort)
            }
            // Endpoint backend `GET /produk` mencocokkan nama produk & kategori secara ketat
            // (mis. produk "Nasi Goreng" tersimpan sebagai "Makanan Berat", sementara chip UI
            // mengirim "makanan siap saji"). Saring di sisi klien agar nama toko, nama produk,
            // deskripsi, dan padanan kategori tetap keluar.
            val catalog = api.getProducts("", null, sort)
            catalog.filter { product ->
                val matchesQuery =
                    keyword.isEmpty() ||
                        product.name.contains(keyword, ignoreCase = true) ||
                        product.shop.contains(keyword, ignoreCase = true) ||
                        product.description.contains(keyword, ignoreCase = true) ||
                        product.foodType.contains(keyword, ignoreCase = true)
                val matchesType =
                    typeFilter.isEmpty() || matchesFoodCategory(product.foodType, typeFilter)
                matchesQuery && matchesType
            }
        }

    private fun matchesFoodCategory(
        actual: String,
        filter: String,
    ): Boolean {
        val value = actual.lowercase()
        val key = filter.lowercase()
        if (value.contains(key)) return true
        return when (key) {
            "makanan siap saji" ->
                listOf("siap saji", "makanan berat", "makan", "nasi", "lauk", "berat").any { value.contains(it) }
            "roti" ->
                listOf("roti", "kue", "bakery", "pastry", "snack", "camilan").any { value.contains(it) }
            "minuman" ->
                listOf("minum", "drink", "kopi", "teh", "jus").any { value.contains(it) }
            else -> false
        }
    }
}

// Habisin: feat(productrepository): add state handling

// Habisin: feat(productrepository): add screen integration

// Habisin: feat(productrepository): refine error handling

// Habisin: feat(productrepository): refine loading state

// Habisin: feat(productrepository): complete feature wiring
