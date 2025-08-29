package com.example.myapplication.presentation.weather.currentWeather

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.example.myapplication.R
import com.example.myapplication.data.model.ForecastResponse
import com.example.myapplication.data.model.WeatherResponse
import com.example.myapplication.navigation.BottomNavItem
import com.example.myapplication.presentation.components.atoms.WeatherAppBar
import com.example.myapplication.presentation.components.atoms.WeatherGradientBackground
import com.example.myapplication.presentation.components.atoms.WeatherTitle
import com.example.myapplication.presentation.components.LocationPermissionHandler
import com.example.myapplication.presentation.components.molecules.WeatherEmptyState
import com.example.myapplication.presentation.components.molecules.WeatherLoadingState
import com.example.myapplication.presentation.weather.currentWeather.components.ErrorContent
import com.example.myapplication.presentation.weather.currentWeather.components.ForecastContent
import com.example.myapplication.presentation.weather.currentWeather.components.SearchCityDialog
import com.example.myapplication.presentation.weather.currentWeather.components.SunTimesCard
import com.example.myapplication.presentation.weather.currentWeather.components.WeatherDetailsGrid
import com.example.myapplication.presentation.weather.currentWeather.components.WeatherMainCard
import com.example.myapplication.presentation.weather.currentWeather.viewmodel.WeatherIntent
import com.example.myapplication.presentation.weather.currentWeather.viewmodel.WeatherState
import com.example.myapplication.presentation.weather.currentWeather.viewmodel.WeatherViewModel
import com.example.myapplication.ui.theme.Spacing
import com.example.myapplication.util.getCurrentLocation
import com.example.myapplication.util.rememberLocationPermissionState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrentWeatherScreen(
    navController: NavController,
    viewModel: WeatherViewModel = hiltViewModel(),
    onLogout: () -> Unit = {}
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val locationPermissionState = rememberLocationPermissionState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    
    var showSearchDialog by remember { mutableStateOf(false) }
    var showLocationPermissionDialog by remember { mutableStateOf(false) }
    var hasInitialized by remember { mutableStateOf(false) }
    
    val useLocationForWeather by viewModel.preferencesManager.useLocationForWeather
        .collectAsStateWithLifecycle(initialValue = false)
    
    // Initialize weather data on first composition
    LaunchedEffect(Unit) {
        if (!hasInitialized) {
            if (locationPermissionState.hasPermission && useLocationForWeather) {
                // User has permission and wants to use location
                val location = getCurrentLocation(context)
                if (location != null) {
                    viewModel.handleIntent(
                        WeatherIntent.LoadCurrentWeatherByLocation(
                            latitude = location.latitude,
                            longitude = location.longitude
                        )
                    )
                } else {
                    viewModel.handleIntent(WeatherIntent.LoadCurrentWeatherByCity("Manila"))
                }
            } else {
                // User doesn't want to use location or no permission
                viewModel.handleIntent(WeatherIntent.LoadCurrentWeatherByCity("Manila"))
            }
            hasInitialized = true
        }
    }

    // Search Dialog
    if (showSearchDialog) {
        SearchCityDialog(
            onDismiss = { showSearchDialog = false },
            onSearch = { cityName ->
                viewModel.handleIntent(WeatherIntent.LoadWeatherByCity(cityName))
                showSearchDialog = false
            }
        )
    }
    
    // Location Permission Handler
    LocationPermissionHandler(
        showDialog = showLocationPermissionDialog,
        onDismissDialog = { showLocationPermissionDialog = false },
        locationPermissionState = locationPermissionState,
        preferencesManager = viewModel.preferencesManager,
        onPermissionGranted = {
            val location = getCurrentLocation(context)
            if (location != null) {
                viewModel.handleIntent(
                    WeatherIntent.LoadCurrentWeatherByLocation(
                        latitude = location.latitude,
                        longitude = location.longitude
                    )
                )
            } else {
                viewModel.handleIntent(WeatherIntent.LoadCurrentWeatherByCity("Manila"))
            }
        },
        onPermissionDenied = {
            viewModel.handleIntent(WeatherIntent.LoadCurrentWeatherByCity("Manila"))
        }
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(300.dp)
            ) {
                DrawerContent(
                    onNavigateToSettings = {
                        coroutineScope.launch { drawerState.close() }
                        navController.navigate(BottomNavItem.Settings.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onNavigateToHome = {
                        coroutineScope.launch { drawerState.close() }
                        navController.navigate(BottomNavItem.CurrentWeather.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onNavigateToHistory = {
                        coroutineScope.launch { drawerState.close() }
                        navController.navigate(BottomNavItem.WeatherHistory.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onLogout = {
                        coroutineScope.launch { drawerState.close() }
                        onLogout()
                    },
                    useLocationForWeather = useLocationForWeather,
                    hasLocationPermission = locationPermissionState.hasPermission,
                    onLocationToggle = { enabled ->
                        if (enabled) {
                            if (!locationPermissionState.hasPermission) {
                                // Show permission dialog if location permission not granted
                                showLocationPermissionDialog = true
                            } else {
                                // Permission already granted, enable location and fetch weather
                                coroutineScope.launch {
                                    viewModel.preferencesManager.setUseLocationForWeather(true)
                                    val location = getCurrentLocation(context)
                                    if (location != null) {
                                        viewModel.handleIntent(
                                            WeatherIntent.LoadCurrentWeatherByLocation(
                                                latitude = location.latitude,
                                                longitude = location.longitude
                                            )
                                        )
                                    } else {
                                        viewModel.handleIntent(WeatherIntent.LoadCurrentWeatherByCity("Manila"))
                                    }
                                }
                            }
                        } else {
                            // Turning off location, use default city
                            coroutineScope.launch {
                                viewModel.preferencesManager.setUseLocationForWeather(false)
                                viewModel.handleIntent(WeatherIntent.LoadCurrentWeatherByCity("Manila"))
                            }
                        }
                    },
                    modifier = Modifier.fillMaxHeight()
                )
            }
        }
    ) {
        MainContent(
            state = state,
            onMenuClick = { coroutineScope.launch { drawerState.open() } },
            onSearchClick = { showSearchDialog = true },
            onRetry = { viewModel.handleIntent(WeatherIntent.RefreshWeather) }
        )
    }
}

@Composable
private fun MainContent(
    state: WeatherState,
    onMenuClick: () -> Unit,
    onSearchClick: () -> Unit,
    onRetry: () -> Unit
) {
    WeatherGradientBackground(
        topColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
        bottomColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            WeatherTopBar(
                cityName = state.currentWeather?.name,
                onMenuClick = onMenuClick,
                onSearchClick = onSearchClick
            )

            WeatherContent(
                state = state,
                onRetry = onRetry
            )
        }
    }
}

@Composable
private fun WeatherTopBar(
    cityName: String?,
    onMenuClick: () -> Unit,
    onSearchClick: () -> Unit
) {
    WeatherAppBar(
        title = cityName ?: stringResource(R.string.weather),
        icon = Icons.Default.LocationOn,
        navigationIcon = Icons.Default.Menu,
        onNavigationClick = onMenuClick,
        actions = {
            IconButton(onClick = onSearchClick) {
                Icon(
                    Icons.Default.Search,
                    contentDescription = stringResource(R.string.search_city),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    )
}

@Composable
private fun DrawerContent(
    onNavigateToSettings: () -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onLogout: () -> Unit,
    useLocationForWeather: Boolean,
    hasLocationPermission: Boolean,
    onLocationToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(vertical = 8.dp)
    ) {
        // Header Section
        DrawerHeader()

        Spacer(modifier = Modifier.height(16.dp))

        // Navigation Section
        DrawerSection(
            title = stringResource(R.string.navigation),
            content = {
                NavigationItem(
                    icon = Icons.Default.Home,
                    label = stringResource(R.string.home),
                    isSelected = true,
                    onClick =  onNavigateToHome
                )

                NavigationItem(
                    icon = Icons.Filled.History,
                    label = stringResource(R.string.weather_history),
                    isSelected = false,
                    onClick = onNavigateToHistory
                )
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Preferences Section
        DrawerSection(
            title = stringResource(R.string.preferences),
            content = {
                NavigationItem(
                    icon = Icons.Default.Settings,
                    label = stringResource(R.string.settings),
                    isSelected = false,
                    onClick = onNavigateToSettings
                )
                
                // Location preference toggle
                LocationPreferenceItem(
                    useLocation = useLocationForWeather,
                    hasPermission = hasLocationPermission,
                    onToggle = onLocationToggle
                )
            }
        )

        // Push logout to bottom
        Spacer(modifier = Modifier.weight(1f))

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 24.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Logout Section
        NavigationDrawerItem(
            icon = {
                Icon(
                    Icons.Filled.Logout,
                    contentDescription = stringResource(R.string.sign_out_content_desc),
                    tint = MaterialTheme.colorScheme.error
                )
            },
            label = {
                Text(
                    stringResource(R.string.sign_out),
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Medium
                )
            },
            selected = false,
            onClick = onLogout,
            modifier = Modifier.padding(horizontal = 12.dp),
            colors = NavigationDrawerItemDefaults.colors(
                unselectedIconColor = MaterialTheme.colorScheme.error,
                unselectedTextColor = MaterialTheme.colorScheme.error
            )
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun DrawerHeader() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(20.dp)
            ) {
                Surface(
                    modifier = Modifier.size(64.dp),
                    shape = CircleShape
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.WbCloudy,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = stringResource(R.string.weather_app),
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = stringResource(R.string.your_daily_weather_companion),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun DrawerSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column {
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 28.dp, vertical = 8.dp)
        )

        content()

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
        )
    }
}

@Composable
private fun NavigationItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        icon = {
            Icon(
                icon,
                contentDescription = label,
                modifier = Modifier.size(22.dp)
            )
        },
        label = {
            Text(
                text = label,
                fontSize = 15.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
            )
        },
        selected = isSelected,
        onClick = onClick,
        modifier = Modifier.padding(horizontal = 12.dp),
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurface
        )
    )
}

@Composable
private fun WeatherContent(
    state: WeatherState,
    onRetry: () -> Unit
) {
    when {
        state.isLoading -> {
            LoadingContent()
        }

        state.error != null -> {
            ErrorContent(
                error = state.error,
                onRetry = onRetry
            )
        }

        state.currentWeather != null -> {
            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + slideInVertically()
            ) {
                WeatherSuccessContent(
                    weather = state.currentWeather,
                    forecast = state.forecast
                )
            }
        }

        else -> {
            EmptyContent()
        }
    }
}

@Composable
private fun LoadingContent() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .height(400.dp),
        contentAlignment = Alignment.Center
    ) {
        WeatherLoadingState(
            message = stringResource(R.string.loading_weather_data)
        )
    }
}

@Composable
private fun EmptyContent() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .height(400.dp),
        contentAlignment = Alignment.Center
    ) {
        WeatherEmptyState(
            icon = Icons.Filled.Cloud,
            title = stringResource(R.string.no_weather_data_available),
            description = stringResource(R.string.try_refreshing_or_check_connection)
        )
    }
}

