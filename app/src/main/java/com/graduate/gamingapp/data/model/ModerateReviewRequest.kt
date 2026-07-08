package com.graduate.gamingapp.data.model

import com.google.gson.annotations.SerializedName

data class ModerateReviewRequest(
    @SerializedName("status") val status: String,
    @SerializedName("rejection_reason") val rejectionReason: String? = null
)
