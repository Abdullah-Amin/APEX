package com.graduate.gamingapp.data.model

import com.google.gson.Gson
import retrofit2.HttpException

data class ApiError(
    val message: String? = null,
    val name: String? = null,
    val code: Int? = null
)

fun Exception.toApiError(): Exception {
    if (this is HttpException) {
        return try {
            val errorBody = response()?.errorBody()?.string()
            val apiError = Gson().fromJson(errorBody, ApiError::class.java)
            Exception(apiError.message ?: this.message())
        } catch (e: Exception) {
            this
        }
    }
    return this
}
