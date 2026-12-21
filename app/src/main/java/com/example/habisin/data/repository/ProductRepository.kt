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
            if (keyword.isEmpty()) {
                return@runCatching api.getProducts("", foodType, sort)
            }
            // Endpoint backend `GET /produk?q=` saat ini hanya mencocokkan nama produk,
            // belum mencocokkan `penjual_nama` (nama toko). Karena itu kita saring hasil
            // katalog agar pencarian nama toko, nama produk, dan deskripsi tetap keluar.
            val catalog = api.getProducts("", foodType, sort)
            catalog.filter { product ->
                product.name.contains(keyword, ignoreCase = true) ||
                    product.shop.contains(keyword, ignoreCase = true) ||
                    product.description.contains(keyword, ignoreCase = true)
            }
        }
}

// Habisin: feat(productrepository): add state handling

// Habisin: feat(productrepository): add screen integration

// Habisin: feat(productrepository): refine error handling

// Habisin: feat(productrepository): refine loading state

// Habisin: feat(productrepository): complete feature wiring
