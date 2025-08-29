package com.example.myapplication.presentation.settings

import app.cash.turbine.test
import com.example.myapplication.data.datastore.UserPreferences
import com.example.myapplication.data.model.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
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

@ExperimentalCoroutinesApi
class SettingsViewModelTest {

    @Mock
    private lateinit var userPreferences: UserPreferences

    private lateinit var viewModel: SettingsViewModel
    private val testDispatcher = StandardTestDispatcher()

    private val isDarkThemeFlow = MutableStateFlow(false)
    private val userFlow = MutableStateFlow<User?>(null)

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(testDispatcher)
        
        // Setup mock behavior
        `when`(userPreferences.isDarkTheme).thenReturn(isDarkThemeFlow)
        `when`(userPreferences.user).thenReturn(userFlow)
        
        // Initialize ViewModel
        viewModel = SettingsViewModel(userPreferences)
        testDispatcher.scheduler.advanceUntilIdle()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state should have default values`() = runTest {
        // When & Then
        viewModel.state.test {
            val state = awaitItem()
            assertEquals(false, state.isDarkTheme)
            assertEquals("Celsius", state.temperatureUnit)
            assertEquals(true, state.notificationsEnabled)
            assertNull(state.user)
            assertEquals(false, state.isLoggedIn)
        }
    }

    @Test
    fun `state should update when dark theme preference changes`() = runTest {
        // When
        isDarkThemeFlow.value = true
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        viewModel.state.test {
            val state = awaitItem()
            assertEquals(true, state.isDarkTheme)
        }
    }

    @Test
    fun `state should update when user logs in`() = runTest {
        // Given
        val user = User(
            id = "1",
            name = "testuser",
            email = "test@example.com"
        )
        
        // When
        userFlow.value = user
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        viewModel.state.test {
            val state = awaitItem()
            assertEquals(user, state.user)
            assertEquals(true, state.isLoggedIn)
        }
    }

    @Test
    fun `state should update when user logs out`() = runTest {
        // Given
        val user = User(
            id = "1",
            name = "testuser",
            email = "test@example.com"
        )
        userFlow.value = user
        testDispatcher.scheduler.advanceUntilIdle()
        
        // When
        userFlow.value = null
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        viewModel.state.test {
            val state = awaitItem()
            assertNull(state.user)
            assertEquals(false, state.isLoggedIn)
        }
    }

    @Test
    fun `ToggleDarkTheme event should call userPreferences setDarkTheme`() = runTest {
        // When
        viewModel.handleIntent(SettingsContract.Event.ToggleDarkTheme(true))
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        verify(userPreferences).setDarkTheme(true)
    }

    @Test
    fun `ToggleDarkTheme event should show error effect on exception`() = runTest {
        // Given
        val errorMessage = "Failed to save preference"
        `when`(userPreferences.setDarkTheme(anyBoolean())).thenThrow(RuntimeException(errorMessage))
        
        // When
        viewModel.handleIntent(SettingsContract.Event.ToggleDarkTheme(true))
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        viewModel.effect.test {
            val effect = awaitItem()
            assertTrue(effect is SettingsContract.Effect.ShowError)
            assertEquals(errorMessage, (effect as SettingsContract.Effect.ShowError).message)
        }
    }

    @Test
    fun `ChangeTemperatureUnit event should update state`() = runTest {
        // When
        viewModel.handleIntent(SettingsContract.Event.ChangeTemperatureUnit("Fahrenheit"))
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        viewModel.state.test {
            val state = awaitItem()
            assertEquals("Fahrenheit", state.temperatureUnit)
        }
    }

    @Test
    fun `ToggleNotifications event should update state`() = runTest {
        // When
        viewModel.handleIntent(SettingsContract.Event.ToggleNotifications(false))
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        viewModel.state.test {
            val state = awaitItem()
            assertEquals(false, state.notificationsEnabled)
        }
    }

    @Test
    fun `Logout event should call userPreferences logout`() = runTest {
        // When
        viewModel.handleIntent(SettingsContract.Event.Logout)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        verify(userPreferences).logout()
    }

    @Test
    fun `Logout event should show success effect`() = runTest {
        // When
        viewModel.handleIntent(SettingsContract.Event.Logout)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        viewModel.effect.test {
            val effect = awaitItem()
            assertTrue(effect is SettingsContract.Effect.ShowLogoutSuccess)
        }
    }

    @Test
    fun `Logout event should show error effect on exception`() = runTest {
        // Given
        val errorMessage = "Logout failed"
        `when`(userPreferences.logout()).thenThrow(RuntimeException(errorMessage))
        
        // When
        viewModel.handleIntent(SettingsContract.Event.Logout)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        viewModel.effect.test {
            val effect = awaitItem()
            assertTrue(effect is SettingsContract.Effect.ShowError)
            assertEquals(errorMessage, (effect as SettingsContract.Effect.ShowError).message)
        }
    }

    @Test
    fun `OpenLocationSettings event should send NavigateToLocationSettings effect`() = runTest {
        // When
        viewModel.handleIntent(SettingsContract.Event.OpenLocationSettings)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        viewModel.effect.test {
            val effect = awaitItem()
            assertTrue(effect is SettingsContract.Effect.NavigateToLocationSettings)
        }
    }

    @Test
    fun `OpenPrivacyPolicy event should send NavigateToPrivacyPolicy effect`() = runTest {
        // When
        viewModel.handleIntent(SettingsContract.Event.OpenPrivacyPolicy)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        viewModel.effect.test {
            val effect = awaitItem()
            assertTrue(effect is SettingsContract.Effect.NavigateToPrivacyPolicy)
        }
    }
}