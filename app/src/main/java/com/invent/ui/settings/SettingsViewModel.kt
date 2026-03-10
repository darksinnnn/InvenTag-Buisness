// File: app/src/main/java/com/invent/ui/settings/SettingsViewModel.kt
package com.invent.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.invent.repository.SettingsRepository
import com.invent.repository.ThemePreference
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val ipAddress = settingsRepository.esp32IpAddress.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ""
    )

    val themePreference = settingsRepository.themePreference.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ThemePreference.SYSTEM
    )

    fun saveIpAddress(ipAddress: String) {
        viewModelScope.launch {
            settingsRepository.saveIpAddress(ipAddress)
        }
    }

    fun saveThemePreference(themePreference: ThemePreference) {
        viewModelScope.launch {
            settingsRepository.saveThemePreference(themePreference)
        }
    }
}
