package com.example.myapplication.presentation.settings

import com.example.myapplication.data.model.User
import com.example.myapplication.presentation.baseViewModel.UiIntent
import com.example.myapplication.presentation.baseViewModel.UiState
import com.example.myapplication.presentation.baseViewModel.UiEffect

interface SettingsContract {
    
    data class State(
        val isDarkTheme: Boolean = false,
        val temperatureUnit: String = "Celsius",
        val notificationsEnabled: Boolean = true,
        val user: User? = null,
        val isLoggedIn: Boolean = false
    ) : UiState

    sealed interface Event : UiIntent {
        data class ToggleDarkTheme(val isDarkTheme: Boolean) : Event
        data class ChangeTemperatureUnit(val unit: String) : Event
        data class ToggleNotifications(val enabled: Boolean) : Event
        data object Logout : Event
        data object OpenLocationSettings : Event
        data object OpenPrivacyPolicy : Event
    }

    sealed interface Effect : UiEffect {
        data object NavigateToLocationSettings : Effect
        data object NavigateToPrivacyPolicy : Effect
        data object ShowLogoutSuccess : Effect
        data class ShowError(val message: String) : Effect
    }
}