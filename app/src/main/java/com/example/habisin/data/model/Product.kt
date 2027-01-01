package com.example.habisin.data.model

import com.google.gson.annotations.SerializedName

data class Product(
    val id: Long,
    @SerializedName("nama") val name: String = "",
    @SerializedName("deskripsi") val description: String = "",
    @SerializedName("harga_normal") val normalPrice: Int = 0,
    @SerializedName("harga_diskon") val discountPrice: Int = 0,
    @SerializedName("stok") val stock: Int = 0,
    @SerializedName("jenis_makanan") val foodType: String = "lainnya",
    @SerializedName("batas_konsumsi") val consumeBy: String? = null,
    @SerializedName("cara_penyimpanan") val storage: String = "suhu_ruang",
    @SerializedName("gambar_url") val imageUrl: String? = null,
    @SerializedName("penjual_nama") val sellerName: String? = null,
    @SerializedName("penjual_alamat") val sellerAddress: String? = null,
    @SerializedName("penjual_lat") val sellerLat: Double? = null,
    @SerializedName("penjual_lng") val sellerLng: Double? = null,
) {
    val shop: String get() = sellerName.orEmpty()
}

// Habisin: feat(product): add state handling

// Habisin: feat(product): add screen integration

// Habisin: feat(product): refine error handling

// Habisin: feat(product): refine loading state

// Habisin: feat(product): complete feature wiring
