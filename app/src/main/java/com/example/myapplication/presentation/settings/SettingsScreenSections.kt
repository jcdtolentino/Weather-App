package com.example.myapplication.presentation.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.R
import com.example.myapplication.data.model.User
import com.example.myapplication.presentation.components.molecules.WeatherSettingsItem
import com.example.myapplication.presentation.components.organisms.WeatherSettingsSection
import com.example.myapplication.presentation.components.organisms.WeatherSettingsDivider

@Composable
fun UserProfileSection(user: User?) {
    if (user != null) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 2.dp
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(60.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(30.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.AccountCircle,
                            contentDescription = null,
                            modifier = Modifier.size(40.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = user.name ?: stringResource(R.string.user),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = user.email ?: "",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun AppearanceSection(
    isDarkTheme: Boolean,
    onToggleDarkTheme: (Boolean) -> Unit
) {
    WeatherSettingsSection(
        title = stringResource(R.string.appearance)
    ) {
        WeatherSettingsItem(
            icon = if (isDarkTheme) Icons.Default.DarkMode else Icons.Default.LightMode,
            title = stringResource(R.string.dark_theme),
            subtitle = stringResource(if (isDarkTheme) R.string.dark_theme_enabled else R.string.light_theme_enabled),
            onClick = {},
            trailingContent = {
                Switch(
                    checked = isDarkTheme,
                    onCheckedChange = onToggleDarkTheme,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.primary,
                        checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                        uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                        uncheckedTrackColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
            }
        )
    }
    
    Spacer(modifier = Modifier.height(24.dp))
}

@Composable
fun GeneralSection(
    temperatureUnit: String,
    notificationsEnabled: Boolean,
    onOpenLocationSettings: () -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onChangeTemperatureUnit: (String) -> Unit
) {
    WeatherSettingsSection(
        title = stringResource(R.string.general)
    ) {
        Column {
            WeatherSettingsItem(
                icon = Icons.Default.MyLocation,
                title = stringResource(R.string.location),
                subtitle = stringResource(R.string.manage_location_permissions),
                onClick = onOpenLocationSettings
            )
            
            WeatherSettingsDivider()
            
            WeatherSettingsItem(
                icon = Icons.Default.Notifications,
                title = stringResource(R.string.notifications),
                subtitle = stringResource(R.string.weather_alerts_and_updates),
                onClick = { onToggleNotifications(!notificationsEnabled) }
            )
            
            WeatherSettingsDivider()
            
            WeatherSettingsItem(
                icon = Icons.Default.Language,
                title = stringResource(R.string.units),
                subtitle = "Temperature in $temperatureUnit",
                onClick = {
                    val newUnit = if (temperatureUnit == "Celsius") "Fahrenheit" else "Celsius"
                    onChangeTemperatureUnit(newUnit)
                }
            )
        }
    }
    
    Spacer(modifier = Modifier.height(24.dp))
}

@Composable
fun AboutSection(
    onOpenPrivacyPolicy: () -> Unit
) {
    WeatherSettingsSection(
        title = stringResource(R.string.about)
    ) {
        Column {
            WeatherSettingsItem(
                icon = Icons.Default.Info,
                title = stringResource(R.string.version),
                subtitle = stringResource(R.string.version_number),
                onClick = {}
            )
            
            WeatherSettingsDivider()
            
            WeatherSettingsItem(
                icon = Icons.Default.Policy,
                title = stringResource(R.string.privacy_policy),
                subtitle = stringResource(R.string.view_privacy_policy),
                onClick = onOpenPrivacyPolicy
            )
        }
    }
    
    Spacer(modifier = Modifier.height(24.dp))
}

@Composable
fun LogoutButton(
    onLogout: () -> Unit
) {
    Button(
        onClick = onLogout,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.error,
            contentColor = MaterialTheme.colorScheme.onError
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Icon(
            Icons.Default.Logout,
            contentDescription = null,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            stringResource(R.string.sign_out),
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
    }
}