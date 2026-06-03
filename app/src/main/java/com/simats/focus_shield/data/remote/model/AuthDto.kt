package com.simats.focus_shield.data.remote.model

import com.google.gson.annotations.SerializedName

// DTO representing User Details
data class UserDto(
    @SerializedName("id") val id: String,
    @SerializedName("_id") val mongoId: String? = null, // In case backend uses user._id directly
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("createdAt") val createdAt: String? = null
) {
    val realId: String
        get() = id.ifBlank { mongoId.orEmpty() }
}

// Request payload for User Login
data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

// Request payload for User Registration
data class RegisterRequest(
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

// Request payload for Forgot Password
data class ForgotPasswordRequest(
    @SerializedName("email") val email: String
)

// Response envelope returned by registration & login endpoints
data class AuthResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("token") val token: String?,
    @SerializedName("user") val user: UserDto?,
    @SerializedName("error") val error: String? = null
)
