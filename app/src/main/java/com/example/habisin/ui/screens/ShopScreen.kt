package com.example.habisin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.example.habisin.ui.components.habisinContentPadding
import com.example.habisin.ui.theme.HabisinColor
import com.example.habisin.viewmodel.ShopViewModel

@Composable
fun ShopScreen(
    nav: NavHostController,
    vm: ShopViewModel = viewModel(),
) {
    val allShops by vm.shops.collectAsState()
    val shops = allShops.filter { it.produk.isNotEmpty() }

    LaunchedEffect(Unit) { vm.load() }

    HabisinScreen(
        title = stringResource(R.string.shops_title),
        subtitle = stringResource(R.string.shops_count, shops.size),
        onBack = { nav.popBackStack() },
    ) { pad ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(pad),
            contentPadding = habisinContentPadding(),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12)),
        ) {
            if (shops.isEmpty()) {
                item {
                    EmptyState(
                        title = stringResource(R.string.not_found),
                        icon = HabisinIconKind.Store,
                    )
                }
            } else {
                items(shops, key = { it.id }) { shop ->
                    HabisinCard(onClick = { nav.navigate(Routes.shopDetail(shop.id)) }) {
                        Text(
                            shop.nama,
                            style = MaterialTheme.typography.titleLarge,
                            color = HabisinColor.Ink,
                        )
                        Text(
                            stringResource(R.string.products_available, shop.produk.size),
                            style = MaterialTheme.typography.labelLarge,
                            color = HabisinColor.Green,
                        )
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(dimensionResource(R.dimen.stroke_1))
                                .background(HabisinColor.BorderSoft),
                        )
                        Text(
                            stringResource(R.string.shop_products_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = HabisinColor.Ink2,
                        )
                        shop.produk.take(3).forEach { product ->
                            Text(
                                stringResource(R.string.bullet_product, product.name),
                                style = MaterialTheme.typography.bodySmall,
                                color = HabisinColor.Muted,
                            )
                        }
                    }
                }
            }
        }
    }
}
