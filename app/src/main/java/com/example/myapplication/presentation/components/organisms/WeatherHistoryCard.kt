package com.example.myapplication.presentation.components.organisms

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.model.WeatherHistory
import com.example.myapplication.presentation.components.atoms.WeatherCard
import com.example.myapplication.presentation.components.molecules.LocationHeader
import com.example.myapplication.presentation.components.molecules.SunriseSunsetInfo
import com.example.myapplication.presentation.components.molecules.TemperatureWithTimestamp

@Composable
fun WeatherHistoryCard(
    weather: WeatherHistory,
    modifier: Modifier = Modifier
) {
    WeatherCard(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                LocationHeader(
                    city = weather.city,
                    country = weather.country,
                    description = weather.description,
                    modifier = Modifier.weight(1f)
                )
                
                TemperatureWithTimestamp(
                    temperature = weather.temperature,
                    timestamp = weather.timestamp
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            SunriseSunsetInfo(
                sunrise = weather.sunrise,
                sunset = weather.sunset
            )
        }
    }
}
