package hu.ait.weatherapp.data.repository

import hu.ait.weatherapp.data.remote.RetrofitClient
import hu.ait.weatherapp.data.remote.WeatherDto
import hu.ait.weatherapp.util.ApiKey

class WeatherRepository {

    suspend fun getCurrentWeather(cityName: String): WeatherDto {
        return RetrofitClient.weatherApi.getCurrentWeather(
            cityName = cityName,
            apiKey = ApiKey.OPEN_WEATHER_API_KEY
        )
    }
}