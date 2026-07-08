package com.graduate.gamingapp.data.model

import com.google.gson.annotations.SerializedName

data class OrderRequest(
    @SerializedName("payment_method") val paymentMethod: String = "COD",
    val street: String,
    val city: String,
    @SerializedName("property_number") val propertyNumber: String,
    val floor: String?,
    val note: String?,
    val tel: String
)
