package hu.ait.ostrovu.data.nominatimresult


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Feature(
    @SerialName("bbox")
    var bbox: List<Double?>? = null,
    @SerialName("geometry")
    var geometry: Geometry? = null,
    @SerialName("properties")
    var properties: Properties? = null,
    @SerialName("type")
    var type: String? = null
)