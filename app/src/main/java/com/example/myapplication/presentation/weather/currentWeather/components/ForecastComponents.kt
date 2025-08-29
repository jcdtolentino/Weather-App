package com.example.myapplication.presentation.weather.currentWeather.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.myapplication.R
import com.example.myapplication.data.model.ForecastItem
import com.example.myapplication.data.model.ForecastResponse
import com.example.myapplication.data.model.Weather
import com.example.myapplication.presentation.components.atoms.WeatherCaption
import com.example.myapplication.presentation.components.atoms.WeatherHeadline
import com.example.myapplication.presentation.components.atoms.WeatherIcon
import com.example.myapplication.presentation.components.atoms.WeatherLabel
import com.example.myapplication.ui.theme.Elevation
import com.example.myapplication.ui.theme.IconSize
import com.example.myapplication.ui.theme.Padding
import com.example.myapplication.ui.theme.RainyBlue
import com.example.myapplication.ui.theme.Spacing
import com.example.myapplication.ui.theme.TemperatureCold
import com.example.myapplication.ui.theme.TemperatureCool
import com.example.myapplication.ui.theme.TemperatureHot
import com.example.myapplication.ui.theme.TemperatureMild
import com.example.myapplication.ui.theme.TemperatureWarm
import com.example.myapplication.util.getTemperatureIconColor
import com.example.myapplication.util.getTemperatureTextColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ForecastContent(forecast: ForecastResponse) {
    Column(
        modifier = Modifier
            .padding(horizontal = Spacing.md)
            .animateContentSize()
    ) {
        DailyForecastSection(forecast)
        
        Spacer(modifier = Modifier.height(Spacing.lg))
        
        HourlyForecastSection(forecast)
        
        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
private fun DailyForecastSection(forecast: ForecastResponse) {
    Column {
        WeatherHeadline(
            text = stringResource(R.string.five_day_forecast),
            modifier = Modifier.padding(vertical = Spacing.sm)
        )
        
        val dailyForecasts = remember(forecast) {
            forecast.list
                .groupBy { item ->
                    SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        .format(Date(item.dt * 1000))
                }
                .mapValues { entry ->
                    entry.value.maxByOrNull { it.main.temp_max }
                }
                .filterValues { it != null }
                .toList()
                .take(5)
        }
        
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            contentPadding = PaddingValues(vertical = Spacing.sm)
        ) {
            itemsIndexed(dailyForecasts) { index, (date, forecastItem) ->
                forecastItem?.let {
                    ForecastCard(
                        forecast = it,
                        displayType = ForecastDisplayType.Daily(date),
                        animationDelay = index * 50
                    )
                }
            }
        }
    }
}

@Composable
private fun HourlyForecastSection(forecast: ForecastResponse) {
    Column {
        WeatherHeadline(
            text = stringResource(R.string.hourly_forecast),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(vertical = Spacing.sm)
        )
        
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            contentPadding = PaddingValues(vertical = Spacing.sm, horizontal = Spacing.xs)
        ) {
            itemsIndexed(forecast.list.take(12)) { index, item ->
                ForecastCard(
                    forecast = item,
                    displayType = ForecastDisplayType.Hourly,
                    animationDelay = index * 30
                )
            }
        }
    }
}

sealed class ForecastDisplayType {
    data class Daily(val date: String) : ForecastDisplayType()
    object Hourly : ForecastDisplayType()
}

@Composable
fun ForecastCard(
    modifier: Modifier = Modifier,
    forecast: ForecastItem,
    displayType: ForecastDisplayType,
    animationDelay: Int = 0,
) {
    val isDaily = displayType is ForecastDisplayType.Daily
    var isSelected by remember { mutableStateOf(false) }
    
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale"
    )
    
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        animationSpec = tween(300),
        label = "background"
    )
    
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(animationDelay.toLong())
    }
    
    Card(
        modifier = modifier
            .width(if (isDaily) 140.dp else 100.dp)
            .height(if (isDaily) 180.dp else 140.dp)
            .scale(scale),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(Padding.card),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            TimeDisplay(
                displayType = displayType,
                timestamp = forecast.dt
            )
            
            WeatherIconSection(
                weather = forecast.weather.firstOrNull(),
                isCompact = !isDaily
            )
            
            TemperatureDisplay(
                forecast = forecast,
                displayType = displayType
            )
            
            AdditionalInfo(
                forecast = forecast,
                displayType = displayType
            )
        }
    }
}

@Composable
private fun TimeDisplay(
    displayType: ForecastDisplayType,
    timestamp: Long
) {
    val text = when (displayType) {
        is ForecastDisplayType.Daily -> {
            SimpleDateFormat("EEE", Locale.getDefault())
                .format(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(displayType.date)!!)
        }
        ForecastDisplayType.Hourly -> {
            SimpleDateFormat("HH:mm", Locale.getDefault())
                .format(Date(timestamp * 1000))
        }
    }
    
    WeatherLabel(
        text = text,
        style = if (displayType is ForecastDisplayType.Daily) {
            MaterialTheme.typography.titleMedium
        } else {
            MaterialTheme.typography.labelLarge
        },
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
private fun WeatherIconSection(
    weather: Weather?,
    isCompact: Boolean
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        weather?.let {
            WeatherIcon(
                weather = it,
                size = if (isCompact) IconSize.large else IconSize.xlarge,
                animated = false,
                tint = getTemperatureIconColor(it.main).second
            )
            
            if (!isCompact) {
                Spacer(modifier = Modifier.height(Spacing.xs))
                WeatherCaption(
                    text = it.main,
                    textAlign = TextAlign.Center
                )
            }
        } ?: Icon(
            imageVector = Icons.Default.Cloud,
            contentDescription = "Weather",
            modifier = Modifier.size(if (isCompact) IconSize.large else IconSize.xlarge),
            tint = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun TemperatureDisplay(
    forecast: ForecastItem,
    displayType: ForecastDisplayType
) {
    when (displayType) {
        is ForecastDisplayType.Daily -> {
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "${forecast.main.temp_max.roundToInt()}°",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = getTemperatureTextColor(forecast.main.temp_max)
                )
                Text(
                    text = "${forecast.main.temp_min.roundToInt()}°",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        ForecastDisplayType.Hourly -> {
            Text(
                text = "${forecast.main.temp.roundToInt()}°",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = getTemperatureTextColor(forecast.main.temp)
            )
        }
    }
}

@Composable
private fun AdditionalInfo(
    forecast: ForecastItem,
    displayType: ForecastDisplayType
) {
    when (displayType) {
        is ForecastDisplayType.Daily -> {
            WeatherCaption(
                text = "Feels ${forecast.main.feels_like.roundToInt()}°",
                textAlign = TextAlign.Center
            )
        }
        ForecastDisplayType.Hourly -> {
            if (forecast.pop > 0) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(top = Spacing.xs)
                ) {
                    Icon(
                        imageVector = Icons.Default.WaterDrop,
                        contentDescription = stringResource(R.string.precipitation),
                        modifier = Modifier.size(IconSize.small),
                        tint = RainyBlue
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    WeatherCaption(
                        text = "${(forecast.pop * 100).toInt()}%",
                        color = RainyBlue
                    )
                }
            } else {
                WeatherCaption(
                    text = "${forecast.main.humidity}% RH",
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}


