package com.graduate.gamingapp.data.repository

import com.graduate.gamingapp.data.model.*
import com.graduate.gamingapp.data.remote.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import javax.inject.Inject

interface AdminRepository {
    suspend fun getDashboardStats(): Result<DashboardStats>
    suspend fun getAllProducts(search: String? = null, sort: String? = null, page: Int = 1): Result<ProductListResponse>
    suspend fun deleteProduct(productId: String): Result<Unit>
    suspend fun getAllOrders(status: String? = null, page: Int = 1): Result<OrderListResponse>
    suspend fun updateOrderStatus(orderId: String, status: String): Result<Order>
    suspend fun getPendingReviews(page: Int = 1, limit: Int = 12): Result<List<Review>>
    suspend fun moderateReview(reviewId: String, status: String, rejectionReason: String? = null): Result<Review>
    suspend fun deleteReview(reviewId: String): Result<Unit>

    suspend fun createProduct(
        nameEn: RequestBody,
        nameAr: RequestBody,
        descriptionEn: RequestBody,
        descriptionAr: RequestBody,
        price: RequestBody,
        currentStock: RequestBody,
        categoryId: RequestBody,
        platforms: RequestBody,
        mainImage: MultipartBody.Part,
        images: List<MultipartBody.Part>
    ): Result<Product>

    suspend fun updateProduct(productId: String, request: AdminProductRequest): Result<Product>
    suspend fun deleteProductImages(productId: String, imageIds: String): Result<Unit>
    suspend fun checkSlug(slug: String): Result<SlugCheckResponse>
}

class AdminRepositoryImpl @Inject constructor(
    private val adminApi: AdminApiService,
    private val productApi: ProductApiService,
    private val orderApi: OrderApiService,
    private val reviewApi: ReviewApiService
) : AdminRepository {

    override suspend fun getDashboardStats(): Result<DashboardStats> {
        return try {
            val stats = adminApi.getDashboardStats()
            Result.success(stats)
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }

    override suspend fun getAllProducts(search: String?, sort: String?, page: Int): Result<ProductListResponse> {
        return try {
            val response = productApi.getProducts(search = search, sort = sort, page = page)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }

    override suspend fun deleteProduct(productId: String): Result<Unit> {
        return try {
            adminApi.deleteProduct(productId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }

    override suspend fun getAllOrders(status: String?, page: Int): Result<OrderListResponse> {
        return try {
            val response = orderApi.getOrders(status = status, page = page)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }

    override suspend fun updateOrderStatus(orderId: String, status: String): Result<Order> {
        return try {
            val order = orderApi.updateOrderStatus(orderId, mapOf("status" to status))
            Result.success(order)
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }

    override suspend fun getPendingReviews(page: Int, limit: Int): Result<List<Review>> {
        return try {
            val response = reviewApi.getPendingReviews(page = page, limit = limit)
            Result.success(response.data)
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }

    override suspend fun moderateReview(reviewId: String, status: String, rejectionReason: String?): Result<Review> {
        return try {
            val request = ModerateReviewRequest(status, rejectionReason)
            val review = reviewApi.moderateReview(reviewId, request)
            Result.success(review)
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }

    override suspend fun deleteReview(reviewId: String): Result<Unit> {
        return try {
            reviewApi.deleteReview(reviewId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }

    override suspend fun createProduct(
        nameEn: RequestBody,
        nameAr: RequestBody,
        descriptionEn: RequestBody,
        descriptionAr: RequestBody,
        price: RequestBody,
        currentStock: RequestBody,
        categoryId: RequestBody,
        platforms: RequestBody,
        mainImage: MultipartBody.Part,
        images: List<MultipartBody.Part>
    ): Result<Product> {
        return try {
            val product = adminApi.createProduct(
                nameEn, nameAr, descriptionEn, descriptionAr,
                price, currentStock, categoryId, platforms,
                mainImage, images
            )
            Result.success(product)
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }

    override suspend fun updateProduct(productId: String, request: AdminProductRequest): Result<Product> {
        return try {
            val product = adminApi.updateProduct(productId, request)
            Result.success(product)
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }

    override suspend fun deleteProductImages(productId: String, imageIds: String): Result<Unit> {
        return try {
            adminApi.deleteProductImages(productId, imageIds)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }

    override suspend fun checkSlug(slug: String): Result<SlugCheckResponse> {
        return try {
            val response = adminApi.checkSlug(slug)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }
}
