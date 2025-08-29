package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myapplication.data.datastore.UserPreferences
import com.example.myapplication.navigation.WeatherNavigation
import com.example.myapplication.ui.theme.WeatherAppTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var userPreferences: UserPreferences
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val isDarkTheme by userPreferences.isDarkTheme.collectAsStateWithLifecycle(initialValue = false)
            
            WeatherAppTheme(
                darkTheme = isDarkTheme
            ) {
                WeatherNavigation()
            }
        }
    }
}
