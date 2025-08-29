package com.example.myapplication.util

import org.junit.Test
import org.junit.Assert.*

class SecurityUtilsTest {
    
    @Test
    fun `validatePassword should return Valid for strong password`() {
        // Given
        val password = "TestPassword123!"
        
        // When
        val result = SecurityUtils.validatePassword(password)
        
        // Then
        assertTrue(result is SecurityUtils.PasswordValidationResult.Valid)
    }
    
    @Test
    fun `validatePassword should return Invalid for password with spaces`() {
        // Given
        val password = "Test Password123!"
        
        // When
        val result = SecurityUtils.validatePassword(password)
        
        // Then
        assertTrue(result is SecurityUtils.PasswordValidationResult.Invalid)
        val errors = (result as SecurityUtils.PasswordValidationResult.Invalid).errors
        assertTrue(errors.contains("Password must not contain any spaces"))
    }
    
    @Test
    fun `validatePassword should return Invalid for short password`() {
        // Given
        val password = "Test1!"
        
        // When
        val result = SecurityUtils.validatePassword(password)
        
        // Then
        assertTrue(result is SecurityUtils.PasswordValidationResult.Invalid)
        val errors = (result as SecurityUtils.PasswordValidationResult.Invalid).errors
        assertTrue(errors.contains("Password must be at least 8 characters long"))
    }
    
    @Test
    fun `validatePassword should return Invalid for password without uppercase`() {
        // Given
        val password = "testpassword123!"
        
        // When
        val result = SecurityUtils.validatePassword(password)
        
        // Then
        assertTrue(result is SecurityUtils.PasswordValidationResult.Invalid)
        val errors = (result as SecurityUtils.PasswordValidationResult.Invalid).errors
        assertTrue(errors.contains("Password must contain at least one uppercase letter"))
    }
    
    @Test
    fun `validatePassword should return Invalid for password without lowercase`() {
        // Given
        val password = "TESTPASSWORD123!"
        
        // When
        val result = SecurityUtils.validatePassword(password)
        
        // Then
        assertTrue(result is SecurityUtils.PasswordValidationResult.Invalid)
        val errors = (result as SecurityUtils.PasswordValidationResult.Invalid).errors
        assertTrue(errors.contains("Password must contain at least one lowercase letter"))
    }
    
    @Test
    fun `validatePassword should return Invalid for password without digit`() {
        // Given
        val password = "TestPassword!"
        
        // When
        val result = SecurityUtils.validatePassword(password)
        
        // Then
        assertTrue(result is SecurityUtils.PasswordValidationResult.Invalid)
        val errors = (result as SecurityUtils.PasswordValidationResult.Invalid).errors
        assertTrue(errors.contains("Password must contain at least one digit"))
    }
    
    @Test
    fun `validatePassword should return Invalid for password without special character`() {
        // Given
        val password = "TestPassword123"
        
        // When
        val result = SecurityUtils.validatePassword(password)
        
        // Then
        assertTrue(result is SecurityUtils.PasswordValidationResult.Invalid)
        val errors = (result as SecurityUtils.PasswordValidationResult.Invalid).errors
        assertTrue(errors.contains("Password must contain at least one special character"))
    }
    
    @Test
    fun `validatePassword should return multiple errors for weak password`() {
        // Given
        val password = "test"
        
        // When
        val result = SecurityUtils.validatePassword(password)
        
        // Then
        assertTrue(result is SecurityUtils.PasswordValidationResult.Invalid)
        val errors = (result as SecurityUtils.PasswordValidationResult.Invalid).errors
        assertTrue(errors.size >= 4) // Should have at least 4 errors
    }
    
    @Test
    fun `validateEmail should return true for valid email`() {
        // Given
        val validEmails = listOf(
            "test@example.com",
            "user.name@example.com",
            "user+tag@example.co.uk",
            "user123@test-domain.com"
        )
        
        // When & Then
        validEmails.forEach { email ->
            assertTrue("Email $email should be valid", SecurityUtils.validateEmail(email))
        }
    }
    
    @Test
    fun `validateEmail should return false for invalid email`() {
        // Given
        val invalidEmails = listOf(
            "invalid",
            "@example.com",
            "user@",
            "user@.com",
            "user@example",
            "user @example.com",
            "user@exam ple.com"
        )
        
        // When & Then
        invalidEmails.forEach { email ->
            assertFalse("Email $email should be invalid", SecurityUtils.validateEmail(email))
        }
    }
    
    @Test
    fun `sanitizeInput should remove leading and trailing whitespace`() {
        // Given
        val input = "  test input  "
        
        // When
        val result = SecurityUtils.sanitizeInput(input)
        
        // Then
        assertEquals("test input", result)
    }
    
    @Test
    fun `sanitizeInput should escape HTML special characters`() {
        // Given
        val input = "<script>alert('XSS')</script>"
        
        // When
        val result = SecurityUtils.sanitizeInput(input)
        
        // Then
        assertEquals("&lt;script&gt;alert(&#x27;XSS&#x27;)&lt;&#x2F;script&gt;", result)
    }
    
    @Test
    fun `sanitizeInput should escape quotes`() {
        // Given
        val input = "Test \"double\" and 'single' quotes"
        
        // When
        val result = SecurityUtils.sanitizeInput(input)
        
        // Then
        assertEquals("Test &quot;double&quot; and &#x27;single&#x27; quotes", result)
    }
    
    @Test
    fun `sanitizeInput should handle empty string`() {
        // Given
        val input = ""
        
        // When
        val result = SecurityUtils.sanitizeInput(input)
        
        // Then
        assertEquals("", result)
    }
    
    @Test
    fun `sanitizeInput should handle normal text`() {
        // Given
        val input = "Normal text without special characters"
        
        // When
        val result = SecurityUtils.sanitizeInput(input)
        
        // Then
        assertEquals("Normal text without special characters", result)
    }
}