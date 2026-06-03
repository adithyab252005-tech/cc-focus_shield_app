package com.simats.focus_shield.data.repository

import com.simats.focus_shield.data.local.DataStoreManager
import com.simats.focus_shield.data.remote.AuthApiService
import com.simats.focus_shield.data.remote.model.AuthResponse
import com.simats.focus_shield.data.remote.model.ForgotPasswordRequest
import com.simats.focus_shield.data.remote.model.LoginRequest
import com.simats.focus_shield.data.remote.model.RegisterRequest
import com.simats.focus_shield.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import org.json.JSONObject
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val apiService: AuthApiService,
    private val dataStoreManager: DataStoreManager
) : AuthRepository {

    override fun getSessionToken(): Flow<String?> {
        return dataStoreManager.authToken
    }

    override fun getUserName(): Flow<String?> {
        return dataStoreManager.userName
    }

    override fun getUserEmail(): Flow<String?> {
        return dataStoreManager.userEmail
    }

    override suspend fun login(request: LoginRequest): Result<AuthResponse> {
        return try {
            val response = apiService.login(request)
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success && !body.token.isNullOrBlank() && body.user != null) {
                    // Persist session tokens and profiles
                    dataStoreManager.saveAuthToken(body.token)
                    dataStoreManager.saveUserProfile(
                        id = body.user.realId,
                        email = body.user.email,
                        name = body.user.name
                    )
                    Result.success(body)
                } else {
                    Result.failure(Exception(body.error ?: "Failed to validate credentials"))
                }
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string())
                Result.failure(Exception(errorMsg))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Network failure. Please check your internet connection."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun register(request: RegisterRequest): Result<AuthResponse> {
        return try {
            val response = apiService.register(request)
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success && !body.token.isNullOrBlank() && body.user != null) {
                    dataStoreManager.saveAuthToken(body.token)
                    dataStoreManager.saveUserProfile(
                        id = body.user.realId,
                        email = body.user.email,
                        name = body.user.name
                    )
                    Result.success(body)
                } else {
                    Result.failure(Exception(body.error ?: "Registration failed"))
                }
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string())
                Result.failure(Exception(errorMsg))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Network failure. Please check your internet connection."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun forgotPassword(email: String): Result<String> {
        return try {
            val response = apiService.forgotPassword(ForgotPasswordRequest(email))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success) {
                    Result.success(body.error ?: "Password reset instructions logged successfully")
                } else {
                    Result.failure(Exception(body.error ?: "Forgot password request failed"))
                }
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string())
                Result.failure(Exception(errorMsg))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Network failure. Please check your connection."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getProfile(): Result<AuthResponse> {
        return try {
            val response = apiService.getProfile()
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success && body.user != null) {
                    dataStoreManager.saveUserProfile(
                        id = body.user.realId,
                        email = body.user.email,
                        name = body.user.name
                    )
                    Result.success(body)
                } else {
                    Result.failure(Exception(body.error ?: "Failed to fetch profile"))
                }
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string())
                Result.failure(Exception(errorMsg))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Network failure. Please check your connection."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout(): Result<Unit> {
        return try {
            // Standard session purge locally
            dataStoreManager.clearAuthToken()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Helper to parse backend central JSON errors
    private fun parseErrorMessage(errorBodyString: String?): String {
        return try {
            if (!errorBodyString.isNullOrBlank()) {
                val json = JSONObject(errorBodyString)
                json.optString("error", "An unexpected error occurred")
            } else {
                "An unexpected error occurred"
            }
        } catch (e: Exception) {
            "An unexpected error occurred"
        }
    }
}
