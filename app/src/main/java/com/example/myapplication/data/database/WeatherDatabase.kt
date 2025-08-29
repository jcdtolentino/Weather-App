package com.example.myapplication.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import com.example.myapplication.data.dao.WeatherHistoryDao
import com.example.myapplication.data.model.DateConverter
import com.example.myapplication.data.model.WeatherHistory

@Database(
    entities = [WeatherHistory::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(DateConverter::class)
abstract class WeatherDatabase : RoomDatabase() {
    abstract fun weatherHistoryDao(): WeatherHistoryDao
}
