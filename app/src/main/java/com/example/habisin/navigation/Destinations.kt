package com.example.habisin.navigation

import android.os.Bundle
import androidx.compose.runtime.Composable
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.habisin.ui.screens.AiScreen
import com.example.habisin.ui.screens.CartScreen
import com.example.habisin.ui.screens.FavoritesScreen
import com.example.habisin.ui.screens.HomeScreen
import com.example.habisin.ui.screens.LoginScreen
import com.example.habisin.ui.screens.OrdersScreen
import com.example.habisin.ui.screens.ProfileScreen
import com.example.habisin.ui.screens.RegisterScreen
import com.example.habisin.ui.screens.ReceiptsScreen
import com.example.habisin.ui.screens.ReviewsScreen
import com.example.habisin.ui.screens.SellerScreen
import com.example.habisin.ui.screens.ShopDetailScreen
import com.example.habisin.ui.screens.ShopScreen

/**
 * Satu destination aplikasi: route + argumen + konten.
 *
 * Semua destination terdaftar di [appDestinations], sehingga NavHost cukup
 * meng-iterate list ini. Tambah screen baru cukup tambah 1 entry di sini,
 * tidak perlu menyentuh NavHost.
 */
data class AppDestination(
    val route: String,
    val arguments: List<NamedNavArgument> = emptyList(),
    val content: @Composable (nav: NavHostController, args: Bundle?) -> Unit,
)

val appDestinations: List<AppDestination> = listOf(
    AppDestination(Routes.LOGIN) { nav, _ -> LoginScreen(nav) },
    AppDestination(Routes.REGISTER) { nav, _ -> RegisterScreen(nav) },
    AppDestination(Routes.HOME) { nav, _ -> HomeScreen(nav) },
    AppDestination(Routes.PROFILE) { nav, _ -> ProfileScreen(nav) },
    AppDestination(Routes.SELLER) { nav, _ -> SellerScreen(nav) },
    AppDestination(Routes.ORDERS) { nav, _ -> OrdersScreen(nav) },
    AppDestination(Routes.AI) { nav, _ -> AiScreen(nav) },
    AppDestination(Routes.FAVORITES) { nav, _ -> FavoritesScreen(nav) },
    AppDestination(Routes.REVIEWS) { nav, _ -> ReviewsScreen(nav) },
    AppDestination(Routes.RECEIPTS) { nav, _ -> ReceiptsScreen(nav) },
    AppDestination(Routes.CART) { nav, _ -> CartScreen(nav) },
    AppDestination(Routes.SHOPS) { nav, _ -> ShopScreen(nav) },
    AppDestination(
        route = Routes.SHOP_DETAIL,
        arguments = listOf(navArgument("id") { type = NavType.LongType }),
    ) { nav, args -> ShopDetailScreen(nav, args?.getLong("id") ?: 0L) },
)
