package com.graduate.gamingapp.data.remote

import com.graduate.gamingapp.data.model.ModerateReviewRequest
import com.graduate.gamingapp.data.model.Review
import com.graduate.gamingapp.data.model.ReviewListResponse
import com.graduate.gamingapp.data.model.ReviewRequest
import retrofit2.http.*

interface ReviewApiService {
    @POST("/api/reviews")
    suspend fun submitReview(@Body request: ReviewRequest): Review

    @GET("/api/reviews")
    suspend fun getProductReviews(
        @Query("product_id") productId: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 12
    ): List<Review>

    @GET("/api/admin/reviews")
    suspend fun getPendingReviews(
        @Query("status") status: String = "PENDING",
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 12
    ): ReviewListResponse

    @PATCH("/api/admin/reviews/{id}")
    suspend fun moderateReview(
        @Path("id") reviewId: String,
        @Body request: ModerateReviewRequest
    ): Review

    @DELETE("/api/admin/reviews/{id}")
    suspend fun deleteReview(@Path("id") reviewId: String)
}
