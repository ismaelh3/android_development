package hu.ait.ostrovu.data.nominatimresult


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Properties(
    @SerialName("category")
    var category: String? = null,
    @SerialName("display_name")
    var displayName: String? = null,
    @SerialName("importance")
    var importance: Double? = null,
    @SerialName("osm_id")
    var osmId: Long? = null,
    @SerialName("osm_type")
    var osmType: String? = null,
    @SerialName("place_id")
    var placeId: Long? = null,
    @SerialName("place_rank")
    var placeRank: Int? = null,
    @SerialName("type")
    var type: String? = null
)