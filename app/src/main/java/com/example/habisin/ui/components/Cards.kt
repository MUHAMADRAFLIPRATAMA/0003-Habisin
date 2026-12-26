package com.example.habisin.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.example.habisin.R
import com.example.habisin.data.dummy.DummyProducts
import com.example.habisin.data.dummy.DummyStores
import com.example.habisin.data.dummy.Store
import com.example.habisin.data.model.Product
import com.example.habisin.ui.theme.HabisinColor
import com.example.habisin.ui.theme.HabisinTheme
import com.example.habisin.ui.util.discountPercent
import com.example.habisin.ui.util.formatJarak
import com.example.habisin.ui.util.formatJumlah
import com.example.habisin.ui.util.formatRating
import com.example.habisin.ui.util.rupiah

/**
 * Baris produk ringkas: gambar, nama, toko, harga diskon, harga coret, dan
 * badge sisa stok. Dipakai di Keranjang, Favorit, dan hasil pencarian.
 */
@Composable
fun ProductRowItem(
    product: Product,
    modifier: Modifier = Modifier,
    isFavorite: Boolean = false,
    onClick: () -> Unit = {},
    onFavorite: (() -> Unit)? = null,
) {
    val diskon = discountPercent(product.normalPrice, product.discountPrice)
    Row(
        modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(dimensionResource(R.dimen.radius_18)))
            .border(dimensionResource(R.dimen.stroke_1), HabisinColor.Border, RoundedCornerShape(dimensionResource(R.dimen.radius_18)))
            .clickable { onClick() }
            .padding(dimensionResource(R.dimen.space_12)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12)),
    ) {
        Box(
            Modifier
                .size(dimensionResource(R.dimen.thumb_64))
                .background(HabisinColor.GreenSoft, RoundedCornerShape(dimensionResource(R.dimen.radius_12))),
            contentAlignment = Alignment.Center,
        ) {
            HabisinIcon(
                HabisinIconKind.Image,
                size = dimensionResource(R.dimen.icon_24),
                color = HabisinColor.Mint,
                contentDescription = product.name,
            )
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_2))) {
            Text(
                product.name,
                style = MaterialTheme.typography.titleSmall,
                color = HabisinColor.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                product.shop,
                style = MaterialTheme.typography.labelMedium,
                color = HabisinColor.Muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_6)),
            ) {
                Text(
                    rupiah(product.discountPrice),
                    style = MaterialTheme.typography.titleMedium,
                    color = HabisinColor.Green,
                )
                Text(
                    rupiah(product.normalPrice),
                    style = MaterialTheme.typography.labelMedium,
                    color = HabisinColor.Faint,
                    textDecoration = TextDecoration.LineThrough,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_6))) {
                if (diskon > 0) DiscountBadge(stringResource(R.string.discount_badge, diskon))
                StockPill(stringResource(R.string.product_remaining, product.stock))
            }
        }
        if (onFavorite != null) {
            val description = stringResource(R.string.favorite_toggle)
            Box(
                Modifier
                    .size(dimensionResource(R.dimen.touch_target))
                    .clickable { onFavorite() },
                contentAlignment = Alignment.Center,
            ) {
                HabisinIcon(
                    HabisinIconKind.Heart,
                    size = dimensionResource(R.dimen.icon_20),
                    color = if (isFavorite) HabisinColor.Red else HabisinColor.Faint,
                    filled = isFavorite,
                    contentDescription = description,
                )
            }
        }
    }
}

