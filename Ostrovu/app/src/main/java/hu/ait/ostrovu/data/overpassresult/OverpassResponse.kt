package hu.ait.ostrovu.data.overpassresult

data class OverpassResponse(
    val elements: List<OverpassElement> = emptyList()
)
