package com.graduate.gamingapp.data.remote

import com.graduate.gamingapp.data.model.Cart
import com.graduate.gamingapp.data.model.CartItemRequest
import retrofit2.http.*

interface CartApiService {
    @GET("/api/cart-items")
    suspend fun getCart(): Cart

    @POST("/api/cart-items")
    suspend fun addItem(@Body request: CartItemRequest): Cart

    @PATCH("/api/cart-items/{productId}")
    suspend fun updateItem(
        @Path("productId") productId: String,
        @Body body: Map<String, Int>
    ): Cart

    @DELETE("/api/cart-items/{productId}")
    suspend fun removeItem(@Path("productId") productId: String): Cart

    @POST("/api/carts/merge")
    suspend fun mergeGuestCart(): Cart
}
