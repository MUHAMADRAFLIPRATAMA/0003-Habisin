package com.example.habisin.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.habisin.R
import com.example.habisin.navigation.Routes
import com.example.habisin.ui.components.EmptyState
import com.example.habisin.ui.components.HabisinCard
import com.example.habisin.ui.components.HabisinIconKind
import com.example.habisin.ui.components.HabisinScreen
import com.example.habisin.ui.components.ProductCard
import com.example.habisin.ui.components.habisinContentPadding
import com.example.habisin.ui.theme.HabisinColor
import com.example.habisin.ui.util.asString
import com.example.habisin.viewmodel.CartViewModel
import com.example.habisin.viewmodel.OrderViewModel
import com.example.habisin.viewmodel.ShopViewModel
import com.example.habisin.viewmodel.SocialViewModel

@Composable
fun ShopDetailScreen(
    nav: NavHostController,
    id: Long,
    vm: ShopViewModel = viewModel(),
) {
    val shops by vm.shops.collectAsState()
    val shop = shops.firstOrNull { it.id == id }
    val orderVm: OrderViewModel = viewModel()
    val cartVm: CartViewModel = viewModel()
    val socialVm: SocialViewModel = viewModel()
    val favorites by socialVm.favorites.collectAsState()
    val orderMessage by orderVm.message.collectAsState()
    val cartMessage by cartVm.message.collectAsState()
    val socialMessage by socialVm.message.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        if (shops.isEmpty()) vm.load()
        socialVm.loadFavorites()
    }

    val orderMessageText = orderMessage?.asString()
    LaunchedEffect(orderMessageText) {
        if (orderMessageText != null) {
            orderVm.clearMessage()
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(orderMessageText, duration = SnackbarDuration.Short)
        }
    }
    val cartMessageText = cartMessage?.asString()
    LaunchedEffect(cartMessageText) {
        if (cartMessageText != null) {
            cartVm.clearMessage()
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(cartMessageText, duration = SnackbarDuration.Short)
        }
    }
    val socialMessageText = socialMessage?.asString()
    LaunchedEffect(socialMessageText) {
        if (socialMessageText != null) {
            socialVm.clearMessage()
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(socialMessageText, duration = SnackbarDuration.Short)
        }
    }
    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose { snackbar.currentSnackbarData?.dismiss() }
    }

    val availableProducts = shop?.produk.orEmpty().filter { it.stock > 0 }

    HabisinScreen(
        title = shop?.nama ?: stringResource(R.string.shops_title),
        subtitle = stringResource(R.string.products_available, availableProducts.size),
        onBack = { nav.popBackStack() },
        snackbarHostState = snackbar,
    ) { pad ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(pad),
            contentPadding = habisinContentPadding(),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12)),
        ) {
            item {
                HabisinCard(color = HabisinColor.GreenTint) {
                    Text(
                        stringResource(R.string.shop_profile_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = HabisinColor.Green,
                    )
                    Text(
                        shop?.nama.orEmpty(),
                        style = MaterialTheme.typography.headlineSmall,
                        color = HabisinColor.Ink,
                    )
                    Text(
                        stringResource(R.string.products_available, availableProducts.size),
                        style = MaterialTheme.typography.bodySmall,
                        color = HabisinColor.Muted,
                    )
                }
            }

            if (availableProducts.isEmpty()) {
                item {
                    EmptyState(
                        title = stringResource(R.string.shop_empty_products),
                        icon = HabisinIconKind.Box,
                    )
                }
            } else {
                items(availableProducts, key = { it.id }) { product ->
                    ProductCard(
                        product = product,
                        isFavorite = favorites.any { it.product_id == product.id },
                        onOrder = { productId, quantity, stock ->
                            orderVm.create(productId, quantity, stock)
                        },
                        onAddCart = { productId, quantity, stock ->
                            cartVm.add(productId, quantity, stock)
                        },
                        onAskAi = { selected ->
                            nav.currentBackStackEntry?.savedStateHandle?.apply {
                                set("ai_product", selected.name)
                                set("ai_product_id", selected.id)
                                set("ai_product_description", selected.description)
                                set("ai_product_price", selected.discountPrice)
                                set("ai_product_stock", selected.stock)
                            }
                            nav.navigate(Routes.AI)
                        },
                        onFavorite = { socialVm.toggle(product.id) },
                    )
                }
            }
        }
    }
}
