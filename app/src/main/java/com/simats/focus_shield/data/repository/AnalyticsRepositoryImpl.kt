package com.simats.focus_shield.data.repository

import com.simats.focus_shield.data.remote.AnalyticsApiService
import com.simats.focus_shield.data.remote.model.AIPredictionResponse
import com.simats.focus_shield.data.remote.model.LeaderboardEntryDto
import com.simats.focus_shield.domain.repository.AnalyticsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AnalyticsRepositoryImpl @Inject constructor(
    private val apiService: AnalyticsApiService
) : AnalyticsRepository {

    override suspend fun getLeaderboard(): Result<List<LeaderboardEntryDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getLeaderboard()
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.leaderboard ?: emptyList())
            } else {
                Result.failure(Exception(response.errorBody()?.string() ?: "Failed to fetch leaderboard"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getAIPredictions(): Result<AIPredictionResponse> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getAIPredictions()
            if (response.isSuccessful) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(response.errorBody()?.string() ?: "Failed to fetch AI predictions"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun chat(message: String): Result<com.simats.focus_shield.data.remote.model.ChatResponse> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.chat(com.simats.focus_shield.data.remote.model.ChatRequest(message))
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(response.errorBody()?.string() ?: "Failed to get AI response"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getDashboardInsights(request: com.simats.focus_shield.data.remote.model.InsightsRequest): Result<List<com.simats.focus_shield.data.remote.model.InsightDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getDashboardInsights(request)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.insights ?: emptyList())
            } else {
                Result.failure(Exception(response.errorBody()?.string() ?: "Failed to fetch dashboard insights"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
