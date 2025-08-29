package com.example.myapplication.presentation.weather.historyWeather

import com.example.myapplication.data.model.WeatherHistory
import com.example.myapplication.presentation.baseViewModel.UiEffect
import com.example.myapplication.presentation.baseViewModel.UiIntent
import com.example.myapplication.presentation.baseViewModel.UiState

interface WeatherHistoryContract {
    
    data class State(
        val weatherHistory: List<WeatherHistory> = emptyList(),
        val isLoading: Boolean = false,
        val error: String? = null,
        val activeFilter: FilterType = FilterType.None
    ) : UiState

    sealed interface Event : UiIntent {
        data object RefreshHistory : Event
        data class DeleteHistoryItem(val item: WeatherHistory) : Event
        data object ClearAllHistory : Event
        data class FilterByLocation(val location: String) : Event
        data class FilterByDateRange(val startDate: Long, val endDate: Long) : Event
        data object ClearFilters : Event
    }

    sealed interface Effect : UiEffect {
        data object ShowRefreshSuccess : Effect
        data object ShowDeleteSuccess : Effect
        data object ShowClearAllSuccess : Effect
        data class ShowError(val message: String) : Effect
    }

    sealed interface FilterType {
        data object None : FilterType
        data class Location(val location: String) : FilterType
        data class DateRange(val startDate: Long, val endDate: Long) : FilterType
    }
}
