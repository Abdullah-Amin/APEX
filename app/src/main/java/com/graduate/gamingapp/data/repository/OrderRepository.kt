package com.graduate.gamingapp.data.repository

import com.graduate.gamingapp.data.model.*
import com.graduate.gamingapp.data.remote.OrderApiService
import javax.inject.Inject

interface OrderRepository {
    suspend fun placeOrder(request: OrderRequest): Result<PlaceOrderResponse>
    suspend fun getOrders(status: String? = null, page: Int = 1): Result<OrderListResponse>
    suspend fun getOrderById(orderId: String): Result<Order>
    suspend fun updateOrderStatus(orderId: String, status: String): Result<Order>
}

class OrderRepositoryImpl @Inject constructor(
    private val api: OrderApiService
) : OrderRepository {

    override suspend fun placeOrder(request: OrderRequest): Result<PlaceOrderResponse> {
        return try {
            val response = api.placeOrder(request)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }

    override suspend fun getOrders(status: String?, page: Int): Result<OrderListResponse> {
        return try {
            val response = api.getOrders(status = status, page = page)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }

    override suspend fun getOrderById(orderId: String): Result<Order> {
        return try {
            val order = api.getOrderById(orderId)
            Result.success(order)
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }

    override suspend fun updateOrderStatus(orderId: String, status: String): Result<Order> {
        return try {
            val order = api.updateOrderStatus(orderId, mapOf("status" to status))
            Result.success(order)
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }
}
