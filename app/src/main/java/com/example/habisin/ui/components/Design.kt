package com.example.habisin.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import com.example.habisin.R
import com.example.habisin.navigation.Routes
import com.example.habisin.ui.theme.HabisinColor

/**
 * Komponen dasar Habisin.
 *
 * Semua ukuran dibaca langsung dari `res/values/dimens.xml` lewat
 * `dimensionResource(...)`; tidak ada angka `.dp` maupun warna `Color(0xFF...)`
 * yang ditulis di sini.
 */
@Composable
fun HabisinSurfaceCard(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surface,
    radius: Dp? = null,
    content: @Composable () -> Unit,
) {
    val corner = RoundedCornerShape(radius ?: dimensionResource(R.dimen.radius_18))
    Box(
        modifier
            .background(color, corner)
            .border(dimensionResource(R.dimen.stroke_1), HabisinColor.Border, corner),
    ) { content() }
}

@Composable
fun HabisinTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actionIcon: HabisinIconKind? = null,
    actionContentDescription: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).statusBarsPadding()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(R.dimen.screen_padding), vertical = dimensionResource(R.dimen.top_bar_vertical_padding)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12)),
        ) {
            if (onBack != null) {
                val backCorner = RoundedCornerShape(dimensionResource(R.dimen.radius_14))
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
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleLarge)
                if (subtitle != null) {
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = HabisinColor.Muted)
                }
            }
            if (actionIcon != null && onAction != null) {
                val actionCorner = RoundedCornerShape(dimensionResource(R.dimen.radius_14))
                Box(
                    Modifier
                        .size(dimensionResource(R.dimen.top_bar_action_size))
                        .clip(actionCorner)
                        .background(HabisinColor.GreenSoft, actionCorner)
                        .clickable { onAction() },
                    contentAlignment = Alignment.Center,
                ) {
                    HabisinIcon(
                        actionIcon,
                        size = dimensionResource(R.dimen.icon_20),
                        color = HabisinColor.Green,
                        contentDescription = actionContentDescription ?: title,
                    )
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(dimensionResource(R.dimen.stroke_1)).background(HabisinColor.Border))
    }
}

/**
 * Berpindah tab pada navigasi bawah tanpa menumpuk back stack.
 */
fun NavHostController.navigateTab(route: String) {
    if (currentDestination?.route == route) return
    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun HabisinBottomNav(
    current: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = listOf(
        Triple(Routes.HOME, R.string.home_nav, HabisinIconKind.Home),
        Triple(Routes.FAVORITES, R.string.favorite, HabisinIconKind.Heart),
        Triple(Routes.CART, R.string.cart_title, HabisinIconKind.Cart),
        Triple(Routes.ORDERS, R.string.orders_nav, HabisinIconKind.Receipt),
        Triple(Routes.PROFILE, R.string.profile, HabisinIconKind.User),
    )
    val capsuleShape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill))
    val activePillShape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill))

    Box(
        modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(
                horizontal = dimensionResource(R.dimen.screen_padding),
                vertical = dimensionResource(R.dimen.space_12),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.floating_nav_height)),
            shape = capsuleShape,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = dimensionResource(R.dimen.floating_nav_elevation),
            border = BorderStroke(
                width = dimensionResource(R.dimen.stroke_1),
                color = MaterialTheme.colorScheme.outline,
            ),
        ) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimensionResource(R.dimen.space_8)),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                items.forEach { (route, label, icon) ->
                    val active = route == current
                    val tint =
                        if (active) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    Box(
                        modifier =
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(vertical = dimensionResource(R.dimen.space_8))
                                .clip(activePillShape)
                                .background(
                                    if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                    activePillShape,
                                )
                                .clickable(role = Role.Tab) { onSelect(route) },
                        contentAlignment = Alignment.Center,
                    ) {
                        HabisinIcon(
                            kind = icon,
                            size = dimensionResource(R.dimen.icon_24),
                            color = tint,
                            filled = false,
                            contentDescription = stringResource(label),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HabisinBottomBar(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)) {
        Box(Modifier.fillMaxWidth().height(dimensionResource(R.dimen.stroke_1)).background(HabisinColor.Border))
        Box(
            Modifier
                .navigationBarsPadding()
                .padding(horizontal = dimensionResource(R.dimen.screen_padding), vertical = dimensionResource(R.dimen.bottom_bar_padding)),
        ) { content() }
    }
}

@Composable
fun HabisinSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    trailingIcon: HabisinIconKind? = null,
    trailingContentDescription: String? = null,
    onTrailingClick: (() -> Unit)? = null,
) {
    Row(
        modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.search_height))
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(dimensionResource(R.dimen.radius_16)))
            .border(dimensionResource(R.dimen.stroke_1), HabisinColor.Border, RoundedCornerShape(dimensionResource(R.dimen.radius_16)))
            .padding(horizontal = dimensionResource(R.dimen.card_padding)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12)),
    ) {
        HabisinIcon(HabisinIconKind.Search, size = dimensionResource(R.dimen.icon_19), color = HabisinColor.Muted)
        androidx.compose.foundation.text.BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            modifier = Modifier.weight(1f),
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = HabisinColor.Ink),
            cursorBrush = androidx.compose.ui.graphics.SolidColor(HabisinColor.Green),
            decorationBox = { inner ->
                if (value.isEmpty()) {
                    Text(placeholder, style = MaterialTheme.typography.bodyLarge, color = HabisinColor.Faint)
                }
                inner()
            },
        )
        if (trailingIcon != null) {
            val trailCorner = RoundedCornerShape(dimensionResource(R.dimen.radius_12))
            Box(
                Modifier
                    .size(dimensionResource(R.dimen.trailing_icon_box))
                    .clip(trailCorner)
                    .background(HabisinColor.GreenSoft, trailCorner)
                    .clickable(enabled = onTrailingClick != null) { onTrailingClick?.invoke() },
                contentAlignment = Alignment.Center,
            ) {
                HabisinIcon(
                    trailingIcon,
                    size = dimensionResource(R.dimen.icon_19),
                    color = HabisinColor.Green,
                    contentDescription = trailingContentDescription,
                )
            }
        }
    }
}

