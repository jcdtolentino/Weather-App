package com.example.myapplication.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.presentation.auth.AuthScreen
import com.example.myapplication.presentation.settings.SettingsScreen
import com.example.myapplication.presentation.weather.historyWeather.WeatherHistoryScreen
import com.example.myapplication.presentation.weather.currentWeather.CurrentWeatherScreen

sealed class Screen(val route: String) {
    object Auth : Screen("auth")
    object Main : Screen("main")
}

sealed class BottomNavItem(val route: String, val icon: ImageVector, val selectedIcon: ImageVector, val label: String) {
    object CurrentWeather : BottomNavItem("current_weather", Icons.Filled.Home, Icons.Filled.Home, "Weather")
    object WeatherHistory : BottomNavItem("weather_history", Icons.Filled.History, Icons.Filled.History, "History")
    object Settings : BottomNavItem("settings", Icons.Filled.Settings, Icons.Filled.Settings, "Settings")
}

@Composable
fun WeatherNavigation(
    weatherNavigationViewModel: WeatherNavigationViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val isLoggedIn by weatherNavigationViewModel.isLoggedIn.collectAsStateWithLifecycle()

    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn) {
            navController.navigate(Screen.Main.route) {
                popUpTo(Screen.Auth.route) { inclusive = true }
            }
        } else {
            navController.navigate(Screen.Auth.route) {
                popUpTo(Screen.Main.route) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = if (isLoggedIn) Screen.Main.route else Screen.Auth.route
    ) {
        composable(Screen.Auth.route) {
            AuthScreen(
                onNavigateToMain = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Screen.Main.route) {
            MainScreenWithBottomNav(weatherNavigationViewModel = weatherNavigationViewModel)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainScreenWithBottomNav(
    weatherNavigationViewModel: WeatherNavigationViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val coroutineScope = rememberCoroutineScope()
    val bottomNavItems = listOf(
        BottomNavItem.CurrentWeather,
        BottomNavItem.WeatherHistory,
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                bottomNavItems.forEach { item ->
                    val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                    NavigationBarItem(
                        icon = { 
                            Icon(
                                if (selected) item.selectedIcon else item.icon,
                                contentDescription = item.label
                            ) 
                        },
                        label = { Text(item.label) },
                        selected = selected,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomNavItem.CurrentWeather.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomNavItem.CurrentWeather.route) {
                CurrentWeatherScreen(
                    navController = navController,
                    onLogout = {
                        coroutineScope.launch {
                            weatherNavigationViewModel.userPreferences.logout()
                        }
                    }
                )
            }
            composable(BottomNavItem.WeatherHistory.route) {
                WeatherHistoryScreen()
            }
            composable(BottomNavItem.Settings.route) {
                SettingsScreen(onBackClick = {navController.popBackStack()})
            }
        }
    }
}
