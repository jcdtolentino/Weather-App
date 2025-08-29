package com.example.myapplication.data.repository

import com.example.myapplication.data.api.WeatherApiService
import com.example.myapplication.data.dao.WeatherHistoryDao
import com.example.myapplication.data.model.ForecastResponse
import com.example.myapplication.data.model.WeatherHistory
import com.example.myapplication.data.model.WeatherResponse
import com.example.myapplication.data.model.toWeatherHistory
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherRepository @Inject constructor(
    private val weatherApiService: WeatherApiService,
    private val weatherHistoryDao: WeatherHistoryDao
) {
    suspend fun getCurrentWeather(latitude: Double, longitude: Double): Result<WeatherResponse> {
        return try {
            val response = weatherApiService.getCurrentWeather(
                latitude = latitude,
                longitude = longitude
            )
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch weather data: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getCurrentWeatherByCity(cityName: String): Result<WeatherResponse> {
        return try {
            val response = weatherApiService.getCurrentWeatherByCity(
                cityName = cityName
            )
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch weather data: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun saveWeatherToHistory(weatherResponse: WeatherResponse, userId: String) {
        try {
            val weatherHistory = weatherResponse.toWeatherHistory(userId)
            weatherHistoryDao.insertWeatherHistory(weatherHistory)
        } catch (e: Exception) {
            // Log error but don't fail the main operation
        }
    }
    
    fun getWeatherHistory(userId: String): Flow<List<WeatherHistory>> {
        return weatherHistoryDao.getWeatherHistoryByUser(userId)
    }
    
    suspend fun clearWeatherHistory(userId: String) {
        weatherHistoryDao.clearHistoryForUser(userId)
    }
    
    suspend fun getForecast(latitude: Double, longitude: Double): Result<ForecastResponse> {
        return try {
            val response = weatherApiService.getForecast(
                latitude = latitude,
                longitude = longitude
            )
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch forecast data: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getForecastByCity(cityName: String): Result<ForecastResponse> {
        return try {
            val response = weatherApiService.getForecastByCity(
                cityName = cityName
            )
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch forecast data: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
