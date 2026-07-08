package com.graduate.gamingapp.data.repository

import com.graduate.gamingapp.data.model.*
import com.graduate.gamingapp.data.remote.ProductApiService
import javax.inject.Inject

interface ProductRepository {
    suspend fun getCategories(): Result<List<Category>>
    suspend fun getProductById(productId: String): Result<Product>
    suspend fun getProducts(
        categoryId: String? = null,
        search: String? = null,
        sort: String? = null,
        page: Int = 1,
        limit: Int = 12,
        inStock: Boolean? = null
    ): Result<ProductListResponse>

    suspend fun getPlatforms(): Result<List<Platform>>
}

class ProductRepositoryImpl @Inject constructor(
    private val api: ProductApiService
) : ProductRepository {

    override suspend fun getCategories(): Result<List<Category>> {
        return try {
            val categories = api.getCategories()
            Result.success(categories)
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }

    override suspend fun getProductById(productId: String): Result<Product> {
        return try {
            val product = api.getProductById(productId)
            Result.success(product)
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }

    override suspend fun getProducts(
        categoryId: String?,
        search: String?,
        sort: String?,
        page: Int,
        limit: Int,
        inStock: Boolean?
    ): Result<ProductListResponse> {
        return try {
            val response = api.getProducts(
                search = search,
                sort = sort,
                page = page,
                limit = limit,
                categoryId = categoryId,
                inStock = inStock
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }

    override suspend fun getPlatforms(): Result<List<Platform>> {
        return try {
            val platforms = api.getPlatforms()
            Result.success(platforms)
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }
}
