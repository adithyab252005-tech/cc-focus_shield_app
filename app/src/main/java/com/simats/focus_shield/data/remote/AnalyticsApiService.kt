package com.simats.focus_shield.data.remote

import com.simats.focus_shield.data.remote.model.AIPredictionResponse
import com.simats.focus_shield.data.remote.model.LeaderboardResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.POST

interface AnalyticsApiService {
    
    @GET("analytics/leaderboard")
    suspend fun getLeaderboard(): Response<LeaderboardResponse>

    @GET("analytics/predict")
    suspend fun getAIPredictions(): Response<AIPredictionResponse>

    @POST("analytics/chat")
    suspend fun chat(@retrofit2.http.Body request: com.simats.focus_shield.data.remote.model.ChatRequest): Response<com.simats.focus_shield.data.remote.model.ChatResponse>

    @POST("analytics/insights")
    suspend fun getDashboardInsights(@retrofit2.http.Body request: com.simats.focus_shield.data.remote.model.InsightsRequest): Response<com.simats.focus_shield.data.remote.model.InsightsResponse>
}
