package com.example.habisin.viewmodel

import com.example.habisin.ui.util.UiText
import com.example.habisin.ui.util.Validation
import com.example.habisin.R
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.habisin.data.api.ApiClient
import com.example.habisin.data.api.ReviewRequest
import com.example.habisin.data.api.ReviewResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ReviewsViewModel(application: Application) : AndroidViewModel(application) {
    private val validation = Validation(application.resources)
    private val _reviews = MutableStateFlow<List<ReviewResponse>>(emptyList())
    val reviews = _reviews.asStateFlow()

    private val _query = MutableStateFlow("")
    val query = _query.asStateFlow()

    private val _rating = MutableStateFlow<Int?>(null)
    val rating = _rating.asStateFlow()

    private val _message = MutableStateFlow<UiText?>(null)
    val message = _message.asStateFlow()

    fun setQuery(value: String) {
        _query.value = value
        load()
    }

    fun setRating(value: Int?) {
        _rating.value = value
        load()
    }

    fun load() =
        viewModelScope.launch {
            runCatching { ApiClient.socialApi.myReviews(_query.value.trim()) }
                .onSuccess { list ->
                    val filter = _rating.value
                    _reviews.value = if (filter == null) list else list.filter { it.rating == filter }
                }.onFailure { _message.value = UiText.Res(R.string.msg_review_failed) }
        }

    fun update(
        id: Long,
        rating: Int,
        komentar: String,
    ) = viewModelScope.launch {
        val validationResult = validation.id(id).let { idResult ->
            if (idResult.isValid) validation.review(rating, komentar) else idResult
        }
        if (!validationResult.isValid) {
            _message.value = validationResult.message
            return@launch
        }
        runCatching { ApiClient.socialApi.updateReview(id, ReviewRequest(rating, komentar)) }
            .onSuccess {
                _message.value = UiText.Res(R.string.review_saved)
                load()
            }.onFailure { _message.value = UiText.Res(R.string.msg_review_failed) }
    }

    fun delete(id: Long) =
        viewModelScope.launch {
            val validationResult = validation.id(id)
            if (!validationResult.isValid) {
                _message.value = validationResult.message
                return@launch
            }
            runCatching { ApiClient.socialApi.deleteReview(id) }
                .onSuccess {
                    _message.value = UiText.Res(R.string.review_deleted)
                    load()
                }.onFailure { _message.value = UiText.Res(R.string.msg_review_failed) }
        }

    fun clearMessage() {
        _message.value = null
    }
}
