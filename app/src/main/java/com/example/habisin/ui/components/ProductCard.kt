package com.example.habisin.ui.components

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.habisin.R
import com.example.habisin.data.api.ApiClient
import com.example.habisin.data.model.Product
import com.example.habisin.data.session.LocationStore
import com.example.habisin.data.session.ProductImageStore
import com.example.habisin.ui.theme.HabisinColor
import com.example.habisin.ui.util.ImageCache
import com.example.habisin.ui.util.discountPercent
import com.example.habisin.ui.util.formatJarak
import com.example.habisin.ui.util.rupiah
import com.example.habisin.ui.util.rememberValidation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL

/**
 * Kartu produk untuk kisi Beranda.
 *
 * Ukuran dibaca langsung dari `res/values/dimens.xml`; teks dari `strings.xml`.
 */
@Composable
fun ProductCard(
    product: Product,
    isFavorite: Boolean = false,
    onOrder: (Long, Int, Int) -> Unit,
    onAddCart: (Long, Int, Int) -> Unit = { _, _, _ -> },
    onAskAi: (Product) -> Unit = {},
    onFavorite: () -> Unit = {},
) {
    val validation = rememberValidation()
    var quantity by remember(product.id, validation) { mutableIntStateOf(validation.quantityMin) }
    var showDetails by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val buyerLocation = remember { LocationStore(context).savedLocation() }
    val distanceKm =
        remember(buyerLocation, product.sellerLat, product.sellerLng) {
            if (buyerLocation != null && product.sellerLat != null && product.sellerLng != null) {
                LocationStore.distanceKm(
                    buyerLocation.latitude,
                    buyerLocation.longitude,
                    product.sellerLat,
                    product.sellerLng,
                )
            } else {
                null
            }
        }
    val distanceLabel = distanceKm?.let { stringResource(R.string.store_distance, formatJarak(it)) }
    val locationLine =
        listOfNotNull(product.sellerAddress?.takeIf { it.isNotBlank() }, distanceLabel)
            .joinToString(stringResource(R.string.list_separator))
    val imageStore = remember { ProductImageStore(context) }
    val localUri = remember(product.id) { imageStore.get(product.id) }
    val cacheKey = product.imageUrl ?: localUri ?: "produk-" + product.id
    var bitmap by remember(cacheKey) { mutableStateOf(ImageCache.get(cacheKey)) }
    var loaded by remember(cacheKey) { mutableStateOf(bitmap != null) }
    LaunchedEffect(cacheKey) {
        if (bitmap != null) return@LaunchedEffect
        val result =
            withContext(Dispatchers.IO) {
                runCatching {
                    if (!product.imageUrl.isNullOrBlank()) {
                        BitmapFactory.decodeStream(URL(ApiClient.baseUrl.removeSuffix("/") + product.imageUrl).openStream())
                    } else {
                        localUri?.let { BitmapFactory.decodeStream(context.contentResolver.openInputStream(Uri.parse(it))) }
                    }
                }.getOrNull()
            }
        result?.let { ImageCache.put(cacheKey, it) }
        bitmap = result
        loaded = true
    }

    val percent = discountPercent(product.normalPrice, product.discountPrice)

    Column(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(dimensionResource(R.dimen.radius_18)))
            .border(dimensionResource(R.dimen.stroke_1), HabisinColor.Border, RoundedCornerShape(dimensionResource(R.dimen.radius_18)))
            .clickable { showDetails = true }
            .padding(dimensionResource(R.dimen.space_10)),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.product_card_image_height))
                .clip(RoundedCornerShape(dimensionResource(R.dimen.radius_13)))
                .background(HabisinColor.GreenSoft),
        ) {
            when {
                bitmap != null -> Image(
                    bitmap!!.asImageBitmap(),
                    stringResource(R.string.product_image),
                    Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )

                !loaded -> Unit

                else -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    HabisinIcon(HabisinIconKind.Image, size = dimensionResource(R.dimen.icon_30), color = HabisinColor.Mint)
                }
            }
            if (percent > 0) {
                DiscountBadge(
                    stringResource(R.string.discount_label, percent),
                    Modifier.align(Alignment.TopStart).padding(dimensionResource(R.dimen.space_8)),
                )
            }
            val favoriteDescription = stringResource(R.string.favorite_toggle)
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(dimensionResource(R.dimen.space_8))
                    .size(dimensionResource(R.dimen.qty_stepper_box))
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(dimensionResource(R.dimen.radius_10)))
                    .clickable { onFavorite() },
                contentAlignment = Alignment.Center,
            ) {
                HabisinIcon(
                    HabisinIconKind.Heart,
                    size = dimensionResource(R.dimen.icon_15),
                    color = if (isFavorite) HabisinColor.Red else HabisinColor.Faint,
                    filled = isFavorite,
                    contentDescription = favoriteDescription,
                )
            }
        }
        Text(
            product.name,
            style = MaterialTheme.typography.titleSmall,
            color = HabisinColor.Ink,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = dimensionResource(R.dimen.space_10)),
        )
        Text(
            product.shop,
            style = MaterialTheme.typography.labelMedium,
            color = HabisinColor.Muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (locationLine.isNotBlank()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_4)),
                modifier = Modifier.padding(top = dimensionResource(R.dimen.space_2)),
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
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = dimensionResource(R.dimen.space_6))) {
            Text(rupiah(product.discountPrice), style = MaterialTheme.typography.titleMedium, color = HabisinColor.Green)
            if (percent > 0) {
                Text(
                    rupiah(product.normalPrice),
                    style = MaterialTheme.typography.labelSmall,
                    color = HabisinColor.Faint,
                    textDecoration = TextDecoration.LineThrough,
                    modifier = Modifier.padding(start = dimensionResource(R.dimen.space_6)),
                )
            }
        }
        StockPill(
            stringResource(R.string.stock_left, product.stock),
            Modifier.padding(top = dimensionResource(R.dimen.space_6)),
        )
    }

    if (showDetails) {
        val cardShape = RoundedCornerShape(dimensionResource(R.dimen.radius_26))
        Dialog(
            onDismissRequest = { showDetails = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = dimensionResource(R.dimen.screen_padding),
                        vertical = dimensionResource(R.dimen.space_32),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(cardShape)
                        .background(MaterialTheme.colorScheme.surface, cardShape)
                        .border(dimensionResource(R.dimen.stroke_1), HabisinColor.Border, cardShape),
                ) {
                    // Header kartu: nama produk, toko, dan tombol favorit.
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                start = dimensionResource(R.dimen.space_18),
                                end = dimensionResource(R.dimen.space_12),
                                top = dimensionResource(R.dimen.space_14),
                                bottom = dimensionResource(R.dimen.space_10),
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_10)),
                    ) {
                        Column(
                            Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_2)),
                        ) {
                            Text(
                                product.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = HabisinColor.Ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (product.shop.isNotBlank()) {
                                Text(
                                    product.shop,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = HabisinColor.Muted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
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
                                        style = MaterialTheme.typography.labelSmall,
                                        color = HabisinColor.Green,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                        val favShape = RoundedCornerShape(dimensionResource(R.dimen.radius_14))
                        Box(
                            Modifier
                                .size(dimensionResource(R.dimen.top_bar_action_size))
                                .clip(favShape)
                                .background(
                                    if (isFavorite) HabisinColor.RedSoft else HabisinColor.GreenSoft,
                                    favShape,
                                )
                                .clickable { onFavorite() },
                            contentAlignment = Alignment.Center,
                        ) {
                            HabisinIcon(
                                HabisinIconKind.Heart,
                                size = dimensionResource(R.dimen.icon_20),
                                color = if (isFavorite) HabisinColor.Red else HabisinColor.Green,
                                filled = isFavorite,
                                contentDescription = stringResource(R.string.favorite_toggle),
                            )
                        }
                    }

                    // Isi bergulir (tidak memenuhi seluruh layar).
                    Column(
                        Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = dimensionResource(R.dimen.space_18)),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12)),
                    ) {
                        val heroCorner = RoundedCornerShape(dimensionResource(R.dimen.radius_20))
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(dimensionResource(R.dimen.image_hero_height))
                                .clip(heroCorner)
                                .background(HabisinColor.GreenSoft, heroCorner),
                        ) {
                            if (bitmap != null) {
                                Image(
                                    bitmap!!.asImageBitmap(),
                                    stringResource(R.string.product_image),
                                    Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop,
                                )
                            } else {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    HabisinIcon(
                                        HabisinIconKind.Image,
                                        size = dimensionResource(R.dimen.icon_30),
                                        color = HabisinColor.Mint,
                                    )
                                }
                            }
                            if (percent > 0) {
                                DiscountBadge(
                                    stringResource(R.string.discount_label, percent),
                                    Modifier
                                        .align(Alignment.TopStart)
                                        .padding(dimensionResource(R.dimen.space_10)),
                                )
                            }
                        }

                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_8)),
                            ) {
                                Text(
                                    rupiah(product.discountPrice),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = HabisinColor.Green,
                                )
                                if (percent > 0) {
                                    Text(
                                        rupiah(product.normalPrice),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = HabisinColor.Faint,
                                        textDecoration = TextDecoration.LineThrough,
                                    )
                                }
                            }
                            StockPill(stringResource(R.string.stock_left, product.stock))
                        }

                        Text(
                            product.description.ifBlank { stringResource(R.string.description_unavailable) },
                            style = MaterialTheme.typography.bodySmall,
                            color = HabisinColor.Ink2,
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_8)),
                        ) {
                            HabisinIcon(
                                HabisinIconKind.Box,
                                size = dimensionResource(R.dimen.icon_16),
                                color = HabisinColor.Green,
                            )
                            Text(
                                stringResource(
                                    R.string.storage_value,
                                    stringResource(
                                        if (product.storage == "dingin") R.string.storage_cold else R.string.storage_room,
                                    ),
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = HabisinColor.Muted,
                            )
                        }

                        product.consumeBy?.let { expiry ->
                            InfoBanner(
                                text = stringResource(R.string.consume_by_value, expiry),
                                tone = InfoBannerTone.Warning,
                                icon = HabisinIconKind.Clock,
                            )
                        }

                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            HabisinQtyStepper(
                                quantity = quantity,
                                onChange = { quantity = it },
                                min = validation.quantityMin,
                                max = product.stock.coerceAtLeast(validation.quantityMin),
                            )
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    stringResource(R.string.cart_total),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = HabisinColor.Muted,
                                )
                                Text(
                                    rupiah(product.discountPrice * quantity),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = HabisinColor.Green,
                                )
                            }
                        }

                        HabisinButton(
                            text = stringResource(R.string.ask_ai_about_product),
                            onClick = {
                                showDetails = false
                                onAskAi(product)
                            },
                            outlined = true,
                            height = dimensionResource(R.dimen.button_height_small),
                        )

                        Spacer(Modifier.height(dimensionResource(R.dimen.space_4)))
                    }

                    // Garis pemisah & tombol aksi utama tetap terlihat.
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(R.dimen.stroke_1))
                            .background(HabisinColor.BorderSoft),
                    )
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = dimensionResource(R.dimen.space_18),
                                vertical = dimensionResource(R.dimen.space_14),
                            ),
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_10)),
                    ) {
                        HabisinButton(
                            text = stringResource(R.string.cart_title),
                            onClick = {
                                showDetails = false
                                onAddCart(product.id, quantity, product.stock)
                            },
                            outlined = true,
                            height = dimensionResource(R.dimen.button_height_compact),
                            enabled = product.stock >= validation.quantityMin,
                            modifier = Modifier.weight(1f),
                        )
                        HabisinButton(
                            text = stringResource(R.string.order_now),
                            onClick = {
                                showDetails = false
                                onOrder(product.id, quantity, product.stock)
                            },
                            height = dimensionResource(R.dimen.button_height_compact),
                            enabled = product.stock >= validation.quantityMin,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}
