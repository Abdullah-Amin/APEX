package com.graduate.gamingapp.data.repository

import com.graduate.gamingapp.data.model.*
import com.graduate.gamingapp.data.remote.ReviewApiService
import javax.inject.Inject

interface ReviewRepository {
    suspend fun getProductReviews(productId: String, page: Int = 1, limit: Int = 12): Result<List<Review>>
    suspend fun submitReview(orderItemId: String, rating: Int, comment: String?): Result<Review>
    suspend fun getPendingReviews(page: Int = 1, limit: Int = 12): Result<List<Review>>
    suspend fun moderateReview(reviewId: String, status: String, rejectionReason: String? = null): Result<Review>
    suspend fun deleteReview(reviewId: String): Result<Unit>
}

class ReviewRepositoryImpl @Inject constructor(
    private val api: ReviewApiService
) : ReviewRepository {

    override suspend fun getProductReviews(productId: String, page: Int, limit: Int): Result<List<Review>> {
        return try {
            val reviews = api.getProductReviews(productId, page, limit)
            Result.success(reviews)
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }

    override suspend fun submitReview(orderItemId: String, rating: Int, comment: String?): Result<Review> {
        return try {
            val request = ReviewRequest(orderItemId, rating, comment)
            val review = api.submitReview(request)
            Result.success(review)
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }

    override suspend fun getPendingReviews(page: Int, limit: Int): Result<List<Review>> {
        return try {
            val response = api.getPendingReviews(page = page, limit = limit)
            Result.success(response.data)
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }

    override suspend fun moderateReview(reviewId: String, status: String, rejectionReason: String?): Result<Review> {
        return try {
            val request = ModerateReviewRequest(status, rejectionReason)
            val review = api.moderateReview(reviewId, request)
            Result.success(review)
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }

    override suspend fun deleteReview(reviewId: String): Result<Unit> {
        return try {
            api.deleteReview(reviewId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }
}
