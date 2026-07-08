package com.graduate.gamingapp.data.repository

import com.graduate.gamingapp.data.model.User
import com.graduate.gamingapp.data.model.toApiError
import com.graduate.gamingapp.data.preferences.SessionManager
import com.graduate.gamingapp.data.remote.*
import javax.inject.Inject

interface AuthRepository {
    suspend fun login(email: String, password: String): Result<AuthResponse>
    suspend fun register(
        firstName: String,
        lastName: String,
        email: String,
        password: String
    ): Result<User>
    suspend fun verifyEmail(email: String, otp: String): Result<MessageResponse>
    suspend fun forgotPassword(email: String): Result<MessageResponse>
    suspend fun resetPassword(email: String, token: String, password: String): Result<MessageResponse>
}

class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApiService,
    private val session: SessionManager
) : AuthRepository {

    override suspend fun login(email: String, password: String): Result<AuthResponse> {
        return try {
            val response = api.login(LoginRequest(email = email, password = password))
            session.saveSession(
                accessToken = response.accessToken,
                role = response.user.role,
                userId = response.user.userId
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }

    override suspend fun register(
        firstName: String,
        lastName: String,
        email: String,
        password: String
    ): Result<User> {
        return try {
            val user = api.register(
                RegisterRequest(
                    firstName = firstName,
                    lastName = lastName,
                    email = email,
                    password = password
                )
            )
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }

    override suspend fun verifyEmail(email: String, otp: String): Result<MessageResponse> {
        return try {
            val response = api.verifyEmail(VerifyEmailRequest(email, otp))
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }

    override suspend fun forgotPassword(email: String): Result<MessageResponse> {
        return try {
            val response = api.forgotPassword(ForgotPasswordRequest(email))
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }

    override suspend fun resetPassword(email: String, token: String, password: String): Result<MessageResponse> {
        return try {
            val response = api.resetPassword(ResetPasswordRequest(email, token, password))
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e.toApiError())
        }
    }
}
