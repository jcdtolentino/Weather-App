package com.example.myapplication.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.myapplication.data.model.WeatherHistory
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherHistoryDao {
    @Query("SELECT * FROM weather_history WHERE userId = :userId ORDER BY timestamp DESC")
    fun getWeatherHistoryByUser(userId: String): Flow<List<WeatherHistory>>
    
    @Insert
    suspend fun insertWeatherHistory(weatherHistory: WeatherHistory)
    
    @Query("DELETE FROM weather_history WHERE userId = :userId")
    suspend fun clearHistoryForUser(userId: String)
}