@Composable
fun HabisinChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val corner = RoundedCornerShape(dimensionResource(R.dimen.radius_18))
    Box(
        modifier
            .height(dimensionResource(R.dimen.chip_height))
            .clip(corner)
            .background(
                if (selected) HabisinColor.Green else MaterialTheme.colorScheme.surface,
                corner,
            )
            .border(dimensionResource(R.dimen.stroke_1), if (selected) HabisinColor.Green else HabisinColor.Border, corner)
            .clickable { onClick() }
            .padding(horizontal = dimensionResource(R.dimen.card_padding)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) HabisinColor.Surface else HabisinColor.Ink2,
        )
    }
}

@Composable
fun HabisinChipRow(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_8)),
    ) {
        labels.forEachIndexed { index, label ->
            HabisinChip(label = label, selected = index == selectedIndex, onClick = { onSelect(index) })
        }
    }
}

@Composable
fun HabisinSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_2))) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = HabisinColor.Muted)
            }
        }
        if (actionLabel != null && onAction != null) {
            Text(
                actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = HabisinColor.Green,
                modifier = Modifier.clickable { onAction() },
            )
        }
    }
}

@Composable
fun DiscountBadge(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier
            .background(HabisinColor.AmberSoft, RoundedCornerShape(dimensionResource(R.dimen.radius_10)))
            .padding(horizontal = dimensionResource(R.dimen.space_9), vertical = dimensionResource(R.dimen.space_5)),
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = HabisinColor.AmberInk)
    }
}

@Composable
fun StockPill(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier
            .background(HabisinColor.GreenSoft, RoundedCornerShape(dimensionResource(R.dimen.radius_10)))
            .padding(horizontal = dimensionResource(R.dimen.space_9), vertical = dimensionResource(R.dimen.space_5)),
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = HabisinColor.Green)
    }
}

@Composable
fun HabisinButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    outlined: Boolean = false,
    height: Dp? = null,
) {
    val corner = RoundedCornerShape(dimensionResource(R.dimen.radius_16))
    val bg = if (outlined) MaterialTheme.colorScheme.surface else HabisinColor.Green
    val fg = if (outlined) HabisinColor.Green else HabisinColor.Surface
    Box(
        modifier
            .fillMaxWidth()
            .height(height ?: dimensionResource(R.dimen.button_height))
            .clip(corner)
            .background(if (enabled) bg else HabisinColor.BorderSoft, corner)
            .border(
                dimensionResource(R.dimen.stroke_1),
                if (outlined) HabisinColor.Border else Color.Transparent,
                corner,
            )
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.titleMedium,
            color = if (enabled) fg else HabisinColor.Faint,
        )
    }
}

