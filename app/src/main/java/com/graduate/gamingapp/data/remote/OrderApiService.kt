package com.graduate.gamingapp.data.remote

import com.graduate.gamingapp.data.model.*
import retrofit2.http.*

interface OrderApiService {
    @POST("/api/orders")
    suspend fun placeOrder(@Body request: OrderRequest): PlaceOrderResponse

    @GET("/api/orders")
    suspend fun getOrders(
        @Query("status") status: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("sort") sort: String? = null
    ): OrderListResponse

    @GET("/api/orders/{id}")
    suspend fun getOrderById(@Path("id") orderId: String): Order

    @PATCH("/api/orders/{id}")
    suspend fun updateOrderStatus(
        @Path("id") orderId: String,
        @Body body: Map<String, String>
    ): Order
}
