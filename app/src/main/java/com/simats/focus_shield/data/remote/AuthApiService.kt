package com.simats.focus_shield.data.remote

import com.simats.focus_shield.data.remote.model.AuthResponse
import com.simats.focus_shield.data.remote.model.ForgotPasswordRequest
import com.simats.focus_shield.data.remote.model.LoginRequest
import com.simats.focus_shield.data.remote.model.RegisterRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApiService {

    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<AuthResponse>

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<AuthResponse>

    @POST("auth/forgot-password")
    suspend fun forgotPassword(
        @Body request: ForgotPasswordRequest
    ): Response<AuthResponse>

    @GET("auth/me")
    suspend fun getProfile(): Response<AuthResponse>
}
