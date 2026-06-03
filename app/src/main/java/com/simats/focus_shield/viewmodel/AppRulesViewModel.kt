package com.simats.focus_shield.viewmodel

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.focus_shield.data.local.entity.BlockedAppRuleEntity
import com.simats.focus_shield.domain.repository.AppRuleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class InstalledAppInfo(
    val packageName: String,
    val appName: String,
    val iconDrawable: android.graphics.drawable.Drawable?
)

@HiltViewModel
class AppRulesViewModel @Inject constructor(
    private val appRuleRepository: AppRuleRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    val activeRules: StateFlow<List<BlockedAppRuleEntity>> = appRuleRepository.getAllRules()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppInfo>> = _installedApps

    private val _isLoadingApps = MutableStateFlow(false)
    val isLoadingApps: StateFlow<Boolean> = _isLoadingApps

    fun loadInstalledApps() {
        if (_installedApps.value.isNotEmpty()) return
        
        _isLoadingApps.value = true
        viewModelScope.launch {
            val apps = withContext(Dispatchers.IO) {
                val pm = context.packageManager
                val packages = pm.getInstalledApplications(PackageManager.GET_META_DATA)
                packages.filter { 
                    // Filter out system apps unless they are updated
                    (it.flags and ApplicationInfo.FLAG_SYSTEM) == 0 || (it.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
                }.mapNotNull { appInfo ->
                    val appName = pm.getApplicationLabel(appInfo).toString()
                    val packageName = appInfo.packageName
                    if (packageName == context.packageName) return@mapNotNull null // Don't allow blocking self
                    
                    val icon = try {
                        pm.getApplicationIcon(appInfo)
                    } catch (e: Exception) {
                        null
                    }
                    InstalledAppInfo(packageName, appName, icon)
                }.sortedBy { it.appName.lowercase() }
            }
            _installedApps.value = apps
            _isLoadingApps.value = false
        }
    }

    fun addRule(packageName: String, appName: String, limitMins: Int) {
        viewModelScope.launch {
            appRuleRepository.insertRule(
                BlockedAppRuleEntity(packageName, appName, limitMins)
            )
        }
    }

    fun removeRule(rule: BlockedAppRuleEntity) {
        viewModelScope.launch {
            appRuleRepository.deleteRule(rule)
        }
    }
}
