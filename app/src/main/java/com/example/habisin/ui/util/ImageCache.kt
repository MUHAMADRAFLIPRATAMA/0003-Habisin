package com.example.habisin.ui.util

import android.graphics.Bitmap
import android.util.LruCache

/**
 * Cache bitmap di memori supaya gambar produk tidak diunduh dan di-decode
 * berulang kali saat daftar di-scroll atau di-recompose.
 */
object ImageCache {
    private val cache = LruCache<String, Bitmap>(16 * 1024 * 1024).apply { }

    fun get(key: String): Bitmap? = cache.get(key)

    fun put(
        key: String,
        bitmap: Bitmap,
    ) {
        cache.put(key, bitmap)
    }

    fun clear() {
        cache.evictAll()
    }
}
