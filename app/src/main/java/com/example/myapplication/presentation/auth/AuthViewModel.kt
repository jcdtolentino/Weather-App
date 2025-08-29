package com.example.myapplication.presentation.auth

import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.LoginRequest
import com.example.myapplication.data.model.RegisterRequest
import com.example.myapplication.data.repository.AuthRepository
import com.example.myapplication.data.local.PreferencesManager
import com.example.myapplication.presentation.baseViewModel.BaseViewModel
import com.example.myapplication.util.SecurityUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    val preferencesManager: PreferencesManager
) : BaseViewModel<AuthIntent, AuthState, AuthEffect>() {

    override fun createInitialState(): AuthState = AuthState()

    override fun handleIntent(intent: AuthIntent) {
        when (intent) {
            is AuthIntent.Login -> login(intent.email, intent.password)
            is AuthIntent.Register -> register(intent.name, intent.email, intent.password)
            AuthIntent.ToggleAuthMode -> toggleAuthMode()
        }
    }

    private fun login(email: String, password: String) {
        // Client-side validation
        if (email.isBlank() || password.isBlank()) {
            setState { copy(error = "Email and password are required") }
            sendEffect(AuthEffect.ShowError("Email and password are required"))
            return
        }
        
        if (!SecurityUtils.validateEmail(email.trim())) {
            setState { copy(error = "Invalid email format") }
            sendEffect(AuthEffect.ShowError("Invalid email format"))
            return
        }
        
        if (password.contains(" ")) {
            setState { copy(error = "Password must not contain any spaces") }
            sendEffect(AuthEffect.ShowError("Password must not contain any spaces"))
            return
        }
        
        viewModelScope.launch {
            setState { copy(isLoading = true, error = null) }
            
            val result = authRepository.login(LoginRequest(email.trim(), password))
            
            result.fold(
                onSuccess = {
                    setState { copy(isLoading = false) }
                    sendEffect(AuthEffect.NavigateToMain)
                },
                onFailure = { error ->
                    setState { 
                        copy(
                            isLoading = false, 
                            error = error.message ?: "Login failed"
                        ) 
                    }
                    sendEffect(AuthEffect.ShowError(error.message ?: "Login failed"))
                }
            )
        }
    }

    private fun register(name: String, email: String, password: String) {
        // Client-side validation
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            setState { copy(error = "All fields are required") }
            sendEffect(AuthEffect.ShowError("All fields are required"))
            return
        }
        
        if (!SecurityUtils.validateEmail(email)) {
            setState { copy(error = "Invalid email format") }
            sendEffect(AuthEffect.ShowError("Invalid email format"))
            return
        }
        
        // Validate password strength on client side
        when (val passwordValidation = SecurityUtils.validatePassword(password)) {
            is SecurityUtils.PasswordValidationResult.Invalid -> {
                val errorMessage = passwordValidation.errors.first()
                setState { copy(error = errorMessage) }
                sendEffect(AuthEffect.ShowError(errorMessage))
                return
            }
            SecurityUtils.PasswordValidationResult.Valid -> {}
        }
        
        viewModelScope.launch {
            setState { copy(isLoading = true, error = null) }
            
            val result = authRepository.register(RegisterRequest(name, email, password))
            
            result.fold(
                onSuccess = {
                    setState { copy(isLoading = false) }
                    sendEffect(AuthEffect.NavigateToMain)
                },
                onFailure = { error ->
                    setState { 
                        copy(
                            isLoading = false, 
                            error = error.message ?: "Registration failed"
                        ) 
                    }
                    sendEffect(AuthEffect.ShowError(error.message ?: "Registration failed"))
                }
            )
        }
    }

    private fun toggleAuthMode() {
        setState { copy(isLoginMode = !isLoginMode, error = null) }
    }
}
