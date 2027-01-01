package com.example.habisin.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.habisin.R
import com.example.habisin.data.api.FavoriteResponse
import com.example.habisin.navigation.Routes
import com.example.habisin.ui.components.EmptyState
import com.example.habisin.ui.components.HabisinBottomNav
import com.example.habisin.ui.components.navigateTab
import com.example.habisin.ui.components.HabisinCard
import com.example.habisin.ui.components.HabisinDialog
import com.example.habisin.ui.components.HabisinIconKind
import com.example.habisin.ui.components.HabisinScreen
import com.example.habisin.ui.components.HabisinSearchField
import com.example.habisin.ui.components.HabisinSectionHeader
import com.example.habisin.ui.components.HabisinTextAction
import com.example.habisin.ui.components.HabisinTextField
import com.example.habisin.ui.components.ProductCard
import com.example.habisin.ui.components.habisinContentPadding
import com.example.habisin.ui.theme.HabisinColor
import com.example.habisin.ui.util.asString
import com.example.habisin.ui.util.rememberValidation
import com.example.habisin.viewmodel.CartViewModel
import com.example.habisin.viewmodel.OrderViewModel
import com.example.habisin.viewmodel.SocialViewModel

@Composable
fun FavoritesScreen(
    nav: NavHostController,
    vm: SocialViewModel = viewModel(),
    orderVm: OrderViewModel = viewModel(),
    cartVm: CartViewModel = viewModel(),
) {
    val validation = rememberValidation()
    val items by vm.favorites.collectAsState()
    val query by vm.favoriteQuery.collectAsState()
    val message by vm.message.collectAsState()
    val orderMessage by orderVm.message.collectAsState()
    val cartMessage by cartVm.message.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var noteTarget by remember { mutableStateOf<FavoriteResponse?>(null) }

    LaunchedEffect(Unit) { vm.loadFavorites() }

    val messageText = message?.asString()
    LaunchedEffect(messageText) {
        if (messageText != null) {
            vm.clearMessage()
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(messageText, duration = SnackbarDuration.Short)
        }
    }
    val orderMessageText = orderMessage?.asString()
    LaunchedEffect(orderMessageText) {
        if (orderMessageText != null) {
            orderVm.clearMessage()
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(orderMessageText, duration = SnackbarDuration.Short)
        }
    }
    val cartMessageText = cartMessage?.asString()
    LaunchedEffect(cartMessageText) {
        if (cartMessageText != null) {
            cartVm.clearMessage()
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(cartMessageText, duration = SnackbarDuration.Short)
        }
    }
    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose { snackbar.currentSnackbarData?.dismiss() }
    }

    HabisinScreen(
        title = stringResource(R.string.favorites_title),
        snackbarHostState = snackbar,
        bottomBar = {
            HabisinBottomNav(
                current = Routes.FAVORITES,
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
                    onValueChange = vm::setFavoriteQuery,
                    placeholder = stringResource(R.string.favorites_search_hint),
                )
            }

            if (items.isNotEmpty()) {
                item {
                    HabisinSectionHeader(
                        title = stringResource(R.string.favorites_count, items.size),
                    )
                }
            }

            if (items.isEmpty()) {
                item {
                    EmptyState(
                        title = stringResource(R.string.favorites_empty),
                        icon = HabisinIconKind.Heart,
                        actionLabel = stringResource(R.string.home_nav),
                        onAction = { nav.navigate(Routes.HOME) },
                    )
                }
            } else {
                items(items, key = { it.id }) { favorite ->
                    HabisinCard {
                        favorite.product?.let { product ->
                            ProductCard(
                                product = product,
                                isFavorite = true,
                                onOrder = { id, quantity, stock ->
                                    orderVm.create(id, quantity, stock) { vm.loadFavorites() }
                                },
                                onAddCart = { id, quantity, stock ->
                                    cartVm.add(id, quantity, stock)
                                },
                                onAskAi = { selected ->
                                    nav.currentBackStackEntry?.savedStateHandle?.apply {
                                        set("ai_product", selected.name)
                                        set("ai_product_id", selected.id)
                                        set("ai_product_description", selected.description)
                                        set("ai_product_price", selected.discountPrice)
                                        set("ai_product_stock", selected.stock)
                                    }
                                    nav.navigate(Routes.AI)
                                },
                                onFavorite = { vm.remove(favorite.id) },
                            )
                        }
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text =
                                    if (favorite.catatan.isNotBlank()) {
                                        stringResource(R.string.favorite_note, favorite.catatan)
                                    } else {
                                        stringResource(R.string.favorite_note_hint)
                                    },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (favorite.catatan.isNotBlank()) HabisinColor.Ink2 else HabisinColor.Faint,
                                modifier = Modifier.weight(1f),
                            )
                            HabisinTextAction(
                                text = stringResource(R.string.favorite_note_edit),
                                onClick = { noteTarget = favorite },
                            )
                        }
                    }
                }
            }
        }
    }

    noteTarget?.let { favorite ->
        var note by remember(favorite.id) { mutableStateOf(favorite.catatan) }
        HabisinDialog(
            title = stringResource(R.string.favorite_note_title),
            onDismiss = { noteTarget = null },
            confirmLabel = stringResource(R.string.save),
            onConfirm = {
                vm.updateNote(favorite.id, note)
                noteTarget = null
            },
            dismissLabel = stringResource(R.string.cancel),
        ) {
            HabisinTextField(
                value = note,
                onValueChange = { value ->
                    if (value.length <= validation.favoriteNoteMaxLength) note = value
                },
                label = stringResource(R.string.favorite_note_hint),
                singleLine = false,
                minLines = 3,
                imeAction = ImeAction.Default,
            )
        }
    }
}
