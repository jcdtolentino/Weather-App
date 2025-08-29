package com.example.myapplication.presentation.weather.currentWeather.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.R
import com.example.myapplication.data.model.WeatherResponse
import com.example.myapplication.presentation.components.atoms.WeatherCard
import com.example.myapplication.presentation.components.atoms.WeatherLabel
import com.example.myapplication.ui.theme.CloudWhite
import com.example.myapplication.ui.theme.IconSize
import com.example.myapplication.ui.theme.NightBlue
import com.example.myapplication.ui.theme.Padding
import com.example.myapplication.ui.theme.Spacing
import com.example.myapplication.ui.theme.SunriseEnd
import com.example.myapplication.ui.theme.SunriseStart
import com.example.myapplication.util.formatTime
import kotlin.math.roundToInt

data class WeatherDetail(
    val icon: ImageVector,
    val label: String,
    val value: String,
    val color: Color,
    val animationDelay: Int = 0
)

@Composable
fun WeatherDetailsGrid(weather: WeatherResponse) {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp

    val details = listOf(
        WeatherDetail(
            icon = Icons.Default.WaterDrop,
            label = stringResource(R.string.humidity),
            value = "${weather.main.humidity}%",
            color = MaterialTheme.colorScheme.tertiary,
            animationDelay = 0
        ),
        WeatherDetail(
            icon = Icons.Default.Air,
            label = stringResource(R.string.wind_speed),
            value = "${weather.wind.speed} m/s",
            color = MaterialTheme.colorScheme.primary,
            animationDelay = 100
        ),
        WeatherDetail(
            icon = Icons.Default.Compress,
            label = stringResource(R.string.pressure),
            value = "${weather.main.pressure} hPa",
            color = MaterialTheme.colorScheme.secondary,
            animationDelay = 200
        ),
        WeatherDetail(
            icon = Icons.Default.Visibility,
            label = stringResource(R.string.visibility),
            value = "${(weather.visibility / 1000)} km",
            color = MaterialTheme.colorScheme.primary,
            animationDelay = 300
        ),
        WeatherDetail(
            icon = Icons.Default.Thermostat,
            label = stringResource(R.string.feels_like_label),
            value = "${weather.main.feels_like.roundToInt()}°C",
            color = MaterialTheme.colorScheme.error,
            animationDelay = 400
        ),
        WeatherDetail(
            icon = Icons.Default.WaterDrop,
            label = stringResource(R.string.clouds),
            value = "${weather.clouds.all}%",
            color = MaterialTheme.colorScheme.tertiary,
            animationDelay = 500
        )
    )

    val columns = if (screenWidth < 400.dp) 2 else 3

    WeatherCard(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        Column(
            modifier = Modifier.padding(Padding.card)
        ) {

            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                modifier = Modifier.height((details.size / columns * 100).dp)
            ) {
                items(details) { detail ->
                    WeatherDetailItem(
                        detail = detail,
                        modifier = Modifier.animateContentSize()
                    )
                }
            }
        }
    }
}

@Composable
fun WeatherDetailItem(
    detail: WeatherDetail,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(
        targetValue = 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "rotation"
    )
    Column(
        modifier = modifier
            .padding(Spacing.sm)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(IconSize.large),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = detail.icon,
                contentDescription = detail.label,
                tint = detail.color,
                modifier = Modifier
                    .size(IconSize.medium)
                    .rotate(rotation)
            )
        }

        Spacer(modifier = Modifier.height(Spacing.xs))

        WeatherLabel(
            text = detail.label,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = detail.value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun SunTimesCard(weather: WeatherResponse) {
    val sunriseRotation by animateFloatAsState(
        targetValue = 15f,
        animationSpec = tween(1000),
        label = "sunrise_rotation"
    )

    val sunsetRotation by animateFloatAsState(
        targetValue = -15f,
        animationSpec = tween(1000),
        label = "sunset_rotation"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = MaterialTheme.shapes.large,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Padding.card),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SunTimeItem(
                    isSunrise = true,
                    icon = Icons.Default.WbSunny,
                    label = stringResource(R.string.sunrise),
                    time = formatTime(weather.sys.sunrise),
                    rotation = sunriseRotation,
                    modifier = Modifier.weight(1f)
                )

                SunTimeItem(
                    icon = Icons.Default.Nightlight,
                    label = stringResource(R.string.sunset),
                    time = formatTime(weather.sys.sunset),
                    rotation = sunsetRotation,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SunTimeItem(
    modifier: Modifier = Modifier,
    isSunrise: Boolean = false,
    icon: ImageVector,
    label: String,
    time: String,
    rotation: Float,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSunrise) {
                SunriseStart
            } else NightBlue,
            modifier = Modifier
                .size(IconSize.large)
                .rotate(rotation)
        )

        Spacer(modifier = Modifier.height(Spacing.xs))

        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
        )

        Text(
            text = time,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
    }
}
