// File: app/src/main/java/com/invent/repository/SettingsRepository.kt
package com.invent.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

enum class ThemePreference {
    SYSTEM, LIGHT, DARK
}

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private object PreferencesKeys {
        val ESP32_IP_ADDRESS = stringPreferencesKey("esp32_ip_address")
        val THEME_PREFERENCE = stringPreferencesKey("theme_preference")
    }

    val esp32IpAddress: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.ESP32_IP_ADDRESS] ?: "192.168.1.100"
        }

    suspend fun saveIpAddress(ipAddress: String) {
        context.dataStore.edit { settings ->
            settings[PreferencesKeys.ESP32_IP_ADDRESS] = ipAddress
        }
    }

    val themePreference: Flow<ThemePreference> = context.dataStore.data
        .map { preferences ->
            ThemePreference.valueOf(
                preferences[PreferencesKeys.THEME_PREFERENCE]
                    ?: ThemePreference.SYSTEM.name
            )
        }

    suspend fun saveThemePreference(themePreference: ThemePreference) {
        context.dataStore.edit { settings ->
            settings[PreferencesKeys.THEME_PREFERENCE] =
                themePreference.name
        }
    }
}
