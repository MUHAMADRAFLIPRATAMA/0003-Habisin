package com.example.habisin.ui.screens

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.habisin.R
import com.example.habisin.data.api.CartInsightResponse
import com.example.habisin.data.api.CartResponse
import com.example.habisin.navigation.Routes
import com.example.habisin.ui.components.EmptyState
import com.example.habisin.ui.components.HabisinBottomBar
import com.example.habisin.ui.components.HabisinButton
import com.example.habisin.ui.components.HabisinCard
import com.example.habisin.ui.components.HabisinDialog
import com.example.habisin.ui.components.HabisinIcon
import com.example.habisin.ui.components.HabisinIconKind
import com.example.habisin.ui.components.HabisinQtyStepper
import com.example.habisin.ui.components.HabisinScreen
import com.example.habisin.ui.components.HabisinSearchField
import com.example.habisin.ui.components.HabisinTextField
import com.example.habisin.ui.components.InfoBanner
import com.example.habisin.ui.components.InfoBannerTone
import com.example.habisin.ui.theme.HabisinColor
import com.example.habisin.ui.util.asString
import com.example.habisin.ui.util.rememberValidation
import com.example.habisin.ui.util.rupiah
import com.example.habisin.viewmodel.CartViewModel
import kotlinx.coroutines.delay

