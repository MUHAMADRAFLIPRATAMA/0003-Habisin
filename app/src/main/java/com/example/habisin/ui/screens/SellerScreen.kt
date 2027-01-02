@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.habisin.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.habisin.R
import com.example.habisin.data.api.ProductRequest
import com.example.habisin.data.model.Product
import com.example.habisin.data.session.ProductImageStore
import com.example.habisin.ui.components.EmptyState
import com.example.habisin.ui.components.HabisinBottomBar
import com.example.habisin.ui.components.HabisinButton
import com.example.habisin.ui.components.HabisinCard
import com.example.habisin.ui.components.HabisinChip
import com.example.habisin.ui.components.HabisinDialog
import com.example.habisin.ui.components.HabisinIcon
import com.example.habisin.ui.components.HabisinIconKind
import com.example.habisin.ui.components.HabisinScreen
import com.example.habisin.ui.components.HabisinSearchField
import com.example.habisin.ui.components.HabisinSectionHeader
import com.example.habisin.ui.components.HabisinStatusPill
import com.example.habisin.ui.components.HabisinTextAction
import com.example.habisin.ui.components.HabisinTextField
import com.example.habisin.ui.components.InfoBanner
import com.example.habisin.ui.components.InfoBannerTone
import com.example.habisin.ui.components.StatCard
import com.example.habisin.ui.components.StockPill
import com.example.habisin.ui.components.TextActionTone
import com.example.habisin.ui.theme.HabisinColor
import com.example.habisin.ui.util.UiText
import com.example.habisin.ui.util.ValidationField
import com.example.habisin.ui.util.ValidationResult
import com.example.habisin.ui.util.asString
import com.example.habisin.ui.util.rememberValidation
import com.example.habisin.ui.util.rupiah
import com.example.habisin.viewmodel.ImageUpload
import com.example.habisin.viewmodel.SellerViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.util.Calendar
import java.util.Locale

private fun sellerStatusLabel(status: String) =
    when (status) {
        "menunggu" -> R.string.status_waiting
        "diproses" -> R.string.status_processing
        "siap_diambil" -> R.string.status_ready
        "selesai" -> R.string.status_completed
        "dibatalkan" -> R.string.status_cancelled
        else -> R.string.status_unknown
    }

