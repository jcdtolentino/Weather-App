package com.example.myapplication.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.res.stringResource
import com.example.myapplication.R
import com.example.myapplication.presentation.components.atoms.WeatherAppBar
import com.example.myapplication.presentation.components.atoms.WeatherGradientBackground
import com.example.myapplication.presentation.components.molecules.WeatherSettingsItem
import com.example.myapplication.presentation.components.organisms.WeatherSettingsSection
import com.example.myapplication.presentation.components.organisms.WeatherSettingsDivider

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {}
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    
    WeatherGradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            WeatherAppBar(
                title = stringResource(R.string.settings),
                icon = Icons.Default.Settings,
                navigationIcon = Icons.Default.ArrowBack,
                onNavigationClick = onBackClick,
                useGradient = false
            )
            
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                UserProfileSection(user = state.user)
                
                AppearanceSection(
                    isDarkTheme = state.isDarkTheme,
                    onToggleDarkTheme = { 
                        viewModel.handleIntent(SettingsContract.Event.ToggleDarkTheme(it)) 
                    }
                )
                
                GeneralSection(
                    temperatureUnit = state.temperatureUnit,
                    notificationsEnabled = state.notificationsEnabled,
                    onOpenLocationSettings = { 
                        viewModel.handleIntent(SettingsContract.Event.OpenLocationSettings) 
                    },
                    onToggleNotifications = { 
                        viewModel.handleIntent(SettingsContract.Event.ToggleNotifications(it)) 
                    },
                    onChangeTemperatureUnit = { 
                        viewModel.handleIntent(SettingsContract.Event.ChangeTemperatureUnit(it)) 
                    }
                )
                
                AboutSection(
                    onOpenPrivacyPolicy = { 
                        viewModel.handleIntent(SettingsContract.Event.OpenPrivacyPolicy) 
                    }
                )
                
                if (state.isLoggedIn) {
                    LogoutButton(
                        onLogout = { 
                            viewModel.handleIntent(SettingsContract.Event.Logout) 
                        }
                    )
                }
                
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

