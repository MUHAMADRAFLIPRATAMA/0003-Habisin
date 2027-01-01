package com.example.habisin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.habisin.ui.components.HabisinSearchField
import com.example.habisin.ui.components.StockPill
import com.example.habisin.ui.components.habisinContentPadding
import com.example.habisin.ui.theme.HabisinColor
import com.example.habisin.ui.util.formatJarak
import com.example.habisin.ui.util.rupiah
import com.example.habisin.viewmodel.ShopViewModel

@Composable
fun ShopScreen(
    nav: NavHostController,
    vm: ShopViewModel = viewModel(),
) {
    val context = LocalContext.current
    val buyerLocation = remember { LocationStore(context).savedLocation() }
    val allShops by vm.shops.collectAsState()
    var query by remember { mutableStateOf("") }

    val activeShops = allShops.filter { it.produk.isNotEmpty() }
    val keyword = query.trim()
    val shops =
        if (keyword.isEmpty()) {
            activeShops
        } else {
            activeShops.filter { shop ->
                shop.nama.contains(keyword, ignoreCase = true) ||
                    shop.alamat.orEmpty().contains(keyword, ignoreCase = true) ||
                    shop.produk.any { it.name.contains(keyword, ignoreCase = true) }
            }
        }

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
            item {
                HabisinSearchField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = stringResource(R.string.search_hint),
                )
            }

            if (shops.isEmpty()) {
                item {
                    EmptyState(
                        title = stringResource(R.string.not_found),
                        icon = HabisinIconKind.Store,
                    )
                }
            } else {
                items(shops, key = { it.id }) { shop ->
                    val distanceKm =
                        if (buyerLocation != null && shop.latitude != null && shop.longitude != null) {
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
                        listOfNotNull(shop.alamat?.takeIf { it.isNotBlank() }, distanceLabel)
                            .joinToString(stringResource(R.string.list_separator))

                    HabisinCard(onClick = { nav.navigate(Routes.shopDetail(shop.id)) }) {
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
                                    contentDescription = shop.nama,
                                )
                            }
                            Column(
                                Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_2)),
                            ) {
                                Text(
                                    shop.nama,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = HabisinColor.Ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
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
                                            style = MaterialTheme.typography.labelSmall,
                                            color = HabisinColor.Muted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                            StockPill(stringResource(R.string.products_available, shop.produk.size))
                        }

                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(dimensionResource(R.dimen.stroke_1))
                                .background(HabisinColor.BorderSoft),
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_6))) {
                            shop.produk.take(3).forEach { product ->
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        product.name,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = HabisinColor.Ink2,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(
                                        rupiah(product.discountPrice),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = HabisinColor.Green,
                                    )
                                }
                            }
                        }

                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(top = dimensionResource(R.dimen.space_2)),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                stringResource(R.string.home_see_all),
                                style = MaterialTheme.typography.labelLarge,
                                color = HabisinColor.Green,
                            )
                            HabisinIcon(
                                HabisinIconKind.Chevron,
                                size = dimensionResource(R.dimen.icon_16),
                                color = HabisinColor.Green,
                            )
                        }
                    }
                }
            }
        }
    }
}
