package hu.ait.weatherapp.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import hu.ait.weatherapp.ui.citylist.CityListScreen
import hu.ait.weatherapp.ui.weatherdetails.WeatherDetailsScreen

@Composable
fun WeatherApp() {
    var selectedCity by remember {
        mutableStateOf<String?>(null)
    }

    if (selectedCity == null) {
        CityListScreen(
            onCitySelected = { cityName ->
                selectedCity = cityName
            }
        )
    } else {
        WeatherDetailsScreen(
            cityName = selectedCity!!,
            onBackClicked = {
                selectedCity = null
            }
        )
    }
}