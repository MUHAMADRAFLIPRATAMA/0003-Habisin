package com.example.habisin.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.core.content.ContextCompat
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.habisin.R
import com.example.habisin.data.session.LocationStore
import com.example.habisin.data.session.SavedLocation
import com.example.habisin.navigation.Routes
import kotlinx.coroutines.launch
import com.example.habisin.ui.components.HabisinButton
import com.example.habisin.ui.components.HabisinCard
import com.example.habisin.ui.components.HabisinCheckbox
import com.example.habisin.ui.components.HabisinChip
import com.example.habisin.ui.components.HabisinIcon
import com.example.habisin.ui.components.HabisinIconKind
import com.example.habisin.ui.components.HabisinTextAction
import com.example.habisin.ui.components.HabisinTextField
import com.example.habisin.ui.components.InfoBanner
import com.example.habisin.ui.components.InfoBannerTone
import com.example.habisin.ui.theme.HabisinColor
import com.example.habisin.ui.theme.HabisinTheme
import com.example.habisin.ui.util.UiText
import com.example.habisin.ui.util.ValidationField
import com.example.habisin.ui.util.asString
import com.example.habisin.ui.util.rememberValidation
import com.example.habisin.viewmodel.AuthViewModel

/**
 * Layar Masuk (frame 01 Login).
 *
 * Seluruh teks berasal dari `strings.xml`, ukuran dari `dimens.xml`, dan warna
 * dari [HabisinColor]. Isi layar dipisah ke [LoginContent] yang stateless.
 */
@Composable
fun LoginScreen(
    nav: NavHostController,
    auth: AuthViewModel = viewModel(),
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val loading by auth.loading.collectAsState()
    val error by auth.error.collectAsState()

    LoginContent(
        email = email,
        password = password,
        loading = loading,
        error = error,
        onEmailChange = { email = it },
        onPasswordChange = { password = it },
        onLogin = {
            auth.login(email, password) {
                nav.navigate(Routes.HOME) { popUpTo(Routes.LOGIN) { inclusive = true } }
            }
        },
        onCreateAccount = { nav.navigate(Routes.REGISTER) },
    )
}

@Composable
private fun LoginContent(
    email: String,
    password: String,
    loading: Boolean,
    error: UiText?,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLogin: () -> Unit,
    onCreateAccount: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val validation = rememberValidation()
    val validationResult = validation.login(email, password)
    val canSubmit = !loading && validationResult.isValid

    Column(
        Modifier
            .fillMaxSize()
            .background(HabisinColor.Cream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimensionResource(R.dimen.screen_padding)),
    ) {
        Spacer(Modifier.height(dimensionResource(R.dimen.space_32)))

        // Identitas merek: ringkas dan bersih.
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12)),
        ) {
            Box(
                Modifier
                    .size(dimensionResource(R.dimen.thumb_44))
                    .background(
                        HabisinColor.Green,
                        RoundedCornerShape(dimensionResource(R.dimen.radius_14)),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                HabisinIcon(
                    HabisinIconKind.Box,
                    size = dimensionResource(R.dimen.icon_22),
                    color = HabisinColor.GreenSoft,
                    contentDescription = stringResource(R.string.app_name),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_2))) {
                Text(
                    stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = HabisinColor.Ink,
                )
                Text(
                    stringResource(R.string.tagline),
                    style = MaterialTheme.typography.labelMedium,
                    color = HabisinColor.Muted,
                )
            }
        }

        Spacer(Modifier.height(dimensionResource(R.dimen.space_32)))

        Text(
            stringResource(R.string.login),
            style = MaterialTheme.typography.displaySmall,
            color = HabisinColor.Ink,
        )
        Text(
            stringResource(R.string.login_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = HabisinColor.Muted,
            modifier = Modifier.padding(top = dimensionResource(R.dimen.space_6)),
        )

        Spacer(Modifier.height(dimensionResource(R.dimen.space_20)))

        // Formulir utama dalam satu permukaan putih bersih.
        HabisinCard(contentPadding = dimensionResource(R.dimen.space_20)) {
            HabisinTextField(
                value = email,
                onValueChange = onEmailChange,
                label = stringResource(R.string.email_label),
                placeholder = stringResource(R.string.email_placeholder),
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
                enabled = !loading,
                errorText = validationResult.error(ValidationField.EMAIL)?.asString().takeIf { email.isNotBlank() },
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.space_6)))
            HabisinTextField(
                value = password,
                onValueChange = onPasswordChange,
                label = stringResource(R.string.password_label),
                placeholder = stringResource(R.string.password_placeholder, validation.passwordMinLength),
                isPassword = true,
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
                enabled = !loading,
                errorText = validationResult.error(ValidationField.PASSWORD)?.asString().takeIf { password.isNotBlank() },
                keyboardActions =
                    KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                            if (canSubmit) onLogin()
                        },
                    ),
            )

            if (error != null) {
                Spacer(Modifier.height(dimensionResource(R.dimen.space_4)))
                InfoBanner(
                    text = error.asString(),
                    tone = InfoBannerTone.Danger,
                    icon = HabisinIconKind.Help,
                )
            }

            Spacer(Modifier.height(dimensionResource(R.dimen.space_10)))
            HabisinButton(
                text = stringResource(if (loading) R.string.login_loading else R.string.login),
                onClick = {
                    focusManager.clearFocus()
                    onLogin()
                },
                enabled = canSubmit,
            )
        }

        Spacer(Modifier.height(dimensionResource(R.dimen.space_16)))

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.no_account),
                style = MaterialTheme.typography.bodySmall,
                color = HabisinColor.Muted,
            )
            HabisinTextAction(
                text = stringResource(R.string.register),
                onClick = onCreateAccount,
                enabled = !loading,
            )
        }

        Text(
            stringResource(R.string.terms_note),
            style = MaterialTheme.typography.labelSmall,
            color = HabisinColor.Faint,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    top = dimensionResource(R.dimen.space_24),
                    bottom = dimensionResource(R.dimen.space_28),
                ),
        )
    }
}

