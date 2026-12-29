@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.habisin.ui.screens
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.habisin.R
import com.example.habisin.navigation.Routes
import com.example.habisin.viewmodel.ShopViewModel

@Composable fun ShopScreen(
    nav: NavHostController,
    vm: ShopViewModel = viewModel(),
) {
    val allShops by vm.shops.collectAsState()
    val shops = allShops.filter { it.produk.isNotEmpty() }
    LaunchedEffect(Unit) { vm.load() }
    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.shops_title)) }) }) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(dimensionResource(R.dimen.space_16)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12)),
        ) {
            item {
                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_22)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                ) {
                    Column(Modifier.padding(dimensionResource(R.dimen.space_18)), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_4))) {
                        Text(stringResource(R.string.shops_title), style = MaterialTheme.typography.headlineSmall)
                        Text(stringResource(R.string.shops_count, shops.size), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            if (shops.isEmpty()) {
                item {
                    Card(
                        Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_20)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    ) {
                        Text(stringResource(R.string.not_found), Modifier.padding(dimensionResource(R.dimen.space_20)))
                    }
                }
            }
            items(shops, key = { it.id }) { shop ->
                Card(Modifier.fillMaxWidth().clickable { nav.navigate(Routes.shopDetail(shop.id)) }, shape = RoundedCornerShape(dimensionResource(R.dimen.radius_20))) {
                    Column(Modifier.padding(dimensionResource(R.dimen.space_16)), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_8))) {
                        Text(shop.nama, style = MaterialTheme.typography.titleLarge)
                        Text(
                            stringResource(R.string.products_available, shop.produk.size),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        HorizontalDivider()
                        Text(stringResource(R.string.shop_products_title), style = MaterialTheme.typography.titleMedium)
                        if (shop.produk.isEmpty()) {
                            Text(
                                stringResource(R.string.shop_empty_products),
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        shop.produk
                            .take(
                                3,
                            ).forEach {
                                Text(
                                    stringResource(R.string.bullet_product, it.name),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                    }
                }
            }
        }
    }
}
