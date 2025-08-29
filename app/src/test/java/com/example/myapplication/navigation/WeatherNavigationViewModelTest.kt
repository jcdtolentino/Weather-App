package com.example.myapplication.navigation

import app.cash.turbine.test
import org.junit.Assert.*
import com.example.myapplication.data.datastore.UserPreferences
import com.example.myapplication.data.repository.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.MockitoAnnotations

@ExperimentalCoroutinesApi
class WeatherNavigationViewModelTest {

    @Mock
    private lateinit var authRepository: AuthRepository

    @Mock
    private lateinit var userPreferences: UserPreferences

    private lateinit var viewModel: WeatherNavigationViewModel
    private val testDispatcher = StandardTestDispatcher()

    private val isLoggedInFlow = MutableStateFlow(false)

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(testDispatcher)
        
        // Setup mock behavior
        `when`(authRepository.isLoggedIn).thenReturn(isLoggedInFlow)
        
        // Initialize ViewModel
        viewModel = WeatherNavigationViewModel(authRepository, userPreferences)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `isLoggedIn should emit initial value as false`() = runTest {
        // When & Then
        viewModel.isLoggedIn.test {
            assertEquals(false, awaitItem())
        }
    }


    @Test
    fun `isLoggedIn should emit false when user logs out`() = runTest {
        // Given
        isLoggedInFlow.value = true
        testDispatcher.scheduler.advanceUntilIdle()
        
        // When
        isLoggedInFlow.value = false
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        viewModel.isLoggedIn.test {
            assertEquals(false, awaitItem())
        }
    }

    @Test
    fun `logout should call authRepository logout`() = runTest {
        // When
        viewModel.logout()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        verify(authRepository, times(1)).logout()
    }

    @Test
    fun `userPreferences should be accessible`() {
        // Then
        assertNotNull(viewModel.userPreferences)
        assertEquals(userPreferences, viewModel.userPreferences)
    }

    @Test
    fun `isLoggedIn should handle multiple state changes`() = runTest {
        // When & Then
        viewModel.isLoggedIn.test {
            // Initial state
            assertEquals(false, awaitItem())
            
            // User logs in
            isLoggedInFlow.value = true
            assertEquals(true, awaitItem())
            
            // User logs out
            isLoggedInFlow.value = false
            assertEquals(false, awaitItem())
            
            // User logs in again
            isLoggedInFlow.value = true
            assertEquals(true, awaitItem())
        }
    }
}