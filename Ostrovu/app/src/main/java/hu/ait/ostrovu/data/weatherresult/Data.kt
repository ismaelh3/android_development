package hu.ait.ostrovu.data.weatherresult

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WeatherMain(
    @SerialName("temp") val temp: Double? = null,
    @SerialName("feels_like") val feelsLike: Double? = null,
    @SerialName("humidity") val humidity: Int? = null,
    @SerialName("pressure") val pressure: Int? = null
)