/**
 * Layar Buat akun (frame 02 Daftar).
 *
 * Isi layar dipisah ke [RegisterContent] yang stateless.
 */
@Composable
fun RegisterScreen(
    nav: NavHostController,
    auth: AuthViewModel = viewModel(),
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var seller by remember { mutableStateOf(false) }
    var agreed by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val locationStore = remember { LocationStore(context) }
    var sellerLocation by remember { mutableStateOf<SavedLocation?>(locationStore.savedLocation()) }
    var locating by remember { mutableStateOf(false) }
    var locationError by remember { mutableStateOf<UiText?>(null) }
    val loading by auth.loading.collectAsState()
    val error by auth.error.collectAsState()

    fun fetchSellerLocation() {
        scope.launch {
            locating = true
            locationError = null
            val result = try { locationStore.fetchCurrentLocation(context) } finally { locating = false }
            if (result != null) {
                locationStore.saveLocation(result)
                sellerLocation = result
            } else {
                locationError = UiText.Res(R.string.location_unavailable)
            }
        }
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { map ->
            val granted =
                map[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
                    map[Manifest.permission.ACCESS_FINE_LOCATION] == true
            if (granted) {
                fetchSellerLocation()
            } else {
                locationError = UiText.Res(R.string.location_permission_denied)
            }
        }

    val requestSellerLocation = {
        val hasCoarse =
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
        val hasFine =
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
        if (hasCoarse || hasFine) {
            fetchSellerLocation()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION,
                ),
            )
        }
    }

    RegisterContent(
        name = name,
        email = email,
        password = password,
        confirmPassword = confirmPassword,
        seller = seller,
        sellerLocationArea = sellerLocation?.area,
        locating = locating,
        locationError = locationError,
        agreed = agreed,
        loading = loading,
        error = error,
        onNameChange = { name = it },
        onEmailChange = { email = it },
        onPasswordChange = { password = it },
        onConfirmChange = { confirmPassword = it },
        onRoleChange = { isSeller ->
            seller = isSeller
            if (isSeller && sellerLocation == null && !locating) {
                requestSellerLocation()
            }
        },
        onPickLocation = requestSellerLocation,
        onAgreedChange = { agreed = it },
        onRegister = {
            auth.register(
                name = name,
                email = email,
                password = password,
                confirmPassword = confirmPassword,
                seller = seller,
                agreed = agreed,
                sellerAddress = sellerLocation?.area,
                sellerLat = sellerLocation?.latitude,
                sellerLng = sellerLocation?.longitude,
            ) {
                nav.navigate(Routes.LOGIN) { popUpTo(Routes.REGISTER) { inclusive = true } }
            }
        },
        onBack = { nav.popBackStack() },
        onLogin = {
            nav.navigate(Routes.LOGIN) { popUpTo(Routes.REGISTER) { inclusive = true } }
        },
    )
}

