package com.simats.focus_shield.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.simats.focus_shield.MainActivity
import com.simats.focus_shield.data.local.entity.FocusSessionEntity
import com.simats.focus_shield.domain.repository.SessionRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@AndroidEntryPoint
class FocusTimerService : Service() {

    @Inject
    lateinit var sessionRepository: SessionRepository

    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var timerJob: Job? = null

    companion object {
        const val CHANNEL_ID = "focus_shield_timer_channel"
        const val NOTIFICATION_ID = 4242

        const val ACTION_START = "ACTION_START"
        const val ACTION_PAUSE = "ACTION_PAUSE"
        const val ACTION_RESUME = "ACTION_RESUME"
        const val ACTION_ABANDON = "ACTION_ABANDON"

        const val EXTRA_DURATION_MIN = "EXTRA_DURATION_MIN"
        const val EXTRA_CATEGORY = "EXTRA_CATEGORY"

        // Global observed flow states for ViewModels & Accessibility blockers
        val isTimerActive = MutableStateFlow(false)
        val isTimerPaused = MutableStateFlow(false)
        val timeRemainingSec = MutableStateFlow(0)
        val activeCategory = MutableStateFlow("General")
        val currentSessionId = MutableStateFlow<String?>(null)
        val distractionsCount = MutableStateFlow(0)
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val durationMin = intent.getIntExtra(EXTRA_DURATION_MIN, 25)
                val category = intent.getStringExtra(EXTRA_CATEGORY) ?: "General"
                startFocusSession(durationMin, category)
            }
            ACTION_PAUSE -> pauseFocusSession()
            ACTION_RESUME -> resumeFocusSession()
            ACTION_ABANDON -> abandonFocusSession()
        }
        return START_NOT_STICKY
    }

    private fun startFocusSession(durationMin: Int, category: String) {
        currentSessionId.value = UUID.randomUUID().toString()
        activeCategory.value = category
        distractionsCount.value = 0
        timeRemainingSec.value = durationMin * 60
        isTimerActive.value = true
        isTimerPaused.value = false

        startForeground(NOTIFICATION_ID, buildTimerNotification())
        startTickerLoop()
    }

    private fun pauseFocusSession() {
        if (!isTimerActive.value || isTimerPaused.value) return
        isTimerPaused.value = true
        timerJob?.cancel()
        updateNotification()
    }

    private fun resumeFocusSession() {
        if (!isTimerActive.value || !isTimerPaused.value) return
        isTimerPaused.value = false
        startTickerLoop()
    }

    private fun abandonFocusSession() {
        if (!isTimerActive.value) return
        isTimerActive.value = false
        isTimerPaused.value = false
        timerJob?.cancel()

        // Persist session locally as abandoned
        saveSessionToDatabase(isCompleted = false)

        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun completeFocusSession() {
        isTimerActive.value = false
        isTimerPaused.value = false
        timerJob?.cancel()

        // Persist session locally as completed
        saveSessionToDatabase(isCompleted = true)

        // Trigger an automatic background synchronization
        serviceScope.launch {
            sessionRepository.syncPendingSessions()
        }

        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun startTickerLoop() {
        timerJob?.cancel()
        timerJob = serviceScope.launch {
            while (timeRemainingSec.value > 0) {
                delay(1000)
                timeRemainingSec.value -= 1
                updateNotification()
            }
            completeFocusSession()
        }
    }

    private fun saveSessionToDatabase(isCompleted: Boolean) {
        val sessionId = currentSessionId.value ?: return
        val categoryText = activeCategory.value
        val durationMins = (timeRemainingSec.value / 60L) // calculate active or target
        val now = System.currentTimeMillis()
        val startMilli = now - (durationMins * 60 * 1000)

        serviceScope.launch {
            val entity = FocusSessionEntity(
                id = sessionId,
                category = categoryText,
                startTime = startMilli,
                endTime = now,
                duration = durationMins,
                isCompleted = isCompleted,
                synced = false,
                distractionsCount = distractionsCount.value
            )
            sessionRepository.insertSession(entity)
        }
    }

    private fun updateNotification() {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, buildTimerNotification())
    }

    private fun buildTimerNotification(): Notification {
        val minutes = timeRemainingSec.value / 60
        val seconds = timeRemainingSec.value % 60
        val timeString = String.format("%02d:%02d", minutes, seconds)

        val titleText = if (isTimerPaused.value) {
            "Focus Interrupted"
        } else {
            "Flow Shield Active [${activeCategory.value}]"
        }

        val contentText = if (isTimerPaused.value) {
            "Session currently paused at $timeString"
        } else {
            "Protecting your flow state: $timeString remaining"
        }

        // Tap notification to reopen app
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openAppPendingIntent = PendingIntent.getActivity(
            this, 0, openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action Buttons inside notification
        val abandonIntent = Intent(this, FocusTimerService::class.java).apply {
            action = ACTION_ABANDON
        }
        val abandonPendingIntent = PendingIntent.getService(
            this, 1, abandonIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val pauseOrResumeIntent = Intent(this, FocusTimerService::class.java).apply {
            action = if (isTimerPaused.value) ACTION_RESUME else ACTION_PAUSE
        }
        val pauseOrResumePendingIntent = PendingIntent.getService(
            this, 2, pauseOrResumeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock) // Standard lock system emblem
            .setContentTitle(titleText)
            .setContentText(contentText)
            .setContentIntent(openAppPendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .addAction(
                android.R.drawable.ic_media_pause,
                if (isTimerPaused.value) "RESUME" else "PAUSE",
                pauseOrResumePendingIntent
            )
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                "ABANDON",
                abandonPendingIntent
            )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            builder.setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_IMMEDIATE)
        }

        return builder.build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Focus Shield Sessions"
            val descriptionText = "Displays real-time countdown progress for protected focus timers."
            val importance = NotificationManager.IMPORTANCE_LOW
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
                setShowBadge(false)
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        timerScopeCancel()
        super.onDestroy()
    }

    private fun timerScopeCancel() {
        timerJob?.cancel()
        isTimerActive.value = false
        isTimerPaused.value = false
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
