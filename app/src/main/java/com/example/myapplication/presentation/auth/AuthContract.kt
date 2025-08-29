package com.example.myapplication.presentation.auth

import com.example.myapplication.presentation.baseViewModel.UiEffect
import com.example.myapplication.presentation.baseViewModel.UiIntent
import com.example.myapplication.presentation.baseViewModel.UiState

sealed class AuthIntent : UiIntent {
    data class Login(val email: String, val password: String) : AuthIntent()
    data class Register(val name: String, val email: String, val password: String) : AuthIntent()
    object ToggleAuthMode : AuthIntent()
}

data class AuthState(
    val isLoading: Boolean = false,
    val isLoginMode: Boolean = true,
    val error: String? = null
) : UiState

sealed class AuthEffect : UiEffect {
    object NavigateToMain : AuthEffect()
    data class ShowError(val message: String) : AuthEffect()
}
