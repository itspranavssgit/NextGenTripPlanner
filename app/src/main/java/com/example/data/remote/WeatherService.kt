package com.example.data.remote

import com.example.data.model.WeatherInfo

class WeatherService {

    fun getWeatherForDestination(destinationName: String): WeatherInfo {
        val name = destinationName.lowercase()
        return when {
            name.contains("goa") -> WeatherInfo(
                locationName = "Goa, India",
                temperatureC = 28,
                condition = "Sunny & Breezy",
                rainProbabilityPercent = 10,
                windKmh = 14,
                humidityPercent = 65,
                forecastSummary = "Ideal coastal weather for beach hopping and water sports."
            )
            name.contains("manali") || name.contains("mountain") || name.contains("leh") -> WeatherInfo(
                locationName = destinationName,
                temperatureC = 16,
                condition = "Partly Cloudy",
                rainProbabilityPercent = 20,
                windKmh = 18,
                humidityPercent = 45,
                forecastSummary = "Cool mountain breeze, perfect for trekking and sightseeing."
            )
            name.contains("jaipur") || name.contains("rajasthan") -> WeatherInfo(
                locationName = "Jaipur, Rajasthan",
                temperatureC = 26,
                condition = "Clear & Warm",
                rainProbabilityPercent = 5,
                windKmh = 10,
                humidityPercent = 35,
                forecastSummary = "Sunny days and comfortable evenings for heritage palace exploration."
            )
            else -> WeatherInfo(
                locationName = destinationName,
                temperatureC = 24,
                condition = "Pleasant & Clear",
                rainProbabilityPercent = 15,
                windKmh = 12,
                humidityPercent = 50,
                forecastSummary = "Great outdoor weather suitable for all planned activities."
            )
        }
    }
}
