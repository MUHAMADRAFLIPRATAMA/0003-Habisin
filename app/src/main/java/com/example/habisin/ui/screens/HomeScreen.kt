@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.habisin.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.rememberCoroutineScope
import androidx.core.content.ContextCompat
import com.example.habisin.data.session.LocationStore
import kotlinx.coroutines.launch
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.habisin.R
import com.example.habisin.ui.util.asString
import com.example.habisin.navigation.Routes
import com.example.habisin.ui.components.EmptyState
import com.example.habisin.ui.components.HabisinBottomNav
import com.example.habisin.ui.components.navigateTab
import com.example.habisin.ui.components.HabisinButton
import com.example.habisin.ui.components.HabisinChipRow
import com.example.habisin.ui.components.HabisinIcon
import com.example.habisin.ui.components.HabisinIconKind
import com.example.habisin.ui.components.HabisinSearchField
import com.example.habisin.ui.components.HabisinSectionHeader
import com.example.habisin.ui.components.InfoBanner
import com.example.habisin.ui.components.InfoBannerTone
import com.example.habisin.ui.components.ProductCard
import com.example.habisin.ui.theme.HabisinColor
import com.example.habisin.viewmodel.CartViewModel
import com.example.habisin.viewmodel.HomeViewModel
import com.example.habisin.viewmodel.OrderViewModel
import com.example.habisin.viewmodel.SocialViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun HomeScreen(
    nav: NavHostController,
    homeViewModel: HomeViewModel = viewModel(),
) {
    val query by homeViewModel.query.collectAsState()
    val products by homeViewModel.products.collectAsState()
    val loading by homeViewModel.loading.collectAsState()
    val error by homeViewModel.error.collectAsState()
    val sort by homeViewModel.sort.collectAsState()
    val orderViewModel: OrderViewModel = viewModel()
    val orderMessage by orderViewModel.message.collectAsState()
    val cartViewModel: CartViewModel = viewModel()
    val cartMessage by cartViewModel.message.collectAsState()
    val socialViewModel: SocialViewModel = viewModel()
    val socialMessage by socialViewModel.message.collectAsState()
    val favorites by socialViewModel.favorites.collectAsState()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val locationStore = remember { LocationStore(context) }
    var locationLabel by remember { mutableStateOf(locationStore.savedArea()) }
    var locating by remember { mutableStateOf(false) }
    val locationDeniedText = stringResource(R.string.location_permission_denied)
    val locationUnavailableText = stringResource(R.string.location_unavailable)
    val locationTapHint = stringResource(R.string.location_tap_hint)
    fun loadCurrentLocation() {
        scope.launch {
            locating = true
            val area = try { locationStore.fetchCurrentArea(context) } finally { locating = false }
            if (area != null) {
                locationStore.saveArea(area)
                locationLabel = area
                snackbar.currentSnackbarData?.dismiss()
                snackbar.showSnackbar(context.getString(R.string.location_updated, area), duration = androidx.compose.material3.SnackbarDuration.Short)
            } else {
                snackbar.currentSnackbarData?.dismiss()
                snackbar.showSnackbar(locationUnavailableText, duration = androidx.compose.material3.SnackbarDuration.Short)
            }
        }
    }
    val locationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        val granted = result[Manifest.permission.ACCESS_COARSE_LOCATION] == true || result[Manifest.permission.ACCESS_FINE_LOCATION] == true
        if (granted) {
            loadCurrentLocation()
        } else {
            scope.launch {
                snackbar.currentSnackbarData?.dismiss()
                snackbar.showSnackbar(locationDeniedText, duration = androidx.compose.material3.SnackbarDuration.Short)
            }
        }
    }

    var profileName by remember { mutableStateOf(context.getSharedPreferences("profile", 0).getString("photo_file", null)) }
    var profileBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    LaunchedEffect(profileName) {
        profileBitmap =
            withContext(Dispatchers.IO) {
                profileName?.let { name ->
                    runCatching {
                        com.example.habisin.data.storage.LocalFileStore(context).bacaGambar(name)?.let {
                            BitmapFactory.decodeByteArray(it, 0, it.size)
                        }
                    }.getOrNull()
                }
            }
    }
    LaunchedEffect(Unit) { socialViewModel.loadFavorites() }

    val cartMessageText = cartMessage?.asString()
    LaunchedEffect(cartMessageText) {
        if (cartMessageText != null) {
            cartViewModel.clearMessage()
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(cartMessageText, duration = androidx.compose.material3.SnackbarDuration.Short)
        }
    }
    val orderMessageText = orderMessage?.asString()
    LaunchedEffect(orderMessageText) {
        if (orderMessageText != null) {
            orderViewModel.clearMessage()
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(orderMessageText, duration = androidx.compose.material3.SnackbarDuration.Short)
        }
    }
    val socialMessageText = socialMessage?.asString()
    LaunchedEffect(socialMessageText) {
        if (socialMessageText != null) {
            socialViewModel.clearMessage()
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(socialMessageText, duration = androidx.compose.material3.SnackbarDuration.Short)
        }
    }
    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose { snackbar.currentSnackbarData?.dismiss() }
    }

    var selectedCategory by remember { mutableIntStateOf(0) }
    val categoryLabels = listOf(
        stringResource(R.string.category_all),
        stringResource(R.string.category_meals),
        stringResource(R.string.category_bakery),
        stringResource(R.string.category_drinks),
    )
    val sortLabels = listOf(
        stringResource(R.string.sort_new),
        stringResource(R.string.sort_cheap),
        stringResource(R.string.sort_expensive),
    )
    val sortValues = listOf("terbaru", "termurah", "termahal")

    Scaffold(
        containerColor = HabisinColor.Cream,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            HabisinBottomNav(current = Routes.HOME, onSelect = { route -> nav.navigateTab(route) })
        },
    ) { pad ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(start = dimensionResource(R.dimen.space_20), end = dimensionResource(R.dimen.space_20), top = dimensionResource(R.dimen.space_18), bottom = dimensionResource(R.dimen.space_20)),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12)),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_2))) {
                        Text(
                            stringResource(R.string.home_greeting),
                            style = MaterialTheme.typography.bodySmall,
                            color = HabisinColor.Muted,
                        )
                        Text(
                            stringResource(R.string.home_headline),
                            style = MaterialTheme.typography.headlineLarge,
                            color = HabisinColor.Ink,
                        )
                    }
                    Box(
                        Modifier
                            .size(dimensionResource(R.dimen.avatar_size_small))
                            .clip(CircleShape)
                            .background(HabisinColor.GreenSoft)
                            .clickable { nav.navigate(Routes.PROFILE) },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (profileBitmap != null) {
                            Image(
                                profileBitmap!!.asImageBitmap(),
                                stringResource(R.string.profile_photo),
                                Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                            )
                        } else {
                            HabisinIcon(HabisinIconKind.User, size = dimensionResource(R.dimen.icon_22), color = HabisinColor.Green)
                        }
                    }
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    Modifier
                        .clip(CircleShape)
                        .clickable(enabled = !locating) {
                            val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                            val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                            if (hasCoarse || hasFine) {
                                loadCurrentLocation()
                            } else {
                                locationPermissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION))
                            }
                        }
                        .padding(vertical = dimensionResource(R.dimen.space_4), horizontal = dimensionResource(R.dimen.space_2)),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_6)),
                ) {
                    HabisinIcon(HabisinIconKind.Pin, size = dimensionResource(R.dimen.icon_14), color = HabisinColor.Green, contentDescription = locationTapHint)
                    Text(
                        when {
                            locating -> stringResource(R.string.location_loading)
                            !locationLabel.isNullOrBlank() -> locationLabel.orEmpty()
                            else -> stringResource(R.string.location_default)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = HabisinColor.Green,
                    )
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                HabisinSearchField(
                    value = query,
                    onValueChange = { homeViewModel.search(it, homeViewModel.foodType.value, sort) },
                    placeholder = stringResource(R.string.search_hint),
                    trailingIcon = HabisinIconKind.Spark,
                    trailingContentDescription = stringResource(R.string.ai_title),
                    onTrailingClick = {
                        nav.currentBackStackEntry?.savedStateHandle?.set("ai_initial_question", query)
                        nav.navigate(Routes.AI)
                    },
                )
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                HabisinChipRow(
                    labels = categoryLabels,
                    selectedIndex = selectedCategory,
                    onSelect = { index ->
                        selectedCategory = index
                        val foodType = when (index) {
                            0 -> null
                            1 -> "makanan siap saji"
                            2 -> "roti"
                            else -> "minuman"
                        }
                        homeViewModel.search(query, foodType, sort)
                    },
                )
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                HabisinChipRow(
                    labels = sortLabels,
                    selectedIndex = sortValues.indexOf(sort).coerceAtLeast(0),
                    onSelect = { index -> homeViewModel.search(query, homeViewModel.foodType.value, sortValues[index]) },
                )
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                HabisinSectionHeader(
                    title = stringResource(R.string.home_section_title),
                    subtitle = stringResource(R.string.home_section_sub, products.size),
                    actionLabel = stringResource(R.string.home_see_all),
                    onAction = { nav.navigate(Routes.SHOPS) },
                )
            }
            when {
                loading -> item(span = { GridItemSpan(maxLineSpan) }) {
                    Box(Modifier.fillMaxWidth().height(dimensionResource(R.dimen.image_hero_height)), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = HabisinColor.Green)
                    }
                }

                error != null -> item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12))) {
                        InfoBanner(
                            text = error?.asString().orEmpty(),
                            tone = InfoBannerTone.Danger,
                            icon = HabisinIconKind.Help,
                        )
                        HabisinButton(
                            text = stringResource(R.string.retry),
                            onClick = { homeViewModel.search(query, homeViewModel.foodType.value, sort) },
                            outlined = true,
                            height = dimensionResource(R.dimen.button_height_small),
                        )
                    }
                }

                products.none { it.stock > 0 } -> item(span = { GridItemSpan(maxLineSpan) }) {
                    EmptyState(
                        title = stringResource(R.string.empty_title_default),
                        description = stringResource(R.string.not_found),
                        icon = HabisinIconKind.Box,
                        actionLabel = stringResource(R.string.empty_state_action),
                        onAction = {
                            selectedCategory = 0
                            homeViewModel.search("", null, sort)
                        },
                    )
                }

                else -> items(products.filter { it.stock > 0 }, key = { it.id }) { product ->
                    ProductCard(
                        product = product,
                        isFavorite = favorites.any { it.product_id == product.id },
                        onOrder = { id, quantity, stock -> orderViewModel.create(id, quantity, stock) { homeViewModel.search(query) } },
                        onAddCart = { id, quantity, stock -> cartViewModel.add(id, quantity, stock) },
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
                        onFavorite = { socialViewModel.toggle(product.id) },
                    )
                }
            }
        }
    }
}

// Habisin: feat(homescreen): add state handling

// Habisin: feat(homescreen): add screen integration

// Habisin: feat(homescreen): refine error handling

// Habisin: feat(homescreen): refine loading state

// Habisin: feat(homescreen): complete feature wiring
