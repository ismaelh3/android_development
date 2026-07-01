package hu.ait.ostrovu.ui.screen

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.MarkerState.Companion.invoke
import com.google.maps.android.compose.rememberCameraPositionState
import hu.ait.ostrovu.data.Trail
import hu.ait.ostrovu.ui.theme.AppBackground
import androidx.core.net.toUri

@SuppressLint("UnrememberedMutableState")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrailDetailScreen(
    trail: Trail,
    viewModel: OstrovuViewModel,
    innerPadding: PaddingValues,
    onBack: () -> Unit
) {
    val weatherData by viewModel.weatherState.collectAsState()
    val weather = weatherData[trail.id]
    val context = LocalContext.current
    var notes by remember { mutableStateOf(trail.userNotes) }
    val hasPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    LaunchedEffect(trail.id) { viewModel.fetchWeather(trail) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.padding(12.dp).background(Color.White, CircleShape)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().background(AppBackground),
            contentPadding = PaddingValues(
                bottom = innerPadding.calculateBottomPadding() + 32.dp
            )
        ) {
            item {
                Box(modifier = Modifier.fillMaxWidth().height(320.dp)) {
                    GoogleMap(
                        modifier = Modifier.fillMaxSize(),
                        cameraPositionState = rememberCameraPositionState { position = CameraPosition.fromLatLngZoom(LatLng(trail.lat, trail.lng), 14f) },
                        properties = MapProperties(mapType = MapType.TERRAIN, isMyLocationEnabled = hasPermission),
                        uiSettings = MapUiSettings(myLocationButtonEnabled = hasPermission)
                    ) { Marker(state = MarkerState(position = LatLng(trail.lat, trail.lng)), title = trail.name) }
                }
            }
            item {
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(trail.location, style = MaterialTheme.typography.labelLarge, color = Color.Gray)
                            Text(trail.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
                        }
                        Surface(shape = CircleShape, color = Color(0xFFE8F5E9), modifier = Modifier.size(64.dp)) {
                            Box(contentAlignment = Alignment.Center) { Text(trail.score.toString(), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, color = Color(0xFF2E7D32)) }
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                    ElevationGainChart(Modifier.fillMaxWidth().height(80.dp))
                    Spacer(Modifier.height(24.dp))
                    WeatherSection(weather, trail.condition)
                    Spacer(Modifier.height(24.dp))
                    AIAssistantSection(trail, weather)
                    Spacer(Modifier.height(24.dp))

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it; viewModel.updateNotes(trail, it) },
                        label = { Text("Personal Hike Notes") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        minLines = 3
                    )

                    Spacer(Modifier.height(40.dp))
                    Button(
                        onClick = {
                            val uri =
                                "https://www.google.com/maps/dir/?api=1&destination=${trail.lat},${trail.lng}".toUri()
                            val mapIntent = Intent(Intent.ACTION_VIEW, uri)
                            context.startActivity(mapIntent)
                        },
                        modifier = Modifier.fillMaxWidth().height(60.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B3122)),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        Icon(Icons.Default.Directions, contentDescription = null)
                        Spacer(Modifier.width(12.dp))
                        Text("Get Directions", fontWeight = FontWeight.Black, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}