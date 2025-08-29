package com.example.myapplication.presentation.weather.historyWeather

import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.WeatherHistory
import com.example.myapplication.data.repository.AuthRepository
import com.example.myapplication.data.repository.WeatherRepository
import com.example.myapplication.presentation.baseViewModel.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WeatherHistoryViewModel @Inject constructor(
    private val weatherRepository: WeatherRepository,
    private val authRepository: AuthRepository
) : BaseViewModel<WeatherHistoryContract.Event, WeatherHistoryContract.State, WeatherHistoryContract.Effect>() {

    override fun createInitialState(): WeatherHistoryContract.State = WeatherHistoryContract.State()

    init {
        observeWeatherHistory()
    }

    private fun loadWeatherHistory() {
        viewModelScope.launch {
            setState { copy(isLoading = true) }
            try {
                val currentUser = authRepository.currentUser.firstOrNull()
                if (currentUser != null) {
                    val history = weatherRepository.getWeatherHistory(currentUser.id).firstOrNull() ?: emptyList()
                    setState { 
                        copy(
                            weatherHistory = history,
                            isLoading = false
                        ) 
                    }
                } else {
                    setState { 
                        copy(
                            weatherHistory = emptyList(),
                            isLoading = false
                        ) 
                    }
                }
            } catch (e: Exception) {
                setState { 
                    copy(
                        error = e.message,
                        isLoading = false
                    ) 
                }
                sendEffect(WeatherHistoryContract.Effect.ShowError(e.message ?: "Failed to load history"))
            }
        }
    }

    private fun observeWeatherHistory() {
        viewModelScope.launch {
            authRepository.currentUser.collect { user ->
                setState { copy(isLoading = true) }
                try {
                    if (user != null) {
                        weatherRepository.getWeatherHistory(user.id).collect { history ->
                            setState { 
                                copy(
                                    weatherHistory = history,
                                    isLoading = false
                                ) 
                            }
                        }
                    } else {
                        setState { 
                            copy(
                                weatherHistory = emptyList(),
                                isLoading = false
                            ) 
                        }
                    }
                } catch (e: Exception) {
                    setState { 
                        copy(
                            error = e.message,
                            isLoading = false
                        ) 
                    }
                    sendEffect(WeatherHistoryContract.Effect.ShowError(e.message ?: "Failed to load history"))
                }
            }
        }
    }

    override fun handleIntent(intent: WeatherHistoryContract.Event) {
        when (intent) {
            WeatherHistoryContract.Event.RefreshHistory -> {
                loadWeatherHistory()
                sendEffect(WeatherHistoryContract.Effect.ShowRefreshSuccess)
            }
            is WeatherHistoryContract.Event.DeleteHistoryItem -> {
                deleteHistoryItem(intent.item)
            }
            WeatherHistoryContract.Event.ClearAllHistory -> {
                clearAllHistory()
            }
            is WeatherHistoryContract.Event.FilterByLocation -> {
                filterByLocation(intent.location)
            }
            is WeatherHistoryContract.Event.FilterByDateRange -> {
                filterByDateRange(intent.startDate, intent.endDate)
            }
            WeatherHistoryContract.Event.ClearFilters -> {
                clearFilters()
            }
        }
    }

    private fun deleteHistoryItem(@Suppress("UNUSED_PARAMETER") item: WeatherHistory) {
        // Since there's no deleteWeatherHistory method in the repository, we can't delete individual items
        // We'll just show an error for now
        sendEffect(WeatherHistoryContract.Effect.ShowError("Delete functionality not implemented"))
    }

    private fun clearAllHistory() {
        // Since there's no clearAllWeatherHistory method in the repository, we can't clear all items
        // We'll just show an error for now
        sendEffect(WeatherHistoryContract.Effect.ShowError("Clear all functionality not implemented"))
    }

    private fun filterByLocation(location: String) {
        // Filter the existing weather history in memory
        val filtered = state.value.weatherHistory.filter { it.city == location }
        setState { 
            copy(
                weatherHistory = filtered,
                activeFilter = WeatherHistoryContract.FilterType.Location(location)
            ) 
        }
    }

    private fun filterByDateRange(startDate: Long, endDate: Long) {
        // Filter the existing weather history in memory
        val filtered = state.value.weatherHistory.filter { 
            it.timestamp.time in startDate..endDate
        }
        setState { 
            copy(
                weatherHistory = filtered,
                activeFilter = WeatherHistoryContract.FilterType.DateRange(startDate, endDate)
            ) 
        }
    }

    private fun clearFilters() {
        setState { copy(activeFilter = WeatherHistoryContract.FilterType.None) }
        loadWeatherHistory()
    }
}
