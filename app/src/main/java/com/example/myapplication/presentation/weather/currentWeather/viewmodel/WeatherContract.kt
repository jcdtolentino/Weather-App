package com.example.myapplication.presentation.weather.currentWeather.viewmodel

import com.example.myapplication.data.model.ForecastResponse
import com.example.myapplication.data.model.WeatherHistory
import com.example.myapplication.data.model.WeatherResponse
import com.example.myapplication.presentation.baseViewModel.UiEffect
import com.example.myapplication.presentation.baseViewModel.UiIntent
import com.example.myapplication.presentation.baseViewModel.UiState

sealed class WeatherIntent : UiIntent {
    data class LoadCurrentWeather(val city: String) : WeatherIntent()
    object RefreshWeather : WeatherIntent()
    object RequestLocationPermission : WeatherIntent()
    data class LoadCurrentWeatherByLocation(val latitude: Double, val longitude: Double) : WeatherIntent()
    data class LoadCurrentWeatherByCity(val cityName: String) : WeatherIntent()
    data class LoadWeatherByCity(val cityName: String) : WeatherIntent()
    data class LoadForecastByLocation(val latitude: Double, val longitude: Double) : WeatherIntent()
    data class LoadForecastByCity(val cityName: String) : WeatherIntent()
}

data class WeatherState(
    val city: String? = "",
    val isLoading: Boolean = false,
    val currentWeather: WeatherResponse? = null,
    val forecast: ForecastResponse? = null,
    val weatherHistory: List<WeatherHistory> = emptyList(),
    val error: String? = null,
    val hasLocationPermission: Boolean = false
) : UiState

sealed class WeatherEffect : UiEffect {
    data class ShowError(val message: String) : WeatherEffect()
    object RequestLocationPermission : WeatherEffect()
    data class ShowToast(val message: String) : WeatherEffect()
}
