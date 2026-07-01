package hu.ait.ostrovu.ui.screen

import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import hu.ait.ostrovu.data.Trail
import hu.ait.ostrovu.data.weatherresult.WeatherResponse
import hu.ait.ostrovu.ui.theme.*
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OstrovuApp(viewModel: OstrovuViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        containerColor = AppBackground,
        bottomBar = {
            val route = currentDestination?.route
            if ((route == "home") || (route == "saved")) {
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
                            icon = { Icon(if (currentDestination.hierarchy.any { it.route == "home" }) Icons.Filled.Explore else Icons.Outlined.Explore, null) },
                            label = { Text("Explore", fontWeight = FontWeight.Bold) },
                            selected = currentDestination.hierarchy.any { it.route == "home" },
                            onClick = {
                                navController.navigate("home") {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.White,
                                selectedTextColor = OstrovuGreen,
                                indicatorColor = OstrovuGreen,
                                unselectedIconColor = Color.Gray,
                                unselectedTextColor = Color.Gray
                            )
                        )
                        NavigationBarItem(
                            icon = { Icon(if (currentDestination.hierarchy.any { it.route == "saved" }) Icons.Filled.Bookmark else Icons.Outlined.Bookmark, null) },
                            label = { Text("Saved", fontWeight = FontWeight.Bold) },
                            selected = currentDestination.hierarchy.any { it.route == "saved" },
                            onClick = {
                                navController.navigate("saved") {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.White,
                                selectedTextColor = OstrovuGreen,
                                indicatorColor = OstrovuGreen,
                                unselectedIconColor = Color.Gray,
                                unselectedTextColor = Color.Gray
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController, 
            startDestination = "home",
            modifier = Modifier.fillMaxSize()
        ) {
            composable("home") { 
                HomeScreen(viewModel, onNavigateToDetail = { id -> navController.navigate("detail/$id") }, innerPadding) 
            }
            composable(
                route = "detail/{trailId}",
                arguments = listOf(navArgument("trailId") { type = NavType.StringType })
            ) { backStackEntry ->
                val trailId = backStackEntry.arguments?.getString("trailId")
                val trails by viewModel.allTrails.collectAsState()
                val trail = trails.find { it.id == trailId }
                trail?.let { t ->
                    TrailDetailScreen(
                        trail = t,
                        viewModel = viewModel,
                        innerPadding = innerPadding
                    ) { navController.popBackStack() }
                }
            }
            composable("saved") { 
                SavedTrailsScreen(viewModel, onNavigateToDetail = { id -> navController.navigate("detail/$id") }, innerPadding) 
            }
        }
    }
}

@Composable
fun HomeScreen(
    viewModel: OstrovuViewModel,
    onNavigateToDetail: (String) -> Unit,
    innerPadding: PaddingValues
) {
    val trails by viewModel.recommendedTrails.collectAsState()
    val filters by viewModel.filterState.collectAsState()
    val userLocation by viewModel.userLocation.collectAsState()
    val isLoadingTrails by viewModel.isLoadingTrails.collectAsState()
    val fetchError by viewModel.fetchError.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(AppBackground),
        contentPadding = PaddingValues(
            bottom = innerPadding.calculateBottomPadding() + 40.dp
        )
    ) {
        item {
            Box(modifier = Modifier.fillMaxWidth().height(440.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFF4A5568), Color(0xFF718096), OstrovuCream),
                                startY = 0f,
                                endY = 1200f
                            )
                        )
                )
                
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 50.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Explore, null, tint = Color.White.copy(0.8f), modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "WANDER WISELY · FIELD JOURNAL",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f),
                            letterSpacing = 1.sp
                        )
                    }
                    Spacer(Modifier.height(48.dp))
                    Text(
                        "Into the\nwild green.",
                        style = MaterialTheme.typography.displayLarge,
                        color = Color.White
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "One clear score per trail. Aggregated from thousands of real hikers — so you know if 'moderate' actually means moderate before you're halfway up.",
                        style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 22.sp),
                        color = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.fillMaxWidth(0.85f)
                    )
                }

                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = 4.dp),
                    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                    color = Color.White,
                    shadowElevation = 0.dp
                ) {
                    Text(
                        "Ostrovu",
                        modifier = Modifier.padding(horizontal = 64.dp, vertical = 20.dp),
                        style = MaterialTheme.typography.headlineMedium.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 32.sp),
                        color = Color.Black
                    )
                }
            }
        }

        item { Spacer(Modifier.height(56.dp)) }

        item {
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Text("FILTER", style = MaterialTheme.typography.labelSmall, color = Color.Gray, letterSpacing = 1.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Find your trail", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.weight(1f))
                    
                    LocationSelector(
                        onLocationSelected = { location ->
                            viewModel.updateRegionLocation(location.lat, location.lon)
                            viewModel.fetchTrailsForLocation(location.lat, location.lon, location.displayName)
                        }
                    )
                }
            }
        }

        item {
            Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp)) {
                Text("DIFFICULTY", style = MaterialTheme.typography.labelSmall, color = Color.Gray, modifier = Modifier.padding(bottom = 12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val difficulties = listOf(
                        "All" to Icons.Outlined.Explore,
                        "Easy" to Icons.AutoMirrored.Outlined.DirectionsWalk,
                        "Moderate" to Icons.Outlined.Landscape,
                        "Hard" to Icons.Outlined.Whatshot,
                        "Expert" to Icons.Outlined.SentimentVeryDissatisfied
                    )
                    items(difficulties) { (name, icon) ->
                        val selected = filters.difficulty == name
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) OstrovuGreen else Color.White,
                            border = if (selected) null else BorderStroke(1.dp, Color.LightGray.copy(0.4f)),
                            modifier = Modifier.clickable { viewModel.updateFilters(difficulty = name) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(icon, null, tint = if (selected) Color.White else Color.Black, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(name, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp), fontWeight = FontWeight.Bold, color = if (selected) Color.White else Color.Black)
                            }
                        }
                    }
                }
            }
        }

        when {
            isLoadingTrails && trails.isEmpty() -> {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            color = OstrovuGreen,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "Finding trails...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )
                    }
                }
            }

            !isLoadingTrails && trails.isEmpty() -> {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp, vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            if (fetchError != null) Icons.Outlined.Warning else Icons.Outlined.Landscape,
                            contentDescription = null,
                            tint = if (fetchError != null) Color(0xFFE67E22) else Color.LightGray,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            fetchError ?: "Use the location button above to find trails near any city or region.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (fetchError != null) Color(0xFFE67E22) else Color.Gray,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            else -> {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                "TOP TRAILS",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Gray,
                                letterSpacing = 1.sp
                            )
                            Text(
                                "Best ${trails.size} nearby",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Black
                            )
                        }
                        if (isLoadingTrails) {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = OstrovuGreen.copy(alpha = 0.08f),
                                border = BorderStroke(1.dp, OstrovuGreen.copy(alpha = 0.15f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(12.dp),
                                        color = OstrovuGreen,
                                        strokeWidth = 2.dp
                                    )
                                    Text(
                                        "Updating",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OstrovuGreen,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
                items(trails) { trail ->
                    TrailCard(
                        trail = trail,
                        userLocation = userLocation,
                        onSaveToggle = { viewModel.toggleSave(trail) }
                    ) { onNavigateToDetail(trail.id) }
                }
            }
        }
    }
}

