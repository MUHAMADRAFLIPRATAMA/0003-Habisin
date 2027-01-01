package com.example.habisin.ui.screens

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.habisin.R
import com.example.habisin.data.api.ApiClient
import com.example.habisin.data.session.SessionStore
import com.example.habisin.data.storage.LocalFileStore
import com.example.habisin.navigation.Routes
import com.example.habisin.ui.components.HabisinBottomNav
import com.example.habisin.ui.components.navigateTab
import com.example.habisin.ui.components.HabisinCard
import com.example.habisin.ui.components.HabisinIcon
import com.example.habisin.ui.components.HabisinIconKind
import com.example.habisin.ui.components.InfoBanner
import com.example.habisin.ui.components.InfoBannerTone
import com.example.habisin.ui.theme.HabisinColor
import com.example.habisin.ui.util.UiText
import com.example.habisin.ui.util.asString
import com.example.habisin.ui.util.rememberValidation
import com.example.habisin.viewmodel.OrderViewModel
import com.example.habisin.viewmodel.ReviewsViewModel
import com.example.habisin.viewmodel.SocialViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
private fun ProfileMenuItem(
    icon: HabisinIconKind,
    label: String,
    danger: Boolean = false,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.menu_row_height))
            .clickable { onClick() }
            .padding(horizontal = dimensionResource(R.dimen.space_14)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12)),
    ) {
        Box(
            Modifier
                .size(dimensionResource(R.dimen.menu_icon_box))
                .background(
                    if (danger) HabisinColor.RedSoft else HabisinColor.GreenSoft,
                    RoundedCornerShape(dimensionResource(R.dimen.radius_10)),
                ),
            contentAlignment = Alignment.Center,
        ) {
            HabisinIcon(
                icon,
                size = dimensionResource(R.dimen.icon_16),
                color = if (danger) HabisinColor.Red else HabisinColor.Green,
            )
        }
        Text(
            label,
            style = MaterialTheme.typography.titleSmall,
            color = if (danger) HabisinColor.Red else HabisinColor.Ink,
            modifier = Modifier.weight(1f),
        )
        if (!danger) {
            HabisinIcon(
                HabisinIconKind.Chevron,
                size = dimensionResource(R.dimen.icon_18),
                color = HabisinColor.Faint,
            )
        }
    }
}

@Composable
private fun MenuDivider() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = dimensionResource(R.dimen.space_14))
            .height(dimensionResource(R.dimen.stroke_1))
            .background(HabisinColor.BorderSoft),
    )
}

