package com.simats.focus_shield.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.focus_shield.data.remote.model.AIPredictionResponse
import com.simats.focus_shield.data.remote.model.LeaderboardEntryDto
import com.simats.focus_shield.domain.repository.AnalyticsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    private val analyticsRepository: AnalyticsRepository
) : ViewModel() {

    private val _leaderboardState = MutableStateFlow<List<LeaderboardEntryDto>>(emptyList())
    val leaderboardState: StateFlow<List<LeaderboardEntryDto>> = _leaderboardState

    private val _aiPredictionState = MutableStateFlow<AIPredictionResponse?>(null)
    val aiPredictionState: StateFlow<AIPredictionResponse?> = _aiPredictionState

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    init {
        fetchAnalyticsData()
    }

    fun fetchAnalyticsData() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            val leaderboardResult = analyticsRepository.getLeaderboard()
            val predictionResult = analyticsRepository.getAIPredictions()

            if (leaderboardResult.isSuccess) {
                _leaderboardState.value = leaderboardResult.getOrDefault(emptyList())
            } else {
                _errorMessage.value = leaderboardResult.exceptionOrNull()?.message
            }

            if (predictionResult.isSuccess) {
                _aiPredictionState.value = predictionResult.getOrNull()
            }

            _isLoading.value = false
        }
    }
}
