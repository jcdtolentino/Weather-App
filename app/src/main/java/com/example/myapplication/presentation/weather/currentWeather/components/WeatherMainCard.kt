package com.example.myapplication.presentation.weather.currentWeather.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import com.example.myapplication.R
import com.example.myapplication.data.model.Weather
import com.example.myapplication.data.model.WeatherResponse
import com.example.myapplication.presentation.components.atoms.TemperatureText
import com.example.myapplication.presentation.components.atoms.WeatherDescriptionText
import com.example.myapplication.presentation.components.atoms.WeatherIcon
import com.example.myapplication.presentation.components.atoms.WeatherLabel
import com.example.myapplication.presentation.components.atoms.WeatherBody
import com.example.myapplication.ui.theme.IconSize
import com.example.myapplication.ui.theme.Padding
import com.example.myapplication.ui.theme.Spacing
import com.example.myapplication.ui.theme.TemperatureCool
import com.example.myapplication.ui.theme.TemperatureWarm
import com.example.myapplication.util.getTemperatureIconColor
import kotlin.math.roundToInt

@Composable
fun WeatherMainCard(weather: WeatherResponse) {
    val temperatureColor by animateColorAsState(
        targetValue = getTemperatureIconColor(weather.weather.firstOrNull()?.main.orEmpty()).second,
        animationSpec = tween(1000, easing = FastOutSlowInEasing),
        label = "temp_color"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
    ) {
        Column(
            modifier = Modifier.padding(Padding.card),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val weatherData = weather.weather.firstOrNull()

            weatherData?.let {
                WeatherDescriptionText(
                    description = it.description,
                    modifier = Modifier.padding(top = Spacing.xs),
                    style = MaterialTheme.typography.titleLarge
                )
            }
            Spacer(modifier = Modifier.height(Spacing.md))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                TemperatureDisplay(weather)
                Spacer(modifier = Modifier.width(Spacing.sm))
                WeatherIcon(weatherData, temperatureColor)
            }

            Spacer(modifier = Modifier.height(Spacing.sm))

            WeatherBody(
                text = stringResource(R.string.feels_like, weather.main.feels_like.roundToInt()),
            )

            Spacer(modifier = Modifier.height(Spacing.lg))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                TemperatureChip(
                    label = stringResource(R.string.max),
                    value = "${weather.main.temp_max.roundToInt()}°",
                    icon = Icons.Default.KeyboardArrowUp,
                    color = TemperatureWarm
                )

                TemperatureChip(
                    label = stringResource(R.string.min),
                    value = "${weather.main.temp_min.roundToInt()}°",
                    icon = Icons.Default.KeyboardArrowDown,
                    color = TemperatureCool
                )
            }
        }
    }
}

@Composable
private fun WeatherIcon(weatherData: Weather?, temperatureColor: Color) {
    val infiniteTransition = rememberInfiniteTransition(label = "weather_icon")

    val iconScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "icon_scale"
    )

    val rotation by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "icon_rotation"
    )

    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    Box(
        modifier = Modifier
            .size(IconSize.xlarge)
            .clip(CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(IconSize.xlarge)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            temperatureColor.copy(alpha = glowAlpha),
                            temperatureColor.copy(alpha = glowAlpha * 0.5f),
                            Color.Transparent
                        )
                    )
                )
        )

        weatherData?.let {
            WeatherIcon(
                weather = it,
                modifier = Modifier
                    .scale(iconScale)
                    .rotate(rotation),
                size = IconSize.large,
                animated = true,
                tint = temperatureColor
            )
        }
    }
}

@Composable
private fun TemperatureDisplay(
    weather: WeatherResponse,
    temperatureColor: Color = MaterialTheme.colorScheme.primary
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.Center
    ) {
        TemperatureText(
            temperature = weather.main.temp,
            color = temperatureColor,
        )
    }
}

@Composable
fun TemperatureChip(
    label: String,
    value: String,
    icon: ImageVector,
    color: Color
) {
    val infiniteTransition = rememberInfiniteTransition(label = "chip_animation")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Surface(
        color = color.copy(alpha = pulseAlpha),
        shape = MaterialTheme.shapes.small,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(IconSize.small)
            )
            Spacer(modifier = Modifier.width(Spacing.xs))
            WeatherLabel(
                text = label,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(Spacing.sm))
            Text(
                text = value,
                color = color,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}
