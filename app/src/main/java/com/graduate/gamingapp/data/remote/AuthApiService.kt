package com.graduate.gamingapp.data.remote

import com.google.gson.annotations.SerializedName
import com.graduate.gamingapp.data.model.User
import retrofit2.http.Body
import retrofit2.http.POST

data class LoginRequest(
    val strategy: String = "local",
    val email: String,
    val password: String
)

data class AuthResponse(
    val accessToken: String,
    val user: User
)

data class RegisterRequest(
    @SerializedName("first_name") val firstName: String,
    @SerializedName("last_name") val lastName: String,
    val email: String,
    val password: String
)

data class VerifyEmailRequest(
    val email: String,
    val otp: String
)

data class ForgotPasswordRequest(
    val email: String
)

data class ResetPasswordRequest(
    val email: String,
    val token: String,
    val password: String
)

data class MessageResponse(
    val message: String
)

interface AuthApiService {
    @POST("/authentication")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("/users")
    suspend fun register(@Body request: RegisterRequest): User

    @POST("/users/verify")
    suspend fun verifyEmail(@Body request: VerifyEmailRequest): MessageResponse

    @POST("/users/forgot-password")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequest): MessageResponse

    @POST("/users/reset-password")
    suspend fun resetPassword(@Body request: ResetPasswordRequest): MessageResponse
}
