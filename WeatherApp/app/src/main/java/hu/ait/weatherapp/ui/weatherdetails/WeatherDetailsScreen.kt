package hu.ait.weatherapp.ui.weatherdetails

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import hu.ait.weatherapp.data.remote.WeatherDto
import hu.ait.weatherapp.data.repository.WeatherRepository
import hu.ait.weatherapp.ui.components.GlassCard
import hu.ait.weatherapp.ui.components.PurpleGradientBackground
import hu.ait.weatherapp.util.Constants
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Success(val weather: WeatherDto) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherDetailsScreen(
    cityName: String,
    onBackClicked: () -> Unit
) {
    val repository = remember { WeatherRepository() }

    var uiState by remember {
        mutableStateOf<WeatherUiState>(WeatherUiState.Loading)
    }

    var retryCount by remember {
        mutableIntStateOf(0)
    }

    LaunchedEffect(cityName, retryCount) {
        uiState = WeatherUiState.Loading

        try {
            val result = repository.getCurrentWeather(cityName)
            uiState = WeatherUiState.Success(result)
        } catch (e: Exception) {
            uiState = WeatherUiState.Error(
                message = getFriendlyErrorMessage(e)
            )
        }
    }

    PurpleGradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = cityName,
                            color = Color.White
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBackClicked
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White
                    )
                )
            }
        ) { innerPadding ->
            when (val state = uiState) {
                WeatherUiState.Loading -> {
                    LoadingContent(
                        cityName = cityName,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }

                is WeatherUiState.Success -> {
                    WeatherContent(
                        weather = state.weather,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(16.dp)
                    )
                }

                is WeatherUiState.Error -> {
                    ErrorContent(
                        message = state.message,
                        onRetryClicked = {
                            retryCount++
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadingContent(
    cityName: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(
            color = Color.White
        )

        Spacer(modifier = Modifier.padding(8.dp))

        Text(
            text = "Loading weather for $cityName...",
            color = Color.White
        )
    }
}

@Composable
private fun ErrorContent(
    message: String,
    onRetryClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GlassCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Could not load weather",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.padding(8.dp))

                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.75f)
                )

                Spacer(modifier = Modifier.padding(12.dp))

                Button(
                    onClick = onRetryClicked
                ) {
                    Text(text = "Retry")
                }
            }
        }
    }
}

@Composable
private fun WeatherContent(
    weather: WeatherDto,
    modifier: Modifier = Modifier
) {
    val weatherInfo = weather.weather.firstOrNull()
    val main = weather.main
    val sys = weather.sys
    val wind = weather.wind

    val iconUrl = weatherInfo?.icon?.let { iconCode ->
        "${Constants.ICON_BASE_URL}${iconCode}@2x.png"
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GlassCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = weather.name ?: "Unknown city",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                if (!sys?.country.isNullOrBlank()) {
                    Text(
                        text = sys?.country.orEmpty(),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White.copy(alpha = 0.76f)
                    )
                }

                if (iconUrl != null) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(iconUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = weatherInfo?.description ?: "Weather icon",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                    )
                }

                Text(
                    text = formatTemp(main?.temp),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Text(
                    text = formatDescription(weatherInfo?.description),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White.copy(alpha = 0.86f)
                )
            }
        }

        WeatherInfoCard(
            title = "Temperature details",
            rows = listOf(
                "Feels like" to formatTemp(main?.feelsLike),
                "Minimum" to formatTemp(main?.tempMin),
                "Maximum" to formatTemp(main?.tempMax)
            )
        )

        WeatherInfoCard(
            title = "Other details",
            rows = listOf(
                "Humidity" to formatPercent(main?.humidity),
                "Wind speed" to formatWindSpeed(wind?.speed),
                "Sunrise" to formatUnixTime(sys?.sunrise),
                "Sunset" to formatUnixTime(sys?.sunset)
            )
        )
    }
}

@Composable
private fun WeatherInfoCard(
    title: String,
    rows: List<Pair<String, String>>
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = row.first,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.72f)
                    )

                    Text(
                        text = row.second,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

private fun formatTemp(temp: Double?): String {
    return temp?.let {
        String.format(Locale.getDefault(), "%.1f °C", it)
    } ?: "-"
}

private fun formatPercent(percent: Int?): String {
    return percent?.let {
        "$it%"
    } ?: "-"
}

private fun formatWindSpeed(speed: Double?): String {
    return speed?.let {
        String.format(Locale.getDefault(), "%.1f m/s", it)
    } ?: "-"
}

private fun formatDescription(description: String?): String {
    if (description.isNullOrBlank()) {
        return "No description"
    }

    return description.replaceFirstChar {
        if (it.isLowerCase()) {
            it.titlecase()
        } else {
            it.toString()
        }
    }
}

private fun formatUnixTime(timestamp: Long?): String {
    if (timestamp == null) return "-"

    val date = Date(timestamp * 1000)
    val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())

    return formatter.format(date)
}

private fun getFriendlyErrorMessage(exception: Exception): String {
    val rawMessage = exception.message.orEmpty()

    return when {
        rawMessage.contains("401") -> {
            "Invalid API key. Check your OpenWeather API key."
        }

        rawMessage.contains("404") -> {
            "City not found. Check the spelling and try again."
        }

        rawMessage.contains("Unable to resolve host", ignoreCase = true) -> {
            "No internet connection. Check your network and try again."
        }

        rawMessage.contains("timeout", ignoreCase = true) -> {
            "The request timed out. Try again."
        }

        else -> {
            "Something went wrong. Try again."
        }
    }
}