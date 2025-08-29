package com.example.myapplication.presentation.components.atoms

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.example.myapplication.R
import com.example.myapplication.data.model.Weather
import com.example.myapplication.ui.theme.IconSize
import com.example.myapplication.util.getTemperatureIconColor

@Composable
fun WeatherIcon(
    weather: Weather,
    modifier: Modifier = Modifier,
    size: Dp = IconSize.large,
    animated: Boolean = false,
    tint: Color? = null
) {
    val (icon, defaultColor) = getTemperatureIconColor(weather.main)
    val contentDescription = weather.description
    
    if (animated) {
        AnimatedWeatherIcon(
            icon = icon,
            modifier = modifier.size(size),
            tint = tint ?: defaultColor,
            contentDescription = contentDescription
        )
    } else {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = modifier
                .size(size)
                .semantics { this.contentDescription = contentDescription },
            tint = tint ?: defaultColor
        )
    }
}

@Composable
fun AnimatedWeatherIcon(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    contentDescription: String
) {
    val infiniteTransition = rememberInfiniteTransition(label = "weather_animation")
    
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    
    val rotation by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rotation"
    )
    
    Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        modifier = modifier
            .scale(scale)
            .rotate(rotation)
            .semantics { this.contentDescription = contentDescription },
        tint = tint
    )
}

@Composable
fun SimpleWeatherIcon(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = IconSize.medium,
    tint: Color = LocalContentColor.current,
    contentDescription: String? = null
) {
    Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        modifier = modifier.size(size),
        tint = tint
    )
}

@Composable
fun TemperatureIcon(
    temperature: Double,
    modifier: Modifier = Modifier,
    size: Dp = IconSize.small
) {
    val color = when {
        temperature > 30 -> MaterialTheme.colorScheme.error
        temperature > 20 -> MaterialTheme.colorScheme.tertiary
        temperature > 10 -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.secondary
    }
    
    Icon(
        imageVector = Icons.Default.WbSunny,
        contentDescription = stringResource(R.string.temperature_icon_content_desc, temperature.toInt()),
        modifier = modifier.size(size),
        tint = color
    )
}
