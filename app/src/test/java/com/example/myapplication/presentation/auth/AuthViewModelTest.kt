package com.example.myapplication.presentation.auth

import app.cash.turbine.test
import com.example.myapplication.data.model.LoginRequest
import com.example.myapplication.data.model.User
import com.example.myapplication.data.repository.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.whenever
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    @Mock
    private lateinit var authRepository: AuthRepository

    private lateinit var viewModel: AuthViewModel

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(testDispatcher)
        viewModel = AuthViewModel(authRepository)
    }

    @Test
    fun `initial state should be correct`() = runTest {
        viewModel.state.test {
            val initialState = awaitItem()
            assertFalse(initialState.isLoading)
            assertTrue(initialState.isLoginMode)
            assertEquals(null, initialState.error)
        }
    }

    @Test
    fun `toggle auth mode should change isLoginMode`() = runTest {
        viewModel.state.test {
            awaitItem() // initial state
            
            viewModel.handleIntent(AuthIntent.ToggleAuthMode)
            
            val newState = awaitItem()
            assertFalse(newState.isLoginMode)
            assertEquals(null, newState.error)
        }
    }

    @Test
    fun `successful login should navigate to main`() = runTest {
        val user = User("1", "test@example.com", "Test User")
        whenever(authRepository.login(LoginRequest("test@example.com", "password")))
            .thenReturn(Result.success(user))

        viewModel.state.test {
            awaitItem() // initial state

            viewModel.handleIntent(AuthIntent.Login("test@example.com", "password"))
            
            // Loading state
            val loadingState = awaitItem()
            assertTrue(loadingState.isLoading)
            
            advanceUntilIdle()
            
            // Success state
            val successState = awaitItem()
            assertFalse(successState.isLoading)
            assertEquals(null, successState.error)
        }

        // Check effect
        viewModel.effect.test {
            val effect = awaitItem()
            assertEquals(AuthEffect.NavigateToMain, effect)
        }
    }

    @Test
    fun `failed login should show error`() = runTest {
        whenever(authRepository.login(LoginRequest("test@example.com", "wrong")))
            .thenReturn(Result.failure(Exception("Invalid credentials")))

        viewModel.state.test {
            awaitItem() // initial state

            viewModel.handleIntent(AuthIntent.Login("test@example.com", "wrong"))
            
            // Loading state
            val loadingState = awaitItem()
            assertTrue(loadingState.isLoading)
            
            advanceUntilIdle()
            
            // Error state
            val errorState = awaitItem()
            assertFalse(errorState.isLoading)
            assertEquals("Invalid credentials", errorState.error)
        }

        // Check effect
        viewModel.effect.test {
            val effect = awaitItem()
            assertEquals(AuthEffect.ShowError("Invalid credentials"), effect)
        }
    }
}
