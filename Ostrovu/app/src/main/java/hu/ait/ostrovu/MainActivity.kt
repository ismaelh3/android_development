package hu.ait.ostrovu

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.google.android.gms.location.LocationServices
import hu.ait.ostrovu.navigation.*
import hu.ait.ostrovu.ui.screen.*
import hu.ait.ostrovu.ui.theme.AppBackground
import hu.ait.ostrovu.ui.theme.OstrovuTheme

class MainActivity : ComponentActivity() {

    private val ostrovuApp get() = application as MainApplication

    private lateinit var viewModel: OstrovuViewModel

    private val factory by lazy {
        OstrovuViewModelFactory(
            ostrovuApp.database.trailDao(),
            LocationServices.getFusedLocationProviderClient(this)
        )
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                      permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        
        if (granted) {
            viewModel.startLocationUpdates()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize ViewModel outside of setContent for lifecycle robustness
        viewModel = ViewModelProvider(this, factory)[OstrovuViewModel::class.java]

        // Check and request permissions
        val hasFineLocation = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarseLocation = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

        if (!hasFineLocation && !hasCoarseLocation) {
            requestPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        } else {
            viewModel.startLocationUpdates()
        }
        
        setContent {
            OstrovuTheme {
                MainNav(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MainNav(viewModel: OstrovuViewModel, modifier: Modifier = Modifier) {
    // Navigation starts with OstrovuScreenRoute as requested
    val backStack = rememberNavBackStack(OstrovuScreenRoute)
    val currentRoute = backStack.lastOrNull()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AppBackground,
        bottomBar = {
            // Only show bottom bar on main screens
            if (currentRoute is OstrovuScreenRoute || currentRoute is SavedScreenRoute) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 24.dp)
                ) {
                    NavigationBar(
                        containerColor = Color.White,
                        tonalElevation = 8.dp,
                        modifier = Modifier
                            .height(80.dp)
                            .clip(RoundedCornerShape(40.dp))
                            .border(1.dp, Color.LightGray.copy(0.1f), RoundedCornerShape(40.dp))
                    ) {
                        NavigationBarItem(
                            icon = { Icon(if (currentRoute is OstrovuScreenRoute) Icons.Filled.Explore else Icons.Outlined.Explore, null) },
                            label = { Text("Explore", fontWeight = FontWeight.Bold) },
                            selected = currentRoute is OstrovuScreenRoute,
                            onClick = {
                                if (currentRoute !is OstrovuScreenRoute) {
                                    backStack.clear()
                                    backStack.add(OstrovuScreenRoute)
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.White,
                                selectedTextColor = Color(0xFF1B3122),
                                indicatorColor = Color(0xFF1B3122),
                                unselectedIconColor = Color.Gray,
                                unselectedTextColor = Color.Gray
                            )
                        )
                        NavigationBarItem(
                            icon = { Icon(if (currentRoute is SavedScreenRoute) Icons.Filled.Bookmark else Icons.Outlined.Bookmark, null) },
                            label = { Text("Saved", fontWeight = FontWeight.Bold) },
                            selected = currentRoute is SavedScreenRoute,
                            onClick = {
                                if (currentRoute !is SavedScreenRoute) {
                                    // Clear backstack to avoid deep stacks when switching bottom tabs
                                    backStack.clear()
                                    backStack.add(OstrovuScreenRoute) // Keep home as base
                                    backStack.add(SavedScreenRoute)
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.White,
                                selectedTextColor = Color(0xFF1B3122),
                                indicatorColor = Color(0xFF1B3122),
                                unselectedIconColor = Color.Gray,
                                unselectedTextColor = Color.Gray
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavDisplay(
            modifier = Modifier.fillMaxSize(),
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            entryProvider = entryProvider {
                entry<OstrovuScreenRoute> {
                    HomeScreen(
                        viewModel = viewModel,
                        onNavigateToDetail = { id -> backStack.add(TrailDetailScreenRoute(id)) },
                        innerPadding = innerPadding
                    )
                }
                entry<SavedScreenRoute> {
                    SavedTrailsScreen(
                        viewModel = viewModel,
                        onNavigateToDetail = { id -> backStack.add(TrailDetailScreenRoute(id)) },
                        innerPadding = innerPadding
                    )
                }
                entry<TrailDetailScreenRoute> { route ->
                    val trails by viewModel.allTrails.collectAsState()
                    val trail = trails.find { it.id == route.trailId }
                    trail?.let { t ->
                        TrailDetailScreen(
                            trail = t,
                            viewModel = viewModel,
                            innerPadding = innerPadding,
                            onBack = { backStack.removeLastOrNull() }
                        )
                    }
                }
            }
        )
    }
}
