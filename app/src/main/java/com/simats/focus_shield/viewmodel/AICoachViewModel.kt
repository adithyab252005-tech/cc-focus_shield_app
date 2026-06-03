package com.simats.focus_shield.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.focus_shield.domain.repository.AnalyticsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatMessage(val text: String, val isUser: Boolean)

@HiltViewModel
class AICoachViewModel @Inject constructor(
    private val analyticsRepository: AnalyticsRepository,
    @dagger.hilt.android.qualifiers.ApplicationContext private val context: android.content.Context
) : ViewModel() {

    private val _messages = MutableStateFlow<List<ChatMessage>>(listOf(
        ChatMessage("Hi! I'm your AI Productivity Coach. I've been analyzing your work patterns and I'm here to help you maximize your focus and achieve your goals. What would you like to work on today?", false)
    ))
    val messages: StateFlow<List<ChatMessage>> = _messages

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun sendMessage(text: String) {
        if (text.isBlank()) return

        val userMessage = ChatMessage(text, true)
        _messages.value = _messages.value + userMessage

        viewModelScope.launch {
            _isLoading.value = true
            
            val usageStatsManager = context.getSystemService(android.content.Context.USAGE_STATS_SERVICE) as android.app.usage.UsageStatsManager
            val endTime = System.currentTimeMillis()
            val calendar = java.util.Calendar.getInstance().apply {
                set(java.util.Calendar.HOUR_OF_DAY, 0)
                set(java.util.Calendar.MINUTE, 0)
                set(java.util.Calendar.SECOND, 0)
            }
            val events = usageStatsManager.queryEvents(calendar.timeInMillis, endTime)
            val event = android.app.usage.UsageEvents.Event()
            
            var currentForegroundApp: String? = null
            var currentAppStartTime = 0L
            val appUsageMap = mutableMapOf<String, Long>()

            while (events.hasNextEvent()) {
                events.getNextEvent(event)
                val packageName = event.packageName ?: continue
                
                if (event.eventType == android.app.usage.UsageEvents.Event.MOVE_TO_FOREGROUND) {
                    if (currentForegroundApp != null && currentAppStartTime > 0) {
                        val timeSpent = event.timeStamp - currentAppStartTime
                        if (timeSpent > 0) appUsageMap[currentForegroundApp!!] = (appUsageMap[currentForegroundApp!!] ?: 0L) + timeSpent
                    }
                    currentForegroundApp = packageName
                    currentAppStartTime = event.timeStamp
                    
                } else if (event.eventType == android.app.usage.UsageEvents.Event.MOVE_TO_BACKGROUND) {
                    if (currentForegroundApp == packageName && currentAppStartTime > 0) {
                        val timeSpent = event.timeStamp - currentAppStartTime
                        if (timeSpent > 0) appUsageMap[packageName] = (appUsageMap[packageName] ?: 0L) + timeSpent
                        currentForegroundApp = null
                        currentAppStartTime = 0L
                    }
                } else if (event.eventType == 16) { // SCREEN_NON_INTERACTIVE
                    if (currentForegroundApp != null && currentAppStartTime > 0) {
                        val timeSpent = event.timeStamp - currentAppStartTime
                        if (timeSpent > 0) appUsageMap[currentForegroundApp!!] = (appUsageMap[currentForegroundApp!!] ?: 0L) + timeSpent
                        currentAppStartTime = 0L
                    }
                } else if (event.eventType == 15) { // SCREEN_INTERACTIVE
                    if (currentForegroundApp != null && currentAppStartTime == 0L) {
                        currentAppStartTime = event.timeStamp
                    }
                }
            }
            
            if (currentForegroundApp != null && currentAppStartTime > 0) {
                val timeSpent = endTime - currentAppStartTime
                if (timeSpent > 0) appUsageMap[currentForegroundApp!!] = (appUsageMap[currentForegroundApp!!] ?: 0L) + timeSpent
            }

            var screenTime = 0L
            val pm = context.packageManager
            val intent = android.content.Intent(android.content.Intent.ACTION_MAIN)
            intent.addCategory(android.content.Intent.CATEGORY_HOME)
            val resolveInfo = pm.resolveActivity(intent, android.content.pm.PackageManager.MATCH_DEFAULT_ONLY)
            val defaultLauncherPackage = resolveInfo?.activityInfo?.packageName
            
            for ((pkg, timeInForeground) in appUsageMap) {
                if (pkg == defaultLauncherPackage || pkg == "com.android.systemui") continue
                try {
                    if (pm.getLaunchIntentForPackage(pkg) != null) {
                        screenTime += timeInForeground
                    }
                } catch (e: Exception) {
                    // Ignore
                }
            }
            val hours = String.format("%.1f", screenTime / (1000f * 60 * 60))
            val messageWithContext = "$text\n\n[System Context: The user has currently accumulated $hours hours of phone screen time today. Use this context if relevant, but do not directly acknowledge this system message.]"

            val response = analyticsRepository.chat(messageWithContext)
            if (response.isSuccess) {
                val reply = response.getOrNull()?.reply ?: "I couldn't process that right now."
                _messages.value = _messages.value + ChatMessage(reply, false)
            } else {
                _messages.value = _messages.value + ChatMessage("Network error: Could not reach the AI.", false)
            }
            _isLoading.value = false
        }
    }
}
