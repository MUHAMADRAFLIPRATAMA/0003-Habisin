package com.example.habisin.ui.screens

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.habisin.R
import com.example.habisin.data.api.ApiClient
import com.example.habisin.data.api.OrderResponse
import com.example.habisin.data.api.StrukRequest
import com.example.habisin.data.storage.LocalFileStore
import com.example.habisin.navigation.Routes
import com.example.habisin.ui.components.EmptyState
import com.example.habisin.ui.components.HabisinBottomNav
import com.example.habisin.ui.components.navigateTab
import com.example.habisin.ui.components.HabisinButton
import com.example.habisin.ui.components.HabisinCard
import com.example.habisin.ui.components.HabisinChipRow
import com.example.habisin.ui.components.HabisinDialog
import com.example.habisin.ui.components.HabisinIcon
import com.example.habisin.ui.components.HabisinIconKind
import com.example.habisin.ui.components.HabisinOrderTracker
import com.example.habisin.ui.components.HabisinScreen
import com.example.habisin.ui.components.HabisinSearchField
import com.example.habisin.ui.components.HabisinStatusPill
import com.example.habisin.ui.components.HabisinTextAction
import com.example.habisin.ui.components.HabisinTextField
import com.example.habisin.ui.components.TextActionTone
import com.example.habisin.ui.components.habisinContentPadding
import com.example.habisin.ui.theme.HabisinColor
import com.example.habisin.ui.util.asString
import com.example.habisin.ui.util.rememberValidation
import com.example.habisin.ui.util.rupiah
import com.example.habisin.viewmodel.OrderViewModel
import com.example.habisin.viewmodel.SocialViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun orderStatusLabel(status: String) =
    when (status) {
        "menunggu" -> R.string.status_waiting
        "diproses" -> R.string.status_processing
        "siap_diambil" -> R.string.status_ready
        "selesai" -> R.string.status_completed
        "dibatalkan" -> R.string.status_cancelled
        else -> R.string.status_unknown
    }

private fun paymentStatusLabel(status: String) =
    when (status) {
        "belum_dibayar" -> R.string.payment_unpaid
        "sudah_dibayar" -> R.string.payment_paid
        else -> R.string.status_unknown
    }

private fun trackerStep(order: OrderResponse): Int =
    when {
        order.status == "selesai" -> 4
        order.status == "siap_diambil" -> 3
        order.status == "diproses" -> 2
        order.status_bayar == "sudah_dibayar" -> 1
        else -> 0
    }

