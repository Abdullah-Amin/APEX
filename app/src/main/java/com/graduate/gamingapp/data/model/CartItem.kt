package com.graduate.gamingapp.data.model

import com.google.gson.annotations.SerializedName

data class CartItem(
    @SerializedName("product_id") val productId: String,
    @SerializedName("name_en") val nameEn: String,
    @SerializedName("name_ar") val nameAr: String,
    val price: Double,
    val quantity: Int,
    @SerializedName("stock_status") val stockStatus: String,
    @SerializedName("in_stock") val inStock: Boolean,
    @SerializedName("main_image_url") val mainImageUrl: String?,
    @SerializedName("max_available") val maxAvailable: Int
)

data class CartItemRequest(
    @SerializedName("product_id") val productId: String,
    val quantity: Int
)
