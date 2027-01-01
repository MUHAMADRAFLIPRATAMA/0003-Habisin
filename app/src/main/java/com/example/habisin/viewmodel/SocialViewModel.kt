package com.example.habisin.viewmodel
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.habisin.data.api.ApiClient
import com.example.habisin.data.api.ApiError
import com.example.habisin.data.api.FavoriteResponse
import com.example.habisin.data.api.ReviewResponse
import com.example.habisin.R
import com.example.habisin.ui.util.UiText
import com.example.habisin.ui.util.Validation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SocialViewModel(application: Application) : AndroidViewModel(application) {
    private val validation = Validation(application.resources)
    private val _favorites = MutableStateFlow<List<FavoriteResponse>>(emptyList())
    val favorites = _favorites.asStateFlow()
    private val _reviews = MutableStateFlow<List<ReviewResponse>>(emptyList())
    val reviews = _reviews.asStateFlow()
    val message = MutableStateFlow<UiText?>(null)

    private val _favoriteQuery = MutableStateFlow("")
    val favoriteQuery = _favoriteQuery.asStateFlow()

    fun setFavoriteQuery(value: String) {
        _favoriteQuery.value = value
        loadFavorites()
    }

    fun loadFavorites() =
        viewModelScope.launch {
            runCatching { ApiClient.socialApi.favorites(_favoriteQuery.value.trim()) }
                .onSuccess { _favorites.value = it }
                .onFailure { message.value = ApiError.message(it, R.string.msg_favorites_failed) }
        }

    fun updateNote(
        favoriteId: Long,
        note: String,
    ) = viewModelScope.launch {
        val validationResult = validation.id(favoriteId).let { idResult ->
            if (idResult.isValid) validation.favoriteNote(note) else idResult
        }
        if (!validationResult.isValid) {
            message.value = validationResult.message
            return@launch
        }
        runCatching { ApiClient.socialApi.updateFavorite(favoriteId, com.example.habisin.data.api.FavoriteRequest(note)) }
            .onSuccess {
                message.value = UiText.Res(R.string.favorite_note_saved)
                loadFavorites()
            }.onFailure { message.value = ApiError.message(it, R.string.msg_favorite_failed) }
    }

    fun clearMessage() {
        message.value = null
    }

    fun toggle(productId: Long) =
        viewModelScope.launch {
            val validationResult = validation.id(productId)
            if (!validationResult.isValid) {
                message.value = validationResult.message
                return@launch
            }
            val existing = _favorites.value.firstOrNull { it.product_id == productId }
            runCatching {
                if (existing == null) {
                    ApiClient.socialApi.addFavorite(productId)
                } else {
                    ApiClient.socialApi.deleteFavorite(existing.id)
                }
            }.onSuccess {
                message.value = UiText.Res(if (existing == null) R.string.favorite_added else R.string.favorite_removed)
                loadFavorites()
            }.onFailure { message.value = ApiError.message(it, R.string.msg_favorite_failed) }
        }

    fun remove(favoriteId: Long) =
        viewModelScope.launch {
            val validationResult = validation.id(favoriteId)
            if (!validationResult.isValid) {
                message.value = validationResult.message
                return@launch
            }
            runCatching { ApiClient.socialApi.deleteFavorite(favoriteId) }
                .onSuccess {
                    _favorites.value = _favorites.value.filterNot { it.id == favoriteId }
                    message.value = UiText.Res(R.string.favorite_removed)
                }.onFailure { message.value = ApiError.message(it, R.string.msg_favorite_failed) }
        }

    fun loadReviews(productId: Long) =
        viewModelScope.launch {
            val validationResult = validation.id(productId)
            if (!validationResult.isValid) {
                message.value = validationResult.message
                return@launch
            }
            runCatching { ApiClient.socialApi.reviews(productId = productId) }.onSuccess {
                _reviews.value =
                    it
            }
        }

    fun review(
        orderId: Long,
        rating: Int,
        comment: String,
    ) = viewModelScope.launch {
        val validationResult = validation.id(orderId).let { idResult ->
            if (idResult.isValid) validation.review(rating, comment) else idResult
        }
        if (!validationResult.isValid) {
            message.value = validationResult.message
            return@launch
        }
        runCatching {
            ApiClient.socialApi.addReview(
                orderId,
                com.example.habisin.data.api
                    .ReviewRequest(rating, comment),
            )
        }.onSuccess {
            message.value = UiText.Res(R.string.review_saved)
        }.onFailure { message.value = UiText.Res(R.string.msg_review_failed) }
    }
}

// Habisin: feat(socialviewmodel): add state handling

// Habisin: feat(socialviewmodel): add screen integration

// Habisin: feat(socialviewmodel): refine error handling

// Habisin: feat(socialviewmodel): refine loading state

// Habisin: feat(socialviewmodel): complete feature wiring
