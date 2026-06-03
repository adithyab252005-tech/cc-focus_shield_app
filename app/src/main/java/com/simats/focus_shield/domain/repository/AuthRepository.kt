package com.simats.focus_shield.domain.repository

import com.simats.focus_shield.data.remote.model.AuthResponse
import com.simats.focus_shield.data.remote.model.LoginRequest
import com.simats.focus_shield.data.remote.model.RegisterRequest
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun getSessionToken(): Flow<String?>
    fun getUserName(): Flow<String?>
    fun getUserEmail(): Flow<String?>
    suspend fun login(request: LoginRequest): Result<AuthResponse>
    suspend fun register(request: RegisterRequest): Result<AuthResponse>
    suspend fun forgotPassword(email: String): Result<String>
    suspend fun getProfile(): Result<AuthResponse>
    suspend fun logout(): Result<Unit>
}
