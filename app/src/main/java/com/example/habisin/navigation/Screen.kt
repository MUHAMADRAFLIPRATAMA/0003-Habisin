package com.example.habisin.navigation

/**
 * Daftar tujuan navigasi Habisin.
 *
 * Rute tidak lagi ditulis sebagai string literal di composable: setiap layar
 * memakai [Screen] sehingga salah ketik rute terdeteksi saat compile.
 */
sealed class Screen(val route: String) {
    // --- autentikasi ---
    data object Login : Screen("login")
    data object Register : Screen("register")

    // --- pembeli ---
    data object Home : Screen("home")
    data object Profile : Screen("profile")
    data object Cart : Screen("cart")
    data object Orders : Screen("orders")
    data object Favorites : Screen("favorites")
    data object Reviews : Screen("reviews")
    data object Receipts : Screen("receipts")
    data object Shops : Screen("shops")
    data object Ai : Screen("ai")
    data object AiProduct : Screen("ai_product/{product}") {
        const val ARG_PRODUCT = "product"

        fun route(product: String): String = "ai_product/$product"
    }

    data object ShopDetail : Screen("shop/{id}") {
        const val ARG_ID = "id"

        fun route(id: Long): String = "shop/$id"
    }

    // --- penjual ---
    data object Seller : Screen("seller")
    data object SellerProductForm : Screen("seller/product/form")
}
