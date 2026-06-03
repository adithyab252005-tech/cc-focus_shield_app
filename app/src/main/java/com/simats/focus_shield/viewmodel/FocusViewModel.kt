package com.simats.focus_shield.viewmodel

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.focus_shield.data.local.entity.FocusSessionEntity
import com.simats.focus_shield.data.local.entity.BlockedAppRuleEntity
import com.simats.focus_shield.domain.repository.SessionRepository
import com.simats.focus_shield.domain.repository.AppRuleRepository
import com.simats.focus_shield.services.FocusTimerService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FocusViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val appRuleRepository: AppRuleRepository
) : ViewModel() {

    // Bind reactive session flows directly from background timer service
    val isTimerActive: StateFlow<Boolean> = FocusTimerService.isTimerActive
    val isTimerPaused: StateFlow<Boolean> = FocusTimerService.isTimerPaused
    val timeRemainingSec: StateFlow<Int> = FocusTimerService.timeRemainingSec
    val activeCategory: StateFlow<String> = FocusTimerService.activeCategory
    val distractionsCount: StateFlow<Int> = FocusTimerService.distractionsCount

    val activeRules: StateFlow<List<BlockedAppRuleEntity>> = appRuleRepository.getAllRules()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Reactive local history session logs from database
    val focusHistory: StateFlow<List<FocusSessionEntity>> = sessionRepository.getAllSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun startFocus(context: Context, durationMin: Int, category: String) {
        val intent = Intent(context, FocusTimerService::class.java).apply {
            action = FocusTimerService.ACTION_START
            putExtra(FocusTimerService.EXTRA_DURATION_MIN, durationMin)
            putExtra(FocusTimerService.EXTRA_CATEGORY, category)
        }
        context.startService(intent)
    }

    fun pauseFocus(context: Context) {
        val intent = Intent(context, FocusTimerService::class.java).apply {
            action = FocusTimerService.ACTION_PAUSE
        }
        context.startService(intent)
    }

    fun resumeFocus(context: Context) {
        val intent = Intent(context, FocusTimerService::class.java).apply {
            action = FocusTimerService.ACTION_RESUME
        }
        context.startService(intent)
    }

    fun abandonFocus(context: Context) {
        val intent = Intent(context, FocusTimerService::class.java).apply {
            action = FocusTimerService.ACTION_ABANDON
        }
        context.startService(intent)
    }

    fun triggerDatabaseSync() {
        viewModelScope.launch {
            sessionRepository.syncPendingSessions()
        }
    }

    fun fetchHistoryFromServer() {
        viewModelScope.launch {
            sessionRepository.fetchHistoryFromServer()
        }
    }
}
