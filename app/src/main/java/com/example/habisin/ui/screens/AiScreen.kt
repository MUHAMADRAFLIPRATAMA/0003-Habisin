package com.example.habisin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.habisin.R
import com.example.habisin.data.api.ChatProduct
import com.example.habisin.data.session.SessionStore
import com.example.habisin.ui.components.EmptyState
import com.example.habisin.ui.components.HabisinBottomBar
import com.example.habisin.ui.components.HabisinButton
import com.example.habisin.ui.components.HabisinCard
import com.example.habisin.ui.components.HabisinChip
import com.example.habisin.ui.components.HabisinIcon
import com.example.habisin.ui.components.HabisinIconKind
import com.example.habisin.ui.components.HabisinScreen
import com.example.habisin.ui.components.HabisinTextField
import com.example.habisin.ui.components.InfoBanner
import com.example.habisin.ui.components.InfoBannerTone
import com.example.habisin.ui.components.StockPill
import com.example.habisin.ui.theme.HabisinColor
import com.example.habisin.ui.util.UiText
import com.example.habisin.ui.util.asString
import com.example.habisin.ui.util.rememberValidation
import com.example.habisin.ui.util.rupiah
import com.example.habisin.viewmodel.AiViewModel
import com.example.habisin.viewmodel.OrderViewModel

