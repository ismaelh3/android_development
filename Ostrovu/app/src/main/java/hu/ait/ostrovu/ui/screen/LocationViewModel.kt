package hu.ait.ostrovu.ui.screen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import hu.ait.ostrovu.data.nominatimresult.NominatimResponse
import hu.ait.ostrovu.network.NominatimClient
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class LocationViewModel : ViewModel() {

    var searchQuery by mutableStateOf("")
        private set

    var suggestions by mutableStateOf<NominatimResponse?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    private var searchJob: Job? = null

    fun onQueryChange(query: String) {
        searchQuery = query
        searchJob?.cancel()

        if (query.length < 2) {
            suggestions = null
            return
        }

        searchJob = viewModelScope.launch {
            delay(300)
            isLoading = true
            error = null
            try {
                suggestions = NominatimClient.service.searchLocations(query)
            } catch (e: Exception) {
                error = "Failed to load suggestions"
                suggestions = null
            } finally {
                isLoading = false
            }
        }
    }

    fun clearSearch() {
        searchQuery = ""
        suggestions = null
        searchJob?.cancel()
    }
}