@Composable
fun SellerScreen(
    nav: NavHostController,
    vm: SellerViewModel = viewModel(),
) {
    val products by vm.products.collectAsState()
    val loading by vm.loading.collectAsState()
    val message by vm.message.collectAsState()
    val orders by vm.orders.collectAsState()
    val productQuery by vm.productQuery.collectAsState()
    val salesSummary by vm.salesSummary.collectAsState()
    val summaryLoading by vm.summaryLoading.collectAsState()
    var editing by remember { mutableStateOf<Product?>(null) }
    var deletingProduct by remember { mutableStateOf<Product?>(null) }
    var selectedTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) { vm.refresh() }

    val openAddProduct = { editing = Product(0, "", "", 0, 0, 0) }
    val visibleProducts =
        remember(products, productQuery) {
            val key = productQuery.trim()
            if (key.isEmpty()) {
                products
            } else {
                products.filter {
                    it.name.contains(key, ignoreCase = true) ||
                        it.foodType.contains(key, ignoreCase = true)
                }
            }
        }
    val revenue =
        orders
            .filter { it.status_bayar == "sudah_dibayar" || it.status == "selesai" }
            .sumOf { it.total_harga }

    HabisinScreen(
        title = stringResource(R.string.seller_dashboard),
        subtitle = stringResource(R.string.seller_dashboard_subtitle),
        onBack = { nav.popBackStack() },
        actionIcon = HabisinIconKind.Plus,
        actionContentDescription = stringResource(R.string.add_product),
        onAction = openAddProduct,
    ) { pad ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(pad),
            contentPadding =
                PaddingValues(
                    horizontal = dimensionResource(R.dimen.screen_padding),
                    vertical = dimensionResource(R.dimen.section_gap),
                ),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12)),
        ) {
            // Ringkasan angka penjual.
            item {
                Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_10))) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12)),
                    ) {
                        StatCard(
                            label = stringResource(R.string.my_products),
                            value = stringResource(R.string.count_value, products.size),
                            icon = HabisinIconKind.Box,
                            modifier = Modifier.weight(1f),
                        )
                        StatCard(
                            label = stringResource(R.string.incoming_orders),
                            value = stringResource(R.string.count_value, orders.size),
                            icon = HabisinIconKind.Receipt,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    StatCard(
                        label = stringResource(R.string.stat_revenue),
                        value = rupiah(revenue),
                        icon = HabisinIconKind.Chart,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            item {
                HabisinButton(
                    text = stringResource(R.string.add_product),
                    onClick = openAddProduct,
                    enabled = !loading,
                )
            }

            item {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_10)),
                ) {
                    HabisinButton(
                        text = stringResource(R.string.export_csv),
                        onClick = { vm.exportOrdersCsv() },
                        outlined = true,
                        enabled = !loading,
                        height = dimensionResource(R.dimen.button_height_small),
                        modifier = Modifier.weight(1f),
                    )
                    HabisinButton(
                        text = stringResource(R.string.ai_summary_button),
                        onClick = { vm.loadSalesSummary() },
                        outlined = true,
                        enabled = !summaryLoading,
                        height = dimensionResource(R.dimen.button_height_small),
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            salesSummary?.let { summary ->
                item {
                    HabisinCard(color = HabisinColor.GreenTint) {
                        Text(
                            stringResource(R.string.ai_summary_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = HabisinColor.Ink,
                        )
                        Text(
                            summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = HabisinColor.Ink2,
                        )
                    }
                }
            }

            message?.let { uiText ->
                val isSuccess =
                    uiText is UiText.Res &&
                        uiText.id in
                        setOf(
                            R.string.msg_product_saved,
                            R.string.msg_product_deleted,
                            R.string.msg_export_csv_saved,
                        )
                item {
                    InfoBanner(
                        text = uiText.asString(),
                        tone = if (isSuccess) InfoBannerTone.Success else InfoBannerTone.Danger,
                        icon = if (isSuccess) HabisinIconKind.Check else HabisinIconKind.Help,
                    )
                }
            }

            if (loading) {
                item {
                    Box(
                        Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.space_12)),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = HabisinColor.Green)
                    }
                }
            }

            // Tab sejajar: Pesanan masuk & Produk saya.
            item {
                val trackCorner = RoundedCornerShape(dimensionResource(R.dimen.radius_16))
                val tabCorner = RoundedCornerShape(dimensionResource(R.dimen.radius_12))
                val tabs =
                    listOf(
                        stringResource(R.string.incoming_orders),
                        stringResource(R.string.my_products),
                    )
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface, trackCorner)
                        .border(dimensionResource(R.dimen.stroke_1), HabisinColor.Border, trackCorner)
                        .padding(dimensionResource(R.dimen.space_4)),
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_4)),
                ) {
                    tabs.forEachIndexed { index, label ->
                        val active = selectedTab == index
                        Box(
                            Modifier
                                .weight(1f)
                                .height(dimensionResource(R.dimen.button_height_small))
                                .clip(tabCorner)
                                .background(if (active) HabisinColor.Green else HabisinColor.Cream, tabCorner)
                                .clickable { selectedTab = index },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) HabisinColor.Surface else HabisinColor.Ink2,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            if (selectedTab == 0) {
                if (orders.isEmpty() && !loading) {
                    item {
                        EmptyState(
                            title = stringResource(R.string.incoming_orders_empty),
                            icon = HabisinIconKind.Receipt,
                        )
                    }
                } else {
                    items(orders, key = { it.id }) { order ->
                        val isPositive = order.status == "siap_diambil" || order.status == "selesai"
                        val isPaid = order.status_bayar == "sudah_dibayar"
                        HabisinCard {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    stringResource(R.string.order_number, order.id),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = HabisinColor.Ink,
                                )
                                HabisinStatusPill(
                                    text = stringResource(sellerStatusLabel(order.status)),
                                    positive = isPositive,
                                )
                            }
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    rupiah(order.total_harga),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = HabisinColor.Green,
                                )
                                Text(
                                    stringResource(
                                        R.string.payment_status,
                                        stringResource(
                                            if (isPaid) R.string.payment_paid else R.string.payment_unpaid,
                                        ),
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isPaid) HabisinColor.Green else HabisinColor.Muted,
                                )
                            }
                            val hasActions =
                                (order.status == "menunggu" && isPaid) ||
                                    order.status == "diproses" ||
                                    order.status == "siap_diambil" ||
                                    ((order.status == "menunggu" || order.status == "diproses") && !isPaid)
                            if (hasActions) {
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .height(dimensionResource(R.dimen.stroke_1))
                                        .background(HabisinColor.BorderSoft),
                                )
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    if ((order.status == "menunggu" || order.status == "diproses") && !isPaid) {
                                        HabisinTextAction(
                                            text = stringResource(R.string.cancel_order),
                                            onClick = { vm.updateOrderStatus(order.id, "dibatalkan") },
                                            tone = TextActionTone.Danger,
                                        )
                                    }
                                    if (order.status == "menunggu" && isPaid) {
                                        HabisinTextAction(
                                            text = stringResource(R.string.process_order),
                                            onClick = { vm.updateOrderStatus(order.id, "diproses") },
                                        )
                                    }
                                    if (order.status == "diproses") {
                                        HabisinTextAction(
                                            text = stringResource(R.string.seller_ready_pickup),
                                            onClick = { vm.updateOrderStatus(order.id, "siap_diambil") },
                                        )
                                    }
                                    if (order.status == "siap_diambil") {
                                        HabisinTextAction(
                                            text = stringResource(R.string.complete_order),
                                            onClick = { vm.updateOrderStatus(order.id, "selesai") },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    HabisinSearchField(
                        value = productQuery,
                        onValueChange = vm::setProductQuery,
                        placeholder = stringResource(R.string.products_search_hint),
                    )
                }

                if (visibleProducts.isEmpty() && !loading) {
                    item {
                        EmptyState(
                            title = stringResource(R.string.seller_products_empty),
                            icon = HabisinIconKind.Box,
                            actionLabel = stringResource(R.string.add_product),
                            onAction = openAddProduct,
                        )
                    }
                } else {
                    items(visibleProducts, key = { it.id }) { product ->
                        HabisinCard {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    product.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = HabisinColor.Ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(Modifier.width(dimensionResource(R.dimen.space_8)))
                                StockPill(stringResource(R.string.stock_left, product.stock))
                            }
                            Text(
                                rupiah(product.discountPrice),
                                style = MaterialTheme.typography.titleSmall,
                                color = HabisinColor.Green,
                            )
                            Text(
                                product.consumeBy?.let {
                                    stringResource(R.string.consume_by_value, it)
                                } ?: stringResource(R.string.expiry_not_set),
                                style = MaterialTheme.typography.labelMedium,
                                color = HabisinColor.Muted,
                            )
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(dimensionResource(R.dimen.stroke_1))
                                    .background(HabisinColor.BorderSoft),
                            )
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                HabisinTextAction(
                                    text = stringResource(R.string.edit),
                                    onClick = { editing = product },
                                )
                                HabisinTextAction(
                                    text = stringResource(R.string.delete),
                                    onClick = { deletingProduct = product },
                                    tone = TextActionTone.Danger,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    editing?.let { product ->
        ProductForm(
            product = product,
            vm = vm,
            save = { body, image ->
                vm.save(
                    if (product.id == 0L) null else product.id,
                    body,
                    image,
                )
                editing = null
            },
            cancel = { editing = null },
        )
    }

    deletingProduct?.let { product ->
        HabisinDialog(
            title = stringResource(R.string.product_delete_title),
            onDismiss = { deletingProduct = null },
            confirmLabel = stringResource(R.string.delete),
            onConfirm = {
                vm.delete(product.id)
                deletingProduct = null
            },
            dismissLabel = stringResource(R.string.cancel),
            danger = true,
        ) {
            Text(
                stringResource(R.string.product_delete_body, product.name),
                style = MaterialTheme.typography.bodyMedium,
                color = HabisinColor.Ink2,
            )
        }
    }
}

@Composable
private fun ProductForm(
    product: Product,
    vm: SellerViewModel,
    save: (ProductRequest, ImageUpload?) -> Unit,
    cancel: () -> Unit,
) {
    val context = LocalContext.current
    val validation = rememberValidation()
    val pickerScope = rememberCoroutineScope()
    var showValidation by remember { mutableStateOf(false) }
    var imageError by remember { mutableStateOf<UiText?>(null) }
    var selectedImageValidation by remember { mutableStateOf<ValidationResult?>(null) }
    val imageStore = remember { ProductImageStore(context) }
    var imageUri by remember { mutableStateOf(imageStore.get(product.id)) }
    var selectedImage by remember { mutableStateOf<ImageUpload?>(null) }

    val picker =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let { selectedUri ->
                pickerScope.launch {
                    val (mimeType, bytes, imageValidation) =
                        withContext(Dispatchers.IO) {
                            val mimeType = context.contentResolver.getType(selectedUri)
                            val bytes =
                                context.contentResolver
                                    .openInputStream(selectedUri)
                                    ?.use(InputStream::readBytes)
                            val imageValidation = validation.productImage(mimeType, bytes)
                            Triple(mimeType, bytes, imageValidation)
                        }
                    if (imageValidation.isValid && mimeType != null && bytes != null) {
                        imageUri = selectedUri.toString()
                        imageStore.save(product.id, selectedUri.toString())
                        selectedImage = ImageUpload("product_${product.id}.jpg", mimeType, bytes)
                        selectedImageValidation = imageValidation
                        imageError = null
                    } else {
                        selectedImageValidation = imageValidation
                        imageError = imageValidation.message
                        showValidation = true
                    }
                }
            }
        }

    var name by remember { mutableStateOf(product.name) }
    var desc by remember { mutableStateOf(product.description) }
    var foodType by remember { mutableStateOf(product.foodType) }
    var normal by remember { mutableStateOf(product.normalPrice.toString().takeUnless { it == "0" } ?: "") }
    var discount by remember { mutableStateOf(product.discountPrice.toString().takeUnless { it == "0" } ?: "") }
    var stock by remember { mutableStateOf(product.stock.toString()) }
    var consumeBy by remember { mutableStateOf(product.consumeBy.orEmpty()) }
    var storage by remember { mutableStateOf(product.storage) }

    val dates =
        remember {
            (0..30)
                .map { offset ->
                    Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }
                }.map {
                    "%04d-%02d-%02d".format(
                        Locale.US,
                        it.get(Calendar.YEAR),
                        it.get(Calendar.MONTH) + 1,
                        it.get(Calendar.DAY_OF_MONTH),
                    )
                }
        }
    val times =
        remember {
            (0..23).flatMap { hour ->
                listOf("%02d:00".format(Locale.US, hour), "%02d:30".format(Locale.US, hour))
            }
        }
    var dateExpanded by remember { mutableStateOf(false) }
    var timeExpanded by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableStateOf(consumeBy.take(10)) }
    var selectedTime by remember { mutableStateOf(consumeBy.drop(11).take(5).ifBlank { "12:00" }) }

    fun updateConsumeBy() {
        consumeBy = if (selectedDate.isBlank()) "" else "$selectedDate $selectedTime"
    }

    val loading by vm.loading.collectAsState()
    val aiDescription by vm.aiDescription.collectAsState()
    val aiPrice by vm.aiPrice.collectAsState()

    LaunchedEffect(aiDescription) {
        aiDescription?.let { desc = it }
    }

    val normalValue = normal.toIntOrNull()
    val discountValue = discount.toIntOrNull()
    val stockValue = stock.toIntOrNull()
    val productValidation =
        validation.product(
            name = name,
            description = desc,
            normalPrice = normalValue,
            discountPrice = discountValue,
            stock = stockValue,
            foodType = foodType,
            consumeBy = consumeBy.ifBlank { null },
            storage = storage,
        )
    val imageValidation = selectedImageValidation
    val formError = imageError ?: productValidation.message ?: imageValidation?.message
    val canSave =
        imageError == null &&
            productValidation.isValid &&
            (imageValidation == null || imageValidation.isValid)

    val bitmap =
        remember(imageUri) {
            imageUri?.let { uri ->
                runCatching {
                    context.contentResolver.openInputStream(Uri.parse(uri))?.use {
                        BitmapFactory.decodeStream(it)?.asImageBitmap()
                    }
                }.getOrNull()
            }
        }

    Dialog(
        onDismissRequest = cancel,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        HabisinScreen(
            title = stringResource(if (product.id == 0L) R.string.product_title_add else R.string.product_title_edit),
            onBack = cancel,
            bottomBar = {
                HabisinBottomBar {
                    HabisinButton(
                        text = stringResource(R.string.save),
                        onClick = {
                            showValidation = true
                            val n = normalValue
                            val d = discountValue
                            val s = stockValue
                            if (canSave && n != null && d != null && s != null) {
                                save(
                                    ProductRequest(
                                        name,
                                        desc,
                                        n,
                                        d,
                                        s,
                                        foodType,
                                        consumeBy.ifBlank { null },
                                        storage,
                                    ),
                                    selectedImage,
                                )
                            }
                        },
                        enabled = !loading,
                    )
                }
            },
        ) { pad ->
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(pad)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = dimensionResource(R.dimen.screen_padding),
                        vertical = dimensionResource(R.dimen.section_gap),
                    ),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_14)),
            ) {
                // Foto produk.
                HabisinCard {
                    val imageCorner = RoundedCornerShape(dimensionResource(R.dimen.radius_14))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(R.dimen.image_hero_height))
                            .clip(imageCorner)
                            .background(HabisinColor.GreenSoft, imageCorner)
                            .border(dimensionResource(R.dimen.stroke_1), HabisinColor.Border, imageCorner)
                            .clickable { picker.launch("image/*") },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (bitmap != null) {
                            Image(
                                bitmap,
                                stringResource(R.string.product_image),
                                Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                            )
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_6)),
                            ) {
                                HabisinIcon(
                                    HabisinIconKind.Image,
                                    size = dimensionResource(R.dimen.icon_30),
                                    color = HabisinColor.Mint,
                                )
                                Text(
                                    stringResource(R.string.choose_image),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = HabisinColor.Green,
                                )
                            }
                        }
                    }
                    if (bitmap != null) {
                        HabisinButton(
                            text = stringResource(R.string.choose_image),
                            onClick = { picker.launch("image/*") },
                            outlined = true,
                            height = dimensionResource(R.dimen.button_height_small),
                        )
                    }
                    imageError?.let { error ->
                        InfoBanner(
                            text = error.asString(),
                            tone = InfoBannerTone.Danger,
                            icon = HabisinIconKind.Help,
                        )
                    }
                }

                // Informasi dasar produk.
                HabisinCard {
                    Text(
                        stringResource(R.string.seller_section_info),
                        style = MaterialTheme.typography.titleMedium,
                        color = HabisinColor.Ink,
                    )
                    HabisinTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = stringResource(R.string.name),
                        enabled = !loading,
                        errorText = productValidation.error(ValidationField.NAME)?.asString().takeIf { showValidation },
                    )
                    HabisinTextField(
                        value = foodType,
                        onValueChange = { foodType = it },
                        label = stringResource(R.string.food_type),
                        enabled = !loading,
                        errorText = productValidation.error(ValidationField.FOOD_TYPE)?.asString().takeIf { showValidation },
                    )
                    HabisinTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = stringResource(R.string.description),
                        singleLine = false,
                        minLines = 3,
                        imeAction = ImeAction.Default,
                        enabled = !loading,
                        errorText = productValidation.error(ValidationField.DESCRIPTION)?.asString().takeIf { showValidation },
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        HabisinTextAction(
                            text = stringResource(R.string.ai_description),
                            onClick = { vm.suggestDescription(name, foodType) },
                            enabled = validation.productDescription(name, foodType).isValid && !loading,
                        )
                    }
                }

                // Harga & stok.
                HabisinCard {
                    Text(
                        stringResource(R.string.seller_section_price_stock),
                        style = MaterialTheme.typography.titleMedium,
                        color = HabisinColor.Ink,
                    )
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_10)),
                    ) {
                        HabisinTextField(
                            value = normal,
                            onValueChange = { normal = it.filter(Char::isDigit) },
                            label = stringResource(R.string.normal_price),
                            keyboardType = KeyboardType.Number,
                            enabled = !loading,
                            errorText = productValidation.error(ValidationField.NORMAL_PRICE)?.asString().takeIf { showValidation },
                            modifier = Modifier.weight(1f),
                        )
                        HabisinTextField(
                            value = discount,
                            onValueChange = { discount = it.filter(Char::isDigit) },
                            label = stringResource(R.string.discount_price),
                            keyboardType = KeyboardType.Number,
                            enabled = !loading,
                            errorText = productValidation.error(ValidationField.DISCOUNT_PRICE)?.asString().takeIf { showValidation },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    HabisinTextField(
                        value = stock,
                        onValueChange = { stock = it.filter(Char::isDigit) },
                        label = stringResource(R.string.stock),
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done,
                        enabled = !loading,
                        errorText = productValidation.error(ValidationField.STOCK)?.asString().takeIf { showValidation },
                    )
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        aiPrice?.let { price ->
                            HabisinTextAction(
                                text = stringResource(R.string.use_ai_price, price),
                                onClick = { discount = price.toString() },
                            )
                        }
                        HabisinTextAction(
                            text = stringResource(R.string.ai_price),
                            onClick = { normalValue?.let { vm.suggestPrice(name, it, consumeBy.ifBlank { null }) } },
                            enabled =
                                normalValue?.let { value ->
                                    validation.priceSuggestion(name, value, consumeBy.ifBlank { null }).isValid
                                } == true && !loading,
                        )
                    }
                }

                // Penyimpanan & batas konsumsi.
                HabisinCard {
                    Text(
                        stringResource(R.string.seller_section_storage_expiry),
                        style = MaterialTheme.typography.titleMedium,
                        color = HabisinColor.Ink,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_8))) {
                        HabisinChip(
                            label = stringResource(R.string.storage_room),
                            selected = storage != "dingin",
                            onClick = { storage = "suhu_ruang" },
                        )
                        HabisinChip(
                            label = stringResource(R.string.storage_cold),
                            selected = storage == "dingin",
                            onClick = { storage = "dingin" },
                        )
                    }
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_10)),
                    ) {
                        ExposedDropdownMenuBox(
                            expanded = dateExpanded,
                            onExpandedChange = { dateExpanded = !dateExpanded },
                            modifier = Modifier.weight(1f),
                        ) {
                            OutlinedTextField(
                                value = selectedDate,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text(stringResource(R.string.expiry_picker_label)) },
                                placeholder = { Text(stringResource(R.string.expiry_placeholder)) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(dateExpanded) },
                                shape = RoundedCornerShape(dimensionResource(R.dimen.radius_16)),
                                colors =
                                    OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = HabisinColor.Green,
                                        unfocusedBorderColor = HabisinColor.Border,
                                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                    ),
                                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                            )
                            ExposedDropdownMenu(
                                expanded = dateExpanded,
                                onDismissRequest = { dateExpanded = false },
                            ) {
                                dates.forEach { date ->
                                    DropdownMenuItem(
                                        text = { Text(date) },
                                        onClick = {
                                            selectedDate = date
                                            dateExpanded = false
                                            updateConsumeBy()
                                        },
                                    )
                                }
                            }
                        }
                        ExposedDropdownMenuBox(
                            expanded = timeExpanded,
                            onExpandedChange = { timeExpanded = !timeExpanded },
                            modifier = Modifier.weight(1f),
                        ) {
                            OutlinedTextField(
                                value = selectedTime,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text(stringResource(R.string.pick_time)) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(timeExpanded) },
                                shape = RoundedCornerShape(dimensionResource(R.dimen.radius_16)),
                                colors =
                                    OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = HabisinColor.Green,
                                        unfocusedBorderColor = HabisinColor.Border,
                                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                    ),
                                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                            )
                            ExposedDropdownMenu(
                                expanded = timeExpanded,
                                onDismissRequest = { timeExpanded = false },
                            ) {
                                times.forEach { time ->
                                    DropdownMenuItem(
                                        text = { Text(time) },
                                        onClick = {
                                            selectedTime = time
                                            timeExpanded = false
                                            updateConsumeBy()
                                        },
                                    )
                                }
                            }
                        }
                    }
                    if (selectedDate.isNotBlank()) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            HabisinTextAction(
                                text = stringResource(R.string.clear_date),
                                onClick = {
                                    selectedDate = ""
                                    consumeBy = ""
                                },
                                tone = TextActionTone.Neutral,
                            )
                        }
                    }
                }

                if (showValidation && formError != null) {
                    InfoBanner(
                        text = formError.asString(),
                        tone = InfoBannerTone.Danger,
                        icon = HabisinIconKind.Help,
                    )
                }
            }
        }
    }
}
