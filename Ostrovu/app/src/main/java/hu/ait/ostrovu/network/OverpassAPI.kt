package hu.ait.ostrovu.network

import com.google.gson.GsonBuilder
import hu.ait.ostrovu.data.Trail
import hu.ait.ostrovu.data.overpassresult.OverpassElement
import hu.ait.ostrovu.data.overpassresult.OverpassResponse
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST
import java.util.concurrent.TimeUnit
import kotlin.math.*

interface OverpassService {
    @POST("interpreter")
    @FormUrlEncoded
    suspend fun fetchTrails(@Field("data") query: String): OverpassResponse
}

object OverpassClient {
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val service: OverpassService = Retrofit.Builder()
        .baseUrl("https://overpass-api.de/")
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create(GsonBuilder().create()))
        .build()
        .create(OverpassService::class.java)

    suspend fun fetchHikingTrails(lat: Double, lon: Double, locationName: String): List<Trail> {
        val query = buildQuery(lat, lon)
        val response = service.fetchTrails(query)
        return response.elements
            .mapNotNull { it.toTrail(locationName) }
            .filter { it.distanceKm >= 0.1 }
            .take(100)
    }

    private fun buildQuery(lat: Double, lon: Double, radiusMeters: Int = 25000): String {
        val r = radiusMeters
        return "[out:json][timeout:60];" +
                "(way[\"highway\"~\"path|track|footway\"](around:$r,$lat,$lon);" +
                "way[\"sac_scale\"](around:$r,$lat,$lon););" +
                "out body geom qt;"
    }
}

private fun haversine(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
    return r * 2 * atan2(sqrt(a), sqrt(1 - a))
}

private fun OverpassElement.toTrail(locationName: String): Trail? {
    // Local val guarantees non-null after this line (no smart-cast ambiguity on `this.tags`)
    val tags = this.tags ?: return null
    val name = tags["name"] ?: tags["ref"] ?: tags["description"]?.take(40) ?: "Trail #$id"
    val points = geometry ?: return null
    if (points.size < 2) return null

    val centLat = points.map { it.lat }.average()
    val centLon = points.map { it.lon }.average()

    val computedDistanceKm = points.zipWithNext().sumOf { (a, b) -> haversine(a.lat, a.lon, b.lat, b.lon) }
    val distanceKm = (tags["distance"]?.toDoubleOrNull() ?: computedDistanceKm).coerceAtLeast(0.1)
    val distanceRounded = (distanceKm * 10).toInt() / 10.0

    val difficulty = when (tags["sac_scale"]) {
        "hiking" -> "Easy"
        "mountain_hiking" -> "Moderate"
        "demanding_mountain_hiking", "alpine_hiking" -> "Hard"
        "demanding_alpine_hiking", "difficult_alpine_hiking" -> "Expert"
        else -> when {
            distanceKm < 5.0 -> "Easy"
            distanceKm < 12.0 -> "Moderate"
            distanceKm < 18.0 -> "Hard"
            else -> "Expert"
        }
    }

    val elevationGainM = tags["ascent"]?.toIntOrNull()
        ?: (distanceKm * when (difficulty) {
            "Easy" -> 25.0; "Moderate" -> 50.0; "Hard" -> 80.0; else -> 100.0
        }).toInt()

    val durationHours = (distanceKm / 4.0 + elevationGainM / 600.0).coerceAtLeast(0.5)
    val durationRounded = (durationHours * 10).toInt() / 10.0

    val surface = tags["surface"] ?: ""
    val condition = when {
        surface.contains("mud", ignoreCase = true) -> "MUDDY"
        surface.contains("snow", ignoreCase = true) || tags["winter_road"] == "yes" -> "SNOW"
        else -> "CLEAR"
    }

    var score = 40
    if (tags.containsKey("sac_scale")) score += 20
    if (tags.containsKey("surface") && tags.containsKey("sac_scale")) score += 10
    else if (tags.containsKey("surface")) score += 4
    if (tags.containsKey("ascent") && tags.containsKey("distance")) score += 10
    else if (tags.containsKey("ascent") || tags.containsKey("distance")) score += 5
    if (tags.containsKey("description")) score += 5
    if (tags.containsKey("operator")) score += 4
    if (tags.containsKey("dog")) score += 3
    when (tags["trail_visibility"]) {
        "excellent", "good" -> score += 5
        "bad", "no" -> score -= 10
    }
    score += when {
        distanceKm in 3.0..10.0 -> 5
        distanceKm in 1.0..3.0 -> 2
        else -> 0
    }
    score = score.coerceIn(0, 98)

    val dogValue = tags["dog"] ?: ""

    return Trail(
        id = "osm_$id",
        name = name,
        location = locationName,
        difficulty = difficulty,
        distanceKm = distanceRounded,
        elevationGainM = elevationGainM,
        durationHours = durationRounded,
        score = score,
        condition = condition,
        lat = centLat,
        lng = centLon,
        isDogFriendly = dogValue == "yes" || dogValue == "leashed",
        isChildFriendly = difficulty == "Easy"
    )
}
