package com.example.myapplication.presentation.weather.currentWeather.viewmodel

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.PreferencesManager
import com.example.myapplication.data.repository.AuthRepository
import com.example.myapplication.data.repository.WeatherRepository
import com.example.myapplication.presentation.baseViewModel.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val weatherRepository: WeatherRepository,
    private val authRepository: AuthRepository,
    val preferencesManager: PreferencesManager
) : BaseViewModel<WeatherIntent, WeatherState, WeatherEffect>() {

    init {
        loadWeatherHistory()
    }

    override fun createInitialState(): WeatherState = WeatherState()

    override fun handleIntent(intent: WeatherIntent) {
        when (intent) {
            WeatherIntent.RefreshWeather -> refreshWeather()
            WeatherIntent.RequestLocationPermission -> requestLocationPermission()
            is WeatherIntent.LoadCurrentWeather -> loadCurrentWeather(intent.city)
            is WeatherIntent.LoadCurrentWeatherByLocation -> loadWeatherByLocation(intent.latitude, intent.longitude)
            is WeatherIntent.LoadCurrentWeatherByCity -> loadWeatherByCity(intent.cityName)
            is WeatherIntent.LoadWeatherByCity -> loadWeatherByCity(intent.cityName)
            is WeatherIntent.LoadForecastByLocation -> loadForecastByLocation(intent.latitude, intent.longitude)
            is WeatherIntent.LoadForecastByCity -> loadForecastByCity(intent.cityName)
        }
    }

    private fun loadCurrentWeather(city: String) {
        viewModelScope.launch {
            loadWeatherByCity(city)
        }
    }

    private fun refreshWeather() {
        setState { copy(isLoading = true, error = null) }
        loadCurrentWeather(createInitialState().city.orEmpty())
    }

    private fun loadWeatherByLocation(latitude: Double, longitude: Double) {
        viewModelScope.launch {
            setState { copy(isLoading = true, error = null) }

            val result = weatherRepository.getCurrentWeather(latitude, longitude)

            result.fold(
                onSuccess = { weather ->
                    setState {
                        copy(
                            isLoading = false,
                            currentWeather = weather,
                            error = null
                        )
                    }

                    // Save to history
                    saveCurrentWeatherToHistory()

                    // Also load forecast
                    loadForecastByLocation(latitude, longitude)

                    sendEffect(WeatherEffect.ShowToast("Weather updated"))
                },
                onFailure = { error ->
                    setState {
                        copy(
                            isLoading = false,
                            error = error.message ?: "Failed to load weather"
                        )
                    }
                    sendEffect(WeatherEffect.ShowError(error.message ?: "Failed to load weather"))
                }
            )
        }
    }
    
    private fun loadWeatherByCity(cityName: String) {
        viewModelScope.launch {
            setState { copy(isLoading = true, error = null) }

            val result = weatherRepository.getCurrentWeatherByCity(cityName)

            result.fold(
                onSuccess = { weather ->
                    setState {
                        copy(
                            isLoading = false,
                            currentWeather = weather,
                            error = null
                        )
                    }

                    // Save to history
                    saveCurrentWeatherToHistory()

                    // Also load forecast
                    loadForecastByCity(cityName)

                    sendEffect(WeatherEffect.ShowToast("Weather updated"))
                },
                onFailure = { error ->
                    setState {
                        copy(
                            isLoading = false,
                            error = error.message ?: "Failed to load weather"
                        )
                    }
                    sendEffect(WeatherEffect.ShowError(error.message ?: "Failed to load weather"))
                }
            )
        }
    }

    private fun loadWeatherHistory() {
        viewModelScope.launch {
            authRepository.currentUser.collect { user ->
                user?.let {
                    weatherRepository.getWeatherHistory(it.id).collect { history ->
                        setState { copy(weatherHistory = history) }
                    }
                }
            }
        }
    }

    private fun requestLocationPermission() {
        sendEffect(WeatherEffect.RequestLocationPermission)
    }
    
    private fun loadForecastByLocation(latitude: Double, longitude: Double) {
        viewModelScope.launch {
            val result = weatherRepository.getForecast(latitude, longitude)
            
            result.fold(
                onSuccess = { forecast ->
                    setState {
                        copy(
                            forecast = forecast
                        )
                    }
                },
                onFailure = { error ->
                    Log.e("WeatherViewModel", "Failed to load forecast: ${error.message}")
                }
            )
        }
    }
    
    private fun loadForecastByCity(cityName: String) {
        viewModelScope.launch {
            val result = weatherRepository.getForecastByCity(cityName)
            
            result.fold(
                onSuccess = { forecast ->
                    setState {
                        copy(
                            forecast = forecast
                        )
                    }
                },
                onFailure = { error ->
                    Log.e("WeatherViewModel", "Failed to load forecast: ${error.message}")
                }
            )
        }
    }
    
    fun saveCurrentWeatherToHistory() {
        viewModelScope.launch {
            val weather = state.value.currentWeather
            val currentUser = authRepository.currentUser.firstOrNull()
            if (weather != null && currentUser != null) {
                weatherRepository.saveWeatherToHistory(weather, currentUser.id)
            }
        }
    }
}
