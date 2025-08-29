package com.example.myapplication.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.myapplication.ui.theme.CloudyGray
import com.example.myapplication.ui.theme.FoggyGray
import com.example.myapplication.ui.theme.NightBlue
import com.example.myapplication.ui.theme.RainyBlue
import com.example.myapplication.ui.theme.SnowyWhite
import com.example.myapplication.ui.theme.StormyDark
import com.example.myapplication.ui.theme.SunnyYellow
import com.example.myapplication.ui.theme.TemperatureCold
import com.example.myapplication.ui.theme.TemperatureCool
import com.example.myapplication.ui.theme.TemperatureHot
import com.example.myapplication.ui.theme.TemperatureMild
import com.example.myapplication.ui.theme.TemperatureWarm
import java.util.Calendar

fun getTemperatureIconColor(weatherMain: String): Pair<ImageVector, Color> {
    return when (weatherMain.lowercase()) {
        "clear" -> {
            // Only apply time-based logic for clear/sunny weather
            if (isAfter6PM()) {
                Icons.Default.NightsStay to NightBlue
            } else {
                Icons.Default.WbSunny to SunnyYellow
            }
        }
        "clouds" -> Icons.Default.Cloud to CloudyGray
        "rain", "drizzle" -> Icons.Default.WaterDrop to RainyBlue
        "thunderstorm" -> Icons.Default.Thunderstorm to StormyDark
        "snow" -> Icons.Default.Grain to SnowyWhite
        "mist", "fog", "haze" -> Icons.Default.CloudQueue to FoggyGray
        else -> Icons.Default.WbCloudy to CloudyGray
    }
}

private fun isAfter6PM(): Boolean {
    val calendar = Calendar.getInstance()
    val hour = calendar.get(Calendar.HOUR_OF_DAY)
    return hour >= 18
}

fun getTemperatureTextColor(temperature: Double): Color {
    return when {
        temperature > 30 -> TemperatureHot
        temperature > 25 -> TemperatureWarm
        temperature > 20 -> TemperatureMild
        temperature > 15 -> TemperatureCool
        else -> TemperatureCold
    }
}