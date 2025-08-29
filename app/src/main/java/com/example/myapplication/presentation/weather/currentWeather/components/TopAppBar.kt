package com.example.myapplication.presentation.weather.currentWeather.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import com.example.myapplication.R
import com.example.myapplication.util.WeatherIconHelper
import com.example.myapplication.util.formatTime
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherTopBar(
    cityName: String?,
    temperature: Double? = null,
    weatherDescription: String? = null,
    weatherMain: String? = null,
    weatherIcon: String? = null,
    lastUpdateTime: Long? = null,
    isRefreshing: Boolean = false,
    onMenuClick: () -> Unit,
    onSearchClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onLocationClick: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    
    val infiniteTransition = rememberInfiniteTransition()
    val refreshRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )
    
    val locationPulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500),
            repeatMode = RepeatMode.Reverse
        )
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
            ),
        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = when(weatherMain) {
                            "Clear" -> listOf(
                                Color(0xFF4FC3F7),
                                Color(0xFF29B6F6)
                            )
                            "Rain", "Drizzle" -> listOf(
                                Color(0xFF616161),
                                Color(0xFF424242)
                            )
                            "Clouds" -> listOf(
                                Color(0xFF90A4AE),
                                Color(0xFF607D8B)
                            )
                            "Snow" -> listOf(
                                Color(0xFFE1F5FE),
                                Color(0xFFB3E5FC)
                            )
                            "Thunderstorm" -> listOf(
                                Color(0xFF37474F),
                                Color(0xFF263238)
                            )
                            else -> listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                            )
                        }
                    )
                )
        ) {
            Column {
                TopAppBar(
                    modifier = Modifier.fillMaxWidth(),
                    title = { },
                    navigationIcon = {
                        AnimatedIconButton(
                            onClick = onMenuClick,
                            icon = Icons.Default.Menu,
                            contentDescription = stringResource(R.string.menu)
                        )
                    },
                    actions = {
                        AnimatedIconButton(
                            onClick = onLocationClick,
                            icon = Icons.Default.MyLocation,
                            contentDescription = stringResource(R.string.current_location),
                            modifier = Modifier.scale(locationPulse)
                        )
                        AnimatedIconButton(
                            onClick = onRefreshClick,
                            icon = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.refresh),
                            modifier = if (isRefreshing) Modifier.rotate(refreshRotation) else Modifier
                        )
                        AnimatedIconButton(
                            onClick = onSearchClick,
                            icon = Icons.Default.Search,
                            contentDescription = stringResource(R.string.search)
                        )
                        AnimatedIconButton(
                            onClick = { expanded = !expanded },
                            icon = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = stringResource(R.string.expand)
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        navigationIconContentColor = Color.White,
                        actionIconContentColor = Color.White
                    )
                )
                
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn() + slideInVertically(),
                    exit = fadeOut() + slideOutVertically()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = cityName ?: stringResource(R.string.select_location),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        
                        if (temperature != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "${temperature.toInt()}",
                                    color = Color.White,
                                    fontSize = 48.sp,
                                    fontWeight = FontWeight.Light
                                )
                                Text(
                                    text = "°C",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Light,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                        }
                        
                        if (weatherDescription != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(vertical = 4.dp)
                            ) {
                                val icon = weatherMain?.let { main ->
                                    weatherIcon?.let { icon ->
                                        WeatherIconHelper.getWeatherIcon(main, icon)
                                    }
                                } ?: Icons.Default.Cloud
                                
                                Icon(
                                    imageVector = icon,
                                    contentDescription = weatherDescription,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = weatherDescription.replaceFirstChar { it.uppercase() },
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 16.sp
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
                
                AnimatedVisibility(
                    visible = expanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            thickness = DividerDefaults.Thickness, color = Color.White.copy(alpha = 0.3f)
                        )
                        
                        if (lastUpdateTime != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Default.Update,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.last_updated, formatTime(lastUpdateTime)),
                                    color = Color.White.copy(alpha = 0.7f),
                                    fontSize = 12.sp
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimatedIconButton(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    var pressed by remember { mutableStateOf(false) }
    
    IconButton(
        onClick = {
            pressed = true
            onClick()
        },
        modifier = modifier
            .clip(CircleShape)
            .graphicsLayer {
                scaleX = if (pressed) 0.9f else 1f
                scaleY = if (pressed) 0.9f else 1f
            }
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(24.dp)
        )
    }
    
    LaunchedEffect(pressed) {
        if (pressed) {
            delay(100)
            pressed = false
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WeatherTopBarPreview() {
    MaterialTheme {
        WeatherTopBar(
            cityName = "San Francisco",
            temperature = 22.5,
            weatherDescription = "clear sky",
            weatherMain = "Clear",
            weatherIcon = "01d",
            lastUpdateTime = System.currentTimeMillis() / 1000,
            isRefreshing = false,
            onMenuClick = {},
            onSearchClick = {},
            onRefreshClick = {},
            onLocationClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Rainy Weather")
@Composable
fun WeatherTopBarRainyPreview() {
    MaterialTheme {
        WeatherTopBar(
            cityName = "London",
            temperature = 15.3,
            weatherDescription = "light rain",
            weatherMain = "Rain",
            weatherIcon = "10d",
            lastUpdateTime = System.currentTimeMillis() / 1000,
            isRefreshing = false,
            onMenuClick = {},
            onSearchClick = {},
            onRefreshClick = {},
            onLocationClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Expanded View")
@Composable
fun WeatherTopBarExpandedPreview() {
    MaterialTheme {
        WeatherTopBar(
            cityName = "New York",
            temperature = 18.0,
            weatherDescription = "cloudy",
            weatherMain = "Clouds",
            weatherIcon = "03d",
            lastUpdateTime = System.currentTimeMillis() / 1000,
            isRefreshing = true,
            onMenuClick = {},
            onSearchClick = {},
            onRefreshClick = {},
            onLocationClick = {}
        )
    }
}
