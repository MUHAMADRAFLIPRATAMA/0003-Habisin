package com.example.habisin.ui.util

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

/**
 * Teks yang ditampilkan ke pengguna, berasal dari `strings.xml` atau dari server.
 *
 * ViewModel tidak menyimpan teks jadi: ia hanya menyimpan [Res] (id string) atau
 * [Raw] untuk pesan yang memang dikirim backend, sehingga tidak ada teks UI yang
 * ditulis langsung di kode Kotlin.
 */
sealed interface UiText {
    /** Teks dari `res/values/strings.xml`, opsional dengan argumen format. */
    data class Res(
        @StringRes val id: Int,
        val args: List<Any> = emptyList(),
    ) : UiText

    /** Teks yang sudah berupa kalimat jadi, misalnya `detail` dari respons API. */
    data class Raw(val value: String) : UiText
}

/** Mengubah [UiText] menjadi String siap tampil. */
@Composable
fun UiText.asString(): String =
    when (this) {
        is UiText.Res -> if (args.isEmpty()) stringResource(id) else stringResource(id, *args.toTypedArray())
        is UiText.Raw -> value
    }
