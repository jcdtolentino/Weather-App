package com.example.myapplication.data.repository

import com.example.myapplication.data.dao.UserDao
import com.example.myapplication.data.datastore.UserPreferences
import com.example.myapplication.data.model.LoginRequest
import com.example.myapplication.data.model.RegisterRequest
import com.example.myapplication.data.model.User
import com.example.myapplication.data.model.UserEntity
import com.example.myapplication.util.SecurityUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val userPreferences: UserPreferences,
    private val weatherRepository: WeatherRepository,
    private val userDao: UserDao
) {
    companion object {
        private const val MAX_LOGIN_ATTEMPTS = 5
        private const val LOCKOUT_DURATION_MILLIS = 15 * 60 * 1000L // 15 minutes
    }
    val isLoggedIn: Flow<Boolean> = userPreferences.isLoggedIn
    val currentUser: Flow<User?> = userPreferences.user
    
    suspend fun login(loginRequest: LoginRequest): Result<User> {
        return try {
            val sanitizedEmail = SecurityUtils.sanitizeInput(loginRequest.email.lowercase())
            val sanitizedPassword = loginRequest.password
            
            if (!SecurityUtils.validateEmail(sanitizedEmail)) {
                return Result.failure(Exception("Invalid email format"))
            }
            
            val userEntity = userDao.getUserByEmail(sanitizedEmail)
            
            if (userEntity == null) {
                return Result.failure(Exception("Invalid email or password"))
            }
            
            // Check if account is locked
            userEntity.lockedUntil?.let { lockedUntil ->
                if (System.currentTimeMillis() < lockedUntil) {
                    val remainingMinutes = (lockedUntil - System.currentTimeMillis()) / 60000
                    return Result.failure(Exception("Account locked. Try again in $remainingMinutes minutes"))
                }
            }
            
            // Verify password
            if (!SecurityUtils.verifyPassword(sanitizedPassword, userEntity.salt, userEntity.passwordHash)) {
                // Increment failed attempts
                val newAttempts = userEntity.failedLoginAttempts + 1
                val lockedUntil = if (newAttempts >= MAX_LOGIN_ATTEMPTS) {
                    System.currentTimeMillis() + LOCKOUT_DURATION_MILLIS
                } else null
                
                userDao.updateFailedAttempts(sanitizedEmail, newAttempts, lockedUntil)
                
                return if (lockedUntil != null) {
                    Result.failure(Exception("Too many failed attempts. Account locked for 15 minutes"))
                } else {
                    Result.failure(Exception("Invalid email or password. ${MAX_LOGIN_ATTEMPTS - newAttempts} attempts remaining"))
                }
            }
            
            // Check if account is active
            if (!userEntity.isActive) {
                return Result.failure(Exception("Account is disabled. Please contact support"))
            }
            
            // Successful login
            userDao.resetFailedAttempts(sanitizedEmail)
            userDao.updateLastLogin(userEntity.id, System.currentTimeMillis())
            
            val user = User(
                id = userEntity.id,
                email = userEntity.email,
                name = userEntity.name
            )
            
            userPreferences.saveUser(user)
            
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(Exception("Login failed: ${e.message}"))
        }
    }
    
    suspend fun register(registerRequest: RegisterRequest): Result<User> {
        return try {
            val sanitizedEmail = SecurityUtils.sanitizeInput(registerRequest.email.lowercase())
            val sanitizedName = SecurityUtils.sanitizeInput(registerRequest.name)
            val sanitizedPassword = registerRequest.password
            
            // Validate inputs
            if (sanitizedEmail.isEmpty() || sanitizedName.isEmpty() || sanitizedPassword.isEmpty()) {
                return Result.failure(Exception("All fields are required"))
            }
            
            if (!SecurityUtils.validateEmail(sanitizedEmail)) {
                return Result.failure(Exception("Invalid email format"))
            }
            
            // Validate password strength
            when (val passwordValidation = SecurityUtils.validatePassword(sanitizedPassword)) {
                is SecurityUtils.PasswordValidationResult.Invalid -> {
                    return Result.failure(Exception(passwordValidation.errors.joinToString("; ")))
                }
                SecurityUtils.PasswordValidationResult.Valid -> {}
            }
            
            // Check if email already exists
            if (userDao.emailExists(sanitizedEmail) > 0) {
                return Result.failure(Exception("This email address is already registered. Please use a different email or login with your existing account."))
            }
            
            // Generate secure password hash
            val salt = SecurityUtils.generateSalt()
            val passwordHash = SecurityUtils.hashPassword(sanitizedPassword, salt)
            
            // Create user entity
            val userId = UUID.randomUUID().toString()
            val userEntity = UserEntity(
                id = userId,
                email = sanitizedEmail,
                name = sanitizedName,
                passwordHash = passwordHash,
                salt = salt,
                createdAt = System.currentTimeMillis(),
                isActive = true,
                failedLoginAttempts = 0
            )
            
            // Save to database
            userDao.insertUser(userEntity)
            
            val user = User(
                id = userId,
                email = sanitizedEmail,
                name = sanitizedName
            )
            
            userPreferences.saveUser(user)
            
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(Exception("Registration failed: ${e.message}"))
        }
    }
    
    suspend fun logout() {
        // Get current user before logging out
        val currentUser = userPreferences.user.firstOrNull()
        currentUser?.let {
            // Clear weather history for this user
            weatherRepository.clearWeatherHistory(it.id)
        }
        // Then logout
        userPreferences.logout()
    }
}
