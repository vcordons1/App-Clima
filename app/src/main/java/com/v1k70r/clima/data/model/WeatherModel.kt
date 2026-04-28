package com.v1k70r.clima.data.model

data class WeatherDescription(
    val description: String,
    val icon: String
)

data class Coordinates(
    val lat: Double,
    val lon: Double
)

data class Main(
    val temp: Double,
    val feels_like: Double,
    val temp_max: Double,
    val temp_min: Double,
    val humidity: Int
)

data class WeatherResponse(
    val coord: Coordinates,
    val main: Main,
    val weather: List<WeatherDescription>,
    val name: String
)


data class UVResponse(
    val value: Double
)