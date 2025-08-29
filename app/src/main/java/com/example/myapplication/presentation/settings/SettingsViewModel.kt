package com.example.myapplication.presentation.settings

import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.datastore.UserPreferences
import com.example.myapplication.presentation.baseViewModel.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferences: UserPreferences
) : BaseViewModel<SettingsContract.Event, SettingsContract.State, SettingsContract.Effect>() {

    override fun createInitialState(): SettingsContract.State = SettingsContract.State()

    init {
        observeUserPreferences()
    }

    private fun observeUserPreferences() {
        userPreferences.isDarkTheme
            .onEach { isDark ->
                setState { copy(isDarkTheme = isDark) }
            }
            .launchIn(viewModelScope)

        userPreferences.user
            .onEach { user ->
                setState { 
                    copy(
                        user = user,
                        isLoggedIn = user != null
                    ) 
                }
            }
            .launchIn(viewModelScope)
    }

    override fun handleIntent(intent: SettingsContract.Event) {
        when (intent) {
            is SettingsContract.Event.ToggleDarkTheme -> {
                viewModelScope.launch {
                    try {
                        userPreferences.setDarkTheme(intent.isDarkTheme)
                    } catch (e: Exception) {
                        sendEffect(SettingsContract.Effect.ShowError(e.message ?: "Failed to toggle theme"))
                    }
                }
            }
            is SettingsContract.Event.ChangeTemperatureUnit -> {
                // Temperature unit is stored in state only
                setState { copy(temperatureUnit = intent.unit) }
            }
            is SettingsContract.Event.ToggleNotifications -> {
                // Notifications are stored in state only
                setState { copy(notificationsEnabled = intent.enabled) }
            }
            SettingsContract.Event.Logout -> {
                viewModelScope.launch {
                    try {
                        userPreferences.logout()
                        sendEffect(SettingsContract.Effect.ShowLogoutSuccess)
                    } catch (e: Exception) {
                        sendEffect(SettingsContract.Effect.ShowError(e.message ?: "Failed to logout"))
                    }
                }
            }
            SettingsContract.Event.OpenLocationSettings -> {
                sendEffect(SettingsContract.Effect.NavigateToLocationSettings)
            }
            SettingsContract.Event.OpenPrivacyPolicy -> {
                sendEffect(SettingsContract.Effect.NavigateToPrivacyPolicy)
            }
        }
    }
}