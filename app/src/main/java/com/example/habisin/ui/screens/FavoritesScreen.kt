@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.habisin.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.habisin.R
import com.example.habisin.ui.util.asString
import com.example.habisin.data.api.FavoriteResponse
import com.example.habisin.ui.components.ProductCard
import com.example.habisin.viewmodel.OrderViewModel
import com.example.habisin.viewmodel.SocialViewModel

@Composable fun FavoritesScreen(
    nav: NavHostController,
    vm: SocialViewModel = viewModel(),
    orderVm: OrderViewModel = viewModel(),
) {
    val items by vm.favorites.collectAsState()
    val query by vm.favoriteQuery.collectAsState()
    val message by vm.message.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var noteTarget by remember { mutableStateOf<FavoriteResponse?>(null) }
    LaunchedEffect(Unit) { vm.loadFavorites() }

    val messageText = message?.asString()
    LaunchedEffect(messageText) {
        if (messageText != null) {
            snackbar.showSnackbar(messageText)
            vm.clearMessage()
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.favorites_title)) }) },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(dimensionResource(R.dimen.space_16)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12)),
        ) {
            item {
                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_22)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                ) {
                    Column(Modifier.padding(dimensionResource(R.dimen.space_18)), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_4))) {
                        Text(stringResource(R.string.favorites_title), style = MaterialTheme.typography.headlineSmall)
                        Text(stringResource(R.string.favorites_count, items.size), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = vm::setFavoriteQuery,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.favorites_search_hint)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                )
            }
            if (items.isEmpty()) {
                item {
                    Card(
                        Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_20)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    ) {
                        Text(stringResource(R.string.favorites_empty), Modifier.padding(dimensionResource(R.dimen.space_20)))
                    }
                }
            }
            items(items, key = { it.id }) { favorite ->
                Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_6))) {
                if (favorite.catatan.isNotBlank()) {
                    Text(
                        stringResource(R.string.favorite_note, favorite.catatan),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                OutlinedButton(onClick = { noteTarget = favorite }) {
                    Text(stringResource(R.string.favorite_note_edit))
                }
                favorite.product?.let { product ->
                    ProductCard(
                        product = product,
                        isFavorite = true,
                        onOrder = { id, quantity -> orderVm.create(id, quantity) { vm.loadFavorites() } },
                        onAskAi = { product ->
                            nav.currentBackStackEntry?.savedStateHandle?.apply {
                                set("ai_product", product.name)
                                set("ai_product_id", product.id)
                                set("ai_product_description", product.description)
                                set("ai_product_price", product.discountPrice)
                                set("ai_product_stock", product.stock)
                            }
                            nav.navigate(com.example.habisin.navigation.Routes.AI)
                        },
                        onFavorite = { vm.remove(favorite.id) },
                    )
                }
                }
            }
        }
    }

    noteTarget?.let { favorite ->
        var note by remember(favorite.id) { mutableStateOf(favorite.catatan) }
        AlertDialog(
            onDismissRequest = { noteTarget = null },
            title = { Text(stringResource(R.string.favorite_note_title)) },
            text = {
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(stringResource(R.string.favorite_note_hint)) },
                )
            },
            confirmButton = {
                Button(onClick = {
                    vm.updateNote(favorite.id, note)
                    noteTarget = null
                }) { Text(stringResource(R.string.save)) }
            },
            dismissButton = {
                TextButton(onClick = { noteTarget = null }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
}

// Habisin: feat(favoritesscreen): add state handling

// Habisin: feat(favoritesscreen): add screen integration

// Habisin: feat(favoritesscreen): refine error handling

// Habisin: feat(favoritesscreen): refine loading state

// Habisin: feat(favoritesscreen): complete feature wiring
