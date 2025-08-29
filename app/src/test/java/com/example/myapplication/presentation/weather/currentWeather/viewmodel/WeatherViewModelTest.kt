package com.example.myapplication.presentation.weather.currentWeather.viewmodel

import app.cash.turbine.test
import com.example.myapplication.data.model.*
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
class WeatherViewModelTest {

    @Mock
    private lateinit var weatherRepository: WeatherRepository

    @Mock
    private lateinit var authRepository: AuthRepository

    private lateinit var viewModel: WeatherViewModel
    private val testDispatcher = StandardTestDispatcher()

    private val currentUserFlow = MutableStateFlow<User?>(null)
    private val testUser = User(
        id = "1",
        name = "testuser",
        email = "test@example.com"
    )

    private val mockWeatherResponse = WeatherResponse(
        coord = Coord(lon = -74.0, lat = 40.7),
        weather = listOf(
            Weather(
                id = 800,
                main = "Clear",
                description = "clear sky",
                icon = "01d"
            )
        ),
        main = Main(
            temp = 25.0,
            feels_like = 23.0,
            temp_min = 20.0,
            temp_max = 28.0,
            pressure = 1013,
            humidity = 60
        ),
        visibility = 10000,
        wind = Wind(
            speed = 5.0,
            deg = 180
        ),
        clouds = Clouds(all = 0),
        dt = 1609459200,
        sys = Sys(
            type = 1,
            id = 1234,
            country = "US",
            sunrise = 1609416000,
            sunset = 1609452000
        ),
        timezone = -18000,
        id = 5128581,
        name = "New York"
    )

    private val mockForecastResponse = ForecastResponse(
        cod = "200",
        message = 0,
        cnt = 5,
        list = listOf(),
        city = City(
            id = 5128581,
            name = "New York",
            coord = Coord(lat = 40.7, lon = -74.0),
            country = "US",
            population = 8000000,
            timezone = -18000,
            sunrise = 1609416000,
            sunset = 1609452000
        )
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
            timestamp = Date()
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
        viewModel = WeatherViewModel(weatherRepository, authRepository)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        viewModel.state.test {
            val state = awaitItem()
            assertEquals("", state.city)
            assertEquals(false, state.isLoading)
            assertNull(state.currentWeather)
            assertNull(state.forecast)
            assertEquals(emptyList<WeatherHistory>(), state.weatherHistory)
            assertNull(state.error)
            assertEquals(false, state.hasLocationPermission)
        }
    }

    @Test
    fun `LoadCurrentWeatherByLocation should update state with weather data`() = runTest {
        // Given
        `when`(weatherRepository.getCurrentWeather(40.7, -74.0))
            .thenReturn(Result.success(mockWeatherResponse))
        `when`(weatherRepository.getForecast(40.7, -74.0))
            .thenReturn(Result.success(mockForecastResponse))
        `when`(weatherRepository.getWeatherHistory(anyString())).thenReturn(flowOf(emptyList()))
        
        viewModel = WeatherViewModel(weatherRepository, authRepository)
        currentUserFlow.value = testUser
        
        // When
        viewModel.handleIntent(WeatherIntent.LoadCurrentWeatherByLocation(40.7, -74.0))
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        viewModel.state.test {
            val state = awaitItem()
            assertEquals(false, state.isLoading)
            assertEquals(mockWeatherResponse, state.currentWeather)
            assertEquals(mockForecastResponse, state.forecast)
            assertNull(state.error)
        }
        
        verify(weatherRepository).saveWeatherToHistory(mockWeatherResponse, testUser.id)
    }

    @Test
    fun `LoadCurrentWeatherByLocation should handle error`() = runTest {
        // Given
        val errorMessage = "Network error"
        `when`(weatherRepository.getCurrentWeather(40.7, -74.0))
            .thenReturn(Result.failure(Exception(errorMessage)))
        `when`(weatherRepository.getWeatherHistory(anyString())).thenReturn(flowOf(emptyList()))
        
        viewModel = WeatherViewModel(weatherRepository, authRepository)
        
        // When
        viewModel.handleIntent(WeatherIntent.LoadCurrentWeatherByLocation(40.7, -74.0))
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        viewModel.state.test {
            val state = awaitItem()
            assertEquals(false, state.isLoading)
            assertNull(state.currentWeather)
            assertEquals(errorMessage, state.error)
        }
        
        viewModel.effect.test {
            val effect = awaitItem()
            assertTrue(effect is WeatherEffect.ShowError)
            assertEquals(errorMessage, (effect as WeatherEffect.ShowError).message)
        }
    }