@Composable
fun HabisinQtyStepper(
    quantity: Int,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    min: Int = 1,
    max: Int = 99,
    enabled: Boolean = true,
) {
    Row(
        modifier
            .height(dimensionResource(R.dimen.qty_stepper_height))
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(dimensionResource(R.dimen.radius_16)))
            .border(dimensionResource(R.dimen.stroke_1), HabisinColor.Border, RoundedCornerShape(dimensionResource(R.dimen.radius_16)))
            .padding(horizontal = dimensionResource(R.dimen.space_12)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_10)),
    ) {
        val kurang = stringResource(R.string.quantity_decrease)
        val tambah = stringResource(R.string.quantity_increase)
        Box(
            Modifier
                .size(dimensionResource(R.dimen.qty_stepper_box))
                .clickable(enabled = enabled && quantity > min) { onChange(quantity - 1) },
            contentAlignment = Alignment.Center,
        ) {
            HabisinIcon(
                HabisinIconKind.Minus,
                size = dimensionResource(R.dimen.icon_16),
                color = if (enabled && quantity > min) HabisinColor.Green else HabisinColor.Faint,
                contentDescription = kurang,
            )
        }
        Text(
            quantity.toString(),
            style = MaterialTheme.typography.titleMedium,
            color = HabisinColor.Ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.size(dimensionResource(R.dimen.qty_value_box)),
        )
        Box(
            Modifier
                .size(dimensionResource(R.dimen.qty_stepper_box))
                .clickable(enabled = enabled && quantity < max) { onChange(quantity + 1) },
            contentAlignment = Alignment.Center,
        ) {
            HabisinIcon(
                HabisinIconKind.Plus,
                size = dimensionResource(R.dimen.icon_16),
                color = if (enabled && quantity < max) HabisinColor.Green else HabisinColor.Faint,
                contentDescription = tambah,
            )
        }
    }
}

@Composable
fun HabisinStatusPill(text: String, positive: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier
            .background(
                if (positive) HabisinColor.GreenSoft else HabisinColor.AmberSoft,
                RoundedCornerShape(dimensionResource(R.dimen.radius_10)),
            )
            .padding(horizontal = dimensionResource(R.dimen.space_10), vertical = dimensionResource(R.dimen.space_5)),
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelSmall,
            color = if (positive) HabisinColor.Green else HabisinColor.AmberInk,
        )
    }
}

@Composable
fun HabisinOrderTracker(step: Int, modifier: Modifier = Modifier) {
    val labels = listOf(
        stringResource(R.string.track_created),
        stringResource(R.string.track_paid),
        stringResource(R.string.track_processing),
        stringResource(R.string.track_ready),
        stringResource(R.string.track_completed),
    )
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_8))) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            labels.forEachIndexed { index, _ ->
                val done = index <= step
                Box(
                    Modifier
                        .size(dimensionResource(R.dimen.tracker_dot))
                        .background(
                            if (done) HabisinColor.Green else MaterialTheme.colorScheme.surface,
                            RoundedCornerShape(dimensionResource(R.dimen.tracker_dot_radius)),
                        )
                        .border(
                            dimensionResource(R.dimen.stroke_1_5),
                            if (done) HabisinColor.Green else HabisinColor.Border,
                            RoundedCornerShape(dimensionResource(R.dimen.tracker_dot_radius)),
                        ),
                )
                if (index != labels.lastIndex) {
                    Box(
                        Modifier
                            .weight(1f)
                            .height(dimensionResource(R.dimen.tracker_line))
                            .background(
                                if (index < step) HabisinColor.Green else HabisinColor.Border,
                                RoundedCornerShape(dimensionResource(R.dimen.radius_2)),
                            ),
                    )
                }
            }
        }
        Row(Modifier.fillMaxWidth()) {
            labels.forEachIndexed { index, label ->
                Text(
                    label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (index <= step) HabisinColor.Green else HabisinColor.Faint,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
