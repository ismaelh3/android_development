package hu.ait.weatherapp.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WeatherDto(
    val name: String? = null,
    val weather: List<WeatherDescriptionDto> = emptyList(),
    val main: MainDto? = null,
    val sys: SysDto? = null,
    val wind: WindDto? = null
)

@Serializable
data class WeatherDescriptionDto(
    val main: String? = null,
    val description: String? = null,
    val icon: String? = null
)

@Serializable
data class MainDto(
    val temp: Double? = null,

    @SerialName("feels_like")
    val feelsLike: Double? = null,

    @SerialName("temp_min")
    val tempMin: Double? = null,

    @SerialName("temp_max")
    val tempMax: Double? = null,

    val humidity: Int? = null
)

@Serializable
data class SysDto(
    val sunrise: Long? = null,
    val sunset: Long? = null,
    val country: String? = null
)

@Serializable
data class WindDto(
    val speed: Double? = null
)