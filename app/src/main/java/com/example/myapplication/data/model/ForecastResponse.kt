package com.example.myapplication.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ForecastResponse(
    @Json(name = "cod")
    val cod: String,
    @Json(name = "message")
    val message: Int,
    @Json(name = "cnt")
    val cnt: Int,
    @Json(name = "list")
    val list: List<ForecastItem>,
    @Json(name = "city")
    val city: City
)

@JsonClass(generateAdapter = true)
data class ForecastItem(
    @Json(name = "dt")
    val dt: Long,
    @Json(name = "main")
    val main: Main,
    @Json(name = "weather")
    val weather: List<Weather>,
    @Json(name = "clouds")
    val clouds: Clouds,
    @Json(name = "wind")
    val wind: Wind,
    @Json(name = "visibility")
    val visibility: Int,
    @Json(name = "pop")
    val pop: Double,
    @Json(name = "rain")
    val rain: Rain? = null,
    @Json(name = "snow")
    val snow: Snow? = null,
    @Json(name = "sys")
    val sys: ForecastSys,
    @Json(name = "dt_txt")
    val dtTxt: String
)

@JsonClass(generateAdapter = true)
data class ForecastSys(
    @Json(name = "pod")
    val pod: String
)

@JsonClass(generateAdapter = true)
data class Rain(
    @Json(name = "3h")
    val h3: Double? = null
)

@JsonClass(generateAdapter = true)
data class Snow(
    @Json(name = "3h")
    val h3: Double? = null
)

@JsonClass(generateAdapter = true)
data class City(
    @Json(name = "id")
    val id: Int,
    @Json(name = "name")
    val name: String,
    @Json(name = "coord")
    val coord: Coord,
    @Json(name = "country")
    val country: String,
    @Json(name = "population")
    val population: Int,
    @Json(name = "timezone")
    val timezone: Int,
    @Json(name = "sunrise")
    val sunrise: Long,
    @Json(name = "sunset")
    val sunset: Long
)
