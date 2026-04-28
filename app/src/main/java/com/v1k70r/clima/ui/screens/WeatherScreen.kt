package com.v1k70r.clima.ui.screens


import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.v1k70r.clima.data.model.ForecastItem
import com.v1k70r.clima.data.model.ForecastResponse
import com.v1k70r.clima.data.model.WeatherResponse
import com.v1k70r.clima.data.remote.RetrofitClient
import kotlinx.coroutines.launch

@Composable
fun WeatherScreen() {
    val apiKey = "31b60cfac4bc4560bf0ff369cedffc3d"
    val scope = rememberCoroutineScope()
    var city by remember { mutableStateOf("Estanzuela, GT") }
    var currentWeather by remember { mutableStateOf<WeatherResponse?>(null) }
    var forecast by remember { mutableStateOf<ForecastResponse?>(null) }
    var uvIndex by remember { mutableStateOf<Double?>(null) }

    val skyBlue = Color(0xFF74B9FF)

    fun fetchData(cityName: String) {
        scope.launch {
            try {
                val weather = RetrofitClient.instance.getWeather(cityName, apiKey)
                currentWeather = weather
                forecast = RetrofitClient.instance.getForecast(cityName, apiKey)
                val uv = RetrofitClient.instance.getUVIndex(weather.coord.lat, weather.coord.lon, apiKey)
                uvIndex = uv.value
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    LaunchedEffect(Unit) {
        fetchData(city)
    }

    Box(modifier = Modifier.fillMaxSize().background(skyBlue)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.Start
        ) {
            OutlinedTextField(
                value = city,
                onValueChange = { city = it },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                trailingIcon = {
                    IconButton(onClick = { fetchData(city) }) {
                        Icon(Icons.Default.Search, null, tint = Color.White)
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White.copy(0.2f),
                    unfocusedContainerColor = Color.White.copy(0.1f),
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            currentWeather?.let { weather ->
                Spacer(modifier = Modifier.height(40.dp))
                Text("${weather.main.temp.toInt()}°", fontSize = 80.sp, color = Color.White, fontWeight = FontWeight.Light)
                Text("Sensación térmica: ${weather.main.feels_like.toInt()}°", fontSize = 18.sp, color = Color.White.copy(0.9f))
                Text(weather.weather[0].description.replaceFirstChar { it.uppercase() }, fontSize = 24.sp, color = Color.White)
                Text(weather.name, fontSize = 20.sp, color = Color.White, modifier = Modifier.padding(top = 8.dp))
                Text("Máx: ${weather.main.temp_max.toInt()}° / Mín: ${weather.main.temp_min.toInt()}°", color = Color.White.copy(0.8f))
            }

            forecast?.let { data ->
                Spacer(modifier = Modifier.height(30.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.15f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Pronóstico de hoy", color = Color.White, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(16.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                            items(data.list.take(12)) { item ->
                                HourlyItem(item)
                            }
                        }
                    }
                }
            }

            uvIndex?.let { uv ->
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.15f))
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Índice UV", color = Color.White.copy(0.7f), style = MaterialTheme.typography.labelMedium)
                            Text(getUVDescription(uv), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(uv.toString(), fontSize = 32.sp, color = Color.White, fontWeight = FontWeight.Light)
                    }
                }
            }
        }
    }
}

@Composable
fun HourlyItem(item: ForecastItem) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        val time = if (item.dt_txt.length >= 16) item.dt_txt.substring(11, 16) else ""
        Text(time, color = Color.White.copy(0.8f), style = MaterialTheme.typography.bodySmall)
        AsyncImage(
            model = "https://openweathermap.org/img/wn/${item.weather[0].icon}@2x.png",
            contentDescription = null,
            modifier = Modifier.size(45.dp)
        )
        Text("${item.main.temp.toInt()}°", color = Color.White, fontWeight = FontWeight.Bold)
    }
}

fun getUVDescription(uv: Double): String {
    return when {
        uv <= 2 -> "Bajo"
        uv <= 5 -> "Moderado"
        uv <= 7 -> "Alto"
        uv <= 10 -> "Muy Alto"
        else -> "Extremo"
    }
}