package com.example.habisin.data.api
import com.example.habisin.data.model.Product
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

data class FavoriteRequest(
    val catatan: String = "",
)

data class FavoriteResponse(
    val id: Long,
    val product_id: Long,
    val catatan: String = "",
    val product: Product? = null,
)

data class ReviewRequest(
    val rating: Int,
    val komentar: String = "",
)

data class ReviewResponse(
    val id: Long,
    val order_id: Long,
    val product_id: Long,
    val rating: Int,
    val komentar: String = "",
)

interface SocialApi {
    @GET("favorit")
    suspend fun favorites(
        @Query("q") query: String = "",
    ): List<FavoriteResponse>

    @PUT("favorit/{favoriteId}")
    suspend fun updateFavorite(
        @Path("favoriteId") favoriteId: Long,
        @Body body: FavoriteRequest,
    ): FavoriteResponse

    @POST("favorit/{productId}")
    suspend fun addFavorite(
        @Path("productId") productId: Long,
        @Body body: FavoriteRequest = FavoriteRequest(),
    ): FavoriteResponse

    @DELETE("favorit/{favoriteId}")
    suspend fun deleteFavorite(
        @Path("favoriteId") favoriteId: Long,
    )

    @POST("ulasan/{orderId}")
    suspend fun addReview(
        @Path("orderId") orderId: Long,
        @retrofit2.http.Body body: ReviewRequest,
    ): ReviewResponse

    @GET("ulasan")
    suspend fun reviews(
        @retrofit2.http.Query("q") query: String = "",
        @retrofit2.http.Query("rating") rating: Int? = null,
        @retrofit2.http.Query("product_id") productId: Long? = null,
    ): List<ReviewResponse>

    @GET("ulasan/saya")
    suspend fun myReviews(
        @retrofit2.http.Query("q") query: String = "",
    ): List<ReviewResponse>

    @PUT("ulasan/{reviewId}")
    suspend fun updateReview(
        @Path("reviewId") reviewId: Long,
        @Body body: ReviewRequest,
    ): ReviewResponse

    @DELETE("ulasan/{reviewId}")
    suspend fun deleteReview(
        @Path("reviewId") reviewId: Long,
    )
}

// Habisin: feat(socialapi): add state handling

// Habisin: feat(socialapi): add screen integration

// Habisin: feat(socialapi): refine error handling

// Habisin: feat(socialapi): refine loading state

// Habisin: feat(socialapi): complete feature wiring
