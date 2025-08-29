package com.example.myapplication.presentation.weather.historyWeather

import app.cash.turbine.test
import com.example.myapplication.data.model.User
import com.example.myapplication.data.model.WeatherHistory
import com.example.myapplication.data.repository.AuthRepository
import com.example.myapplication.data.repository.WeatherRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.MockitoAnnotations
import java.util.Date

@ExperimentalCoroutinesApi
class WeatherHistoryViewModelTest {

    @Mock
    private lateinit var weatherRepository: WeatherRepository

    @Mock
    private lateinit var authRepository: AuthRepository

    private lateinit var viewModel: WeatherHistoryViewModel
    private val testDispatcher = StandardTestDispatcher()

    private val currentUserFlow = MutableStateFlow<User?>(null)
    private val testUser = User(
        id = "1",
        name = "testuser",
        email = "test@example.com"
    )

    private val mockWeatherHistory = listOf(
        WeatherHistory(
            id = 1,
            userId = "1",
            city = "New York",
            country = "US",
            temperature = 25.0,
            description = "Sunny",
            icon = "01d",
            sunrise = 1609416000,
            sunset = 1609452000,
            timestamp = Date(1609459200000L) // Jan 1, 2021
        ),
        WeatherHistory(
            id = 2,
            userId = "1",
            city = "London",
            country = "GB",
            temperature = 15.0,
            description = "Cloudy",
            icon = "02d",
            sunrise = 1609416000,
            sunset = 1609452000,
            timestamp = Date(1609545600000L) // Jan 2, 2021
        ),
        WeatherHistory(
            id = 3,
            userId = "1",
            city = "Tokyo",
            country = "JP",
            temperature = 10.0,
            description = "Rainy",
            icon = "09d",
            sunrise = 1609416000,
            sunset = 1609452000,
            timestamp = Date(1609632000000L) // Jan 3, 2021
        )
    )

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(testDispatcher)
        
