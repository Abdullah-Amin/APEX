package com.graduate.gamingapp.data.model

import com.google.gson.annotations.SerializedName

data class Cart(
    @SerializedName("cart_id") val cartId: String,
    val items: List<CartItem>,
    val warnings: List<String>? = null,
    val subtotal: Double = 0.0, // Keeping for backward compatibility if needed by VM
    val discount: Double = 0.0,
    val total: Double = 0.0
)
