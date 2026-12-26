package com.example.habisin.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.Dp
import com.example.habisin.R
import com.example.habisin.ui.theme.HabisinColor

/**
 * Kerangka layar baku Habisin: latar krem, [HabisinTopBar], snackbar, dan
 * bilah bawah opsional. Semua layar memakai kerangka ini agar tampilannya
 * seragam (judul, tombol kembali, jarak tepi).
 */
@Composable
fun HabisinScreen(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actionIcon: HabisinIconKind? = null,
    actionContentDescription: String? = null,
    onAction: (() -> Unit)? = null,
    snackbarHostState: SnackbarHostState? = null,
    bottomBar: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier,
        containerColor = HabisinColor.Cream,
        topBar = {
            HabisinTopBar(
                title = title,
                subtitle = subtitle,
                onBack = onBack,
                actionIcon = actionIcon,
                actionContentDescription = actionContentDescription,
                onAction = onAction,
            )
        },
        snackbarHost = { snackbarHostState?.let { SnackbarHost(it) } },
        bottomBar = bottomBar,
        content = content,
    )
}

/** Jarak isi layar baku: tepi kiri/kanan dan atas/bawah dari token dimens. */
@Composable
fun habisinContentPadding(): PaddingValues =
    PaddingValues(
        horizontal = dimensionResource(R.dimen.screen_padding),
        vertical = dimensionResource(R.dimen.section_gap),
    )

/**
 * Kartu bersih: latar putih, garis tipis, sudut membulat, dan jarak isi baku.
 * Bila [onClick] diisi, seluruh kartu dapat diketuk.
 */
@Composable
fun HabisinCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    color: Color = MaterialTheme.colorScheme.surface,
    contentPadding: Dp? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val corner = RoundedCornerShape(dimensionResource(R.dimen.radius_18))
    Column(
        modifier
            .fillMaxWidth()
            .clip(corner)
            .background(color, corner)
            .border(dimensionResource(R.dimen.stroke_1), HabisinColor.Border, corner)
            .let { base -> if (onClick != null) base.clickable { onClick() } else base }
            .padding(contentPadding ?: dimensionResource(R.dimen.card_padding)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_8)),
        content = content,
    )
}

/** Nada warna untuk [HabisinTextAction]. */
enum class TextActionTone { Primary, Neutral, Danger }

/**
 * Aksi teks ringan (pengganti `TextButton`): target sentuh minimal 44 dp,
 * ripple mengikuti sudut, dan warna dari token tema.
 */
@Composable
fun HabisinTextAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: TextActionTone = TextActionTone.Primary,
    enabled: Boolean = true,
) {
    val color =
        when {
            !enabled -> HabisinColor.Faint
            tone == TextActionTone.Danger -> HabisinColor.Red
            tone == TextActionTone.Neutral -> HabisinColor.Muted
            else -> HabisinColor.Green
        }
    Box(
        modifier
            .heightIn(min = dimensionResource(R.dimen.touch_target))
            .clip(RoundedCornerShape(dimensionResource(R.dimen.radius_12)))
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = dimensionResource(R.dimen.space_12)),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge, color = color)
    }
}

/**
 * Dialog baku Habisin: judul, isi bergulir, aksi konfirmasi, dan aksi batal.
 * Isi dialog berupa `Column`; jangan menaruh `LazyColumn` di dalamnya.
 */
@Composable
fun HabisinDialog(
    title: String,
    onDismiss: () -> Unit,
    confirmLabel: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    dismissLabel: String? = null,
    confirmEnabled: Boolean = true,
    danger: Boolean = false,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_24)),
        title = { Text(title, style = MaterialTheme.typography.titleLarge, color = HabisinColor.Ink) },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12)),
                content = content,
            )
        },
        confirmButton = {
            HabisinTextAction(
                text = confirmLabel,
                onClick = onConfirm,
                enabled = confirmEnabled,
                tone = if (danger) TextActionTone.Danger else TextActionTone.Primary,
            )
        },
        dismissButton =
            dismissLabel?.let { label ->
                { HabisinTextAction(text = label, onClick = onDismiss, tone = TextActionTone.Neutral) }
            },
    )
}
