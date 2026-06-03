package com.simats.focus_shield.data.remote.model

import com.google.gson.annotations.SerializedName

data class LeaderboardEntryDto(
    @SerializedName("userId") val userId: String,
    @SerializedName("name") val name: String,
    @SerializedName("totalFocusMinutes") val totalFocusMinutes: Int,
    @SerializedName("sessionsCompleted") val sessionsCompleted: Int
)

data class LeaderboardResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("leaderboard") val leaderboard: List<LeaderboardEntryDto>
)

data class AIPredictionResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("burnout_risk_score") val burnoutRiskScore: Double,
    @SerializedName("prediction_label") val predictionLabel: String,
    @SerializedName("recommendation") val recommendation: String,
    @SerializedName("error") val error: String? = null
)

data class InsightsRequest(
    @SerializedName("focus_streak") val focusStreak: Int,
    @SerializedName("screen_time_hours") val screenTimeHours: Float,
    @SerializedName("sessions_completed") val sessionsCompleted: Int
)

data class InsightDto(
    @SerializedName("icon") val icon: String,
    @SerializedName("iconColorHex") val iconColorHex: String,
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String
)

data class InsightsResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("insights") val insights: List<InsightDto>,
    @SerializedName("error") val error: String? = null
)
