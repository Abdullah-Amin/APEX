package com.graduate.gamingapp.data.remote

import com.graduate.gamingapp.data.model.*
import retrofit2.http.*

interface ProductApiService {

    @GET("/api/categories")
    suspend fun getCategories(): List<Category>

    @GET("/api/products")
    suspend fun getProducts(
        @Query("search") search: String? = null,
        @Query("sort") sort: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 12,
        @Query("category_id") categoryId: String? = null,
        @Query("in_stock") inStock: Boolean? = null
    ): ProductListResponse

    @GET("/api/products/{idOrSlug}")
    suspend fun getProductById(
        @Path("idOrSlug") idOrSlug: String
    ): Product

    @GET("/api/platforms")
    suspend fun getPlatforms(): List<Platform>
}
