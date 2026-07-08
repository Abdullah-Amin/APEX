package com.graduate.gamingapp.data.model

import com.google.gson.annotations.SerializedName

data class Platform(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String
)

data class Product(
    @SerializedName("id") val productId: String,
    @SerializedName("category_id") val categoryId: String? = null,
    @SerializedName("name_en") val nameEn: String,
    @SerializedName("name_ar") val nameAr: String,
    @SerializedName("description_en") val descriptionEn: String?,
    @SerializedName("description_ar") val descriptionAr: String?,
    val price: Double,
    @SerializedName("average_rating") val averageRating: Double,
    @SerializedName("stock_status") val stockStatus: String,
    @SerializedName("current_stock") val currentStock: Int,
    val slug: String,
    val status: String,
    @SerializedName("is_featured") val isFeatured: Boolean,
    @SerializedName("is_new_arrival") val isNewArrival: Boolean,
    val images: List<ProductImage>,
    @SerializedName("main_image_url") val mainImageUrl: String?,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    val category: Category? = null,
    @SerializedName("platforms") val platforms: List<Platform>? = null
)

data class ProductListResponse(
    val products: List<Product>,
    val pagination: Pagination
)

data class Pagination(
    val total: Int,
    val page: Int,
    val limit: Int,
    @SerializedName("total_pages") val totalPages: Int
)

data class ProductDetailData(
    val product: Product,
    val reviews: List<Review>
)