@Composable
fun CartScreen(
    nav: NavHostController,
    vm: CartViewModel = viewModel(),
) {
    val validation = rememberValidation()
    val cartItems by vm.items.collectAsState()
    val checkoutQr by vm.checkoutQr.collectAsState()
    val aiInsight by vm.aiInsight.collectAsState()
    val aiAnswer by vm.aiAnswer.collectAsState()
    val aiLoading by vm.aiLoading.collectAsState()
    val message by vm.message.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var query by remember { mutableStateOf("") }
    var deletingItem by remember { mutableStateOf<CartResponse?>(null) }
    var secondsLeft by remember { mutableIntStateOf(PAYMENT_FALLBACK_SECONDS) }

    val messageText = message?.asString()
    LaunchedEffect(messageText) {
        messageText?.let {
            snackbar.showSnackbar(it)
            vm.clearMessage()
        }
    }

    LaunchedEffect(checkoutQr?.session_id, checkoutQr?.payment_code) {
        val qr = checkoutQr ?: return@LaunchedEffect
        secondsLeft = qr.detik_berlaku.takeIf { it > 0 } ?: PAYMENT_FALLBACK_SECONDS
        while (secondsLeft > 0) {
            delay(COUNTDOWN_TICK_MILLIS)
            secondsLeft--
            if (secondsLeft % STATUS_POLL_INTERVAL_SECONDS == 0) vm.pollCheckoutStatus()
        }
        if (vm.checkoutQr.value != null) vm.refreshQr()
    }

    LaunchedEffect(Unit) { vm.load() }

    val total = cartItems.sumOf { (it.product?.discountPrice ?: 0) * it.jumlah }
    val totalItem = cartItems.sumOf { it.jumlah }

    HabisinScreen(
        title = stringResource(R.string.cart_title),
        onBack = { nav.popBackStack() },
        snackbarHostState = snackbar,
        bottomBar = {
            if (cartItems.isNotEmpty()) {
                HabisinBottomBar {
                    HabisinButton(
                        text = stringResource(R.string.cart_pay_qr),
                        onClick = { vm.checkout() },
                    )
                }
            }
        },
    ) { pad ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(pad),
            contentPadding =
                PaddingValues(
                    horizontal = dimensionResource(R.dimen.screen_padding),
                    vertical = dimensionResource(R.dimen.space_14),
                ),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12)),
        ) {
            item {
                HabisinSearchField(
                    value = query,
                    onValueChange = {
                        query = it
                        vm.load(it)
                    },
                    placeholder = stringResource(R.string.cart_search_hint),
                )
            }

            if (cartItems.isEmpty()) {
                item {
                    EmptyState(
                        title = stringResource(R.string.cart_empty),
                        icon = HabisinIconKind.Cart,
                        actionLabel = stringResource(R.string.home_nav),
                        onAction = { nav.navigate(Routes.HOME) },
                    )
                }
            } else {
                item {
                    CartAiCard(
                        insight = aiInsight,
                        answer = aiAnswer,
                        loading = aiLoading,
                        onAsk = { pertanyaan -> vm.tanyaAi(pertanyaan) },
                    )
                }

                items(cartItems, key = { it.id }) { item ->
                    val product = item.product
                    HabisinCard(contentPadding = dimensionResource(R.dimen.space_12)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12)),
                        ) {
                            Box(
                                Modifier
                                    .size(dimensionResource(R.dimen.thumb_64))
                                    .background(
                                        HabisinColor.GreenSoft,
                                        RoundedCornerShape(dimensionResource(R.dimen.radius_12)),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                HabisinIcon(
                                    HabisinIconKind.Image,
                                    size = dimensionResource(R.dimen.icon_24),
                                    color = HabisinColor.Mint,
                                )
                            }
                            Column(
                                Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_2)),
                            ) {
                                Text(
                                    product?.name ?: stringResource(R.string.cart_product_fallback),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = HabisinColor.Ink,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    product?.shop.orEmpty(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = HabisinColor.Muted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    rupiah(product?.discountPrice ?: 0),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = HabisinColor.Green,
                                )
                            }
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_4)),
                            ) {
                                Box(
                                    Modifier
                                        .size(dimensionResource(R.dimen.touch_target))
                                        .clip(RoundedCornerShape(dimensionResource(R.dimen.radius_12)))
                                        .clickable { deletingItem = item },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    HabisinIcon(
                                        HabisinIconKind.Trash,
                                        size = dimensionResource(R.dimen.icon_18),
                                        color = HabisinColor.Red,
                                        contentDescription = stringResource(R.string.delete),
                                    )
                                }
                                HabisinQtyStepper(
                                    quantity = item.jumlah,
                                    onChange = { value ->
                                        if (product != null && value <= product.stock) {
                                            vm.update(item.id, value, product.stock)
                                        }
                                    },
                                    min = validation.quantityMin,
                                    max = product?.stock?.coerceAtLeast(validation.quantityMin) ?: validation.defaultMaxQuantity,
                                    enabled = product != null,
                                )
                            }
                        }
                    }
                }

                item {
                    HabisinCard {
                        Text(
                            stringResource(R.string.cart_summary),
                            style = MaterialTheme.typography.titleMedium,
                            color = HabisinColor.Ink,
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                stringResource(R.string.cart_item_count, totalItem),
                                style = MaterialTheme.typography.bodySmall,
                                color = HabisinColor.Muted,
                            )
                            Text(
                                rupiah(total),
                                style = MaterialTheme.typography.bodySmall,
                                color = HabisinColor.Ink,
                            )
                        }
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(dimensionResource(R.dimen.stroke_1))
                                .background(HabisinColor.BorderSoft),
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                stringResource(R.string.cart_total),
                                style = MaterialTheme.typography.titleMedium,
                                color = HabisinColor.Ink,
                            )
                            Text(
                                rupiah(total),
                                style = MaterialTheme.typography.titleLarge,
                                color = HabisinColor.Green,
                            )
                        }
                    }
                }

                item {
                    InfoBanner(
                        text = stringResource(R.string.cart_saved_note),
                        tone = InfoBannerTone.Success,
                        icon = HabisinIconKind.Clock,
                    )
                }
            }
        }
    }

    deletingItem?.let { item ->
        val itemName = item.product?.name ?: stringResource(R.string.cart_product_fallback)
        HabisinDialog(
            title = stringResource(R.string.cart_delete_title),
            onDismiss = { deletingItem = null },
            confirmLabel = stringResource(R.string.delete),
            onConfirm = {
                vm.remove(item.id)
                deletingItem = null
            },
            dismissLabel = stringResource(R.string.cancel),
            danger = true,
        ) {
            Text(
                stringResource(R.string.cart_delete_body, itemName),
                style = MaterialTheme.typography.bodyMedium,
                color = HabisinColor.Ink2,
            )
        }
    }

    checkoutQr?.let { qr ->
        val bytes = remember(qr.gambar_qr) { Base64.decode(qr.gambar_qr.substringAfter(","), Base64.DEFAULT) }
        val bitmap =
            remember(qr.gambar_qr) {
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            }
        HabisinDialog(
            title = stringResource(R.string.payment_qr_title),
            onDismiss = { vm.clearCheckout() },
            confirmLabel = stringResource(R.string.payment_qr_new),
            onConfirm = { vm.refreshQr() },
            dismissLabel = stringResource(R.string.close),
        ) {
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_8)),
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap,
                        stringResource(R.string.payment_qr_alt),
                        Modifier.size(dimensionResource(R.dimen.qr_image_size)),
                    )
                }
                Text(
                    stringResource(R.string.payment_qr_total, rupiah(qr.total_harga)),
                    style = MaterialTheme.typography.titleLarge,
                    color = HabisinColor.Green,
                )
                Text(
                    stringResource(R.string.payment_time_left, secondsLeft),
                    style = MaterialTheme.typography.titleMedium,
                    color = HabisinColor.Ink,
                )
                Text(
                    stringResource(R.string.payment_qr_scan_other_phone),
                    style = MaterialTheme.typography.bodySmall,
                    color = HabisinColor.Muted,
                    textAlign = TextAlign.Center,
                )
                Text(
                    stringResource(R.string.payment_qr_code, qr.payment_code),
                    style = MaterialTheme.typography.labelMedium,
                    color = HabisinColor.Muted,
                    textAlign = TextAlign.Center,
                )
                Text(
                    qr.url,
                    style = MaterialTheme.typography.labelSmall,
                    color = HabisinColor.Faint,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun CartAiCard(
    insight: CartInsightResponse?,
    answer: String?,
    loading: Boolean,
    onAsk: (String) -> Unit,
) {
    val validation = rememberValidation()
    var pertanyaan by remember { mutableStateOf("") }
    HabisinCard(color = HabisinColor.GreenTint) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_8)),
        ) {
            HabisinIcon(HabisinIconKind.Spark, size = dimensionResource(R.dimen.icon_20), color = HabisinColor.Green)
            Column {
                Text(stringResource(R.string.cart_ai_title), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.cart_ai_subtitle),
                    style = MaterialTheme.typography.labelSmall,
                    color = HabisinColor.Muted,
                )
            }
        }
        insight?.ringkasan?.let { ringkasan ->
            Text(
                stringResource(R.string.cart_ai_detected, ringkasan.jumlah_item, rupiah(ringkasan.hemat)),
                style = MaterialTheme.typography.bodySmall,
                color = HabisinColor.Ink,
            )
            if (ringkasan.segera_kedaluwarsa.isNotEmpty()) {
                Text(
                    stringResource(
                        R.string.cart_ai_expiring,
                        ringkasan.segera_kedaluwarsa.joinToString(stringResource(R.string.list_separator)),
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = HabisinColor.AmberInk,
                )
            }
        }
        HabisinTextField(
            value = pertanyaan,
            onValueChange = { value ->
                if (value.length <= validation.aiMaxLength) pertanyaan = value
            },
            placeholder = stringResource(R.string.cart_ai_hint),
        )
        HabisinButton(
            text = if (loading) stringResource(R.string.cart_ai_thinking) else stringResource(R.string.cart_ai_ask),
            onClick = {
                onAsk(pertanyaan)
                pertanyaan = ""
            },
            enabled = !loading && validation.aiMessage(pertanyaan).isValid,
            outlined = true,
            height = dimensionResource(R.dimen.button_height_small),
        )
        answer?.let { teks ->
            Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_4))) {
                Text(
                    stringResource(R.string.cart_ai_answer),
                    style = MaterialTheme.typography.labelSmall,
                    color = HabisinColor.Muted,
                )
                Text(teks, style = MaterialTheme.typography.bodyMedium, color = HabisinColor.Ink)
            }
        }
    }
}

private const val PAYMENT_FALLBACK_SECONDS = 60
private const val COUNTDOWN_TICK_MILLIS = 1_000L
private const val STATUS_POLL_INTERVAL_SECONDS = 3