@Composable
fun ProfileScreen(nav: NavHostController) {
    val context = LocalContext.current
    val validation = rememberValidation()
    val photoScope = rememberCoroutineScope()
    val fileStore = remember { LocalFileStore(context) }
    var profileName by remember { mutableStateOf(context.getSharedPreferences("profile", 0).getString("photo_file", null)) }
    var profileBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var photoError by remember { mutableStateOf<UiText?>(null) }
    var showLogoutConfirm by remember { mutableStateOf(false) }

    val photoLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let { selectedUri ->
                photoScope.launch {
                    val (bytes, validationResult) =
                        withContext(Dispatchers.IO) {
                            val mimeType = context.contentResolver.getType(selectedUri)
                            val bytes =
                                runCatching {
                                    context.contentResolver.openInputStream(selectedUri)?.use { stream -> stream.readBytes() }
                                }.getOrNull()
                            bytes to validation.profileImage(mimeType, bytes)
                        }
                    if (validationResult.isValid && bytes != null) {
                        val saved = withContext(Dispatchers.IO) { fileStore.simpanGambar(PROFILE_FILE, bytes) }
                        profileName = saved.name
                        photoError = null
                        context.getSharedPreferences("profile", 0).edit().putString("photo_file", saved.name).apply()
                    } else {
                        photoError = validationResult.message
                    }
                }
            }
        }

    LaunchedEffect(profileName) {
        profileBitmap =
            withContext(Dispatchers.IO) {
                profileName?.let { name ->
                    runCatching { fileStore.bacaGambar(name)?.let { BitmapFactory.decodeByteArray(it, 0, it.size) } }.getOrNull()
                }
            }
    }

    val session = SessionStore(context)
    val role = session.role().orEmpty()
    var ownerName by remember { mutableStateOf("") }
    var ownerEmail by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        runCatching { ApiClient.authApi.me() }.onSuccess {
            ownerName = it.nama
            ownerEmail = it.email
        }
    }

    val orderVm: OrderViewModel = viewModel()
    val socialVm: SocialViewModel = viewModel()
    val reviewVm: ReviewsViewModel = viewModel()
    val orders by orderVm.orders.collectAsState()
    val favorites by socialVm.favorites.collectAsState()
    val reviews by reviewVm.reviews.collectAsState()

    LaunchedEffect(Unit) {
        orderVm.loadMine()
        socialVm.loadFavorites()
        reviewVm.load()
    }

    Scaffold(
        containerColor = HabisinColor.Cream,
        bottomBar = {
            HabisinBottomNav(
                current = Routes.PROFILE,
                onSelect = { route -> nav.navigateTab(route) },
            )
        },
    ) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(bottom = pad.calculateBottomPadding())
                .verticalScroll(rememberScrollState()),
        ) {
            // Header akun.
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(
                        HabisinColor.Green,
                        RoundedCornerShape(
                            bottomStart = dimensionResource(R.dimen.radius_26),
                            bottomEnd = dimensionResource(R.dimen.radius_26),
                        ),
                    )
                    .statusBarsPadding()
                    .padding(
                        top = dimensionResource(R.dimen.space_28),
                        bottom = dimensionResource(R.dimen.space_26),
                        start = dimensionResource(R.dimen.screen_padding),
                        end = dimensionResource(R.dimen.screen_padding),
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_6)),
            ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    Box(
                        Modifier
                            .size(dimensionResource(R.dimen.avatar_size))
                            .clip(CircleShape)
                            .background(HabisinColor.GreenSoft)
                            .border(
                                dimensionResource(R.dimen.stroke_1_5),
                                HabisinColor.Surface,
                                CircleShape,
                            )
                            .clickable { photoLauncher.launch("image/*") },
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
                            val initial = ownerName.trim().firstOrNull()?.toString()?.uppercase().orEmpty()
                            Text(
                                initial.ifEmpty { stringResource(R.string.profile_initial_fallback) },
                                style = MaterialTheme.typography.displayMedium,
                                color = HabisinColor.Green,
                            )
                        }
                    }
                    Box(
                        Modifier
                            .size(dimensionResource(R.dimen.menu_icon_box))
                            .clip(CircleShape)
                            .background(HabisinColor.Surface)
                            .border(dimensionResource(R.dimen.stroke_1), HabisinColor.Border, CircleShape)
                            .clickable { photoLauncher.launch("image/*") },
                        contentAlignment = Alignment.Center,
                    ) {
                        HabisinIcon(
                            HabisinIconKind.Edit,
                            size = dimensionResource(R.dimen.icon_14),
                            color = HabisinColor.Green,
                            contentDescription = stringResource(R.string.profile_photo),
                        )
                    }
                }

                Spacer(Modifier.height(dimensionResource(R.dimen.space_4)))

                Text(
                    ownerName.ifBlank { stringResource(R.string.profile_user) },
                    style = MaterialTheme.typography.headlineSmall,
                    color = HabisinColor.Surface,
                    textAlign = TextAlign.Center,
                )
                if (ownerEmail.isNotBlank()) {
                    Text(
                        ownerEmail,
                        style = MaterialTheme.typography.bodySmall,
                        color = HabisinColor.OnGreenMuted,
                        textAlign = TextAlign.Center,
                    )
                }
                if (role.isNotBlank()) {
                    Box(
                        Modifier
                            .padding(top = dimensionResource(R.dimen.space_4))
                            .background(
                                HabisinColor.OnGreenOverlay,
                                RoundedCornerShape(dimensionResource(R.dimen.radius_pill)),
                            )
                            .padding(
                                horizontal = dimensionResource(R.dimen.space_14),
                                vertical = dimensionResource(R.dimen.space_5),
                            ),
                    ) {
                        Text(
                            role.replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.labelMedium,
                            color = HabisinColor.Surface,
                        )
                    }
                }
            }

            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimensionResource(R.dimen.screen_padding)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_14)),
            ) {
                photoError?.let { error ->
                    Spacer(Modifier.height(dimensionResource(R.dimen.space_2)))
                    InfoBanner(
                        text = error.asString(),
                        tone = InfoBannerTone.Danger,
                        icon = HabisinIconKind.Help,
                    )
                }

                // Ringkasan angka (bisa diketuk langsung ke halamannya).
                HabisinCard(
                    modifier = Modifier.padding(top = dimensionResource(R.dimen.space_16)),
                    contentPadding = dimensionResource(R.dimen.space_8),
                ) {
                    val statItems =
                        listOf(
                            Triple(orders.size, stringResource(R.string.orders_nav), Routes.ORDERS),
                            Triple(favorites.size, stringResource(R.string.favorite), Routes.FAVORITES),
                            Triple(reviews.size, stringResource(R.string.profile_reviews), Routes.REVIEWS),
                        )
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        statItems.forEachIndexed { index, (value, label, route) ->
                            Column(
                                Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(dimensionResource(R.dimen.radius_12)))
                                    .clickable { nav.navigate(route) }
                                    .padding(vertical = dimensionResource(R.dimen.space_10)),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_2)),
                            ) {
                                Text(
                                    value.toString(),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = HabisinColor.Green,
                                )
                                Text(
                                    label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = HabisinColor.Muted,
                                    textAlign = TextAlign.Center,
                                )
                            }
                            if (index < statItems.lastIndex) {
                                Box(
                                    Modifier
                                        .size(
                                            width = dimensionResource(R.dimen.stroke_1),
                                            height = dimensionResource(R.dimen.divider_height),
                                        )
                                        .background(HabisinColor.BorderSoft),
                                )
                            }
                        }
                    }
                }

                if (role == "penjual") {
                    HabisinCard(
                        contentPadding = dimensionResource(R.dimen.space_4),
                        color = HabisinColor.GreenTint,
                    ) {
                        ProfileMenuItem(HabisinIconKind.Chart, stringResource(R.string.seller_dashboard)) {
                            nav.navigate(Routes.SELLER)
                        }
                    }
                }

                Text(
                    stringResource(R.string.account_section),
                    style = MaterialTheme.typography.labelMedium,
                    color = HabisinColor.Muted,
                    modifier = Modifier.padding(start = dimensionResource(R.dimen.space_4)),
                )

                // Daftar menu akun yang dikelompokkan rapi dalam satu kartu.
                HabisinCard(contentPadding = dimensionResource(R.dimen.space_4)) {
                    ProfileMenuItem(HabisinIconKind.Star, stringResource(R.string.reviews_title)) {
                        nav.navigate(Routes.REVIEWS)
                    }
                    MenuDivider()
                    ProfileMenuItem(HabisinIconKind.Receipt, stringResource(R.string.receipts_title)) {
                        nav.navigate(Routes.RECEIPTS)
                    }
                    MenuDivider()
                    ProfileMenuItem(HabisinIconKind.Store, stringResource(R.string.view_shops)) {
                        nav.navigate(Routes.SHOPS)
                    }
                    MenuDivider()
                    ProfileMenuItem(HabisinIconKind.Spark, stringResource(R.string.ai_title)) {
                        nav.navigate(Routes.AI)
                    }
                }

                // Aksi keluar dipisah agar tidak tidak sengaja tertekan.
                HabisinCard(contentPadding = dimensionResource(R.dimen.space_4)) {
                    ProfileMenuItem(HabisinIconKind.Logout, stringResource(R.string.logout), danger = true) {
                        showLogoutConfirm = true
                    }
                }

                Spacer(Modifier.height(dimensionResource(R.dimen.space_12)))
            }
        }
    }

    if (showLogoutConfirm) {
        val dialogShape = RoundedCornerShape(dimensionResource(R.dimen.radius_26))
        val buttonShape = RoundedCornerShape(dimensionResource(R.dimen.radius_16))
        Dialog(
            onDismissRequest = { showLogoutConfirm = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimensionResource(R.dimen.screen_padding)),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(dialogShape)
                        .background(MaterialTheme.colorScheme.surface, dialogShape)
                        .border(dimensionResource(R.dimen.stroke_1), HabisinColor.Border, dialogShape)
                        .padding(dimensionResource(R.dimen.space_24)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_10)),
                ) {
                    Box(
                        Modifier
                            .size(dimensionResource(R.dimen.thumb_56))
                            .background(
                                HabisinColor.RedSoft,
                                RoundedCornerShape(dimensionResource(R.dimen.radius_18)),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        HabisinIcon(
                            HabisinIconKind.Logout,
                            size = dimensionResource(R.dimen.icon_24),
                            color = HabisinColor.Red,
                        )
                    }
                    Spacer(Modifier.height(dimensionResource(R.dimen.space_2)))
                    Text(
                        stringResource(R.string.logout_confirm_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = HabisinColor.Ink,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        stringResource(R.string.logout_confirm_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = HabisinColor.Muted,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(dimensionResource(R.dimen.space_6)))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_10)),
                    ) {
                        Box(
                            Modifier
                                .weight(1f)
                                .height(dimensionResource(R.dimen.button_height_compact))
                                .clip(buttonShape)
                                .background(MaterialTheme.colorScheme.surface, buttonShape)
                                .border(dimensionResource(R.dimen.stroke_1), HabisinColor.Border, buttonShape)
                                .clickable { showLogoutConfirm = false },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                stringResource(R.string.cancel),
                                style = MaterialTheme.typography.titleSmall,
                                color = HabisinColor.Ink2,
                            )
                        }
                        Box(
                            Modifier
                                .weight(1f)
                                .height(dimensionResource(R.dimen.button_height_compact))
                                .clip(buttonShape)
                                .background(HabisinColor.Red, buttonShape)
                                .clickable {
                                    showLogoutConfirm = false
                                    session.clear()
                                    nav.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                stringResource(R.string.logout),
                                style = MaterialTheme.typography.titleSmall,
                                color = HabisinColor.Surface,
                            )
                        }
                    }
                }
            }
        }
    }
}

private const val PROFILE_FILE = "profil.jpg"
