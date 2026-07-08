package com.graduate.gamingapp.data.model

import com.google.gson.annotations.SerializedName

data class OrderItem(
    @SerializedName("order_item_id") val orderItemId: String,
    @SerializedName("product_id") val productId: String,
    @SerializedName("name_en") val nameEn: String,
    @SerializedName("name_ar") val nameAr: String,
    val quantity: Int,
    @SerializedName("price_at_time") val priceAtTime: Double,
    @SerializedName("main_image_url") val mainImageUrl: String?
)
