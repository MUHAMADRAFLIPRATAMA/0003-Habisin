@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.habisin.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.habisin.R
import com.example.habisin.ui.util.asString
import com.example.habisin.ui.components.HabisinDialog
import com.example.habisin.ui.components.HabisinTopBar
import com.example.habisin.ui.theme.HabisinColor
import com.example.habisin.ui.util.rupiah
import com.example.habisin.viewmodel.ReceiptsViewModel
import com.example.habisin.viewmodel.StrukItem

@Composable
fun ReceiptsScreen(
    nav: NavHostController,
    vm: ReceiptsViewModel = viewModel(),
) {
    val items by vm.items.collectAsState()
    val query by vm.query.collectAsState()
    val content by vm.content.collectAsState()
    val openedName by vm.openedName.collectAsState()
    val message by vm.message.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var deletingReceipt by remember { mutableStateOf<StrukItem?>(null) }
    // Daftar diambil dari state Compose (bukan dibaca langsung dari ViewModel),
    // supaya layar ikut ter-render ulang setiap kali daftar struk berubah.
    val visible = remember(items) { items }

    val messageText = message?.asString()
    LaunchedEffect(messageText) {
        messageText?.let {
            snackbar.showSnackbar(it)
            vm.clearMessage()
        }
    }
    LaunchedEffect(Unit) { vm.refresh() }

    Scaffold(
        containerColor = HabisinColor.Cream,
        topBar = {
            HabisinTopBar(
                title = stringResource(R.string.receipts_title),
                onBack = { nav.popBackStack() },
            )
        },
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
                        Text(stringResource(R.string.receipts_count, items.size), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.receipts_hint), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = vm::setQuery,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.receipts_search_hint)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                )
            }
            if (visible.isEmpty()) {
                item { Text(stringResource(R.string.receipts_empty), Modifier.padding(dimensionResource(R.dimen.space_8))) }
            }
            items(visible, key = { it.nama }) { info ->
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(dimensionResource(R.dimen.radius_20))) {
                    Column(Modifier.padding(dimensionResource(R.dimen.space_16)), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_6))) {
                        Text(info.nama, style = MaterialTheme.typography.titleSmall)
                        if (info.totalHarga != null) {
                            Text(
                                rupiah(info.totalHarga),
                                style = MaterialTheme.typography.titleMedium,
                                color = HabisinColor.Green,
                            )
                        }
                        Text(
                            info.waktu + if (info.hanyaLokal) " • " + stringResource(R.string.receipts_local_only) else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_8))) {
                            OutlinedButton(onClick = { vm.buka(info) }) {
                                Text(stringResource(R.string.receipt_open))
                            }
                            OutlinedButton(onClick = { deletingReceipt = info }) {
                                Text(stringResource(R.string.delete))
                            }
                        }
                    }
                }
            }
        }
    }

    deletingReceipt?.let { info ->
        HabisinDialog(
            title = stringResource(R.string.receipt_delete_title),
            onDismiss = { deletingReceipt = null },
            confirmLabel = stringResource(R.string.delete),
            onConfirm = {
                vm.hapus(info)
                deletingReceipt = null
            },
            dismissLabel = stringResource(R.string.cancel),
            danger = true,
        ) {
            Text(
                stringResource(R.string.receipt_delete_body, info.nama),
                style = MaterialTheme.typography.bodyMedium,
                color = HabisinColor.Ink2,
            )
        }
    }

    if (content != null) {
        AlertDialog(
            onDismissRequest = { vm.tutup() },
            title = { Text(stringResource(R.string.receipt_detail_title)) },
            text = {
                Column(
                    Modifier
                        .heightIn(max = dimensionResource(R.dimen.dialog_max_height))
                        .verticalScroll(rememberScrollState()),
                ) {
                    Text(openedName.orEmpty(), style = MaterialTheme.typography.labelMedium)
                    Text(
                        content.orEmpty(),
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = dimensionResource(R.dimen.space_8)),
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { vm.tutup() }) { Text(stringResource(R.string.close)) }
            },
        )
    }
}