private fun trailImageUrl(trail: Trail): String {
    val seed = when {
        trail.condition == "SNOW"          -> "snowy-mountain-winter-trail"
        trail.condition == "MUDDY"         -> "autumn-muddy-forest-path"
        trail.difficulty == "Expert"       -> "alpine-rocky-cliff-peak"
        trail.difficulty == "Hard"         -> "steep-mountain-summit-trail"
        trail.difficulty == "Moderate"     -> "forest-mountain-valley-hike"
        trail.isDogFriendly                -> "sunny-meadow-nature-walk"
        else                               -> "green-forest-easy-trail"
    }
    return "https://picsum.photos/seed/$seed/800/400"
}

@Composable
fun TrailCard(trail: Trail, userLocation: Location?, onSaveToggle: (() -> Unit)? = null, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    // fallback colour while image loads / on error
                    .background(Color(0xFF2D4A38))
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(trailImageUrl(trail))
                        .crossfade(true)
                        .build(),
                    contentDescription = "Image of ${trail.name}",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)),
                    contentScale = ContentScale.Crop
                )
                // Dark scrim so text is always readable
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Black.copy(alpha = 0.15f), Color.Black.copy(alpha = 0.55f))
                            )
                        )
                )
                // Condition badge — top end
                Surface(
                    modifier = Modifier.padding(16.dp).align(Alignment.TopEnd),
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White.copy(alpha = 0.92f)
                ) {
                    Text(
                        trail.condition,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF1B5E20)
                    )
                }
                // Save button — top start
                if (onSaveToggle != null) {
                    Box(
                        modifier = Modifier
                            .padding(16.dp)
                            .align(Alignment.TopStart)
                            .size(36.dp)
                            .background(Color.White.copy(alpha = 0.92f), CircleShape)
                            .clickable { onSaveToggle() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (trail.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (trail.isSaved) "Remove from saved" else "Save trail",
                            tint = if (trail.isSaved) OstrovuGreen else Color.Gray,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column(modifier = Modifier.align(Alignment.BottomStart).padding(24.dp)) {
                    Text(
                        trail.location.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = Color.White.copy(alpha = 0.75f),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        trail.name,
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 26.sp),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val barColor = when(trail.difficulty) {
                            "Easy" -> EasyGreen
                            "Moderate" -> ModerateYellow
                            else -> HardRed
                        }
                        Box(modifier = Modifier.size(10.dp).background(barColor, CircleShape))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            trail.difficulty.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            fontWeight = FontWeight.Black,
                            color = Color.DarkGray
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    val distanceText = remember(userLocation, trail) {
                        userLocation?.let {
                            val results = FloatArray(1)
                            Location.distanceBetween(it.latitude, it.longitude, trail.lat, trail.lng, results)
                            "${(results[0] / 1000).toInt()}km"
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        InfoItem("DIST", "${trail.distanceKm}km")
                        distanceText?.let {
                            InfoItem("AWAY", it)
                        } ?: InfoItem("ELEV", "${trail.elevationGainM}m")
                        InfoItem("TIME", "${trail.durationHours}h")
                    }
                }
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(60.dp)) {
                    CircularProgressIndicator(
                        progress = { trail.score / 100f },
                        modifier = Modifier.fillMaxSize(),
                        color = if (trail.score > 80) EasyGreen else OstrovuGreen,
                        strokeWidth = 6.dp,
                        trackColor = Color.LightGray.copy(alpha = 0.2f)
                    )
                    Text(
                        trail.score.toString(),
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

@Composable
fun InfoItem(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = Color.Gray, fontWeight = FontWeight.Bold)
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp), fontWeight = FontWeight.Black)
    }
}



@Composable
fun LocationSelector(
    viewModel: LocationViewModel = viewModel(),
    onLocationSelected: (SelectedLocation) -> Unit = {} // expose to parent if needed
) {
    var expanded by remember { mutableStateOf(false) }
    var selectedLocation by remember {
        mutableStateOf(
            SelectedLocation(
                displayName = "Budapest, Hungary",
                lat = 47.4979,
                lon = 19.0402
            )
        )
    }

    fun formatDisplayName(raw: String): String {
        val parts = raw.split(", ")
        return when {
            parts.size >= 3 -> "${parts.first()}, ${parts.last()}"
            else -> raw
        }
    }

    Box {
        // ── Trigger Row ──────────────────────────────────────────────
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = OstrovuGreen,
            modifier = Modifier.clickable { expanded = true }
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = "REGION",
                        fontSize = 8.sp,
                        color = Color.White.copy(alpha = 0.6f),
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = selectedLocation.displayName,
                        fontSize = 12.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // ── Dropdown ─────────────────────────────────────────────────
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
                viewModel.clearSearch()
            },
            modifier = Modifier
                .width(260.dp)
                .background(Color(0xFF1E1E2E))
        ) {
            // Search Field
            OutlinedTextField(
                value = viewModel.searchQuery,
                onValueChange = { viewModel.onQueryChange(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                placeholder = {
                    Text(
                        "City, region or country...",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.4f)
                    )
                },
                leadingIcon = {
                    if (viewModel.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = Color.White.copy(alpha = 0.6f),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                },
                trailingIcon = {
                    if (viewModel.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.clearSearch() }) {
                            Icon(
                                Icons.Default.Clear,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.6f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color.White.copy(alpha = 0.4f),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                    cursorColor = Color.White,
                    focusedContainerColor = Color.White.copy(alpha = 0.05f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.05f)
                ),
                textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                shape = RoundedCornerShape(8.dp)
            )

            Spacer(Modifier.height(4.dp))

            // Results
            when {
                viewModel.error != null -> {
                    DropdownMenuItem(
                        text = {
                            Text(
                                viewModel.error!!,
                                fontSize = 11.sp,
                                color = Color.Red.copy(alpha = 0.7f)
                            )
                        },
                        onClick = {},
                        enabled = false
                    )
                }

                viewModel.searchQuery.length < 2 -> {
                    DropdownMenuItem(
                        text = {
                            Text(
                                "Type to search any location...",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.4f)
                            )
                        },
                        onClick = {},
                        enabled = false
                    )
                }

                !viewModel.isLoading && viewModel.suggestions?.features.isNullOrEmpty() -> {
                    DropdownMenuItem(
                        text = {
                            Text(
                                "No results found",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.4f)
                            )
                        },
                        onClick = {},
                        enabled = false
                    )
                }

                else -> {
                    viewModel.suggestions?.features?.filterNotNull()?.forEach { feature ->
                        val displayName = feature.properties?.displayName ?: "Unknown"
                        val formattedName = formatDisplayName(displayName)
                        val query = viewModel.searchQuery
                        val startIndex = formattedName.indexOf(query, ignoreCase = true)
                        val lat = feature.geometry?.coordinates?.getOrNull(1) ?: 0.0
                        val lon = feature.geometry?.coordinates?.getOrNull(0) ?: 0.0

                        DropdownMenuItem(
                            text = {
                                Column {
                                    if (startIndex >= 0) {
                                        Text(
                                            buildAnnotatedString {
                                                append(formattedName.substring(0, startIndex))
                                                withStyle(SpanStyle(color = Color.Cyan, fontWeight = FontWeight.Bold)) {
                                                    append(formattedName.substring(startIndex, startIndex + query.length))
                                                }
                                                append(formattedName.substring(startIndex + query.length))
                                            },
                                            fontSize = 13.sp,
                                            color = Color.White
                                        )
                                    } else {
                                        Text(formattedName, fontSize = 13.sp, color = Color.White)
                                    }
                                }
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.5f),
                                    modifier = Modifier.size(14.dp)
                                )
                            },
                            onClick = {
                                val newLocation = SelectedLocation(
                                    displayName = formattedName,
                                    lat = lat,
                                    lon = lon
                                )
                                selectedLocation = newLocation
                                onLocationSelected(newLocation)
                                expanded = false
                                viewModel.clearSearch()
                            }
                        )
                        HorizontalDivider(
                            color = Color.White.copy(alpha = 0.05f),
                            thickness = 0.5.dp
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun ElevationGainChart(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val path = Path()
        val w = size.width
        val h = size.height
        path.moveTo(0f, h)
        path.quadraticTo(w * 0.2f, h * 0.8f, w * 0.4f, h * 0.3f)
        path.quadraticTo(w * 0.6f, h * 0.5f, w * 0.8f, h * 0.1f)
        path.lineTo(w, h * 0.2f)
        drawPath(path = path, color = OstrovuGreen.copy(alpha = 0.4f), style = Stroke(width = 3.dp.toPx()))
    }
}

@Composable
fun WeatherSection(weather: WeatherResponse?, condition: String) {
    ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.elevatedCardColors(containerColor = Color.White)) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(if (condition == "CLEAR") Icons.Default.WbSunny else Icons.Default.Cloud, null, tint = if (condition == "CLEAR") Color(0xFFFFB300) else Color.Gray, modifier = Modifier.size(32.dp))
            Spacer(Modifier.width(16.dp))
            Column {
                val description = weather?.weather?.firstOrNull()?.description?.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() } ?: "Loading..."
                Text(weather?.main?.let { "${it.temp?.toInt() ?: 0}°C • $description" } ?: "Fetching weather...", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Terrain: $condition", style = MaterialTheme.typography.bodySmall, color = if (condition != "CLEAR") Color(0xFFD32F2F) else Color.Gray)
            }
        }
    }
}

@Composable
fun AIAssistantSection(trail: Trail, weather: WeatherResponse?) {
    Surface(modifier = Modifier.fillMaxWidth(), color = OstrovuGreen.copy(alpha = 0.05f), shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, OstrovuGreen.copy(alpha = 0.1f))) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Default.AutoAwesome, null, tint = OstrovuGreen, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text("AI RECOMMENDATION", style = MaterialTheme.typography.labelSmall, color = OstrovuGreen, fontWeight = FontWeight.Black)
                val temp = weather?.main?.temp ?: 20.0
                val tip = when {
                    trail.condition != "CLEAR" -> "Live sensors detect ${trail.condition.lowercase()} terrain. Proper footwear is mandatory."
                    temp > 25.0 -> "High temperature alert. Pack extra water."
                    trail.difficulty == "Expert" -> "Expert route: Ensure you have offline maps."
                    else -> "Ideal hiking conditions detected. This matches your profile perfectly."
                }
                Text(tip, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = Color.DarkGray)
            }
        }
    }
}

