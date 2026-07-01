package hu.ait.ostrovu.ui.screen

import android.location.Location
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import hu.ait.ostrovu.data.Trail
import hu.ait.ostrovu.ui.theme.*

@Composable
fun SavedTrailsScreen(
    viewModel: OstrovuViewModel,
    onNavigateToDetail: (String) -> Unit,
    innerPadding: PaddingValues
) {
    val savedTrails by viewModel.savedTrails.collectAsState()
    val userLocation by viewModel.userLocation.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(AppBackground),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(
            top = 16.dp + WindowInsets.statusBars.asPaddingValues().calculateTopPadding(),
            bottom = innerPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "MY ITINERARY",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray,
                    letterSpacing = 1.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    "Saved Trails",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.Black,
                    textAlign = TextAlign.Center
                )
            }
        }

        if (savedTrails.isNotEmpty()) {
            item {
                SavedTrailsSummary(
                    trails = savedTrails,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                )
            }
        }

        if (savedTrails.isEmpty()) {
            item {
                Box(
                    modifier = Modifier.fillParentMaxHeight(0.7f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 40.dp)
                    ) {
                        Icon(
                            Icons.Outlined.Bookmark,
                            contentDescription = null,
                            tint = Color.LightGray,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Your itinerary is empty.",
                            color = Color.Gray,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Save trails from Explore to build your hiking plan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.LightGray,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(savedTrails) { trail ->
                SavedTrailCard(
                    trail = trail,
                    userLocation = userLocation,
                    onUnsave = { viewModel.toggleSave(trail) },
                    onClick = { onNavigateToDetail(trail.id) }
                )
            }
        }
    }
}

@Composable
private fun SavedTrailsSummary(trails: List<Trail>, modifier: Modifier = Modifier) {
    val totalDistanceKm = trails.sumOf { it.distanceKm }
    val totalHours = trails.sumOf { it.durationHours }
    val avgScore = trails.map { it.score }.average().toInt()

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = OstrovuGreen
    ) {
        Row(
            modifier = Modifier.padding(vertical = 20.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SummaryStat(icon = Icons.Filled.Bookmark, value = "${trails.size}", label = "Trails")
            SummaryDivider()
            SummaryStat(
                icon = Icons.Filled.Straighten,
                value = String.format("%.1fkm", totalDistanceKm),
                label = "Distance"
            )
            SummaryDivider()
            SummaryStat(
                icon = Icons.Outlined.Schedule,
                value = String.format("%.1fh", totalHours),
                label = "Time"
            )
            SummaryDivider()
            SummaryStat(icon = Icons.Filled.Star, value = "$avgScore", label = "Avg Score")
        }
    }
}

@Composable
private fun SummaryStat(icon: ImageVector, value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            icon,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.65f),
            modifier = Modifier.size(15.dp)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Black,
            color = Color.White,
            fontSize = 15.sp
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = Color.White.copy(alpha = 0.55f)
        )
    }
}

@Composable
private fun SummaryDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(36.dp)
            .background(Color.White.copy(alpha = 0.18f))
    )
}

@Composable
fun SavedTrailCard(
    trail: Trail,
    userLocation: Location?,
    onUnsave: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {

            // Name row + unsave button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        trail.location.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = Color.Gray,
                        letterSpacing = 1.sp
                    )
                    Text(
                        trail.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(OstrovuGreen.copy(alpha = 0.08f), CircleShape)
                        .clickable { onUnsave() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Bookmark,
                        contentDescription = "Remove from saved",
                        tint = OstrovuGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Badges row: difficulty, condition, amenities
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DifficultyBadge(trail.difficulty)
                ConditionBadge(trail.condition)
                if (trail.isDogFriendly) {
                    AmenityBadge(
                        icon = Icons.Filled.Pets,
                        label = "Dogs OK",
                        tint = Color(0xFF6D4C41)
                    )
                }
                if (trail.isChildFriendly) {
                    AmenityBadge(
                        icon = Icons.Filled.ChildCare,
                        label = "Family",
                        tint = Color(0xFF1565C0)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Stats row + score ring
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    IconStat(
                        icon = Icons.Filled.Straighten,
                        value = "${trail.distanceKm}km",
                        label = "DIST"
                    )
                    IconStat(
                        icon = Icons.Outlined.Landscape,
                        value = "${trail.elevationGainM}m",
                        label = "ELEV"
                    )
                    IconStat(
                        icon = Icons.Outlined.Schedule,
                        value = "${trail.durationHours}h",
                        label = "TIME"
                    )
                    userLocation?.let {
                        val results = FloatArray(1)
                        Location.distanceBetween(it.latitude, it.longitude, trail.lat, trail.lng, results)
                        IconStat(
                            icon = Icons.Filled.NearMe,
                            value = "${(results[0] / 1000).toInt()}km",
                            label = "AWAY"
                        )
                    }
                }

                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(52.dp)) {
                    CircularProgressIndicator(
                        progress = { trail.score / 100f },
                        modifier = Modifier.fillMaxSize(),
                        color = if (trail.score > 80) EasyGreen else OstrovuGreen,
                        strokeWidth = 5.dp,
                        trackColor = Color.LightGray.copy(alpha = 0.2f)
                    )
                    Text(
                        trail.score.toString(),
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = Color.Black
                    )
                }
            }

            // Notes preview
            if (trail.userNotes.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        Icons.Outlined.Edit,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(14.dp).padding(top = 1.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        trail.userNotes,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun DifficultyBadge(difficulty: String) {
    val (color, icon) = when (difficulty) {
        "Easy"     -> EasyGreen to Icons.AutoMirrored.Outlined.DirectionsWalk
        "Moderate" -> ModerateYellow to Icons.Outlined.Landscape
        "Hard"     -> HardRed to Icons.Outlined.Whatshot
        "Expert"   -> Color(0xFF7B1FA2) to Icons.Filled.Whatshot
        else       -> Color.Gray to Icons.Outlined.Landscape
    }
    Surface(shape = RoundedCornerShape(8.dp), color = color.copy(alpha = 0.12f)) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(12.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                difficulty,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ConditionBadge(condition: String) {
    val (icon, color, label) = when (condition) {
        "MUDDY" -> Triple(Icons.Filled.WaterDrop, Color(0xFF795548), "Muddy")
        "SNOW"  -> Triple(Icons.Filled.AcUnit, Color(0xFF1565C0), "Snow")
        else    -> Triple(Icons.Filled.WbSunny, Color(0xFFF9A825), "Clear")
    }
    Surface(shape = RoundedCornerShape(8.dp), color = color.copy(alpha = 0.12f)) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(12.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}


@Composable
private fun AmenityBadge(icon: ImageVector, label: String, tint: Color) {
    Surface(shape = RoundedCornerShape(8.dp), color = tint.copy(alpha = 0.10f)) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(12.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = tint,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun IconStat(icon: ImageVector, value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
        Text(
            value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Black,
            fontSize = 13.sp
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = Color.Gray
        )
    }
}