        // Setup mock behavior
        `when`(authRepository.currentUser).thenReturn(currentUserFlow)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state should have default values`() = runTest {
        // Given
        `when`(weatherRepository.getWeatherHistory(anyString())).thenReturn(flowOf(emptyList()))
        
        // When
        viewModel = WeatherHistoryViewModel(weatherRepository, authRepository)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        viewModel.state.test {
            val state = awaitItem()
            assertEquals(emptyList<WeatherHistory>(), state.weatherHistory)
            assertEquals(false, state.isLoading)
            assertNull(state.error)
            assertEquals(WeatherHistoryContract.FilterType.None, state.activeFilter)
        }
    }

    @Test
    fun `state should update when user logs in and has history`() = runTest {
        // Given
        `when`(weatherRepository.getWeatherHistory(testUser.id)).thenReturn(flowOf(mockWeatherHistory))
        
        // When
        viewModel = WeatherHistoryViewModel(weatherRepository, authRepository)
        currentUserFlow.value = testUser
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        viewModel.state.test {
            val state = awaitItem()
            assertEquals(mockWeatherHistory, state.weatherHistory)
            assertEquals(false, state.isLoading)
            assertNull(state.error)
        }
    }

    @Test
    fun `state should be empty when user logs out`() = runTest {
        // Given
        `when`(weatherRepository.getWeatherHistory(testUser.id)).thenReturn(flowOf(mockWeatherHistory))
        viewModel = WeatherHistoryViewModel(weatherRepository, authRepository)
        currentUserFlow.value = testUser
        testDispatcher.scheduler.advanceUntilIdle()
        
        // When
        currentUserFlow.value = null
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        viewModel.state.test {
            val state = awaitItem()
            assertEquals(emptyList<WeatherHistory>(), state.weatherHistory)
            assertEquals(false, state.isLoading)
        }
    }

    @Test
    fun `RefreshHistory event should reload weather history`() = runTest {
        // Given
        `when`(weatherRepository.getWeatherHistory(testUser.id)).thenReturn(flowOf(mockWeatherHistory))
        viewModel = WeatherHistoryViewModel(weatherRepository, authRepository)
        currentUserFlow.value = testUser
        testDispatcher.scheduler.advanceUntilIdle()
        
        // When
        viewModel.handleIntent(WeatherHistoryContract.Event.RefreshHistory)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        viewModel.effect.test {
            val effect = awaitItem()
            assertTrue(effect is WeatherHistoryContract.Effect.ShowRefreshSuccess)
        }
    }

    @Test
    fun `DeleteHistoryItem event should show not implemented error`() = runTest {
        // Given
        viewModel = WeatherHistoryViewModel(weatherRepository, authRepository)
        
        // When
        viewModel.handleIntent(WeatherHistoryContract.Event.DeleteHistoryItem(mockWeatherHistory[0]))
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        viewModel.effect.test {
            val effect = awaitItem()
            assertTrue(effect is WeatherHistoryContract.Effect.ShowError)
            assertEquals("Delete functionality not implemented", (effect as WeatherHistoryContract.Effect.ShowError).message)
        }
    }

    @Test
    fun `ClearAllHistory event should show not implemented error`() = runTest {
        // Given
        viewModel = WeatherHistoryViewModel(weatherRepository, authRepository)
        
        // When
        viewModel.handleIntent(WeatherHistoryContract.Event.ClearAllHistory)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        viewModel.effect.test {
            val effect = awaitItem()
            assertTrue(effect is WeatherHistoryContract.Effect.ShowError)
            assertEquals("Clear all functionality not implemented", (effect as WeatherHistoryContract.Effect.ShowError).message)
        }
    }

    @Test
    fun `FilterByLocation event should filter weather history by city`() = runTest {
        // Given
        `when`(weatherRepository.getWeatherHistory(testUser.id)).thenReturn(flowOf(mockWeatherHistory))
        viewModel = WeatherHistoryViewModel(weatherRepository, authRepository)
        currentUserFlow.value = testUser
        testDispatcher.scheduler.advanceUntilIdle()
        
        // When
        viewModel.handleIntent(WeatherHistoryContract.Event.FilterByLocation("New York"))
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        viewModel.state.test {
            val state = awaitItem()
            assertEquals(1, state.weatherHistory.size)
            assertEquals("New York", state.weatherHistory[0].city)
            assertTrue(state.activeFilter is WeatherHistoryContract.FilterType.Location)
            assertEquals("New York", (state.activeFilter as WeatherHistoryContract.FilterType.Location).location)
        }
    }

    @Test
    fun `FilterByDateRange event should filter weather history by date`() = runTest {
        // Given
        `when`(weatherRepository.getWeatherHistory(testUser.id)).thenReturn(flowOf(mockWeatherHistory))
        viewModel = WeatherHistoryViewModel(weatherRepository, authRepository)
        currentUserFlow.value = testUser
        testDispatcher.scheduler.advanceUntilIdle()
        
        // When
        val startDate = 1609459200000L // Jan 1, 2021
        val endDate = 1609545600000L // Jan 2, 2021
        viewModel.handleIntent(WeatherHistoryContract.Event.FilterByDateRange(startDate, endDate))
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        viewModel.state.test {
            val state = awaitItem()
            assertEquals(2, state.weatherHistory.size)
            assertTrue(state.activeFilter is WeatherHistoryContract.FilterType.DateRange)
            val filter = state.activeFilter as WeatherHistoryContract.FilterType.DateRange
            assertEquals(startDate, filter.startDate)
            assertEquals(endDate, filter.endDate)
        }
    }

    @Test
    fun `ClearFilters event should reset filters and reload all history`() = runTest {
        // Given
        `when`(weatherRepository.getWeatherHistory(testUser.id)).thenReturn(flowOf(mockWeatherHistory))
        viewModel = WeatherHistoryViewModel(weatherRepository, authRepository)
        currentUserFlow.value = testUser
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Apply a filter first
        viewModel.handleIntent(WeatherHistoryContract.Event.FilterByLocation("New York"))
        testDispatcher.scheduler.advanceUntilIdle()
        
        // When
        viewModel.handleIntent(WeatherHistoryContract.Event.ClearFilters)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        viewModel.state.test {
            val state = awaitItem()
            assertEquals(mockWeatherHistory, state.weatherHistory)
            assertEquals(WeatherHistoryContract.FilterType.None, state.activeFilter)
        }
    }

    @Test
    fun `should handle repository exception gracefully`() = runTest {
        // Given
        val errorMessage = "Failed to load weather history"
        `when`(weatherRepository.getWeatherHistory(testUser.id)).thenThrow(RuntimeException(errorMessage))
        
        // When
        viewModel = WeatherHistoryViewModel(weatherRepository, authRepository)
        currentUserFlow.value = testUser
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        viewModel.state.test {
            val state = awaitItem()
            assertEquals(errorMessage, state.error)
            assertEquals(false, state.isLoading)
        }
        
        viewModel.effect.test {
            val effect = awaitItem()
            assertTrue(effect is WeatherHistoryContract.Effect.ShowError)
            assertEquals(errorMessage, (effect as WeatherHistoryContract.Effect.ShowError).message)
        }
    }
}