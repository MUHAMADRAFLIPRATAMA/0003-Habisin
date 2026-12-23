package com.example.habisin.viewmodel

import com.example.habisin.ui.util.UiText
import com.example.habisin.R
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.habisin.data.api.ApiClient
import com.example.habisin.data.api.ApiError
import com.example.habisin.data.storage.LocalFileStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Satu baris pada layar Struk Tersimpan.
 *
 * [id] bernilai null untuk struk yang hanya ada sebagai berkas di perangkat
 * (misalnya saat penyimpanan ke server gagal), sehingga daftar tetap menampilkan
 * data lokal dan tidak pernah tampak kosong padahal berkasnya ada.
 */
data class StrukItem(
    val id: Long?,
    val nama: String,
    val totalHarga: Int?,
    val waktu: String,
    val hanyaLokal: Boolean,
)

class ReceiptsViewModel(app: Application) : AndroidViewModel(app) {
    private val store = LocalFileStore(app)

    private val _items = MutableStateFlow<List<StrukItem>>(emptyList())
    val items = _items.asStateFlow()

    private val _query = MutableStateFlow("")
    val query = _query.asStateFlow()

    private val _content = MutableStateFlow<String?>(null)
    val content = _content.asStateFlow()

    private val _openedName = MutableStateFlow<String?>(null)
    val openedName = _openedName.asStateFlow()

    private val _message = MutableStateFlow<UiText?>(null)
    val message = _message.asStateFlow()

    fun refresh() =
        viewModelScope.launch {
            val kunci = _query.value.trim()
            val dariServer = runCatching { ApiClient.receiptApi.list(kunci) }.getOrNull()
            val berkasLokal = store.daftar(LocalFileStore.FOLDER_STRUK)
            val namaServer = dariServer.orEmpty().map { it.nama_berkas }.toSet()

            val itemServer =
                dariServer.orEmpty().map {
                    StrukItem(
                        id = it.id,
                        nama = it.nama_berkas,
                        totalHarga = it.total_harga,
                        waktu = rapikanWaktu(it.dibuat_pada),
                        hanyaLokal = false,
                    )
                }
            val itemLokal =
                berkasLokal
                    .filterNot { it.nama in namaServer }
                    .filter { kunci.isEmpty() || it.nama.contains(kunci, ignoreCase = true) }
                    .map {
                        StrukItem(
                            id = null,
                            nama = it.nama,
                            totalHarga = null,
                            waktu = SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()).format(Date(it.diubahPada)),
                            hanyaLokal = true,
                        )
                    }
            _items.value = itemServer + itemLokal
            if (dariServer == null && berkasLokal.isEmpty()) {
                _message.value = UiText.Res(R.string.msg_receipt_load_failed)
            }
        }

    fun setQuery(value: String) {
        _query.value = value
        refresh()
    }

    fun buka(item: StrukItem) {
        _openedName.value = item.nama
        if (item.id == null) {
            _content.value = store.bacaTeks(LocalFileStore.FOLDER_STRUK, item.nama)
            if (_content.value == null) _message.value = UiText.Res(R.string.msg_receipt_file_missing)
            return
        }
        viewModelScope.launch {
            runCatching { ApiClient.receiptApi.detail(item.id) }
                .onSuccess { _content.value = it.isi }
                .onFailure {
                    _content.value = store.bacaTeks(LocalFileStore.FOLDER_STRUK, item.nama)
                    if (_content.value == null) _message.value = ApiError.message(it, R.string.msg_receipt_open_failed)
                }
        }
    }

    fun tutup() {
        _openedName.value = null
        _content.value = null
    }

    fun hapus(item: StrukItem) =
        viewModelScope.launch {
            var gagal = false
            if (item.id != null) {
                runCatching { ApiClient.receiptApi.hapus(item.id) }.onFailure {
                    gagal = true
                    _message.value = ApiError.message(it, R.string.msg_receipt_delete_failed)
                }
            }
            store.hapus(LocalFileStore.FOLDER_STRUK, item.nama)
            if (!gagal) _message.value = UiText.Res(R.string.msg_receipt_deleted)
            refresh()
        }

    fun clearMessage() {
        _message.value = null
    }

    private fun rapikanWaktu(nilai: String): String =
        nilai.replace("T", " ").take(16).ifBlank {
            SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()).format(Date())
        }
}
