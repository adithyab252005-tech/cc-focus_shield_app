package com.simats.focus_shield.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.simats.focus_shield.ui.screens.aicoach.AICoachScreen
import com.simats.focus_shield.ui.screens.analytics.AnalyticsScreen
import com.simats.focus_shield.ui.screens.profile.ProfileScreen
import com.simats.focus_shield.ui.screens.auth.ForgotPasswordScreen
import com.simats.focus_shield.ui.screens.auth.LoginScreen
import com.simats.focus_shield.ui.screens.auth.OnboardingScreen
import com.simats.focus_shield.ui.screens.auth.RegisterScreen
import com.simats.focus_shield.ui.screens.auth.SplashScreen
import com.simats.focus_shield.ui.screens.dashboard.DashboardScreen
import com.simats.focus_shield.ui.screens.focus.FocusTimerScreen
import com.simats.focus_shield.ui.theme.CoralRed
import com.simats.focus_shield.ui.theme.FocusCyan
import com.simats.focus_shield.ui.theme.ObsidianBg
import com.simats.focus_shield.ui.theme.TextPrimary
import com.simats.focus_shield.ui.theme.TextSecondary
import com.simats.focus_shield.viewmodel.AnalyticsViewModel
import com.simats.focus_shield.viewmodel.AuthViewModel
import com.simats.focus_shield.viewmodel.FocusViewModel
import com.simats.focus_shield.viewmodel.DashboardViewModel
import com.simats.focus_shield.viewmodel.AICoachViewModel
import com.simats.focus_shield.viewmodel.SettingsViewModel
import com.simats.focus_shield.ui.screens.settings.SettingsScreen
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun AppNavigation(
    authViewModel: AuthViewModel,
    focusViewModel: FocusViewModel,
    analyticsViewModel: AnalyticsViewModel,
    dashboardViewModel: DashboardViewModel,
    aiCoachViewModel: AICoachViewModel,
    settingsViewModel: SettingsViewModel
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        // Splash Screen Route
        composable(Screen.Splash.route) {
            SplashScreen(
                viewModel = authViewModel,
                onNavigateToDashboard = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToOnboarding = {
                    navController.navigate(Screen.Onboarding.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // Onboarding Screen Route
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        // Login Screen Route
        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                },
                onNavigateToForgotPassword = {
                    navController.navigate(Screen.ForgotPassword.route)
                },
                onLoginSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        // Register Screen Route
        composable(Screen.Register.route) {
            RegisterScreen(
                viewModel = authViewModel,
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                },
                onRegisterSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                }
            )
        }

        // Forgot Password Screen Route
        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(
                viewModel = authViewModel,
                onNavigateBackToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.ForgotPassword.route) { inclusive = true }
                    }
                }
            )
        }

        // Secure Dashboard focus timer control panel view
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                viewModel = dashboardViewModel,
                onNavigateToFocus = { navController.navigate(Screen.FocusMode.route) },
                onNavigateToAnalytics = {
                    navController.navigate(Screen.Analytics.route)
                },
                onNavigateToProfile = { navController.navigate(Screen.Profile.route) },
                onNavigateToAICoach = { navController.navigate(Screen.AIProductivityCoach.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
            )
        }

        // Focus Mode Route
        composable(Screen.FocusMode.route) {
            FocusTimerScreen(
                viewModel = focusViewModel,
                onLogout = {},
                onNavigateToAnalytics = { navController.navigate(Screen.Analytics.route) },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // AI Coach Route
        composable(Screen.AIProductivityCoach.route) {
            AICoachScreen(
                viewModel = aiCoachViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Analytics Route
        composable(Screen.Analytics.route) {
            AnalyticsScreen(
                viewModel = analyticsViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Profile Route
        composable(Screen.Profile.route) {
            ProfileScreen(
                viewModel = dashboardViewModel,
                onNavigateBack = { navController.popBackStack() },
                onSettingsClick = { navController.navigate(Screen.Settings.route) },
                onLogoutClick = {
                    authViewModel.logout {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }

        // Settings Route
        composable(Screen.Settings.route) {
            SettingsScreen(
                viewModel = settingsViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAppRules = { navController.navigate(Screen.AppRules.route) },
                onLogoutClick = {
                    authViewModel.logout {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }

        // App Rules Route
        composable(Screen.AppRules.route) {
            val appRulesViewModel = hiltViewModel<com.simats.focus_shield.viewmodel.AppRulesViewModel>()
            com.simats.focus_shield.ui.screens.settings.AppRulesScreen(
                viewModel = appRulesViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