@Composable
fun AiScreen(
    nav: NavHostController,
    vm: AiViewModel = viewModel(),
) {
    val validation = rememberValidation()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val role = remember { SessionStore(context).role().orEmpty() }
    val isChatRole = role == "pembeli" || role == "penjual"

    val orderVm: OrderViewModel = viewModel()
    val result by vm.result.collectAsState()
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()
    val chatProducts by vm.chatProducts.collectAsState()
    val messages by vm.messages.collectAsState()
    val orderMessage by orderVm.message.collectAsState()

    var orderCreated by remember { mutableStateOf(false) }
    LaunchedEffect(orderMessage) {
        val pesan = orderMessage
        if (pesan is UiText.Res && pesan.id == R.string.msg_order_created) {
            orderCreated = true
        }
    }

    var chatInput by remember { mutableStateOf("") }
    val initialQuestion = nav.previousBackStackEntry?.savedStateHandle?.get<String>("ai_initial_question")
    LaunchedEffect(initialQuestion) {
        if (!initialQuestion.isNullOrBlank() && messages.isEmpty()) vm.chat(initialQuestion)
    }

    val productContext = nav.previousBackStackEntry?.savedStateHandle?.get<String>("ai_product")
    val productId = nav.previousBackStackEntry?.savedStateHandle?.get<Long>("ai_product_id")
    val productDescription =
        nav.previousBackStackEntry
            ?.savedStateHandle
            ?.get<String>("ai_product_description")
            .orEmpty()
    val productPrice = nav.previousBackStackEntry?.savedStateHandle?.get<Int>("ai_product_price") ?: 0
    val productStock = nav.previousBackStackEntry?.savedStateHandle?.get<Int>("ai_product_stock") ?: 0

    val chatListState = rememberLazyListState()
    LaunchedEffect(messages.size, chatProducts.size, loading) {
        val total = chatListState.layoutInfo.totalItemsCount
        if (total > 0) chatListState.animateScrollToItem(total - 1)
    }

    val canSend = validation.aiMessage(chatInput).isValid && !loading
    val sendMessage = {
        if (canSend) {
            focusManager.clearFocus()
            vm.chat(chatInput, productContext)
            chatInput = ""
        }
    }

    HabisinScreen(
        title = stringResource(R.string.ai_title),
        subtitle = if (isChatRole) stringResource(R.string.ai_chat_subtitle) else null,
        onBack = { nav.popBackStack() },
        bottomBar = {
            if (isChatRole) {
                HabisinBottomBar(modifier = Modifier.imePadding()) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_10)),
                    ) {
                        HabisinTextField(
                            value = chatInput,
                            onValueChange = { value ->
                                if (value.length <= validation.aiMaxLength) chatInput = value
                            },
                            placeholder = stringResource(R.string.ai_chat_hint),
                            imeAction = ImeAction.Send,
                            keyboardActions = KeyboardActions(onSend = { sendMessage() }),
                            modifier = Modifier.weight(1f),
                        )
                        val sendCorner = RoundedCornerShape(dimensionResource(R.dimen.radius_16))
                        Box(
                            Modifier
                                .height(dimensionResource(R.dimen.field_height))
                                .clip(sendCorner)
                                .background(
                                    if (canSend) HabisinColor.Green else HabisinColor.BorderSoft,
                                    sendCorner,
                                )
                                .clickable(enabled = canSend) { sendMessage() }
                                .padding(horizontal = dimensionResource(R.dimen.space_16)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                stringResource(R.string.ai_chat_send),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (canSend) HabisinColor.Surface else HabisinColor.Faint,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        },
    ) { pad ->
        LazyColumn(
            state = chatListState,
            modifier = Modifier.fillMaxSize().padding(pad),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12)),
            contentPadding =
                PaddingValues(
                    horizontal = dimensionResource(R.dimen.screen_padding),
                    vertical = dimensionResource(R.dimen.section_gap),
                ),
        ) {
            if (isChatRole) {
                if (role == "penjual") {
                    item {
                        HabisinCard(color = HabisinColor.GreenTint) {
                            Text(
                                stringResource(R.string.ai_summary_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = HabisinColor.Ink,
                            )
                            HabisinButton(
                                text = stringResource(R.string.ai_summary_button),
                                onClick = { vm.summary() },
                                enabled = !loading,
                                outlined = true,
                                height = dimensionResource(R.dimen.button_height_small),
                            )
                            result?.let { text ->
                                Text(
                                    text,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = HabisinColor.Ink2,
                                )
                            }
                        }
                    }
                }
                productContext?.let { product ->
                    item {
                        HabisinCard(color = HabisinColor.GreenTint) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12)),
                            ) {
                                Box(
                                    Modifier
                                        .size(dimensionResource(R.dimen.thumb_44))
                                        .background(
                                            HabisinColor.Green,
                                            RoundedCornerShape(dimensionResource(R.dimen.radius_12)),
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        product.take(1).uppercase(),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = HabisinColor.Surface,
                                    )
                                }
                                Column(
                                    Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_2)),
                                ) {
                                    Text(
                                        stringResource(R.string.ai_product_label),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = HabisinColor.Muted,
                                    )
                                    Text(
                                        product,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = HabisinColor.Ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                StockPill(stringResource(R.string.stock_left, productStock))
                            }
                            if (productDescription.isNotBlank()) {
                                Text(
                                    productDescription,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = HabisinColor.Ink2,
                                )
                            }
                            Text(
                                rupiah(productPrice),
                                style = MaterialTheme.typography.titleMedium,
                                color = HabisinColor.Green,
                            )
                            if (productId != null) {
                                HabisinButton(
                                    text =
                                        if (orderCreated) {
                                            stringResource(R.string.order_created)
                                        } else {
                                            stringResource(R.string.order_now)
                                        },
                                    onClick = { orderVm.create(productId, validation.quantityMin, productStock) },
                                    enabled = productStock >= validation.quantityMin && !orderCreated,
                                    height = dimensionResource(R.dimen.button_height_small),
                                )
                            }
                            if (orderCreated) {
                                InfoBanner(
                                    text = stringResource(R.string.order_created_message),
                                    tone = InfoBannerTone.Success,
                                    icon = HabisinIconKind.Check,
                                )
                            }
                        }
                    }

                    item {
                        Text(
                            stringResource(R.string.ai_product_questions, product),
                            style = MaterialTheme.typography.labelLarge,
                            color = HabisinColor.Muted,
                        )
                    }
                    item {
                        Row(
                            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_8)),
                        ) {
                            listOf(
                                R.string.ai_q_ingredients,
                                R.string.ai_q_expiry,
                                R.string.ai_q_condition,
                            ).map { stringResource(it) }.forEach { label ->
                                HabisinChip(
                                    label = label,
                                    selected = false,
                                    onClick = { if (!loading) vm.chat(label, product) },
                                )
                            }
                        }
                    }
                }

                if (messages.isEmpty() && productContext == null) {
                    item {
                        EmptyState(
                            title = stringResource(R.string.ai_chat_subtitle),
                            description = stringResource(R.string.ai_chat_description),
                            icon = HabisinIconKind.Spark,
                        )
                    }
                }

                items(messages) { message ->
                    ChatBubble(
                        fromUser = message.fromUser,
                        senderLabel =
                            if (message.fromUser) {
                                stringResource(R.string.ai_chat_user)
                            } else {
                                stringResource(R.string.ai_title)
                            },
                        text = message.text,
                    )
                }

                items(chatProducts, key = { it.id }) { product ->
                    AiChatProductCard(product) {
                        orderVm.create(product.id, validation.quantityMin, product.stok)
                    }
                }
            }

            if (loading) {
                item {
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.space_4)),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(
                            color = HabisinColor.Green,
                            strokeWidth = dimensionResource(R.dimen.stroke_1_5),
                            modifier = Modifier.size(dimensionResource(R.dimen.icon_20)),
                        )
                    }
                }
            }

            error?.let { err ->
                item {
                    InfoBanner(
                        text = err.asString(),
                        tone = InfoBannerTone.Danger,
                        icon = HabisinIconKind.Help,
                    )
                }
            }

            item { Spacer(Modifier.height(dimensionResource(R.dimen.space_4))) }
        }
    }
}

