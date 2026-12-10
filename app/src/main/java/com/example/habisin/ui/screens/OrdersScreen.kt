@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.habisin.ui.screens

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.habisin.R
import com.example.habisin.ui.util.asString
import com.example.habisin.data.api.ApiClient
import com.example.habisin.data.api.OrderResponse
import com.example.habisin.data.api.StrukRequest
import com.example.habisin.data.storage.LocalFileStore
import com.example.habisin.navigation.Routes
import com.example.habisin.ui.components.HabisinBottomNav
import com.example.habisin.ui.components.HabisinButton
import com.example.habisin.ui.components.HabisinChipRow
import com.example.habisin.ui.components.HabisinIcon
import com.example.habisin.ui.components.HabisinIconKind
import com.example.habisin.ui.components.HabisinOrderTracker
import com.example.habisin.ui.components.HabisinSearchField
import com.example.habisin.ui.components.HabisinStatusPill
import com.example.habisin.ui.components.HabisinTopBar
import com.example.habisin.ui.theme.HabisinColor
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
    val fileStore = remember { LocalFileStore(context) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val social: SocialViewModel = viewModel()

    var paymentOrder by remember { mutableStateOf<Long?>(null) }
    var secondsLeft by remember { mutableIntStateOf(60) }
    var reviewOrder by remember { mutableStateOf<Long?>(null) }
    var rating by remember { mutableIntStateOf(5) }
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
    // Hitung mundur mengikuti kode QR yang tampil. Begitu kode habis, kode baru
    // diminta otomatis (backend menerbitkan kode baru untuk sesi yang masih aktif),
    // jadi pembeli tidak perlu menekan tombol "QR baru" saat 60 detik lewat.
    LaunchedEffect(paymentQr?.payment_code) {
        val qr = paymentQr ?: return@LaunchedEffect
        secondsLeft = qr.detik_berlaku.takeIf { it > 0 } ?: 60
        while (secondsLeft > 0) {
            delay(1000)
            secondsLeft--
            if (secondsLeft % 3 == 0) vm.refreshAfterQr()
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
    val filters = listOf(
        stringResource(R.string.filter_all),
        stringResource(R.string.filter_waiting),
        stringResource(R.string.filter_completed),
    )
    val visible = when (selectedFilter) {
        1 -> orders.filter { it.status == "menunggu" }
        2 -> orders.filter { it.status == "selesai" }
        else -> orders
    }

    fun simpanStruk(order: OrderResponse) {
        val waktu = SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()).format(Date())
        val isiLokal = context.getString(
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
            // Struk disimpan di MySQL lewat API, lalu disalin ke penyimpanan
            // perangkat sesuai kebutuhan penyimpanan berkas lokal.
            val dariServer = runCatching { ApiClient.receiptApi.simpan(StrukRequest(order.id)) }.getOrNull()
            val isi = dariServer?.isi ?: isiLokal
            val ok = withContext(Dispatchers.IO) {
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

    Scaffold(
        containerColor = HabisinColor.Cream,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            HabisinTopBar(
                title = stringResource(R.string.orders_title),
                onBack = { nav.popBackStack() },
                actionIcon = HabisinIconKind.Receipt,
                onAction = { nav.navigate(Routes.RECEIPTS) },
            )
        },
        bottomBar = {
            HabisinBottomNav(current = Routes.ORDERS, onSelect = { route ->
                if (route != Routes.ORDERS) nav.navigate(route)
            })
        },
    ) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(start = dimensionResource(R.dimen.space_20), end = dimensionResource(R.dimen.space_20), top = dimensionResource(R.dimen.space_14), bottom = dimensionResource(R.dimen.space_20)),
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
                    Text(
                        stringResource(R.string.orders_empty),
                        color = HabisinColor.Muted,
                        modifier = Modifier.padding(vertical = dimensionResource(R.dimen.space_24)),
                    )
                }
            }
            items(visible, key = { it.id }) { order ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(dimensionResource(R.dimen.radius_18)))
                        .border(dimensionResource(R.dimen.stroke_1), HabisinColor.Border, RoundedCornerShape(dimensionResource(R.dimen.radius_18)))
                        .padding(dimensionResource(R.dimen.space_16)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_10)),
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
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
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12))) {
                        Box(
                            Modifier.size(dimensionResource(R.dimen.thumb_56)).background(HabisinColor.GreenSoft, RoundedCornerShape(dimensionResource(R.dimen.radius_12))),
                            contentAlignment = Alignment.Center,
                        ) { HabisinIcon(HabisinIconKind.Image, size = dimensionResource(R.dimen.icon_22), color = HabisinColor.Mint) }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_2))) {
                            Text(
                                order.product_nama ?: stringResource(R.string.product_fallback, order.product_id),
                                style = MaterialTheme.typography.titleSmall,
                                color = HabisinColor.Ink,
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
                            stringResource(orderStatusLabel(order.status), order.status),
                            style = MaterialTheme.typography.labelMedium,
                            color = HabisinColor.Muted,
                        )
                    }
                    Box(Modifier.fillMaxWidth().height(dimensionResource(R.dimen.stroke_1)).background(HabisinColor.BorderSoft))
                    HabisinOrderTracker(step = trackerStep(order))
                    Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_8))) {
                        if (order.status_bayar == "belum_dibayar" && order.status != "dibatalkan") {
                            Box(Modifier.weight(1f)) {
                                HabisinButton(
                                    text = stringResource(R.string.pay_simulation),
                                    onClick = {
                                        paymentOrder = order.id
                                        vm.loadPaymentQr(order.id)
                                    },
                                    height = dimensionResource(R.dimen.button_height_small),
                                )
                            }
                        }
                        if (order.status == "menunggu") {
                            Box(Modifier.weight(1f)) {
                                HabisinButton(
                                    text = stringResource(R.string.cancel_order),
                                    onClick = { vm.cancel(order.id) },
                                    outlined = true,
                                    height = dimensionResource(R.dimen.button_height_small),
                                )
                            }
                        }
                        if (order.status == "selesai") {
                            Box(Modifier.weight(1f)) {
                                HabisinButton(
                                    text = stringResource(R.string.review),
                                    onClick = {
                                        reviewOrder = order.id
                                        rating = 5
                                        comment = ""
                                    },
                                    outlined = true,
                                    height = dimensionResource(R.dimen.button_height_small),
                                )
                            }
                        }
                        Box(Modifier.weight(1f)) {
                            HabisinButton(
                                text = stringResource(R.string.save_receipt),
                                onClick = { simpanStruk(order) },
                                outlined = true,
                                height = dimensionResource(R.dimen.button_height_small),
                            )
                        }
                    }
                }
            }
        }
    }

    paymentQr?.let { qr ->
        AlertDialog(
            onDismissRequest = {
                vm.clearPaymentQr()
                paymentOrder = null
            },
            title = { Text(stringResource(R.string.payment_qr_title)) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_8))) {
                    val bytes = remember(qr.gambar_qr) { Base64.decode(qr.gambar_qr.substringAfter(","), Base64.DEFAULT) }
                    val bitmap = remember(qr.gambar_qr) {
                        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                    }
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
                    Text(stringResource(R.string.payment_qr_scan_other_phone), style = MaterialTheme.typography.bodySmall, color = HabisinColor.Muted)
                    Text(
                        stringResource(R.string.payment_time_left, secondsLeft),
                        style = MaterialTheme.typography.titleMedium,
                        color = HabisinColor.Green,
                    )
                    Text(stringResource(R.string.payment_qr_code, qr.payment_code), style = MaterialTheme.typography.labelMedium, color = HabisinColor.Muted)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.clearPaymentQr()
                    paymentOrder = null
                    vm.loadMine()
                }) { Text(stringResource(R.string.close)) }
            },
        )
    }

    reviewOrder?.let { orderId ->
        AlertDialog(
            onDismissRequest = { reviewOrder = null },
            title = { Text(stringResource(R.string.review_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_8))) {
                    Text(stringResource(R.string.rating_value, rating), style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_4))) {
                        (1..5).forEach { value ->
                            Box(
                                Modifier
                                    .size(dimensionResource(R.dimen.star_touch_size))
                                    .clickable { rating = value },
                                contentAlignment = Alignment.Center,
                            ) {
                                HabisinIcon(
                                    HabisinIconKind.Star,
                                    size = dimensionResource(R.dimen.icon_22),
                                    color = if (value <= rating) HabisinColor.Amber else HabisinColor.Faint,
                                    filled = value <= rating,
                                )
                            }
                        }
                    }
                    androidx.compose.material3.OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        label = { Text(stringResource(R.string.comment)) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    social.review(orderId, rating, comment)
                    reviewOrder = null
                }) { Text(stringResource(R.string.send)) }
            },
            dismissButton = {
                TextButton(onClick = { reviewOrder = null }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
}

// Habisin: feat(ordersscreen): add API contract

// Habisin: feat(ordersscreen): add state handling

// Habisin: feat(ordersscreen): add screen integration

// Habisin: feat(ordersscreen): refine error handling

// Habisin: feat(ordersscreen): refine loading state

// Habisin: feat(ordersscreen): complete feature wiring
