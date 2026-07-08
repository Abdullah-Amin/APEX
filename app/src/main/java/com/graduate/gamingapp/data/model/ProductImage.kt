package com.graduate.gamingapp.data.model

import com.google.gson.annotations.SerializedName

data class ProductImage(
    @SerializedName("image_id") val imageId: String,
    @SerializedName("file_path") val filePath: String?,
    val url: String,
    @SerializedName("is_main") val isMain: Boolean
)
