package com.simats.focus_shield.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.focus_shield.data.local.DataStoreManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val dataStoreManager: DataStoreManager
) : ViewModel() {

    val isDarkMode: StateFlow<Boolean> = dataStoreManager.isDarkMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val isSyncEnabled: StateFlow<Boolean> = dataStoreManager.isSyncEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val isShieldActive: StateFlow<Boolean> = dataStoreManager.isShieldActive
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val bypassPledge: StateFlow<String> = dataStoreManager.bypassPledge
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "I am choosing to break my limit")

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            dataStoreManager.setDarkMode(enabled)
        }
    }

    fun toggleSync(enabled: Boolean) {
        viewModelScope.launch {
            dataStoreManager.setSyncEnabled(enabled)
        }
    }

    fun toggleShield(active: Boolean) {
        viewModelScope.launch {
            dataStoreManager.setShieldActive(active)
        }
    }

    fun updateBypassPledge(pledge: String) {
        viewModelScope.launch {
            dataStoreManager.setBypassPledge(pledge)
        }
    }
}
