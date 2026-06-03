package com.simats.focus_shield.data.remote.model

data class ChatRequest(
    val message: String
)

data class ChatResponse(
    val success: Boolean,
    val reply: String?,
    val message: String?
)
