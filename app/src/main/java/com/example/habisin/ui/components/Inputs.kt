package com.example.habisin.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import com.example.habisin.R
import com.example.habisin.ui.theme.HabisinColor
import com.example.habisin.ui.theme.HabisinTheme
import com.example.habisin.ui.util.rememberValidation

/**
 * Kolom isian Habisin: label kecil di atas, ikon di kiri, garis tipis, dan
 * tombol tampil/sembunyi sandi untuk kolom kata sandi.
 *
 * Stateless: nilai dan perubahan dikendalikan pemanggil (state hoisting).
 * Ukuran dibaca langsung dari `res/values/dimens.xml` lewat `dimensionResource(...)`.
 */
@Composable
fun HabisinTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    leadingIcon: HabisinIconKind? = null,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    enabled: Boolean = true,
    errorText: String? = null,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = true,
    minLines: Int = 1,
) {
    var passwordVisible by remember { mutableStateOf(false) }
    val borderColor = if (errorText != null) HabisinColor.Red else HabisinColor.Border

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_6))) {
        if (label != null) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = HabisinColor.Muted,
            )
        }
        Row(
            Modifier
                .fillMaxWidth()
                .let { base ->
                    if (singleLine) {
                        base.height(dimensionResource(R.dimen.field_height))
                    } else {
                        base.heightIn(min = dimensionResource(R.dimen.field_height))
                    }
                }
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(dimensionResource(R.dimen.radius_16)))
                .border(dimensionResource(R.dimen.stroke_1), borderColor, RoundedCornerShape(dimensionResource(R.dimen.radius_16)))
                .padding(
                    horizontal = dimensionResource(R.dimen.space_14),
                    vertical = if (singleLine) dimensionResource(R.dimen.space_2) else dimensionResource(R.dimen.space_14),
                ),
            verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_10)),
        ) {
            if (leadingIcon != null) {
                HabisinIcon(leadingIcon, size = dimensionResource(R.dimen.icon_20), color = HabisinColor.Muted)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.weight(1f),
                enabled = enabled,
                singleLine = singleLine,
                minLines = minLines,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = HabisinColor.Ink),
                cursorBrush = SolidColor(HabisinColor.Green),
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
                keyboardActions = keyboardActions,
                visualTransformation =
                    if (isPassword && !passwordVisible) {
                        PasswordVisualTransformation()
                    } else {
                        VisualTransformation.None
                    },
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty() && placeholder != null) {
                            Text(
                                placeholder,
                                style = MaterialTheme.typography.bodyLarge,
                                color = HabisinColor.Faint,
                            )
                        }
                        innerTextField()
                    }
                },
            )
            if (isPassword) {
                val description = stringResource(
                    if (passwordVisible) R.string.hide_password else R.string.show_password,
                )
                Box(
                    Modifier
                        .size(dimensionResource(R.dimen.touch_target))
                        .clickable { passwordVisible = !passwordVisible },
                    contentAlignment = Alignment.Center,
                ) {
                    HabisinIcon(
                        kind = if (passwordVisible) HabisinIconKind.EyeOff else HabisinIconKind.Eye,
                        size = dimensionResource(R.dimen.icon_20),
                        color = HabisinColor.Muted,
                        contentDescription = description,
                    )
                }
            }
        }
        if (errorText != null) {
            Text(
                errorText,
                style = MaterialTheme.typography.labelMedium,
                color = HabisinColor.Red,
            )
        }
    }
}

/** Kolom pencarian berikon kaca pembesar; dipakai di Beranda, Pesanan, dan Toko. */
@Composable
fun HabisinSearchInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.search_height))
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(dimensionResource(R.dimen.radius_16)))
            .border(dimensionResource(R.dimen.stroke_1), HabisinColor.Border, RoundedCornerShape(dimensionResource(R.dimen.radius_16)))
            .padding(horizontal = dimensionResource(R.dimen.space_14)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_10)),
    ) {
        HabisinIcon(HabisinIconKind.Search, size = dimensionResource(R.dimen.icon_20), color = HabisinColor.Green)
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = HabisinColor.Ink),
            cursorBrush = SolidColor(HabisinColor.Green),
            decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text(placeholder, style = MaterialTheme.typography.bodyLarge, color = HabisinColor.Faint)
                    }
                    innerTextField()
                }
            },
        )
    }
}

/** Kotak centang dengan label, dipakai pada persetujuan saat mendaftar. */
@Composable
fun HabisinCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
) {
    val corner = RoundedCornerShape(dimensionResource(R.dimen.radius_6))
    Row(
        modifier.fillMaxWidth().clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_10)),
    ) {
        Box(
            Modifier
                .size(dimensionResource(R.dimen.checkbox_size))
                .background(
                    if (checked) HabisinColor.Green else MaterialTheme.colorScheme.surface,
                    corner,
                )
                .border(
                    dimensionResource(R.dimen.stroke_1),
                    if (checked) HabisinColor.Green else HabisinColor.Border,
                    corner,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) {
                HabisinIcon(
                    HabisinIconKind.Check,
                    size = dimensionResource(R.dimen.icon_16),
                    color = HabisinColor.Surface,
                )
            }
        }
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = HabisinColor.Ink2,
            modifier = Modifier.weight(1f),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF7FAF5)
@Composable
private fun HabisinTextFieldPreview() {
    val validation = rememberValidation()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    HabisinTheme {
        Column(
            Modifier.padding(dimensionResource(R.dimen.screen_padding)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_16)),
        ) {
            HabisinTextField(
                value = email,
                onValueChange = { email = it },
                label = stringResource(R.string.email_label),
                placeholder = stringResource(R.string.email_placeholder),
                leadingIcon = HabisinIconKind.User,
                keyboardType = KeyboardType.Email,
            )
            HabisinTextField(
                value = password,
                onValueChange = { password = it },
                label = stringResource(R.string.password_label),
                placeholder = stringResource(R.string.password_placeholder, validation.passwordMinLength),
                isPassword = true,
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
            )
        }
    }
}