/** Baris toko: nama, alamat, jarak, rating, dan status buka. */
@Composable
fun StoreItem(
    store: Store,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    Row(
        modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(dimensionResource(R.dimen.radius_18)))
            .border(dimensionResource(R.dimen.stroke_1), HabisinColor.Border, RoundedCornerShape(dimensionResource(R.dimen.radius_18)))
            .clickable { onClick() }
            .padding(dimensionResource(R.dimen.space_14)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12)),
    ) {
        Box(
            Modifier
                .size(dimensionResource(R.dimen.thumb_56))
                .background(HabisinColor.GreenSoft, RoundedCornerShape(dimensionResource(R.dimen.radius_12))),
            contentAlignment = Alignment.Center,
        ) {
            HabisinIcon(
                HabisinIconKind.Store,
                size = dimensionResource(R.dimen.icon_24),
                color = HabisinColor.Green,
                contentDescription = store.name,
            )
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_2))) {
            Text(store.name, style = MaterialTheme.typography.titleSmall, color = HabisinColor.Ink)
            Text(
                store.address,
                style = MaterialTheme.typography.labelMedium,
                color = HabisinColor.Muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_8))) {
                Text(
                    stringResource(R.string.store_distance, formatJarak(store.distanceKm)),
                    style = MaterialTheme.typography.labelMedium,
                    color = HabisinColor.Ink2,
                )
                Text(
                    stringResource(R.string.store_rating, formatRating(store.rating), store.reviewCount),
                    style = MaterialTheme.typography.labelMedium,
                    color = HabisinColor.Muted,
                )
            }
        }
        HabisinStatusPill(
            text = stringResource(if (store.isOpen) R.string.store_open else R.string.store_closed),
            positive = store.isOpen,
        )
    }
}

/** Kartu angka ringkas untuk dashboard penjual. */
@Composable
fun StatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    icon: HabisinIconKind? = null,
) {
    Column(
        modifier
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(dimensionResource(R.dimen.radius_18)))
            .border(dimensionResource(R.dimen.stroke_1), HabisinColor.Border, RoundedCornerShape(dimensionResource(R.dimen.radius_18)))
            .padding(dimensionResource(R.dimen.space_14)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_6)),
    ) {
        if (icon != null) {
            Box(
                Modifier
                    .size(dimensionResource(R.dimen.icon_24))
                    .background(HabisinColor.GreenSoft, RoundedCornerShape(dimensionResource(R.dimen.radius_12))),
                contentAlignment = Alignment.Center,
            ) {
                HabisinIcon(icon, size = dimensionResource(R.dimen.icon_16), color = HabisinColor.Green)
            }
        }
        Text(value, style = MaterialTheme.typography.headlineSmall, color = HabisinColor.Ink)
        Text(label, style = MaterialTheme.typography.labelMedium, color = HabisinColor.Muted)
    }
}

/** Nada warna untuk [InfoBanner]. */
enum class InfoBannerTone { Info, Success, Warning, Danger }

/** Pita informasi: catatan keranjang tersimpan, batas konsumsi, atau peringatan. */
@Composable
fun InfoBanner(
    text: String,
    modifier: Modifier = Modifier,
    tone: InfoBannerTone = InfoBannerTone.Success,
    icon: HabisinIconKind = HabisinIconKind.Clock,
) {
    val background =
        when (tone) {
            InfoBannerTone.Info -> HabisinColor.BlueSoft
            InfoBannerTone.Success -> HabisinColor.GreenSoft
            InfoBannerTone.Warning -> HabisinColor.AmberSoft
            InfoBannerTone.Danger -> HabisinColor.RedSoft
        }
    val foreground =
        when (tone) {
            InfoBannerTone.Info -> HabisinColor.Ink2
            InfoBannerTone.Success -> HabisinColor.Green
            InfoBannerTone.Warning -> HabisinColor.AmberInk
            InfoBannerTone.Danger -> HabisinColor.Red
        }
    Row(
        modifier
            .fillMaxWidth()
            .background(background, RoundedCornerShape(dimensionResource(R.dimen.radius_14)))
            .padding(horizontal = dimensionResource(R.dimen.space_14), vertical = dimensionResource(R.dimen.space_12)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_10)),
    ) {
        HabisinIcon(icon, size = dimensionResource(R.dimen.icon_16), color = foreground)
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            color = foreground,
            modifier = Modifier.weight(1f),
        )
    }
}

