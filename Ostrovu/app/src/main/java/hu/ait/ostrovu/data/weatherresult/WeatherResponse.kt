package hu.ait.ostrovu.data.weatherresult

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WeatherResponse(
    @SerialName("weather") val weather: List<Weather> = emptyList(),
    @SerialName("main") val main: WeatherMain? = null
)
