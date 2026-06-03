package com.simats.focus_shield.domain.repository

import com.simats.focus_shield.data.remote.model.AIPredictionResponse
import com.simats.focus_shield.data.remote.model.LeaderboardEntryDto

interface AnalyticsRepository {
    suspend fun getLeaderboard(): Result<List<LeaderboardEntryDto>>
    suspend fun getAIPredictions(): Result<AIPredictionResponse>
    suspend fun chat(message: String): Result<com.simats.focus_shield.data.remote.model.ChatResponse>
    suspend fun getDashboardInsights(request: com.simats.focus_shield.data.remote.model.InsightsRequest): Result<List<com.simats.focus_shield.data.remote.model.InsightDto>>
}
