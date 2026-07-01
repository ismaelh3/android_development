package hu.ait.ostrovu.data.nominatimresult


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NominatimResponse(
    @SerialName("features")
    var features: List<Feature?>? = null,
    @SerialName("licence")
    var licence: String? = null,
    @SerialName("type")
    var type: String? = null
)