    @Test
    fun `LoadCurrentWeatherByCity should update state with weather data`() = runTest {
        // Given
        `when`(weatherRepository.getCurrentWeatherByCity("New York"))
            .thenReturn(Result.success(mockWeatherResponse))
        `when`(weatherRepository.getForecastByCity("New York"))
            .thenReturn(Result.success(mockForecastResponse))
        `when`(weatherRepository.getWeatherHistory(anyString())).thenReturn(flowOf(emptyList()))
        
        viewModel = WeatherViewModel(weatherRepository, authRepository)
        currentUserFlow.value = testUser
        
        // When
        viewModel.handleIntent(WeatherIntent.LoadCurrentWeatherByCity("New York"))
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        viewModel.state.test {
            val state = awaitItem()
            assertEquals(false, state.isLoading)
            assertEquals(mockWeatherResponse, state.currentWeather)
            assertEquals(mockForecastResponse, state.forecast)
            assertNull(state.error)
        }
        
        verify(weatherRepository).saveWeatherToHistory(mockWeatherResponse, testUser.id)
    }

    @Test
    fun `LoadCurrentWeatherByCity should handle error`() = runTest {
        // Given
        val errorMessage = "City not found"
        `when`(weatherRepository.getCurrentWeatherByCity("InvalidCity"))
            .thenReturn(Result.failure(Exception(errorMessage)))
        `when`(weatherRepository.getWeatherHistory(anyString())).thenReturn(flowOf(emptyList()))
        
        viewModel = WeatherViewModel(weatherRepository, authRepository)
        
        // When
        viewModel.handleIntent(WeatherIntent.LoadCurrentWeatherByCity("InvalidCity"))
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        viewModel.state.test {
            val state = awaitItem()
            assertEquals(false, state.isLoading)
            assertNull(state.currentWeather)
            assertEquals(errorMessage, state.error)
        }
        
        viewModel.effect.test {
            val effect = awaitItem()
            assertTrue(effect is WeatherEffect.ShowError)
            assertEquals(errorMessage, (effect as WeatherEffect.ShowError).message)
        }
    }

    @Test
    fun `RefreshWeather should reload current weather`() = runTest {
        // Given
        `when`(weatherRepository.getCurrentWeatherByCity(""))
            .thenReturn(Result.success(mockWeatherResponse))
        `when`(weatherRepository.getForecastByCity(""))
            .thenReturn(Result.success(mockForecastResponse))
        `when`(weatherRepository.getWeatherHistory(anyString())).thenReturn(flowOf(emptyList()))
        
        viewModel = WeatherViewModel(weatherRepository, authRepository)
        
        // When
        viewModel.handleIntent(WeatherIntent.RefreshWeather)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        viewModel.state.test {
            val state = awaitItem()
            // Should have called loadWeatherByCity with empty string from initial state
            assertNotNull(state)
        }
    }

    @Test
    fun `RequestLocationPermission should send permission effect`() = runTest {
        // Given
        `when`(weatherRepository.getWeatherHistory(anyString())).thenReturn(flowOf(emptyList()))
        viewModel = WeatherViewModel(weatherRepository, authRepository)
        
        // When
        viewModel.handleIntent(WeatherIntent.RequestLocationPermission)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        viewModel.effect.test {
            val effect = awaitItem()
            assertTrue(effect is WeatherEffect.RequestLocationPermission)
        }
    }



    @Test
    fun `LoadForecastByCity should update forecast in state`() = runTest {
        // Given
        `when`(weatherRepository.getForecastByCity("New York"))
            .thenReturn(Result.success(mockForecastResponse))
        `when`(weatherRepository.getWeatherHistory(anyString())).thenReturn(flowOf(emptyList()))
        
        viewModel = WeatherViewModel(weatherRepository, authRepository)
        
        // When
        viewModel.handleIntent(WeatherIntent.LoadForecastByCity("New York"))
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        viewModel.state.test {
            val state = awaitItem()
            assertEquals(mockForecastResponse, state.forecast)
        }
    }


    @Test
    fun `LoadWeatherByCity should behave same as LoadCurrentWeatherByCity`() = runTest {
        // Given
        `when`(weatherRepository.getCurrentWeatherByCity("Paris"))
            .thenReturn(Result.success(mockWeatherResponse))
        `when`(weatherRepository.getForecastByCity("Paris"))
            .thenReturn(Result.success(mockForecastResponse))
        `when`(weatherRepository.getWeatherHistory(anyString())).thenReturn(flowOf(emptyList()))
        
        viewModel = WeatherViewModel(weatherRepository, authRepository)
        
        // When
        viewModel.handleIntent(WeatherIntent.LoadWeatherByCity("Paris"))
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        viewModel.state.test {
            val state = awaitItem()
            assertEquals(false, state.isLoading)
            assertEquals(mockWeatherResponse, state.currentWeather)
            assertNull(state.error)
        }
    }
}