@Composable
private fun ChatBubble(
    fromUser: Boolean,
    senderLabel: String,
    text: String,
) {
    val bubbleShape =
        if (fromUser) {
            RoundedCornerShape(
                topStart = dimensionResource(R.dimen.radius_18),
                topEnd = dimensionResource(R.dimen.radius_18),
                bottomStart = dimensionResource(R.dimen.radius_18),
                bottomEnd = dimensionResource(R.dimen.radius_6),
            )
        } else {
            RoundedCornerShape(
                topStart = dimensionResource(R.dimen.radius_18),
                topEnd = dimensionResource(R.dimen.radius_18),
                bottomStart = dimensionResource(R.dimen.radius_6),
                bottomEnd = dimensionResource(R.dimen.radius_18),
            )
        }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(
                start = if (fromUser) dimensionResource(R.dimen.space_44) else dimensionResource(R.dimen.space_2),
                end = if (fromUser) dimensionResource(R.dimen.space_2) else dimensionResource(R.dimen.space_44),
            ),
        horizontalArrangement = if (fromUser) Arrangement.End else Arrangement.Start,
    ) {
        Column(
            Modifier
                .background(
                    if (fromUser) HabisinColor.ChatUser else MaterialTheme.colorScheme.surface,
                    bubbleShape,
                )
                .border(
                    dimensionResource(R.dimen.stroke_1),
                    if (fromUser) HabisinColor.GreenSoft else HabisinColor.Border,
                    bubbleShape,
                )
                .padding(
                    horizontal = dimensionResource(R.dimen.space_14),
                    vertical = dimensionResource(R.dimen.space_10),
                ),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_4)),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_4)),
            ) {
                if (!fromUser) {
                    HabisinIcon(
                        HabisinIconKind.Spark,
                        size = dimensionResource(R.dimen.icon_14),
                        color = HabisinColor.Green,
                    )
                }
                Text(
                    senderLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = HabisinColor.Green,
                )
            }
            Text(
                text,
                style = MaterialTheme.typography.bodyMedium,
                color = HabisinColor.Ink,
            )
        }
    }
}

@Composable
private fun AiChatProductCard(
    product: ChatProduct,
    onOrder: () -> Unit,
) {
    val validation = rememberValidation()
    HabisinCard {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_2)),
            ) {
                Text(
                    product.nama,
                    style = MaterialTheme.typography.titleMedium,
                    color = HabisinColor.Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                product.jenis_makanan?.takeIf { it.isNotBlank() }?.let { type ->
                    Text(
                        type,
                        style = MaterialTheme.typography.labelMedium,
                        color = HabisinColor.Muted,
                    )
                }
            }
            StockPill(stringResource(R.string.stock_left, product.stok))
        }
        product.deskripsi?.takeIf { it.isNotBlank() }?.let { desc ->
            Text(
                desc,
                style = MaterialTheme.typography.bodySmall,
                color = HabisinColor.Ink2,
            )
        }
        Text(
            rupiah(product.harga_diskon),
            style = MaterialTheme.typography.titleMedium,
            color = HabisinColor.Green,
        )
        HabisinButton(
            text = stringResource(R.string.order_product_action),
            onClick = onOrder,
            enabled = product.stok >= validation.quantityMin,
            height = dimensionResource(R.dimen.button_height_small),
        )
    }
}
