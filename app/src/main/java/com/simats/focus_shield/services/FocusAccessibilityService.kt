package com.simats.focus_shield.services

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.simats.focus_shield.data.local.entity.BlockedAppRuleEntity
import com.simats.focus_shield.domain.repository.AppRuleRepository
import com.simats.focus_shield.ui.screens.focus.BlockOverlayActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class FocusAccessibilityService : AccessibilityService() {

    @Inject
    lateinit var appRuleRepository: AppRuleRepository

    private var activeRules: Map<String, BlockedAppRuleEntity> = emptyMap()
    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun onServiceConnected() {
        super.onServiceConnected()
        serviceScope.launch {
            appRuleRepository.getAllRules().collect { rules ->
                activeRules = rules.associateBy { it.packageName }
            }
        }
    }

    companion object {
        private const val PREFS_NAME = "FocusShieldBypass"

        fun getBypassExpiry(context: android.content.Context, packageName: String): Long {
            return context.getSharedPreferences(PREFS_NAME, android.content.Context.MODE_PRIVATE)
                .getLong(packageName, 0L)
        }

        fun setBypassExpiry(context: android.content.Context, packageName: String, expiryMs: Long) {
            context.getSharedPreferences(PREFS_NAME, android.content.Context.MODE_PRIVATE)
                .edit()
                .putLong(packageName, expiryMs)
                .apply()
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val packageName = event.packageName?.toString() ?: return

        // Dynamic rule check
        val rule = activeRules[packageName] ?: return

        // Check if user has an active Mindful Friction bypass
        val bypassExpiry = getBypassExpiry(this, packageName)
        if (System.currentTimeMillis() < bypassExpiry) {
            return // Allowed to bypass!
        }

        val isTimerActive = FocusTimerService.isTimerActive.value && !FocusTimerService.isTimerPaused.value
        
        var limitExceeded = false
        if (!isTimerActive) {
            val usageStatsManager = getSystemService(android.content.Context.USAGE_STATS_SERVICE) as android.app.usage.UsageStatsManager
            val endTime = System.currentTimeMillis()
            val calendar = java.util.Calendar.getInstance().apply {
                set(java.util.Calendar.HOUR_OF_DAY, 0)
                set(java.util.Calendar.MINUTE, 0)
                set(java.util.Calendar.SECOND, 0)
            }
            val events = usageStatsManager.queryEvents(calendar.timeInMillis, endTime)
            val event = android.app.usage.UsageEvents.Event()
            var currentAppStartTime = 0L
            var isAppInForeground = false
            var totalTime = 0L

            while (events.hasNextEvent()) {
                events.getNextEvent(event)
                val pkg = event.packageName ?: continue
                
                if (event.eventType == android.app.usage.UsageEvents.Event.MOVE_TO_FOREGROUND) {
                    if (isAppInForeground && currentAppStartTime > 0) {
                        totalTime += (event.timeStamp - currentAppStartTime)
                        currentAppStartTime = 0L
                    }
                    if (pkg == packageName) {
                        isAppInForeground = true
                        currentAppStartTime = event.timeStamp
                    } else {
                        isAppInForeground = false
                    }
                } else if (event.eventType == android.app.usage.UsageEvents.Event.MOVE_TO_BACKGROUND) {
                    if (pkg == packageName && isAppInForeground && currentAppStartTime > 0) {
                        totalTime += (event.timeStamp - currentAppStartTime)
                        isAppInForeground = false
                        currentAppStartTime = 0L
                    }
                } else if (event.eventType == 16) { // SCREEN_NON_INTERACTIVE
                    if (isAppInForeground && currentAppStartTime > 0) {
                        totalTime += (event.timeStamp - currentAppStartTime)
                        currentAppStartTime = 0L
                    }
                } else if (event.eventType == 15) { // SCREEN_INTERACTIVE
                    if (isAppInForeground && currentAppStartTime == 0L) {
                        currentAppStartTime = event.timeStamp
                    }
                }
            }
            if (isAppInForeground && currentAppStartTime > 0) {
                totalTime += (endTime - currentAppStartTime)
            }
            if (totalTime > rule.dailyLimitMins * 60 * 1000L) { // Dynamic limit
                limitExceeded = true
            }
        }

        if (isTimerActive || limitExceeded) {
            if (isTimerActive) {
                FocusTimerService.distractionsCount.value += 1
            }
            
            val reason = if (isTimerActive) "Focus Session Active" else "Daily Limit Exceeded (${rule.dailyLimitMins}m)"

            val intent = Intent(this, BlockOverlayActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                putExtra("BLOCKED_APP_NAME", rule.appName)
                putExtra("BLOCKED_PACKAGE_NAME", packageName)
                putExtra("BLOCK_REASON", reason)
            }
            startActivity(intent)
        }
    }

    override fun onInterrupt() {}
}
