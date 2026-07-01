package hu.ait.ostrovu.data.overpassresult

data class OverpassElement(
    val type: String = "",
    val id: Long = 0,
    val tags: Map<String, String>? = null,
    val geometry: List<OverpassPoint>? = null
)
