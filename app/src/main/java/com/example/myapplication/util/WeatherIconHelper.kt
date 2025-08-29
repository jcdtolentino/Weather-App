package com.example.myapplication.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Dehaze
import androidx.compose.material.icons.filled.FilterDrama
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.Tornado
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.ui.graphics.vector.ImageVector
import java.util.Calendar

object WeatherIconHelper {
    private val weatherIconMap = mapOf(
        "rain" to Icons.Filled.WaterDrop,
        "drizzle" to Icons.Filled.Grain,
        "snow" to Icons.Filled.AcUnit,
        "thunderstorm" to Icons.Filled.Thunderstorm,
        "mist" to Icons.Filled.Dehaze,
        "fog" to Icons.Filled.Dehaze,
        "smoke" to Icons.Filled.Air,
        "haze" to Icons.Filled.Air,
        "dust" to Icons.Filled.Air,
        "sand" to Icons.Filled.Air,
        "ash" to Icons.Filled.FilterDrama,
        "squall" to Icons.Filled.Tornado,
        "tornado" to Icons.Filled.Tornado
    )
    
    fun getWeatherIcon(weatherMain: String, weatherIcon: String): ImageVector {
        val weatherKey = weatherMain.lowercase()
        
        return weatherIconMap[weatherKey] ?: when (weatherKey) {
            "clear" -> {
                // Only apply time-based logic for clear/sunny weather
                if (isAfter6PM()) {
                    Icons.Filled.NightsStay
                } else {
                    Icons.Filled.WbSunny
                }
            }
            "clouds" -> if (weatherIcon.contains("02")) Icons.Filled.WbCloudy else Icons.Filled.Cloud
            else -> Icons.Filled.WbSunny // Default to sun icon for unknown weather
        }
    }
    
    fun getWeatherIconDescription(weatherMain: String, weatherIcon: String): String {
        return when (weatherMain.lowercase()) {
            "clear" -> if (isAfter6PM()) "Clear Night" else "Sunny"
            "rain", "drizzle" -> "Rainy"
            "clouds" -> "Cloudy"
            "snow" -> "Snowy"
            "thunderstorm" -> "Thunderstorm"
            "mist", "smoke", "haze", "dust", "fog", "sand", "ash", "squall", "tornado" -> "Foggy"
            else -> "Weather"
        }
    }
    
    private fun isAfter6PM(): Boolean {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        return hour >= 18 || hour < 6
    }
}