/** Keadaan kosong baku: ikon, judul, penjelasan, dan aksi opsional. */
@Composable
fun EmptyState(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    icon: HabisinIconKind = HabisinIconKind.Box,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(vertical = dimensionResource(R.dimen.space_32), horizontal = dimensionResource(R.dimen.screen_padding)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_8)),
    ) {
        Box(
            Modifier
                .size(dimensionResource(R.dimen.empty_state_icon_box))
                .background(HabisinColor.GreenSoft, RoundedCornerShape(dimensionResource(R.dimen.radius_22))),
            contentAlignment = Alignment.Center,
        ) {
            HabisinIcon(icon, size = dimensionResource(R.dimen.icon_28), color = HabisinColor.Mint)
        }
        Text(title, style = MaterialTheme.typography.titleMedium, color = HabisinColor.Ink)
        if (description != null) {
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = HabisinColor.Muted,
            )
        }
        if (actionLabel != null && onAction != null) {
            Box(Modifier.padding(top = dimensionResource(R.dimen.space_8))) {
                HabisinButton(
                    text = actionLabel,
                    onClick = onAction,
                    height = dimensionResource(R.dimen.button_height_small),
                )
            }
        }
    }
}

/**
 * Pemilih jumlah. Nama ini dipakai di daftar komponen desain; isinya
 * meneruskan ke [HabisinQtyStepper] supaya hanya ada satu implementasi.
 */
@Composable
fun QuantitySelector(
    quantity: Int,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    min: Int = 1,
    max: Int = 99,
) {
    HabisinQtyStepper(quantity = quantity, onChange = onChange, modifier = modifier, min = min, max = max)
}

@Preview(showBackground = true, backgroundColor = 0xFFF7FAF5)
@Composable
private fun ProductRowItemPreview() {
    HabisinTheme {
        Column(
            Modifier.padding(dimensionResource(R.dimen.screen_padding)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12)),
        ) {
            ProductRowItem(product = DummyProducts.list.first(), isFavorite = true, onFavorite = {})
            ProductRowItem(product = DummyProducts.list[1])
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7FAF5)
@Composable
private fun StoreItemPreview() {
    HabisinTheme {
        Column(
            Modifier.padding(dimensionResource(R.dimen.screen_padding)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12)),
        ) {
            StoreItem(store = DummyStores.list.first())
            StoreItem(store = DummyStores.list[2])
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7FAF5)
@Composable
private fun StatCardPreview() {
    HabisinTheme {
        Row(
            Modifier.padding(dimensionResource(R.dimen.screen_padding)),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12)),
        ) {
            StatCard(
                label = stringResource(R.string.stat_revenue),
                value = rupiah(386000),
                icon = HabisinIconKind.Chart,
                modifier = Modifier.weight(1f),
            )
            StatCard(
                label = stringResource(R.string.stat_orders),
                value = formatJumlah(12),
                icon = HabisinIconKind.Receipt,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7FAF5)
@Composable
private fun BannerAndEmptyPreview() {
    HabisinTheme {
        Column(
            Modifier.padding(dimensionResource(R.dimen.screen_padding)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_16)),
        ) {
            InfoBanner(text = stringResource(R.string.cart_saved_note))
            InfoBanner(
                text = stringResource(R.string.product_remaining, 2),
                tone = InfoBannerTone.Warning,
                icon = HabisinIconKind.Clock,
            )
            EmptyState(
                title = stringResource(R.string.empty_title_default),
                description = stringResource(R.string.orders_empty),
                actionLabel = stringResource(R.string.empty_state_action),
                onAction = {},
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7FAF5)
@Composable
private fun QuantitySelectorPreview() {
    HabisinTheme {
        Box(Modifier.padding(dimensionResource(R.dimen.screen_padding))) {
            QuantitySelector(quantity = 2, onChange = {}, max = 6)
        }
    }
}
