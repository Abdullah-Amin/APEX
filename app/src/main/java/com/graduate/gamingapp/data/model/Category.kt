package com.graduate.gamingapp.data.model

import com.google.gson.annotations.SerializedName

data class Category(
    @SerializedName("category_id") val categoryId: String,
    @SerializedName("name_en") val nameEn: String,
    @SerializedName("name_ar") val nameAr: String,
    @SerializedName("description_en") val descriptionEn: String,
    @SerializedName("description_ar") val descriptionAr: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String
)