@Composable
private fun LocationPreferenceItem(
    useLocation: Boolean,
    hasPermission: Boolean,
    onToggle: (Boolean) -> Unit
) {
    NavigationDrawerItem(
        icon = {
            Icon(
                Icons.Default.LocationOn,
                contentDescription = stringResource(R.string.use_location),
                modifier = Modifier.size(22.dp)
            )
        },
        label = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.use_location),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
                Switch(
                    checked = useLocation,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.primary,
                        checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                        uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            }
        },
        selected = false,
        onClick = { onToggle(!useLocation) },
        modifier = Modifier.padding(horizontal = 12.dp),
        colors = NavigationDrawerItemDefaults.colors(
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurface
        )
    )
}

@Composable
private fun WeatherSuccessContent(
    weather: WeatherResponse,
    forecast: ForecastResponse?
) {
    Column {
        WeatherMainContent(weather = weather)
        forecast?.let {
            ForecastContent(forecast = it)
        }
    }
}

@Composable
private fun WeatherMainContent(weather: WeatherResponse) {
    Column(
        modifier = Modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        WeatherMainCard(weather = weather)

        Spacer(modifier = Modifier.height(16.dp))

        WeatherTitle(
            text = stringResource(R.string.weather_details),
            modifier = Modifier.padding(bottom = Spacing.md).fillMaxWidth().align(alignment = Alignment.Start))

        WeatherDetailsGrid(weather = weather)

        Spacer(modifier = Modifier.height(16.dp))

        SunTimesCard(weather = weather)
    }
}