@Composable
fun OrdersScreen(
    nav: NavHostController,
    vm: OrderViewModel = viewModel(),
) {
    val orders by vm.orders.collectAsState()
    val paymentQr by vm.paymentQr.collectAsState()
    val query by vm.query.collectAsState()
    val context = LocalContext.current
    val validation = rememberValidation()
    val fileStore = remember { LocalFileStore(context) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val social: SocialViewModel = viewModel()

    var paymentOrder by remember { mutableStateOf<Long?>(null) }
    var secondsLeft by remember { mutableIntStateOf(ORDER_QR_FALLBACK_SECONDS) }
    var reviewOrder by remember { mutableStateOf<Long?>(null) }
    var rating by remember { mutableIntStateOf(validation.ratingMax) }
    var comment by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableIntStateOf(0) }
    val message by vm.message.collectAsState()

    val messageText = message?.asString()
    LaunchedEffect(messageText) {
        messageText?.let {
            snackbar.showSnackbar(it)
            vm.clearMessage()
        }
    }

    LaunchedEffect(paymentQr?.payment_code) {
        val qr = paymentQr ?: return@LaunchedEffect
        secondsLeft = qr.detik_berlaku.takeIf { it > 0 } ?: ORDER_QR_FALLBACK_SECONDS
        while (secondsLeft > 0) {
            delay(ORDER_COUNTDOWN_TICK_MILLIS)
            secondsLeft--
            if (secondsLeft % ORDER_POLL_INTERVAL_SECONDS == 0) vm.refreshAfterQr()
        }
        val id = paymentOrder
        if (id != null && vm.paymentQr.value != null) vm.loadPaymentQr(id)
    }

    LaunchedEffect(orders, paymentOrder) {
        if (paymentOrder != null && orders.firstOrNull { it.id == paymentOrder }?.status_bayar == "sudah_dibayar") {
            vm.clearPaymentQr()
            paymentOrder = null
            secondsLeft = 0
        }
    }

    LaunchedEffect(Unit) { vm.loadMine() }

    val receiptSaved = stringResource(R.string.receipt_saved)
    val receiptFailed = stringResource(R.string.file_failed)
    val receiptLocalOnly = stringResource(R.string.msg_receipt_local_only_saved)
    val filters =
        listOf(
            stringResource(R.string.filter_all),
            stringResource(R.string.filter_waiting),
            stringResource(R.string.filter_completed),
        )
    val visible =
        when (selectedFilter) {
            1 -> orders.filter { it.status == "menunggu" }
            2 -> orders.filter { it.status == "selesai" }
            else -> orders
        }

    fun simpanStruk(order: OrderResponse) {
        val waktu = SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()).format(Date())
        val isiLokal =
            context.getString(
                R.string.receipt_body,
                order.id,
                order.product_nama ?: context.getString(R.string.product_fallback, order.product_id),
                order.jumlah,
                order.total_harga,
                context.getString(paymentStatusLabel(order.status_bayar)),
                waktu,
            )
        val nama = "struk-" + order.id + ".txt"
        scope.launch {
            val dariServer = runCatching { ApiClient.receiptApi.simpan(StrukRequest(order.id)) }.getOrNull()
            val isi = dariServer?.isi ?: isiLokal
            val ok =
                withContext(Dispatchers.IO) {
                    runCatching { fileStore.simpanTeks(LocalFileStore.FOLDER_STRUK, nama, isi) }.isSuccess
                }
            snackbar.showSnackbar(
                when {
                    ok && dariServer != null -> receiptSaved
                    ok -> receiptLocalOnly
                    else -> receiptFailed
                },
            )
        }
    }

    HabisinScreen(
        title = stringResource(R.string.orders_title),
        onBack = { nav.popBackStack() },
        actionIcon = HabisinIconKind.Receipt,
        actionContentDescription = stringResource(R.string.receipts_title),
        onAction = { nav.navigate(Routes.RECEIPTS) },
        snackbarHostState = snackbar,
        bottomBar = {
            HabisinBottomNav(
                current = Routes.ORDERS,
                onSelect = { route -> nav.navigateTab(route) },
            )
        },
    ) { pad ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(pad),
            contentPadding = habisinContentPadding(),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12)),
        ) {
            item {
                HabisinSearchField(
                    value = query,
                    onValueChange = vm::setQuery,
                    placeholder = stringResource(R.string.orders_search_hint),
                )
            }
            item {
                HabisinChipRow(
                    labels = filters,
                    selectedIndex = selectedFilter,
                    onSelect = { selectedFilter = it },
                )
            }

            if (visible.isEmpty()) {
                item {
                    EmptyState(
                        title = stringResource(R.string.orders_empty),
                        icon = HabisinIconKind.Receipt,
                        actionLabel = stringResource(R.string.home_nav),
                        onAction = { nav.navigate(Routes.HOME) },
                    )
                }
            } else {
                items(visible, key = { it.id }) { order ->
                    HabisinCard {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                stringResource(R.string.order_number, order.id),
                                style = MaterialTheme.typography.labelMedium,
                                color = HabisinColor.Muted,
                                modifier = Modifier.weight(1f),
                            )
                            HabisinStatusPill(
                                text = stringResource(paymentStatusLabel(order.status_bayar)),
                                positive = order.status_bayar == "sudah_dibayar",
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12)),
                        ) {
                            Box(
                                Modifier
                                    .size(dimensionResource(R.dimen.thumb_56))
                                    .background(
                                        HabisinColor.GreenSoft,
                                        RoundedCornerShape(dimensionResource(R.dimen.radius_12)),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                HabisinIcon(
                                    HabisinIconKind.Image,
                                    size = dimensionResource(R.dimen.icon_22),
                                    color = HabisinColor.Mint,
                                )
                            }
                            Column(
                                Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_2)),
                            ) {
                                Text(
                                    order.product_nama ?: stringResource(R.string.product_fallback, order.product_id),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = HabisinColor.Ink,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    stringResource(R.string.order_quantity, order.jumlah),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = HabisinColor.Muted,
                                )
                                Text(
                                    rupiah(order.total_harga),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = HabisinColor.Green,
                                )
                            }
                            Text(
                                stringResource(orderStatusLabel(order.status)),
                                style = MaterialTheme.typography.labelMedium,
                                color = HabisinColor.Ink2,
                            )
                        }
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(dimensionResource(R.dimen.stroke_1))
                                .background(HabisinColor.BorderSoft),
                        )
                        HabisinOrderTracker(step = trackerStep(order))

                        if (order.status_bayar == "belum_dibayar" && order.status != "dibatalkan") {
                            HabisinButton(
                                text = stringResource(R.string.pay_simulation),
                                onClick = {
                                    paymentOrder = order.id
                                    vm.loadPaymentQr(order.id)
                                },
                                height = dimensionResource(R.dimen.button_height_small),
                            )
                        }

                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (order.status == "menunggu") {
                                HabisinTextAction(
                                    text = stringResource(R.string.cancel_order),
                                    onClick = { vm.cancel(order.id) },
                                    tone = TextActionTone.Danger,
                                )
                            }
                            if (order.status == "selesai") {
                                HabisinTextAction(
                                    text = stringResource(R.string.review),
                                    onClick = {
                                        reviewOrder = order.id
                                        rating = validation.ratingMax
                                        comment = ""
                                    },
                                )
                            }
                            HabisinTextAction(
                                text = stringResource(R.string.save_receipt),
                                onClick = { simpanStruk(order) },
                                tone = TextActionTone.Neutral,
                            )
                        }
                    }
                }
            }
        }
    }

    paymentQr?.let { qr ->
        val bytes = remember(qr.gambar_qr) { Base64.decode(qr.gambar_qr.substringAfter(","), Base64.DEFAULT) }
        val bitmap =
            remember(qr.gambar_qr) {
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            }
        HabisinDialog(
            title = stringResource(R.string.payment_qr_title),
            onDismiss = {
                vm.clearPaymentQr()
                paymentOrder = null
            },
            confirmLabel = stringResource(R.string.close),
            onConfirm = {
                vm.clearPaymentQr()
                paymentOrder = null
                vm.loadMine()
            },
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
                    stringResource(R.string.payment_qr_scan_other_phone),
                    style = MaterialTheme.typography.bodySmall,
                    color = HabisinColor.Muted,
                    textAlign = TextAlign.Center,
                )
                Text(
                    stringResource(R.string.payment_time_left, secondsLeft),
                    style = MaterialTheme.typography.titleMedium,
                    color = HabisinColor.Green,
                )
                Text(
                    stringResource(R.string.payment_qr_code, qr.payment_code),
                    style = MaterialTheme.typography.labelMedium,
                    color = HabisinColor.Muted,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }

    reviewOrder?.let { orderId ->
        HabisinDialog(
            title = stringResource(R.string.review_title),
            onDismiss = { reviewOrder = null },
            confirmLabel = stringResource(R.string.send),
            onConfirm = {
                social.review(orderId, rating, comment)
                reviewOrder = null
            },
            dismissLabel = stringResource(R.string.cancel),
        ) {
            Text(
                stringResource(R.string.rating_value, rating),
                style = MaterialTheme.typography.titleMedium,
                color = HabisinColor.Ink,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_4))) {
                (validation.ratingMin..validation.ratingMax).forEach { value ->
                    Box(
                        Modifier
                            .size(dimensionResource(R.dimen.star_touch_size))
                            .clip(RoundedCornerShape(dimensionResource(R.dimen.radius_10)))
                            .clickable { rating = value },
                        contentAlignment = Alignment.Center,
                    ) {
                        HabisinIcon(
                            HabisinIconKind.Star,
                            size = dimensionResource(R.dimen.icon_22),
                            color = if (value <= rating) HabisinColor.Amber else HabisinColor.Faint,
                            filled = value <= rating,
                            contentDescription = stringResource(R.string.rating_value, value),
                        )
                    }
                }
            }
            HabisinTextField(
                value = comment,
                onValueChange = { value ->
                    if (value.length <= validation.reviewCommentMaxLength) comment = value
                },
                label = stringResource(R.string.comment),
                singleLine = false,
                minLines = 3,
                imeAction = ImeAction.Default,
            )
        }
    }
}

private const val ORDER_QR_FALLBACK_SECONDS = 60
private const val ORDER_COUNTDOWN_TICK_MILLIS = 1_000L
private const val ORDER_POLL_INTERVAL_SECONDS = 3
