package com.example.myapplication.data.api

import com.example.myapplication.BuildConfig
import com.example.myapplication.data.model.ForecastResponse
import com.example.myapplication.data.model.GeocodingResponse
import com.example.myapplication.data.model.WeatherResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {
    @GET("data/2.5/weather")
    suspend fun getCurrentWeather(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("units") units: String = "metric",
        @Query("appid") apiKey: String = BuildConfig.WEATHER_API_KEY
    ): Response<WeatherResponse>
    
    @GET("data/2.5/weather")
    suspend fun getCurrentWeatherByCity(
        @Query("q") cityName: String,
        @Query("units") units: String = "metric",
        @Query("appid") apiKey: String = BuildConfig.WEATHER_API_KEY
    ): Response<WeatherResponse>
    
    @GET("data/2.5/forecast")
    suspend fun getForecast(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("units") units: String = "metric",
        @Query("appid") apiKey: String = BuildConfig.WEATHER_API_KEY
    ): Response<ForecastResponse>
    
    @GET("data/2.5/forecast")
    suspend fun getForecastByCity(
        @Query("q") cityName: String,
        @Query("units") units: String = "metric",
        @Query("appid") apiKey: String = BuildConfig.WEATHER_API_KEY
    ): Response<ForecastResponse>
    
    @GET("geo/1.0/direct")
    suspend fun getLocationByCity(
        @Query("q") cityName: String,
        @Query("limit") limit: Int = 5,
        @Query("appid") apiKey: String = BuildConfig.WEATHER_API_KEY
    ): Response<List<GeocodingResponse>>
    
    @GET("geo/1.0/zip")
    suspend fun getLocationByZip(
        @Query("zip") zipCode: String,
        @Query("appid") apiKey: String = BuildConfig.WEATHER_API_KEY
    ): Response<GeocodingResponse>
}

object WeatherApiConstants {
    const val BASE_URL = "https://api.openweathermap.org/"
}
