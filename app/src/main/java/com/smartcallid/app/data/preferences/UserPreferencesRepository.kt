package com.smartcallid.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "smart_call_prefs")

enum class ThemeMode(val label: String) {
    SYSTEM("System Default"),
    LIGHT("Light"),
    DARK("Dark")
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val customRingtoneEnabled: Boolean = true,
    val respectSystemRingerMode: Boolean = true,
    val customVibrationEnabled: Boolean = true,
    val callerNotificationEnabled: Boolean = true
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val CUSTOM_RINGTONE_ENABLED = booleanPreferencesKey("custom_ringtone_enabled")
        val RESPECT_RINGER_MODE = booleanPreferencesKey("respect_ringer_mode")
        val CUSTOM_VIBRATION_ENABLED = booleanPreferencesKey("custom_vibration_enabled")
        val CALLER_NOTIFICATION_ENABLED = booleanPreferencesKey("caller_notification_enabled")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            themeMode = prefs[Keys.THEME_MODE]?.let { name ->
                ThemeMode.entries.firstOrNull { it.name == name }
            } ?: ThemeMode.SYSTEM,
            customRingtoneEnabled = prefs[Keys.CUSTOM_RINGTONE_ENABLED] ?: true,
            respectSystemRingerMode = prefs[Keys.RESPECT_RINGER_MODE] ?: true,
            customVibrationEnabled = prefs[Keys.CUSTOM_VIBRATION_ENABLED] ?: true,
            callerNotificationEnabled = prefs[Keys.CALLER_NOTIFICATION_ENABLED] ?: true
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setCustomRingtoneEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CUSTOM_RINGTONE_ENABLED] = enabled }
    }

    suspend fun setRespectSystemRingerMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.RESPECT_RINGER_MODE] = enabled }
    }

    suspend fun setCustomVibrationEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CUSTOM_VIBRATION_ENABLED] = enabled }
    }

    suspend fun setCallerNotificationEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CALLER_NOTIFICATION_ENABLED] = enabled }
    }
}
