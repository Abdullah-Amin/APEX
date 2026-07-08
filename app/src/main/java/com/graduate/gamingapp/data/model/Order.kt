package com.graduate.gamingapp.data.model

import com.google.gson.annotations.SerializedName

data class PlaceOrderResponse(
    @SerializedName("order_id") val orderId: String
)

data class StatusHistory(
    val status: String,
    val timestamp: String?
)

data class OrderCustomer(
    @SerializedName("user_id") val userId: String,
    @SerializedName("first_name") val firstName: String,
    @SerializedName("last_name") val lastName: String,
    val email: String
)

data class Order(
    @SerializedName("order_id") val orderId: String,
    @SerializedName("user_id") val userId: String?,
    val status: String,
    @SerializedName("status_history") val statusHistory: List<StatusHistory>?,
    @SerializedName("total_price") val totalPrice: Double,
    @SerializedName("payment_method") val paymentMethod: String,
    val street: String,
    val city: String,
    @SerializedName("property_number") val propertyNumber: String,
    val floor: String?,
    val note: String?,
    val tel: String,
    val tel2: String?,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    val customer: OrderCustomer?,
    val items: List<OrderItem>?
)

data class OrderListResponse(
    val orders: List<Order>,
    val pagination: Pagination
)
