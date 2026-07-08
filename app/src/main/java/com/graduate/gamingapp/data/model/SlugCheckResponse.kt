package com.graduate.gamingapp.data.model

import com.google.gson.annotations.SerializedName

data class SlugCheckResponse(
    @SerializedName("available") val available: Boolean,
    @SerializedName("slug") val slug: String
)
