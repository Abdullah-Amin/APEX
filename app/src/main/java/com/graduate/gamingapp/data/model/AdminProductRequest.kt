package com.graduate.gamingapp.data.model

import com.google.gson.annotations.SerializedName

data class AdminProductRequest(
    @SerializedName("price") val price: Double? = null,
    @SerializedName("current_stock") val currentStock: Int? = null,
    @SerializedName("main_image_id") val mainImageId: String? = null,
    @SerializedName("name_en") val nameEn: String? = null,
    @SerializedName("name_ar") val nameAr: String? = null,
    @SerializedName("description_en") val descriptionEn: String? = null,
    @SerializedName("description_ar") val descriptionAr: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("is_featured") val isFeatured: Boolean? = null,
    @SerializedName("is_new_arrival") val isNewArrival: Boolean? = null,
    @SerializedName("category_id") val categoryId: String? = null
)
