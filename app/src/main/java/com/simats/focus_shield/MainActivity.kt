package com.simats.focus_shield

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.simats.focus_shield.ui.navigation.AppNavigation
import com.simats.focus_shield.ui.theme.Focus_shieldTheme
import com.simats.focus_shield.viewmodel.AnalyticsViewModel
import com.simats.focus_shield.viewmodel.AuthViewModel
import com.simats.focus_shield.viewmodel.FocusViewModel
import com.simats.focus_shield.viewmodel.DashboardViewModel
import com.simats.focus_shield.viewmodel.AICoachViewModel
import com.simats.focus_shield.viewmodel.SettingsViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import com.simats.focus_shield.data.local.DataStoreManager
import com.simats.focus_shield.domain.repository.AppRuleRepository
import com.simats.focus_shield.data.local.entity.BlockedAppRuleEntity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import android.content.pm.PackageManager
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()
    private val focusViewModel: FocusViewModel by viewModels()
    private val analyticsViewModel: AnalyticsViewModel by viewModels()
    private val dashboardViewModel: DashboardViewModel by viewModels()
    private val aiCoachViewModel: AICoachViewModel by viewModels()
    private val settingsViewModel: SettingsViewModel by viewModels()

    @Inject
    lateinit var dataStoreManager: DataStoreManager

    @Inject
    lateinit var appRuleRepository: AppRuleRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize default hardcoded apps to DB on first launch
        lifecycleScope.launch {
            if (!dataStoreManager.isAppRulesInitialized.first()) {
                val defaults = listOf(
                    "com.instagram.android",
                    "com.twitter.android",
                    "com.facebook.katana",
                    "com.zhiliaoapp.musically",
                    "com.google.android.youtube"
                )
                
                val pm = packageManager
                defaults.forEach { packageName ->
                    try {
                        val appInfo = pm.getApplicationInfo(packageName, PackageManager.GET_META_DATA)
                        val appName = pm.getApplicationLabel(appInfo).toString()
                        appRuleRepository.insertRule(
                            BlockedAppRuleEntity(packageName, appName, 30) // default 30 mins
                        )
                    } catch (e: PackageManager.NameNotFoundException) {
                        // App not installed, skip
                    }
                }
                dataStoreManager.setAppRulesInitialized(true)
            }
        }
        
        enableEdgeToEdge()
        setContent {
            val isDarkMode by settingsViewModel.isDarkMode.collectAsState()
            Focus_shieldTheme(darkTheme = isDarkMode) {
                AppNavigation(
                    authViewModel = authViewModel,
                    focusViewModel = focusViewModel,
                    analyticsViewModel = analyticsViewModel,
                    dashboardViewModel = dashboardViewModel,
                    aiCoachViewModel = aiCoachViewModel,
                    settingsViewModel = settingsViewModel
                )
            }
        }
    }
}
