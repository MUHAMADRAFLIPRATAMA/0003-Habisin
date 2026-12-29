package com.example.habisin.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.habisin.R
import com.example.habisin.data.model.Product
import com.example.habisin.data.session.SessionStore
import com.example.habisin.navigation.Routes
import com.example.habisin.ui.components.ProductCard
import com.example.habisin.viewmodel.OrderViewModel
import com.example.habisin.viewmodel.ShopViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopDetailScreen(
    nav: NavHostController,
    id: Long,
    vm: ShopViewModel = viewModel(),
) {
    val shop =
        vm.shops
            .collectAsState()
            .value
            .firstOrNull { it.id == id }
    val orderVm: OrderViewModel = viewModel()
    val socialVm: com.example.habisin.viewmodel.SocialViewModel = viewModel()
    val favorites by socialVm.favorites.collectAsState()
    LaunchedEffect(Unit) {
        if (vm.shops.value.isEmpty()) vm.load()
        socialVm.loadFavorites()
    }
    Scaffold(topBar = { TopAppBar(title = { Text(shop?.nama ?: stringResource(R.string.shops_title)) }) }) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(dimensionResource(R.dimen.space_16)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12)),
        ) {
            item {
                Card(
                    Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                ) {
                    Column(Modifier.padding(dimensionResource(R.dimen.space_18)), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_6))) {
                        Text(shop?.nama ?: "", style = MaterialTheme.typography.headlineSmall)
                        Text(stringResource(R.string.shop_profile_title), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.products_available, shop?.produk?.size ?: 0))
                    }
                }
            }
            items(shop?.produk.orEmpty().filter { it.stock > 0 }, key = { it.id }) { product ->
                ProductCard(product = product, isFavorite = favorites.any { it.product_id == product.id }, onOrder = {
                    productId,
                    quantity,
                    stock,
                    ->
                    orderVm.create(productId, quantity, stock)
                }, onAskAi = { selected ->
                    nav.currentBackStackEntry?.savedStateHandle?.apply {
                        set("ai_product", selected.name)
                        set("ai_product_id", selected.id)
                        set("ai_product_description", selected.description)
                        set("ai_product_price", selected.discountPrice)
                        set("ai_product_stock", selected.stock)
                    }
                    nav.navigate(Routes.AI)
                }, onFavorite = { socialVm.toggle(product.id) })
            }
        }
    }
}
