package com.graduate.gamingapp.data.repository

import com.graduate.gamingapp.data.model.Cart
import com.graduate.gamingapp.data.model.CartItemRequest
import com.graduate.gamingapp.data.model.toApiError
import com.graduate.gamingapp.data.remote.CartApiService
import javax.inject.Inject

interface CartRepository {
    suspend fun getCart(): Result<Cart>
    suspend fun addItem(productId: String, quantity: Int): Result<Cart>
    suspend fun updateItem(productId: String, quantity: Int): Result<Cart>
    suspend fun removeItem(productId: String): Result<Cart>
    suspend fun mergeGuestCart(): Result<Cart>
}

class CartRepositoryImpl @Inject constructor(
    private val api: CartApiService
) : CartRepository {

    override suspend fun getCart(): Result<Cart> {
        return try {
            val cart = api.getCart()
            Result.success(recalculateCart(cart))
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }

    override suspend fun addItem(productId: String, quantity: Int): Result<Cart> {
        return try {
            val cart = api.addItem(CartItemRequest(productId, quantity))
            Result.success(recalculateCart(cart))
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }

    override suspend fun updateItem(productId: String, quantity: Int): Result<Cart> {
        return try {
            val cart = api.updateItem(productId, mapOf("quantity" to quantity))
            Result.success(recalculateCart(cart))
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }

    override suspend fun removeItem(productId: String): Result<Cart> {
        return try {
            val cart = api.removeItem(productId)
            Result.success(recalculateCart(cart))
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }

    override suspend fun mergeGuestCart(): Result<Cart> {
        return try {
            val cart = api.mergeGuestCart()
            Result.success(recalculateCart(cart))
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }

    private fun recalculateCart(cart: Cart): Cart {
        val subtotal = cart.items.sumOf { it.price * it.quantity }
        return cart.copy(
            subtotal = subtotal,
            total = subtotal // Discount handled separately if needed
        )
    }
}
