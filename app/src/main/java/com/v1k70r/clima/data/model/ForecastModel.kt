package com.v1k70r.clima.data.model

data class ForecastResponse(
    val list: List<ForecastItem>
)

data class ForecastItem(
    val dt_txt: String, // Fecha y hora en formato texto
    val main: Main,
    val weather: List<WeatherDescription>
)