package com.example.habisin.data.api

import androidx.annotation.StringRes
import com.example.habisin.R
import com.example.habisin.ui.util.UiText
import org.json.JSONObject
import retrofit2.HttpException

/**
 * Mengubah kegagalan API menjadi [UiText].
 *
 * Backend mengirim kesalahan sebagai {"detail": "..."} sehingga pesan itu
 * dipakai apa adanya ([UiText.Raw]); bila tidak ada, dipakai id string dari
 * `strings.xml` ([UiText.Res]) — tidak ada teks UI yang ditulis di sini.
 */
object ApiError {
    fun message(
        error: Throwable,
        @StringRes fallback: Int,
    ): UiText {
        if (error is HttpException) {
            val body = runCatching { error.response()?.errorBody()?.string() }.getOrNull().orEmpty()
            val detail = runCatching { JSONObject(body).optString("detail") }.getOrNull()
            if (!detail.isNullOrBlank()) return UiText.Raw(detail)
            return UiText.Res(R.string.msg_server_error, listOf(error.code()))
        }
        val raw = error.message.orEmpty()
        if (raw.isBlank()) return UiText.Res(fallback)
        return when {
            raw.contains("Failed to connect", true) || raw.contains("Connection refused", true) ->
                UiText.Res(R.string.msg_network_unreachable)
            raw.contains("timeout", true) -> UiText.Res(R.string.msg_network_timeout)
            else -> UiText.Res(fallback)
        }
    }
}
