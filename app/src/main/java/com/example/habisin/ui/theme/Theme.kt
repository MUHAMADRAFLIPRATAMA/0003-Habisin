package com.example.habisin.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import com.example.habisin.R

private val DarkColorScheme =
    darkColorScheme(
        primary = Green80,
        secondary = Mint80,
        tertiary = Orange80,
    )

private val LightColorScheme =
    lightColorScheme(
        primary = HabisinColor.Green,
        onPrimary = HabisinColor.Surface,
        primaryContainer = HabisinColor.GreenSoft,
        onPrimaryContainer = HabisinColor.GreenDark,
        secondary = HabisinColor.Mint,
        onSecondary = HabisinColor.Ink,
        secondaryContainer = HabisinColor.GreenTint,
        onSecondaryContainer = HabisinColor.GreenDark,
        tertiary = HabisinColor.Amber,
        onTertiary = HabisinColor.Surface,
        tertiaryContainer = HabisinColor.AmberSoft,
        onTertiaryContainer = HabisinColor.AmberInk,
        background = HabisinColor.Cream,
        onBackground = HabisinColor.Ink,
        surface = HabisinColor.Surface,
        onSurface = HabisinColor.Ink,
        surfaceVariant = HabisinColor.GreenTint,
        onSurfaceVariant = HabisinColor.Muted,
        surfaceTint = HabisinColor.Green,
        outline = HabisinColor.Border,
        outlineVariant = HabisinColor.BorderSoft,
        error = HabisinColor.Red,
        onError = HabisinColor.Surface,
        errorContainer = HabisinColor.RedSoft,
        onErrorContainer = HabisinColor.Red,
        scrim = HabisinColor.Ink,
    )

/**
 * Bentuk sudut Material 3 dari token `dimens.xml`, sehingga komponen bawaan
 * (dialog, menu, snackbar) mengikuti radius desain Habisin.
 */
@Composable
private fun appShapes(): Shapes =
    Shapes(
        extraSmall = RoundedCornerShape(dimensionResource(R.dimen.radius_10)),
        small = RoundedCornerShape(dimensionResource(R.dimen.radius_12)),
        medium = RoundedCornerShape(dimensionResource(R.dimen.radius_16)),
        large = RoundedCornerShape(dimensionResource(R.dimen.radius_20)),
        extraLarge = RoundedCornerShape(dimensionResource(R.dimen.radius_24)),
    )

/**
 * Tema Habisin. Desain hanya memiliki varian terang, jadi tema gelap tidak
 * diaktifkan otomatis agar warna token tetap konsisten dan terbaca.
 */
@Composable
fun HabisinTheme(
    darkTheme: Boolean = false,
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme =
        when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }

            darkTheme -> {
                DarkColorScheme
            }

            else -> {
                LightColorScheme
            }
        }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = appTypography(),
        shapes = appShapes(),
        content = content,
    )
}
