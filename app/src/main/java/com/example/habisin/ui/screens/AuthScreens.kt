@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.habisin.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.habisin.R
import com.example.habisin.ui.util.UiText
import com.example.habisin.ui.util.asString
import com.example.habisin.navigation.Routes
import com.example.habisin.ui.components.HabisinButton
import com.example.habisin.ui.components.HabisinCheckbox
import com.example.habisin.ui.components.HabisinChip
import com.example.habisin.ui.components.HabisinIcon
import com.example.habisin.ui.components.HabisinIconKind
import com.example.habisin.ui.components.HabisinTextField
import com.example.habisin.ui.theme.HabisinColor
import com.example.habisin.ui.theme.HabisinTheme
import com.example.habisin.viewmodel.AuthViewModel

/** Panjang minimal kata sandi sesuai SRS 3.1.1 (delapan karakter). */
private const val MIN_PASSWORD_LENGTH = 8

/**
 * Layar Masuk (frame 01 Login).
 *
 * Teks dari `strings.xml`, ukuran dari `dimens.xml`, warna dari [HabisinColor].
 * Isi layar dipisah ke [LoginContent] yang stateless agar mudah dipratinjau.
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
    Column(
        Modifier
            .fillMaxSize()
            .background(HabisinColor.Cream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimensionResource(R.dimen.space_24)),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.auth_brand_top)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_14)),
        ) {
            Box(
                Modifier
                    .size(dimensionResource(R.dimen.brand_mark_size))
                    .background(HabisinColor.Green, RoundedCornerShape(dimensionResource(R.dimen.radius_17))),
                contentAlignment = Alignment.Center,
            ) {
                HabisinIcon(
                    HabisinIconKind.Box,
                    size = dimensionResource(R.dimen.icon_24),
                    color = HabisinColor.GreenSoft,
                    contentDescription = stringResource(R.string.app_name),
                )
            }
            Column {
                Text(
                    stringResource(R.string.app_name),
                    style = MaterialTheme.typography.displaySmall,
                    color = HabisinColor.Ink,
                )
                Text(
                    stringResource(R.string.tagline),
                    style = MaterialTheme.typography.labelMedium,
                    color = HabisinColor.Muted,
                )
            }
        }

        Text(
            stringResource(R.string.login),
            style = MaterialTheme.typography.displayLarge,
            color = HabisinColor.Ink,
            modifier = Modifier.padding(top = dimensionResource(R.dimen.auth_heading_top)),
        )
        Text(
            stringResource(R.string.login_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = HabisinColor.Muted,
            modifier = Modifier.padding(
                top = dimensionResource(R.dimen.space_6),
                bottom = dimensionResource(R.dimen.space_24),
            ),
        )

        HabisinTextField(
            value = email,
            onValueChange = onEmailChange,
            label = stringResource(R.string.email_label),
            placeholder = stringResource(R.string.email_placeholder),
            keyboardType = KeyboardType.Email,
            enabled = !loading,
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.space_12)))
        HabisinTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = stringResource(R.string.password_label),
            placeholder = stringResource(R.string.password_placeholder),
            isPassword = true,
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            enabled = !loading,
        )

        Text(
            stringResource(R.string.forgot_password),
            style = MaterialTheme.typography.labelLarge,
            color = HabisinColor.Green,
            textAlign = TextAlign.End,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = dimensionResource(R.dimen.space_10)),
        )

        if (error != null) {
            Text(
                error?.asString().orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = HabisinColor.Red,
                modifier = Modifier.padding(top = dimensionResource(R.dimen.space_12)),
            )
        }

        Spacer(Modifier.height(dimensionResource(R.dimen.space_28)))
        HabisinButton(
            text = stringResource(if (loading) R.string.login_loading else R.string.login),
            onClick = onLogin,
            enabled = !loading && email.isNotBlank() && password.isNotBlank(),
        )

        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = dimensionResource(R.dimen.space_28)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12)),
        ) {
            Box(
                Modifier
                    .weight(1f)
                    .height(dimensionResource(R.dimen.stroke_1))
                    .background(HabisinColor.Border),
            )
            Text(
                stringResource(R.string.or_label),
                style = MaterialTheme.typography.labelMedium,
                color = HabisinColor.Faint,
            )
            Box(
                Modifier
                    .weight(1f)
                    .height(dimensionResource(R.dimen.stroke_1))
                    .background(HabisinColor.Border),
            )
        }

        HabisinButton(
            text = stringResource(R.string.create_account_new),
            onClick = onCreateAccount,
            outlined = true,
        )
        Text(
            stringResource(R.string.terms_note),
            style = MaterialTheme.typography.labelSmall,
            color = HabisinColor.Faint,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    top = dimensionResource(R.dimen.auth_terms_top),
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
    val loading by auth.loading.collectAsState()
    val error by auth.error.collectAsState()

    RegisterContent(
        name = name,
        email = email,
        password = password,
        confirmPassword = confirmPassword,
        seller = seller,
        agreed = agreed,
        loading = loading,
        error = error,
        onNameChange = { name = it },
        onEmailChange = { email = it },
        onPasswordChange = { password = it },
        onConfirmChange = { confirmPassword = it },
        onRoleChange = { seller = it },
        onAgreedChange = { agreed = it },
        onRegister = {
            auth.register(name, email, password, seller) {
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
    agreed: Boolean,
    loading: Boolean,
    error: UiText?,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmChange: (String) -> Unit,
    onRoleChange: (Boolean) -> Unit,
    onAgreedChange: (Boolean) -> Unit,
    onRegister: () -> Unit,
    onBack: () -> Unit,
    onLogin: () -> Unit,
) {
    val passwordMismatch = confirmPassword.isNotEmpty() && confirmPassword != password
    val canSubmit =
        !loading && name.isNotBlank() && email.isNotBlank() &&
            password.length >= MIN_PASSWORD_LENGTH && !passwordMismatch && agreed

    Column(
        Modifier
            .fillMaxSize()
            .background(HabisinColor.Cream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimensionResource(R.dimen.space_24)),
    ) {
        Box(
            Modifier
                .padding(top = dimensionResource(R.dimen.space_24))
                .size(dimensionResource(R.dimen.top_bar_action_size))
                .background(
                    MaterialTheme.colorScheme.surface,
                    RoundedCornerShape(dimensionResource(R.dimen.radius_14)),
                )
                .border(
                    dimensionResource(R.dimen.stroke_1),
                    HabisinColor.Border,
                    RoundedCornerShape(dimensionResource(R.dimen.radius_14)),
                )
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

        Text(
            stringResource(R.string.create_account),
            style = MaterialTheme.typography.displayMedium,
            color = HabisinColor.Ink,
            modifier = Modifier.padding(top = dimensionResource(R.dimen.space_24)),
        )
        Text(
            stringResource(R.string.register_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = HabisinColor.Muted,
            modifier = Modifier.padding(
                top = dimensionResource(R.dimen.space_10),
                bottom = dimensionResource(R.dimen.space_4),
            ),
        )

        HabisinTextField(
            value = name,
            onValueChange = onNameChange,
            label = stringResource(R.string.name_label),
            placeholder = stringResource(R.string.name_placeholder),
            leadingIcon = HabisinIconKind.User,
            enabled = !loading,
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.space_12)))
        HabisinTextField(
            value = email,
            onValueChange = onEmailChange,
            label = stringResource(R.string.email_label),
            placeholder = stringResource(R.string.email_placeholder),
            keyboardType = KeyboardType.Email,
            enabled = !loading,
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.space_12)))
        HabisinTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = stringResource(R.string.password_label),
            placeholder = stringResource(R.string.password_placeholder),
            isPassword = true,
            keyboardType = KeyboardType.Password,
            enabled = !loading,
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.space_12)))
        HabisinTextField(
            value = confirmPassword,
            onValueChange = onConfirmChange,
            label = stringResource(R.string.confirm_label),
            placeholder = stringResource(R.string.confirm_placeholder),
            isPassword = true,
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            enabled = !loading,
            errorText = if (passwordMismatch) stringResource(R.string.password_mismatch) else null,
        )

        Text(
            stringResource(R.string.role_label),
            style = MaterialTheme.typography.labelMedium,
            color = HabisinColor.Muted,
            modifier = Modifier.padding(
                top = dimensionResource(R.dimen.space_16),
                bottom = dimensionResource(R.dimen.space_8),
            ),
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

        HabisinCheckbox(
            checked = agreed,
            onCheckedChange = onAgreedChange,
            label = stringResource(R.string.register_terms_checkbox),
            modifier = Modifier.padding(top = dimensionResource(R.dimen.space_12)),
        )

        if (error != null) {
            Text(
                error?.asString().orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = HabisinColor.Red,
                modifier = Modifier.padding(top = dimensionResource(R.dimen.space_12)),
            )
        }

        Spacer(Modifier.height(dimensionResource(R.dimen.space_24)))
        HabisinButton(
            text = stringResource(if (loading) R.string.register_loading else R.string.register),
            onClick = onRegister,
            enabled = canSubmit,
        )

        Row(
            Modifier
                .fillMaxWidth()
                .padding(
                    top = dimensionResource(R.dimen.auth_terms_top),
                    bottom = dimensionResource(R.dimen.space_28),
                ),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.have_account),
                style = MaterialTheme.typography.bodySmall,
                color = HabisinColor.Muted,
            )
            Spacer(Modifier.size(dimensionResource(R.dimen.space_6)))
            Text(
                stringResource(R.string.login),
                style = MaterialTheme.typography.labelLarge,
                color = HabisinColor.Green,
                modifier = Modifier.clickable { onLogin() },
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

// Habisin: feat(authscreens): add state handling

// Habisin: feat(authscreens): add screen integration

// Habisin: feat(authscreens): refine error handling

// Habisin: feat(authscreens): refine loading state

// Habisin: feat(authscreens): complete feature wiring
