package com.example.habisin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.habisin.R
import com.example.habisin.data.session.LocationStore
import com.example.habisin.navigation.Routes
import com.example.habisin.ui.components.EmptyState
import com.example.habisin.ui.components.HabisinCard
import com.example.habisin.ui.components.HabisinIcon
import com.example.habisin.ui.components.HabisinIconKind
import com.example.habisin.ui.components.HabisinScreen
import com.example.habisin.ui.components.ProductCard
import com.example.habisin.ui.components.StockPill
import com.example.habisin.ui.theme.HabisinColor
import com.example.habisin.ui.util.asString
import com.example.habisin.ui.util.formatJarak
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
    val context = LocalContext.current
    val buyerLocation = remember { LocationStore(context).savedLocation() }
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
    DisposableEffect(Unit) {
        onDispose { snackbar.currentSnackbarData?.dismiss() }
    }

    val availableProducts = shop?.produk.orEmpty().filter { it.stock > 0 }
    val distanceKm =
        if (buyerLocation != null && shop?.latitude != null && shop.longitude != null) {
            LocationStore.distanceKm(
                buyerLocation.latitude,
                buyerLocation.longitude,
                shop.latitude,
                shop.longitude,
            )
        } else {
            null
        }
    val distanceLabel = distanceKm?.let { stringResource(R.string.store_distance, formatJarak(it)) }
    val locationLine =
        listOfNotNull(shop?.alamat?.takeIf { it.isNotBlank() }, distanceLabel)
            .joinToString(stringResource(R.string.list_separator))

    HabisinScreen(
        title = shop?.nama ?: stringResource(R.string.shops_title),
        subtitle = stringResource(R.string.products_available, availableProducts.size),
        onBack = { nav.popBackStack() },
        snackbarHostState = snackbar,
    ) { pad ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize().padding(pad),
            contentPadding =
                PaddingValues(
                    horizontal = dimensionResource(R.dimen.screen_padding),
                    vertical = dimensionResource(R.dimen.section_gap),
                ),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12)),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                HabisinCard(color = HabisinColor.GreenTint) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12)),
                    ) {
                        Box(
                            Modifier
                                .size(dimensionResource(R.dimen.thumb_56))
                                .background(
                                    HabisinColor.GreenSoft,
                                    RoundedCornerShape(dimensionResource(R.dimen.radius_16)),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            HabisinIcon(
                                HabisinIconKind.Store,
                                size = dimensionResource(R.dimen.icon_24),
                                color = HabisinColor.Green,
                            )
                        }
                        Column(
                            Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_2)),
                        ) {
                            Text(
                                shop?.nama.orEmpty(),
                                style = MaterialTheme.typography.titleLarge,
                                color = HabisinColor.Ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                stringResource(R.string.shop_profile_title),
                                style = MaterialTheme.typography.labelMedium,
                                color = HabisinColor.Green,
                            )
                        }
                        StockPill(stringResource(R.string.products_available, availableProducts.size))
                    }
                    if (locationLine.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_4)),
                        ) {
                            HabisinIcon(
                                HabisinIconKind.Pin,
                                size = dimensionResource(R.dimen.icon_14),
                                color = HabisinColor.Green,
                            )
                            Text(
                                locationLine,
                                style = MaterialTheme.typography.labelLarge,
                                color = HabisinColor.Ink2,
                            )
                        }
                    }
                }
            }

            if (availableProducts.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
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
