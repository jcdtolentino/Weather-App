package com.example.myapplication.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import java.util.Date

@Entity(tableName = "weather_history")
@TypeConverters(DateConverter::class)
data class WeatherHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val city: String,
    val country: String,
    val temperature: Double,
    val description: String,
    val icon: String,
    val sunrise: Long,
    val sunset: Long,
    val timestamp: Date = Date(),
    val userId: String
)

class DateConverter {
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
}

fun WeatherResponse.toWeatherHistory(userId: String): WeatherHistory {
    return WeatherHistory(
        city = name,
        country = sys.country,
        temperature = main.temp, // Already in Celsius from API (units=metric)
        description = weather.firstOrNull()?.description ?: "",
        icon = weather.firstOrNull()?.icon ?: "",
        sunrise = sys.sunrise,
        sunset = sys.sunset,
        userId = userId
    )
}
