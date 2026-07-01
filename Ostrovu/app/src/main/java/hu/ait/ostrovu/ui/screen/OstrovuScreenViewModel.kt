package hu.ait.ostrovu.ui.screen

import android.annotation.SuppressLint
import android.location.Location
import android.os.Looper
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.*
import com.google.android.gms.tasks.CancellationTokenSource
import hu.ait.ostrovu.BuildConfig
import hu.ait.ostrovu.data.DemoTrails
import hu.ait.ostrovu.data.Trail
import hu.ait.ostrovu.data.TrailDao
import hu.ait.ostrovu.data.weatherresult.WeatherResponse
import hu.ait.ostrovu.network.NetworkModule
import hu.ait.ostrovu.network.OverpassClient

import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class FilterCriteria(
    val difficulty: String = "All",
    val maxDistance: Double = 50.0,
    val maxElevation: Int = 2000,
    val maxDuration: Double = 12.0,
    val showDogFriendly: Boolean = false,
    val showChildFriendly: Boolean = false,
    val regionLat: Double? = null,
    val regionLon: Double? = null
)

class OstrovuViewModel(
    private val dao: TrailDao,
    private val fusedLocationClient: FusedLocationProviderClient? = null
) : ViewModel() {

    val allTrails = dao.getAllTrails().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val savedTrails = dao.getSavedTrails().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _userLocation = MutableStateFlow<Location?>(null)
    val userLocation = _userLocation.asStateFlow()

    private val _weatherState = MutableStateFlow<Map<String, WeatherResponse>>(emptyMap())
    val weatherState = _weatherState.asStateFlow()

    private val _filterState = MutableStateFlow(FilterCriteria())
    val filterState = _filterState.asStateFlow()

    private val _isLoadingTrails = MutableStateFlow(false)
    val isLoadingTrails = _isLoadingTrails.asStateFlow()

    private val _fetchError = MutableStateFlow<String?>(null)
    val fetchError = _fetchError.asStateFlow()

    private var isLocationTrackingStarted = false
    private var hasFetchedInitialTrails = false
    private var locationCallback: LocationCallback? = null
    private var locationCancellationToken: CancellationTokenSource? = null

    @SuppressLint("MissingPermission")
    fun startLocationUpdates() {
        if (isLocationTrackingStarted) return

        fusedLocationClient?.let { client ->
            locationCancellationToken = CancellationTokenSource()
            client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, locationCancellationToken!!.token)
                .addOnSuccessListener { location ->
                    location?.let {
                        _userLocation.value = it
                        if (!hasFetchedInitialTrails) {
                            hasFetchedInitialTrails = true
                            fetchTrailsForLocation(it.latitude, it.longitude, "Nearby")
                        }
                    }
                }

            val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 10000)
                .setMinUpdateIntervalMillis(5000)
                .build()

            locationCallback = object : LocationCallback() {
                override fun onLocationResult(locationResult: LocationResult) {
                    locationResult.lastLocation?.let { loc ->
                        _userLocation.value = loc
                        if (!hasFetchedInitialTrails) {
                            hasFetchedInitialTrails = true
                            fetchTrailsForLocation(loc.latitude, loc.longitude, "Nearby")
                        }
                    }
                }
            }

            client.requestLocationUpdates(locationRequest, locationCallback!!, Looper.getMainLooper())
            isLocationTrackingStarted = true
        }
    }

    override fun onCleared() {
        super.onCleared()
        locationCancellationToken?.cancel()
        locationCallback?.let { fusedLocationClient?.removeLocationUpdates(it) }
    }

    val recommendedTrails = combine(
        allTrails,
        filterState,
        weatherState,
        userLocation
    ) { trails: List<Trail>, filters: FilterCriteria, weather: Map<String, WeatherResponse>, location: Location? ->
        val effectiveTrails = if (trails.isEmpty()) DemoTrails.all else trails
        val effectiveLocation = if (filters.regionLat != null && filters.regionLon != null) {
            Location("region").apply {
                latitude = filters.regionLat
                longitude = filters.regionLon
            }
        } else {
            location
        }
        effectiveTrails.filter { trail ->
            val matchesDifficulty = filters.difficulty == "All" || trail.difficulty == filters.difficulty
            val matchesDistance = trail.distanceKm <= filters.maxDistance
            val matchesElevation = trail.elevationGainM <= filters.maxElevation
            val matchesDuration = trail.durationHours <= filters.maxDuration
            val matchesDog = !filters.showDogFriendly || trail.isDogFriendly
            val matchesChild = !filters.showChildFriendly || trail.isChildFriendly
            matchesDifficulty && matchesDistance && matchesElevation && matchesDuration && matchesDog && matchesChild
        }.sortedByDescending { trail ->
            calculateScore(trail, weather[trail.id], effectiveLocation)
        }.take(10)
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun fetchTrailsForLocation(lat: Double, lon: Double, locationName: String) {
        viewModelScope.launch {
            _isLoadingTrails.value = true
            _fetchError.value = null
            try {
                val trails = OverpassClient.fetchHikingTrails(lat, lon, locationName)
                dao.deleteUnsavedTrails()
                dao.insertIfNew(trails)
            } catch (e: Exception) {
                _fetchError.value = "Could not load trails. Check your connection and try again."
            } finally {
                _isLoadingTrails.value = false
            }
        }
    }

    fun fetchWeather(trail: Trail) {
        viewModelScope.launch {
            if (_weatherState.value.containsKey(trail.id)) return@launch
            try {
                val response = NetworkModule.weatherApi.getWeather(trail.lat, trail.lng, BuildConfig.WEATHER_API_KEY)
                _weatherState.update { it + (trail.id to response) }
            } catch (e: Exception) { }
        }
    }

    fun toggleSave(trail: Trail) {
        viewModelScope.launch {
            dao.updateTrail(trail.copy(isSaved = !trail.isSaved))
        }
    }

    fun updateNotes(trail: Trail, notes: String) {
        viewModelScope.launch {
            dao.updateTrail(trail.copy(userNotes = notes))
        }
    }

    fun updateFilters(
        difficulty: String = _filterState.value.difficulty,
        maxDistance: Double = _filterState.value.maxDistance,
        maxElevation: Int = _filterState.value.maxElevation,
        maxDuration: Double = _filterState.value.maxDuration,
        showDogFriendly: Boolean = _filterState.value.showDogFriendly,
        showChildFriendly: Boolean = _filterState.value.showChildFriendly
    ) {
        _filterState.value = _filterState.value.copy(
            difficulty = difficulty,
            maxDistance = maxDistance,
            maxElevation = maxElevation,
            maxDuration = maxDuration,
            showDogFriendly = showDogFriendly,
            showChildFriendly = showChildFriendly
        )
    }

    fun updateRegionLocation(lat: Double, lon: Double) {
        _filterState.value = _filterState.value.copy(regionLat = lat, regionLon = lon)
    }

    fun calculateScore(trail: Trail, weather: WeatherResponse?, userLocation: Location?): Int {
        var score = trail.score

        weather?.let {
            val condition = it.weather.firstOrNull()?.main ?: ""
            if (condition.contains("Rain") && (trail.difficulty == "Hard" || trail.difficulty == "Expert")) {
                score -= 40
            } else if (condition.contains("Rain")) {
                score -= 10
            }
            if (condition.contains("Snow") && trail.difficulty != "Expert") {
                score -= 40
            }
        } ?: run {
            when (trail.condition) {
                "MUDDY" -> score -= 15
                "SNOW" -> score -= 20
            }
        }

        userLocation?.let {
            val results = FloatArray(1)
            Location.distanceBetween(it.latitude, it.longitude, trail.lat, trail.lng, results)
            val distanceInKm = results[0] / 1000
            score += when {
                distanceInKm < 3  -> 15
                distanceInKm < 8  -> 10
                distanceInKm < 15 -> 5
                distanceInKm < 25 -> 0
                distanceInKm > 100 -> -20
                else -> -5
            }
        }

        return score.coerceIn(0, 100)
    }
}

class OstrovuViewModelFactory(
    private val dao: TrailDao,
    private val fusedLocationClient: FusedLocationProviderClient? = null
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(OstrovuViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return OstrovuViewModel(dao, fusedLocationClient) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
