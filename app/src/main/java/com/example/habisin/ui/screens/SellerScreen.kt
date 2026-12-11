@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.habisin.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.habisin.R
import com.example.habisin.ui.util.asString
import com.example.habisin.data.api.ProductRequest
import com.example.habisin.data.model.Product
import com.example.habisin.viewmodel.ImageUpload
import com.example.habisin.viewmodel.SellerViewModel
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
    var editing by remember { mutableStateOf<Product?>(null) }
    LaunchedEffect(Unit) { vm.refresh() }
    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.seller_dashboard)) }) }) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(pad)
                .padding(horizontal = dimensionResource(R.dimen.space_16), vertical = dimensionResource(R.dimen.space_12)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_10)),
        ) {
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(dimensionResource(R.dimen.radius_22)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            ) {
                Column(Modifier.padding(dimensionResource(R.dimen.space_18))) {
                    Text(stringResource(R.string.seller_dashboard), style = MaterialTheme.typography.headlineSmall)
                    Text(stringResource(R.string.seller_dashboard_subtitle), style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(dimensionResource(R.dimen.space_10)))
                    Button(
                        onClick = {
                            editing = Product(0, "", "", 0, 0, 0)
                        },
                        enabled = !loading,
                        modifier = Modifier.fillMaxWidth(),
                        shape =
                            RoundedCornerShape(
                                dimensionResource(R.dimen.radius_14),
                            ),
                    ) { Text(stringResource(R.string.add_product)) }
                }
            }
            message?.let { uiText ->
                val berhasil =
                    uiText is com.example.habisin.ui.util.UiText.Res &&
                        uiText.id in
                        setOf(
                            R.string.msg_product_saved,
                            R.string.msg_product_deleted,
                        )
                Text(
                    uiText.asString(),
                    color = if (berhasil) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_10))) {
                Card(Modifier.weight(1f), shape = RoundedCornerShape(dimensionResource(R.dimen.radius_16))) {
                    Column(Modifier.padding(dimensionResource(R.dimen.space_14))) {
                        Text(stringResource(R.string.count_value, products.size), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                        Text(stringResource(R.string.my_products), style = MaterialTheme.typography.labelMedium)
                    }
                }
                Card(Modifier.weight(1f), shape = RoundedCornerShape(dimensionResource(R.dimen.radius_16))) {
                    Column(Modifier.padding(dimensionResource(R.dimen.space_14))) {
                        Text(stringResource(R.string.count_value, orders.size), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                        Text(stringResource(R.string.incoming_orders), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            Spacer(Modifier.height(dimensionResource(R.dimen.space_8)))
            if (loading) CircularProgressIndicator()
            Text(stringResource(R.string.incoming_orders), style = MaterialTheme.typography.titleLarge)
            orders.forEach { order ->
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(dimensionResource(R.dimen.radius_18))) {
                    Column(Modifier.padding(dimensionResource(R.dimen.space_14))) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(stringResource(R.string.order_number, order.id), style = MaterialTheme.typography.titleMedium)
                            AssistChip(onClick = {}, label = { Text(stringResource(sellerStatusLabel(order.status), order.status)) })
                        }
                        Text(stringResource(R.string.order_total, order.total_harga), color = MaterialTheme.colorScheme.primary)
                        Text(
                            stringResource(
                                R.string.payment_status,
                                stringResource(
                                    if (order.status_bayar ==
                                        "sudah_dibayar"
                                    ) {
                                        R.string.payment_paid
                                    } else {
                                        R.string.payment_unpaid
                                    },
                                ),
                            ),
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Row {
                            if (order.status == "menunggu" &&
                                order.status_bayar == "sudah_dibayar"
                            ) {
                                TextButton({ vm.updateOrderStatus(order.id, "diproses") }) { Text(stringResource(R.string.process_order)) }
                            }
                            ; if (order.status ==
                                "diproses"
                            ) {
                                TextButton(
                                    { vm.updateOrderStatus(order.id, "siap_diambil") },
                                ) { Text(stringResource(R.string.seller_ready_pickup)) }
                            }
                            if (order.status ==
                                "siap_diambil"
                            ) {
                                TextButton(
                                    { vm.updateOrderStatus(order.id, "selesai") },
                                ) { Text(stringResource(R.string.complete_order)) }
                            }
                            if ((
                                    order.status ==
                                        "menunggu" ||
                                        order.status == "diproses"
                                ) &&
                                order.status_bayar != "sudah_dibayar"
                            ) {
                                TextButton(
                                    { vm.updateOrderStatus(order.id, "dibatalkan") },
                                ) { Text(stringResource(R.string.cancel_order)) }
                            }
                        }
                    }
                }
            }
            Text(stringResource(R.string.my_products), style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = productQuery,
                onValueChange = vm::setProductQuery,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.products_search_hint)) },
                singleLine = true,
            )
            vm.visibleProducts().forEach { product ->
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(dimensionResource(R.dimen.radius_16))) {
                    ListItem(headlineContent = { Text(product.name) }, supportingContent = {
                        Column {
                            Text(stringResource(R.string.price_stock, product.discountPrice, product.stock))
                            Text(
                                product.consumeBy?.let {
                                    stringResource(R.string.consume_by_value, it)
                                } ?: stringResource(
                                    R.string.expiry_not_set,
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }, trailingContent = {
                        Row {
                            TextButton({ editing = product }) { Text(stringResource(R.string.edit)) }
                            TextButton({ vm.delete(product.id) }) { Text(stringResource(R.string.delete)) }
                        }
                    })
                }
            }
        }
    }
    editing?.let { product ->
        ProductForm(product, vm, { body, image ->
            vm.save(
                if (product.id ==
                    0L
                ) {
                    null
                } else {
                    product.id
                },
                body,
                image,
            )
            ; editing = null
        }, { editing = null })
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
    val imageStore =
        remember {
            com.example.habisin.data.session
                .ProductImageStore(context)
        }
    var imageUri by remember { mutableStateOf(imageStore.get(product.id)) }
    var selectedImage by remember { mutableStateOf<ImageUpload?>(null) }
    val picker =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                imageUri = it.toString()
                imageStore.save(product.id, it.toString())
                val bytes = context.contentResolver.openInputStream(it)?.use(java.io.InputStream::readBytes)
                if (bytes !=
                    null
                ) {
                    selectedImage = ImageUpload("product_${product.id}.jpg", context.contentResolver.getType(it) ?: "image/jpeg", bytes)
                }
            }
        }
    var name by remember { mutableStateOf(product.name) }
    var desc by remember { mutableStateOf(product.description) }
    var foodType by remember { mutableStateOf(product.foodType) }
    var normal by remember { mutableStateOf(product.normalPrice.toString().takeUnless { it == "0" } ?: "") }
    var discount by remember {
        mutableStateOf(product.discountPrice.toString().takeUnless { it == "0" } ?: "")
    }
    var stock by remember { mutableStateOf(product.stock.toString()) }
    var consumeBy by remember { mutableStateOf(product.consumeBy.orEmpty()) }
    var storage by remember { mutableStateOf(product.storage) }
    val calendar = remember { Calendar.getInstance() }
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
    val times = remember { (0..23).flatMap { hour -> listOf("%02d:00".format(Locale.US, hour), "%02d:30".format(Locale.US, hour)) } }
    var dateExpanded by remember { mutableStateOf(false) }
    var timeExpanded by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableStateOf(consumeBy.take(10)) }
    var selectedTime by remember { mutableStateOf(consumeBy.drop(11).take(5).ifBlank { "12:00" }) }

    fun updateConsumeBy() {
        consumeBy = if (selectedDate.isBlank()) "" else "$selectedDate $selectedTime"
    }
    val loading by vm.loading.collectAsState()
    val aiText by vm.aiText.collectAsState()
    val aiDescription by vm.aiDescription.collectAsState()
    val aiPrice by vm.aiPrice.collectAsState()
    AlertDialog(onDismissRequest = cancel, title = {
        Text(
            stringResource(
                if (product.id ==
                    0L
                ) {
                    R.string.product_title_add
                } else {
                    R.string.product_title_edit
                },
            ),
        )
    }, text = {
        Column(Modifier.verticalScroll(rememberScrollState()).fillMaxWidth()) {
            TextButton(onClick = { picker.launch("image/*") }) { Text(stringResource(R.string.choose_image)) }
            imageUri?.let { uri ->
                val bitmap = remember(uri) { BitmapFactory.decodeStream(context.contentResolver.openInputStream(Uri.parse(uri))) }
                bitmap?.let {
                    Image(
                        it.asImageBitmap(),
                        stringResource(R.string.product_image),
                        Modifier.fillMaxWidth().height(dimensionResource(R.dimen.image_hero_height)),
                        contentScale = ContentScale.Crop,
                    )
                }
            }
            OutlinedTextField(name, { name = it }, label = { Text(stringResource(R.string.name)) })
            TextButton(
                onClick = { vm.suggestDescription(name, foodType) },
                enabled =
                    name.isNotBlank() && !loading,
            ) { Text(stringResource(R.string.ai_description)) }
            aiDescription?.let { desc = it }
            OutlinedTextField(desc, {
                desc =
                    it
            }, label = { Text(stringResource(R.string.description)) })
            OutlinedTextField(foodType, { foodType = it }, label = { Text(stringResource(R.string.food_type)) })
            OutlinedTextField(normal, {
                normal =
                    it.filter(Char::isDigit)
            }, label = { Text(stringResource(R.string.normal_price)) })
            TextButton(onClick = {
                normal.toIntOrNull()?.let { vm.suggestPrice(name, it, consumeBy.ifBlank { null }) }
            }) { Text(stringResource(R.string.ai_price)) }
            aiPrice?.let {
                TextButton(onClick = {
                    discount =
                        it.toString()
                }) { Text(stringResource(R.string.use_ai_price, it)) }
            }
            OutlinedTextField(discount, {
                discount =
                    it.filter(Char::isDigit)
            }, label = { Text(stringResource(R.string.discount_price)) })
            OutlinedTextField(stock, {
                stock =
                    it.filter(Char::isDigit)
            }, label = { Text(stringResource(R.string.stock)) })
            ExposedDropdownMenuBox(expanded = dateExpanded, onExpandedChange = {
                dateExpanded =
                    !dateExpanded
            }) {
                OutlinedTextField(selectedDate, {
                }, readOnly = true, label = {
                    Text(stringResource(R.string.expiry_picker_label))
                }, placeholder = {
                    Text(stringResource(R.string.expiry_placeholder))
                }, trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        dateExpanded,
                    )
                }, modifier = Modifier.menuAnchor().fillMaxWidth())
                ExposedDropdownMenu(expanded = dateExpanded, onDismissRequest = {
                    dateExpanded =
                        false
                }) {
                    dates.forEach { date ->
                        DropdownMenuItem(text = { Text(date) }, onClick = {
                            selectedDate =
                                date
                            ; dateExpanded = false
                            updateConsumeBy()
                        })
                    }
                }
            }
            ExposedDropdownMenuBox(expanded = timeExpanded, onExpandedChange = {
                timeExpanded =
                    !timeExpanded
            }) {
                OutlinedTextField(
                    selectedTime,
                    {
                    },
                    readOnly = true,
                    label = {
                        Text(stringResource(R.string.pick_time))
                    },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults
                            .TrailingIcon(
                                timeExpanded,
                            )
                    },
                    modifier =
                        Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                )
                ExposedDropdownMenu(expanded = timeExpanded, onDismissRequest = {
                    timeExpanded =
                        false
                }) {
                    times.forEach { time ->
                        DropdownMenuItem(text = {
                            Text(
                                time,
                            )
                        }, onClick = {
                            selectedTime =
                                time
                            ; timeExpanded = false
                            updateConsumeBy()
                        })
                    }
                }
            }
            TextButton(onClick = {
                selectedDate =
                    ""
                ; consumeBy = ""
            }) { Text(stringResource(R.string.clear_date)) }
            TextButton(onClick = {
                storage =
                    if (storage ==
                        "dingin"
                    ) {
                        "suhu_ruang"
                    } else {
                        "dingin"
                    }
            }) {
                Text(
                    stringResource(
                        R.string.storage_toggle,
                        stringResource(
                            if (storage ==
                                "dingin"
                            ) {
                                R.string.storage_cold
                            } else {
                                R.string.storage_room
                            },
                        ),
                    ),
                )
            }
        }
    }, confirmButton = {
        Button({
            val n = normal.toIntOrNull()
            val d = discount.toIntOrNull()
            val s = stock.toIntOrNull()
            if (name.isNotBlank() &&
                n != null &&
                d != null &&
                s != null &&
                d < n
            ) {
                save(ProductRequest(name, desc, n, d, s, foodType, consumeBy.ifBlank { null }, storage), selectedImage)
            }
        }) { Text(stringResource(R.string.save)) }
    }, dismissButton = { TextButton(cancel) { Text(stringResource(R.string.cancel)) } })
}

// Habisin: feat(sellerscreen): add state handling

// Habisin: feat(sellerscreen): add screen integration

// Habisin: feat(sellerscreen): refine error handling

// Habisin: feat(sellerscreen): refine loading state

// Habisin: feat(sellerscreen): complete feature wiring
