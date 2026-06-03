package com.simats.focus_shield.ui.navigation

sealed class Screen(val route: String) {
    // Auth Routes
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Login : Screen("login")
    object Register : Screen("register")
    object ForgotPassword : Screen("forgot_password")

    // Home / Focus Routes
    object Dashboard : Screen("dashboard")
    object AIInsights : Screen("ai_insights")
    object FocusMode : Screen("focus_mode")
    object LiveSession : Screen("live_session")
    object SessionSummary : Screen("session_summary")

    // Analytics Routes
    object Analytics : Screen("analytics")
    object WeeklyAnalytics : Screen("weekly_analytics")
    object MonthlyAnalytics : Screen("monthly_analytics")
    object ProductivityTrends : Screen("productivity_trends")

    // AI Features
    object AIProductivityCoach : Screen("ai_coach")
    object SmartPomodoro : Screen("smart_pomodoro")
    object DistractionPrediction : Screen("distraction_prediction")
    object AISchedulePlanner : Screen("ai_planner")

    // Blocking Features
    object SocialMediaBlocking : Screen("social_blocking")
    object DoomScrollProtection : Screen("doom_scroll_protection")
    object AccessibilityPermission : Screen("accessibility_permission")
    object BlockedApps : Screen("blocked_apps")

    // Tasks & Habits
    object Tasks : Screen("tasks")
    object HabitTracker : Screen("habit_tracker")
    object Streak : Screen("streak")
    object Achievements : Screen("achievements")

    // Settings
    object Profile : Screen("profile")
    object Settings : Screen("settings")
    object AppRules : Screen("app_rules")
    object NotificationSettings : Screen("notification_settings")
    object SyncSettings : Screen("sync_settings")
    object PrivacySettings : Screen("privacy_settings")
    object About : Screen("about")

    // Synchronization
    object DeviceSync : Screen("device_sync")
    object WebSync : Screen("web_sync")
}
