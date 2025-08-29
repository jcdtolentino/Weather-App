package com.example.myapplication.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import com.example.myapplication.data.local.PreferencesManager
import com.example.myapplication.presentation.weather.currentWeather.components.LocationPermissionDialog
import com.example.myapplication.util.LocationPermissionState
import kotlinx.coroutines.launch

@Composable
fun LocationPermissionHandler(
    showDialog: Boolean,
    onDismissDialog: () -> Unit,
    locationPermissionState: LocationPermissionState,
    preferencesManager: PreferencesManager,
    onPermissionGranted: suspend () -> Unit = {},
    onPermissionDenied: suspend () -> Unit = {}
) {
    val coroutineScope = rememberCoroutineScope()
    
    if (showDialog) {
        LocationPermissionDialog(
            onGrantPermission = {
                onDismissDialog()
                locationPermissionState.requestPermission()
                coroutineScope.launch {
                    preferencesManager.setUseLocationForWeather(true)
                    onPermissionGranted()
                }
            },
            onUseDefaultCity = {
                onDismissDialog()
                coroutineScope.launch {
                    preferencesManager.setUseLocationForWeather(false)
                    onPermissionDenied()
                }
            }
        )
    }
}