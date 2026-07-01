package hu.ait.ostrovu.data.nominatimresult


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Geometry(
    @SerialName("coordinates")
    var coordinates: List<Double?>? = null,
    @SerialName("type")
    var type: String? = null
)