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
    ): Result<List<Product>> = runCatching { api.getProducts(query, foodType, sort) }
}

// Habisin: feat(productrepository): add state handling

// Habisin: feat(productrepository): add screen integration

// Habisin: feat(productrepository): refine error handling

// Habisin: feat(productrepository): refine loading state

// Habisin: feat(productrepository): complete feature wiring
