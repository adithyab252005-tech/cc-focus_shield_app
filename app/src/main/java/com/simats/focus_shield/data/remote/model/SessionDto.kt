package com.simats.focus_shield.data.remote.model

import com.google.gson.annotations.SerializedName

data class FocusSessionDto(
    @SerializedName("startTime") val startTime: String,
    @SerializedName("endTime") val endTime: String,
    @SerializedName("duration") val duration: Int,
    @SerializedName("status") val status: String, // "completed" or "abandoned"
    @SerializedName("distractionsCount") val distractionsCount: Int
)

data class SessionSyncRequest(
    @SerializedName("sessions") val sessions: List<FocusSessionDto>
)

data class SessionSyncResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("count") val count: Int
)

data class SessionHistoryResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("sessions") val sessions: List<FocusSessionDto>
)
