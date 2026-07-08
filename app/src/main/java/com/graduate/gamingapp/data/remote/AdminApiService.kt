package com.graduate.gamingapp.data.remote

import com.graduate.gamingapp.data.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.*

interface AdminApiService {

    @GET("/api/admin/dashboard")
    suspend fun getDashboardStats(): DashboardStats

    @GET("/api/products/check-slug")
    suspend fun checkSlug(@Query("slug") slug: String): SlugCheckResponse

    @DELETE("/api/products/{id}/images")
    suspend fun deleteProductImages(
        @Path("id") productId: String,
        @Query("image_ids") imageIds: String
    )

    @Multipart
    @POST("/api/products")
    suspend fun createProduct(
        @Part("name_en") nameEn: RequestBody,
        @Part("name_ar") nameAr: RequestBody,
        @Part("description_en") descriptionEn: RequestBody,
        @Part("description_ar") descriptionAr: RequestBody,
        @Part("price") price: RequestBody,
        @Part("current_stock") currentStock: RequestBody,
        @Part("category_id") categoryId: RequestBody,
        @Part("platforms") platforms: RequestBody,
        @Part mainImage: MultipartBody.Part,
        @Part images: List<MultipartBody.Part>
    ): Product

    @PATCH("/api/products/{id}")
    suspend fun updateProduct(
        @Path("id") productId: String,
        @Body body: AdminProductRequest
    ): Product

    @DELETE("/api/products/{id}")
    suspend fun deleteProduct(@Path("id") productId: String)
}
