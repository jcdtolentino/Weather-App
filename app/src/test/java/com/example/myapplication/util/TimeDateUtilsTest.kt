package com.example.myapplication.util

import org.junit.Test
import org.junit.Assert.*
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class TimeDateUtilsTest {
    
    @Test
    fun `formatTime should format timestamp correctly`() {
        // Given
        val timestamp = 1609459200L // January 1, 2021 00:00:00 UTC
        
        // Save default timezone and set to UTC for test
        val defaultTimeZone = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        
        // When
        val result = formatTime(timestamp)
        
        // Then
        assertEquals("00:00", result)
        
        // Restore default timezone
        TimeZone.setDefault(defaultTimeZone)
    }
    
    @Test
    fun `formatTime should handle afternoon timestamp`() {
        // Given
        val timestamp = 1609502400L // January 1, 2021 12:00:00 UTC
        
        // Save default timezone and set to UTC for test
        val defaultTimeZone = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        
        // When
        val result = formatTime(timestamp)
        
        // Then
        assertEquals("12:00", result)
        
        // Restore default timezone
        TimeZone.setDefault(defaultTimeZone)
    }
    
    @Test
    fun `formatTime should handle evening timestamp`() {
        // Given
        val timestamp = 1609524000L // January 1, 2021 18:00:00 UTC
        
        // Save default timezone and set to UTC for test
        val defaultTimeZone = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        
        // When
        val result = formatTime(timestamp)
        
        // Then
        assertEquals("18:00", result)
        
        // Restore default timezone
        TimeZone.setDefault(defaultTimeZone)
    }
    
    @Test
    fun `formatDateTime should format date correctly`() {
        // Given
        val date = Date(1609459200000L) // January 1, 2021 00:00:00 UTC
        
        // Save default timezone and locale and set to UTC/US for consistent test
        val defaultTimeZone = TimeZone.getDefault()
        val defaultLocale = Locale.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        Locale.setDefault(Locale.US)
        
        // When
        val result = formatDateTime(date)
        
        // Then
        assertEquals("Jan 01, 00:00", result)
        
        // Restore defaults
        TimeZone.setDefault(defaultTimeZone)
        Locale.setDefault(defaultLocale)
    }
    
    @Test
    fun `formatDateTime should handle different months`() {
        // Given
        val date = Date(1625097600000L) // July 1, 2021 00:00:00 UTC
        
        // Save default timezone and locale and set to UTC/US for consistent test
        val defaultTimeZone = TimeZone.getDefault()
        val defaultLocale = Locale.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        Locale.setDefault(Locale.US)
        
        // When
        val result = formatDateTime(date)
        
        // Then
        assertEquals("Jul 01, 00:00", result)
        
        // Restore defaults
        TimeZone.setDefault(defaultTimeZone)
        Locale.setDefault(defaultLocale)
    }
    
    @Test
    fun `formatDateTime should handle different times`() {
        // Given
        val date = Date(1609502400000L) // January 1, 2021 12:00:00 UTC
        
        // Save default timezone and locale and set to UTC/US for consistent test
        val defaultTimeZone = TimeZone.getDefault()
        val defaultLocale = Locale.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        Locale.setDefault(Locale.US)
        
        // When
        val result = formatDateTime(date)
        
        // Then
        assertEquals("Jan 01, 12:00", result)
        
        // Restore defaults
        TimeZone.setDefault(defaultTimeZone)
        Locale.setDefault(defaultLocale)
    }
}