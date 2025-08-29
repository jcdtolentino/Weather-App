package com.example.myapplication.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "weather_preferences")

@Singleton
class PreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val USE_LOCATION_FOR_WEATHER = booleanPreferencesKey("use_location_for_weather")
    }

    val useLocationForWeather: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[USE_LOCATION_FOR_WEATHER] ?: false
        }

    suspend fun setUseLocationForWeather(useLocation: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[USE_LOCATION_FOR_WEATHER] = useLocation
        }
    }
}