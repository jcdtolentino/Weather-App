package com.example.myapplication.presentation.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myapplication.R
import com.example.myapplication.presentation.components.atoms.WeatherBody
import com.example.myapplication.presentation.components.atoms.WeatherCard
import com.example.myapplication.presentation.components.atoms.WeatherHeadline
import com.example.myapplication.presentation.components.atoms.WeatherIconButton
import com.example.myapplication.presentation.components.atoms.WeatherLabel
import com.example.myapplication.presentation.components.atoms.WeatherPrimaryButton
import com.example.myapplication.presentation.components.atoms.WeatherTextButton
import com.example.myapplication.ui.theme.ErrorRedLight
import com.example.myapplication.ui.theme.IconSize
import com.example.myapplication.ui.theme.Padding
import com.example.myapplication.ui.theme.SkyBlue
import com.example.myapplication.ui.theme.Spacing
import com.example.myapplication.presentation.components.atoms.WeatherGradientBackground
import com.example.myapplication.presentation.components.atoms.WeatherTextField
import com.example.myapplication.presentation.components.molecules.WeatherErrorCard
import com.example.myapplication.presentation.components.LocationPermissionHandler
import com.example.myapplication.util.rememberLocationPermissionState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable
fun AuthScreen(
    onNavigateToMain: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val locationPermissionState = rememberLocationPermissionState()
    val coroutineScope = rememberCoroutineScope()
    var showPermissionDialog by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is AuthEffect.NavigateToMain -> {
                    // Show permission dialog after successful auth
                    if (!locationPermissionState.hasPermission) {
                        showPermissionDialog = true
                    } else {
                        onNavigateToMain()
                    }
                }
                is AuthEffect.ShowError -> {
                    // Handle error display
                }
            }
        }
    }

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    WeatherGradientBackground(
        topColor = SkyBlue.copy(alpha = 0.1f),
        bottomColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(Padding.screen),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Cloud,
                    contentDescription = null,
                    modifier = Modifier.size(IconSize.xxlarge),
                    tint = SkyBlue
                )
            }

            Spacer(modifier = Modifier.height(Spacing.lg))

            AnimatedContent(
                targetState = state.isLoginMode,
                transitionSpec = {
                    fadeIn().togetherWith(fadeOut())
                },
                label = "auth_mode_animation"
            ) { isLogin ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    WeatherHeadline(
                        text = stringResource(if (isLogin) R.string.welcome_back else R.string.create_account),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(Spacing.xs))
                    WeatherBody(
                        text = stringResource(if (isLogin) R.string.sign_in_to_continue else R.string.sign_up_to_get_started),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(Spacing.xl))

            // Name Field (for registration)
            AnimatedVisibility(
                visible = !state.isLoginMode,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                WeatherTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = stringResource(R.string.name),
                    leadingIcon = Icons.Default.Person,
                    modifier = Modifier.padding(bottom = Spacing.md),
                    enabled = !state.isLoading
                )
            }

            // Email Field
            WeatherTextField(
                value = email,
                onValueChange = { email = it },
                label = stringResource(R.string.email),
                leadingIcon = Icons.Default.Email,
                keyboardType = KeyboardType.Email,
                modifier = Modifier.padding(bottom = Spacing.md),
                enabled = !state.isLoading
            )

            // Password Field
            WeatherTextField(
                value = password,
                onValueChange = { password = it },
                label = stringResource(R.string.password),
                leadingIcon = Icons.Default.Lock,
                trailingIcon = {
                    WeatherIconButton(
                        icon = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        onClick = { passwordVisible = !passwordVisible },
                        contentDescription = stringResource(if (passwordVisible) R.string.hide_password else R.string.show_password)
                    )
                },
                isPassword = !passwordVisible,
                modifier = Modifier.padding(bottom = Spacing.lg),
                enabled = !state.isLoading
            )

            // Error Message
            WeatherErrorCard(
                errorMessage = state.error,
                modifier = Modifier.padding(bottom = Spacing.md)
            )

            // Submit Button
            WeatherPrimaryButton(
                text = stringResource(if (state.isLoginMode) R.string.sign_in else R.string.sign_up),
                onClick = {
                    if (state.isLoginMode) {
                        viewModel.handleIntent(AuthIntent.Login(email, password))
                    } else {
                        viewModel.handleIntent(AuthIntent.Register(name, email, password))
                    }
                },
                enabled = email.isNotBlank() && password.isNotBlank() &&
                        (state.isLoginMode || name.isNotBlank()),
                loading = state.isLoading,
                icon = if (!state.isLoading) {
                    if (state.isLoginMode) Icons.Default.Login else Icons.Default.PersonAdd
                } else null,
                modifier = Modifier.fillMaxWidth()
            )

            // Toggle Auth Mode Button
            WeatherTextButton(
                text = stringResource(if (state.isLoginMode) R.string.dont_have_account else R.string.already_have_account),
                onClick = { viewModel.handleIntent(AuthIntent.ToggleAuthMode) },
                enabled = !state.isLoading,
                modifier = Modifier.padding(top = Spacing.md)
            )
        }
    }
    
    LocationPermissionHandler(
        showDialog = showPermissionDialog,
        onDismissDialog = { 
            showPermissionDialog = false
        },
        locationPermissionState = locationPermissionState,
        preferencesManager = viewModel.preferencesManager,
        onPermissionGranted = {
            showPermissionDialog = false
        },
        onPermissionDenied = {
            showPermissionDialog = false
        }
    )
}
