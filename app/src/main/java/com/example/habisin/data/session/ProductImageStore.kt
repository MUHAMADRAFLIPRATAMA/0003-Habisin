package com.example.habisin.data.session

import android.content.Context

class ProductImageStore(
    context: Context,
) {
    private val prefs = context.getSharedPreferences("habisin_product_images", Context.MODE_PRIVATE)

    fun get(productId: Long): String? = prefs.getString(productId.toString(), null)

    fun save(
        productId: Long,
        uri: String,
    ) {
        prefs.edit().putString(productId.toString(), uri).apply()
    }
}