@Composable
private fun RegisterContent(
    name: String,
    email: String,
    password: String,
    confirmPassword: String,
    seller: Boolean,
    sellerLocationArea: String? = null,
    locating: Boolean = false,
    locationError: UiText? = null,
    agreed: Boolean,
    loading: Boolean,
    error: UiText?,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmChange: (String) -> Unit,
    onRoleChange: (Boolean) -> Unit,
    onPickLocation: () -> Unit = {},
    onAgreedChange: (Boolean) -> Unit,
    onRegister: () -> Unit,
    onBack: () -> Unit,
    onLogin: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val validation = rememberValidation()
    val validationResult = validation.register(name, email, password, confirmPassword, agreed)
    val canSubmit = !loading && validationResult.isValid
    val backCorner = RoundedCornerShape(dimensionResource(R.dimen.radius_14))

    Column(
        Modifier
            .fillMaxSize()
            .background(HabisinColor.Cream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimensionResource(R.dimen.screen_padding)),
    ) {
        Spacer(Modifier.height(dimensionResource(R.dimen.space_16)))

        Box(
            Modifier
                .size(dimensionResource(R.dimen.top_bar_action_size))
                .clip(backCorner)
                .background(MaterialTheme.colorScheme.surface, backCorner)
                .border(dimensionResource(R.dimen.stroke_1), HabisinColor.Border, backCorner)
                .clickable { onBack() },
            contentAlignment = Alignment.Center,
        ) {
            HabisinIcon(
                HabisinIconKind.Back,
                size = dimensionResource(R.dimen.icon_20),
                color = HabisinColor.Ink,
                contentDescription = stringResource(R.string.back),
            )
        }

        Spacer(Modifier.height(dimensionResource(R.dimen.space_20)))

        Text(
            stringResource(R.string.create_account),
            style = MaterialTheme.typography.displaySmall,
            color = HabisinColor.Ink,
        )
        Text(
            stringResource(R.string.register_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = HabisinColor.Muted,
            modifier = Modifier.padding(top = dimensionResource(R.dimen.space_6)),
        )

        Spacer(Modifier.height(dimensionResource(R.dimen.space_20)))

        HabisinCard(contentPadding = dimensionResource(R.dimen.space_20)) {
            HabisinTextField(
                value = name,
                onValueChange = onNameChange,
                label = stringResource(R.string.name_label),
                placeholder = stringResource(R.string.name_placeholder),
                leadingIcon = HabisinIconKind.User,
                imeAction = ImeAction.Next,
                enabled = !loading,
                errorText = validationResult.error(ValidationField.NAME)?.asString().takeIf { name.isNotBlank() },
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.space_4)))
            HabisinTextField(
                value = email,
                onValueChange = onEmailChange,
                label = stringResource(R.string.email_label),
                placeholder = stringResource(R.string.email_placeholder),
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
                enabled = !loading,
                errorText = validationResult.error(ValidationField.EMAIL)?.asString().takeIf { email.isNotBlank() },
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.space_4)))
            HabisinTextField(
                value = password,
                onValueChange = onPasswordChange,
                label = stringResource(R.string.password_label),
                placeholder = stringResource(R.string.password_placeholder, validation.passwordMinLength),
                isPassword = true,
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Next,
                enabled = !loading,
                errorText = validationResult.error(ValidationField.PASSWORD)?.asString().takeIf { password.isNotBlank() },
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.space_4)))
            HabisinTextField(
                value = confirmPassword,
                onValueChange = onConfirmChange,
                label = stringResource(R.string.confirm_label),
                placeholder = stringResource(R.string.confirm_placeholder),
                isPassword = true,
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
                enabled = !loading,
                errorText = validationResult.error(ValidationField.CONFIRM_PASSWORD)?.asString().takeIf { confirmPassword.isNotBlank() },
                keyboardActions =
                    KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                            if (canSubmit) onRegister()
                        },
                    ),
            )

            Text(
                stringResource(R.string.role_label),
                style = MaterialTheme.typography.labelSmall,
                color = HabisinColor.Muted,
                modifier = Modifier.padding(top = dimensionResource(R.dimen.space_8)),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_8))) {
                HabisinChip(
                    label = stringResource(R.string.buyer),
                    selected = !seller,
                    onClick = { onRoleChange(false) },
                )
                HabisinChip(
                    label = stringResource(R.string.seller),
                    selected = seller,
                    onClick = { onRoleChange(true) },
                )
            }

            if (seller) {
                Spacer(Modifier.height(dimensionResource(R.dimen.space_12)))
                Text(
                    stringResource(R.string.seller_location_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = HabisinColor.Muted,
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.space_6)))
                val locCorner = RoundedCornerShape(dimensionResource(R.dimen.radius_14))
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(HabisinColor.GreenTint, locCorner)
                        .border(dimensionResource(R.dimen.stroke_1), HabisinColor.Border, locCorner)
                        .padding(dimensionResource(R.dimen.space_12)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_8)),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_8)),
                    ) {
                        HabisinIcon(
                            HabisinIconKind.Pin,
                            size = dimensionResource(R.dimen.icon_16),
                            color = HabisinColor.Green,
                        )
                        Text(
                            text =
                                when {
                                    locating -> stringResource(R.string.location_loading)
                                    !sellerLocationArea.isNullOrBlank() -> sellerLocationArea
                                    else -> stringResource(R.string.seller_location_empty)
                                },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (sellerLocationArea.isNullOrBlank()) HabisinColor.Muted else HabisinColor.Ink,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Text(
                        stringResource(R.string.seller_location_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = HabisinColor.Muted,
                    )
                    HabisinButton(
                        text = stringResource(if (locating) R.string.location_loading else R.string.use_my_location),
                        onClick = onPickLocation,
                        outlined = true,
                        enabled = !locating && !loading,
                        height = dimensionResource(R.dimen.button_height_small),
                    )
                    locationError?.let { err ->
                        InfoBanner(
                            text = err.asString(),
                            tone = InfoBannerTone.Warning,
                            icon = HabisinIconKind.Help,
                        )
                    }
                }
            }

            HabisinCheckbox(
                checked = agreed,
                onCheckedChange = onAgreedChange,
                label = stringResource(R.string.register_terms_checkbox),
                modifier = Modifier.padding(top = dimensionResource(R.dimen.space_6)),
            )

            if (error != null) {
                Spacer(Modifier.height(dimensionResource(R.dimen.space_4)))
                InfoBanner(
                    text = error.asString(),
                    tone = InfoBannerTone.Danger,
                    icon = HabisinIconKind.Help,
                )
            }

            Spacer(Modifier.height(dimensionResource(R.dimen.space_10)))
            HabisinButton(
                text = stringResource(if (loading) R.string.register_loading else R.string.register),
                onClick = {
                    focusManager.clearFocus()
                    onRegister()
                },
                enabled = canSubmit,
            )
        }

        Spacer(Modifier.height(dimensionResource(R.dimen.space_16)))

        Row(
            Modifier
                .fillMaxWidth()
                .padding(bottom = dimensionResource(R.dimen.space_24)),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.have_account),
                style = MaterialTheme.typography.bodySmall,
                color = HabisinColor.Muted,
            )
            HabisinTextAction(
                text = stringResource(R.string.login),
                onClick = onLogin,
                enabled = !loading,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7FAF5)
@Composable
private fun LoginContentPreview() {
    HabisinTheme {
        LoginContent(
            email = "",
            password = "",
            loading = false,
            error = null,
            onEmailChange = {},
            onPasswordChange = {},
            onLogin = {},
            onCreateAccount = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7FAF5)
@Composable
private fun RegisterContentPreview() {
    HabisinTheme {
        RegisterContent(
            name = "",
            email = "",
            password = "",
            confirmPassword = "",
            seller = false,
            agreed = false,
            loading = false,
            error = null,
            onNameChange = {},
            onEmailChange = {},
            onPasswordChange = {},
            onConfirmChange = {},
            onRoleChange = {},
            onAgreedChange = {},
            onRegister = {},
            onBack = {},
            onLogin = {},
        )
    }
}
