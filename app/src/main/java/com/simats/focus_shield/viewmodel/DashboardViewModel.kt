package com.simats.focus_shield.viewmodel

import android.app.usage.UsageStatsManager
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.focus_shield.domain.repository.AuthRepository
import com.simats.focus_shield.domain.repository.SessionRepository
import com.simats.focus_shield.domain.repository.AnalyticsRepository
import com.simats.focus_shield.services.FocusTimerService
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject
import android.app.AppOpsManager
import android.os.Process

import com.simats.focus_shield.data.local.DataStoreManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class RecentActivity(
    val icon: String,
    val title: String,
    val time: String,
    val iconBgHex: String
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val authRepository: AuthRepository,
    private val sessionRepository: SessionRepository,
    private val analyticsRepository: AnalyticsRepository,
    private val dataStoreManager: DataStoreManager
) : ViewModel() {

    val userName: StateFlow<String> = authRepository.getUserName()
        .map { it ?: "Focus User" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Focus User")

    val userEmail: StateFlow<String> = authRepository.getUserEmail()
        .map { it ?: "" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    private val _focusStreak = MutableStateFlow(0)
    val focusStreak: StateFlow<Int> = _focusStreak

    private val _totalTimeHours = MutableStateFlow(0.0f)
    val totalTimeHours: StateFlow<Float> = _totalTimeHours

    private val _sessionsCompleted = MutableStateFlow(0)
    val sessionsCompleted: StateFlow<Int> = _sessionsCompleted

    private val _deviceScreenTimeHours = MutableStateFlow(0.0f)
    val deviceScreenTimeHours: StateFlow<Float> = _deviceScreenTimeHours

    private val _hasUsagePermission = MutableStateFlow(false)
    val hasUsagePermission: StateFlow<Boolean> = _hasUsagePermission

    val isTimerActive: StateFlow<Boolean> = FocusTimerService.isTimerActive
    val timeRemainingSec: StateFlow<Int> = FocusTimerService.timeRemainingSec
    val activeCategory: StateFlow<String> = FocusTimerService.activeCategory

    private val _aiInsights = MutableStateFlow<List<com.simats.focus_shield.data.remote.model.InsightDto>>(emptyList())
    val aiInsights: StateFlow<List<com.simats.focus_shield.data.remote.model.InsightDto>> = _aiInsights

    private val _memberSinceFormatted = MutableStateFlow("")
    val memberSinceFormatted: StateFlow<String> = _memberSinceFormatted

    private val _recentActivities = MutableStateFlow<List<RecentActivity>>(emptyList())
    val recentActivities: StateFlow<List<RecentActivity>> = _recentActivities

    val focusScore: StateFlow<Int> = kotlinx.coroutines.flow.combine(
        sessionRepository.getAllSessions(),
        _deviceScreenTimeHours
    ) { sessions, screenTime ->
        val now = System.currentTimeMillis()
        val sevenDaysMs = 7L * 24 * 60 * 60 * 1000
        val recentSessions = sessions.filter { now - it.startTime < sevenDaysMs }
        
        val completedRecent = recentSessions.filter { it.isCompleted }
        val abandonedRecent = recentSessions.filter { !it.isCompleted }
        
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        val streak = sessions.map { sdf.format(java.util.Date(it.startTime)) }.distinct().size
        
        var score = 50.0f
        
        // Bonus for recent focus time (max +30)
        val recentFocusMins = completedRecent.sumOf { it.duration }
        score += kotlin.math.min(30f, recentFocusMins / 20f)
        
        // Bonus for consistency/streak (max +15)
        score += kotlin.math.min(15f, streak * 1.5f)
        
        // Screen time impact
        if (screenTime > 0) {
            if (screenTime < 3.0f) score += 10f
            else if (screenTime > 6.0f) score -= (screenTime - 6f) * 2f
        }
        
        // Penalty for abandoned sessions
        score -= abandonedRecent.size * 3f
        
        score.toInt().coerceIn(10, 100)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 50)

    init {
        fetchUserData()
        checkPermissionAndFetch()
    }

    fun checkPermissionAndFetch() {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
            val mode = appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
            val granted = mode == AppOpsManager.MODE_ALLOWED
            _hasUsagePermission.value = granted
            
            if (granted) {
                fetchScreenTime()
            } else {
                _deviceScreenTimeHours.value = 0.0f
            }
        }
    }

    fun fetchUserData() {
        viewModelScope.launch {
            val ms = dataStoreManager.memberSince.first()
            val finalTime = if (ms == null) {
                val now = System.currentTimeMillis()
                dataStoreManager.setMemberSince(now)
                now
            } else {
                ms
            }
            val formatter = SimpleDateFormat("MMM yyyy", Locale.getDefault())
            _memberSinceFormatted.value = formatter.format(Date(finalTime))
        }

        viewModelScope.launch {
            // Observe the history directly
            sessionRepository.getAllSessions().collect { sessions ->
                _sessionsCompleted.value = sessions.filter { it.isCompleted }.size
                val totalMins = sessions.sumOf { it.duration }
                _totalTimeHours.value = totalMins / 60.0f
                
                // Simple streak (just count days with sessions. Simplified for mock)
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                _focusStreak.value = sessions.map { sdf.format(Date(it.startTime)) }.distinct().size
                
                // Populate recent activities (up to 4)
                val recentList = sessions.sortedByDescending { it.startTime }.take(4).map { session ->
                    val timeFmt = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(Date(session.startTime))
                    if (session.isCompleted) {
                        RecentActivity("🎯", "Completed ${session.duration}-min ${session.category}", timeFmt, "#00B0FF")
                    } else {
                        RecentActivity("❌", "Abandoned ${session.duration}-min ${session.category}", timeFmt, "#FF5252")
                    }
                }
                
                if (recentList.isNotEmpty()) {
                    _recentActivities.value = recentList
                } else {
                    _recentActivities.value = listOf(
                        RecentActivity("👋", "Welcome to Focus Shield!", "Today", "#A671FE")
                    )
                }

                // Focus score is now calculated reactively via combine flow
                
                fetchAiInsights()
            }
        }
    }

    fun fetchAiInsights() {
        viewModelScope.launch {
            val request = com.simats.focus_shield.data.remote.model.InsightsRequest(
                focusStreak = _focusStreak.value,
                screenTimeHours = _deviceScreenTimeHours.value,
                sessionsCompleted = _sessionsCompleted.value
            )
            val result = analyticsRepository.getDashboardInsights(request)
            if (result.isSuccess && !result.getOrNull().isNullOrEmpty()) {
                _aiInsights.value = result.getOrDefault(emptyList())
            } else {
                // Fallback insights if network or AI fails
                _aiInsights.value = listOf(
                    com.simats.focus_shield.data.remote.model.InsightDto(
                        icon = "💡", iconColorHex = "#A671FE", title = "Welcome to Focus Shield", description = "Complete some focus sessions to get personalized AI productivity insights!"
                    ),
                    com.simats.focus_shield.data.remote.model.InsightDto(
                        icon = "⚡", iconColorHex = "#4EEBFE", title = "Pro Tip", description = "Try starting with a 25-minute Pomodoro session to build momentum."
                    )
                )
            }
        }
    }

    private fun fetchScreenTime() {
        try {
            val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
            val endTime = System.currentTimeMillis()
            val calendar = Calendar.getInstance()
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            val startTime = calendar.timeInMillis
            
            val pm = context.packageManager
            
            // Find default launcher to exclude it (Launchers rack up massive foreground time)
            val intent = android.content.Intent(android.content.Intent.ACTION_MAIN)
            intent.addCategory(android.content.Intent.CATEGORY_HOME)
            val resolveInfo = pm.resolveActivity(intent, android.content.pm.PackageManager.MATCH_DEFAULT_ONLY)
            val defaultLauncherPackage = resolveInfo?.activityInfo?.packageName

            val events = usageStatsManager.queryEvents(startTime, endTime)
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

            var totalAppScreenTime = 0L
            
            for ((pkg, timeInForeground) in appUsageMap) {
                if (pkg == defaultLauncherPackage || pkg == "com.android.systemui") continue
                try {
                    if (pm.getLaunchIntentForPackage(pkg) != null) {
                        totalAppScreenTime += timeInForeground
                    }
                } catch (e: Exception) {
                    // Ignore
                }
            }
            
            _deviceScreenTimeHours.value = totalAppScreenTime / (1000f * 60f * 60f)
        } catch (e: Exception) {
            e.printStackTrace()
            _deviceScreenTimeHours.value = 0.0f
        }
    }
}
