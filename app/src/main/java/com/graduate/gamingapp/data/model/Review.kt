package com.graduate.gamingapp.data.model

import com.google.gson.annotations.SerializedName

data class Review(
    @SerializedName("review_id") val reviewId: String,
    @SerializedName("order_item_id") val orderItemId: String,
    @SerializedName("user_id") val userId: String,
    val rating: Int,
    val comment: String?,
    val status: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String? = null,
    
    // Original fields (might be present in some endpoints)
    @SerializedName("user_name") val userName: String? = null,
    @SerializedName("product_name") val productName: String? = null,
    
    // New fields from admin/paginated endpoints
    @SerializedName("customer_name") val customerName: String? = null,
    @SerializedName("customer_email") val customerEmail: String? = null,
    val product: ReviewProduct? = null,
    @SerializedName("rejection_reason") val rejectionReason: String? = null
) {
    val displayUserName: String get() = customerName ?: userName ?: "Anonymous Customer"
    val displayProductName: String get() = product?.nameEn ?: productName ?: "Unknown Product"
}

data class ReviewProduct(
    @SerializedName("product_id") val productId: String,
    @SerializedName("name_en") val nameEn: String,
    @SerializedName("name_ar") val nameAr: String,
    val slug: String
)

data class ReviewListResponse(
    val total: Int,
    val limit: Int,
    val skip: Int,
    val data: List<Review>
)

data class ReviewRequest(
    @SerializedName("order_item_id") val orderItemId: String,
    val rating: Int,
    val comment: String?
)
