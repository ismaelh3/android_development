package hu.ait.ostrovu.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object OstrovuScreenRoute: NavKey

@Serializable
data object SavedScreenRoute: NavKey

@Serializable
data class TrailDetailScreenRoute(val trailId: String): NavKey
