package com.simats.focus_shield.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "focus_shield_prefs")

class DataStoreManager(private val context: Context) {

    companion object {
        val JWT_TOKEN = stringPreferencesKey("jwt_token")
        val USER_ID = stringPreferencesKey("user_id")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_NAME = stringPreferencesKey("user_name")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val SYNC_ENABLED = booleanPreferencesKey("sync_enabled")
        val SHIELD_ACTIVE = booleanPreferencesKey("shield_active")
        val BYPASS_PLEDGE = stringPreferencesKey("bypass_pledge")
        val APP_RULES_INITIALIZED = booleanPreferencesKey("app_rules_initialized")
        val MEMBER_SINCE = androidx.datastore.preferences.core.longPreferencesKey("member_since")
    }

    // Auth Token Management
    val authToken: Flow<String?> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[JWT_TOKEN]
        }

    suspend fun saveAuthToken(token: String) {
        context.dataStore.edit { preferences ->
            preferences[JWT_TOKEN] = token
        }
    }

    suspend fun clearAuthToken() {
        context.dataStore.edit { preferences ->
            preferences.remove(JWT_TOKEN)
            preferences.remove(USER_ID)
            preferences.remove(USER_EMAIL)
            preferences.remove(USER_NAME)
        }
    }

    // User Details Management
    val userId: Flow<String?> = context.dataStore.data.map { it[USER_ID] }
    val userEmail: Flow<String?> = context.dataStore.data.map { it[USER_EMAIL] }
    val userName: Flow<String?> = context.dataStore.data.map { it[USER_NAME] }

    suspend fun saveUserProfile(id: String, email: String, name: String) {
        context.dataStore.edit { preferences ->
            preferences[USER_ID] = id
            preferences[USER_EMAIL] = email
            preferences[USER_NAME] = name
        }
    }

    // Settings Management
    val isDarkMode: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[DARK_MODE] ?: true // Dark Mode by default
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[DARK_MODE] = enabled
        }
    }

    val isSyncEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[SYNC_ENABLED] ?: true
    }

    suspend fun setSyncEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[SYNC_ENABLED] = enabled
        }
    }

    val isShieldActive: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[SHIELD_ACTIVE] ?: false
    }

    suspend fun setShieldActive(active: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[SHIELD_ACTIVE] = active
        }
    }

    val bypassPledge: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[BYPASS_PLEDGE] ?: "I am choosing to break my limit"
    }

    suspend fun setBypassPledge(pledge: String) {
        context.dataStore.edit { preferences ->
            preferences[BYPASS_PLEDGE] = pledge
        }
    }

    val isAppRulesInitialized: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[APP_RULES_INITIALIZED] ?: false
    }

    suspend fun setAppRulesInitialized(initialized: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[APP_RULES_INITIALIZED] = initialized
        }
    }

    val memberSince: Flow<Long?> = context.dataStore.data.map { preferences ->
        preferences[MEMBER_SINCE]
    }

    suspend fun setMemberSince(timestamp: Long) {
        context.dataStore.edit { preferences ->
            preferences[MEMBER_SINCE] = timestamp
        }
    }
}
