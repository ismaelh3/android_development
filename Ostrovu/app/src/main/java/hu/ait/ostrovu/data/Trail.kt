package hu.ait.ostrovu.data

import android.content.Context
import androidx.room.*
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

@Entity(tableName = "trails")
data class Trail(
    @PrimaryKey val id: String,
    val name: String,
    val location: String,
    val difficulty: String, // Easy, Moderate, Hard, Expert
    val distanceKm: Double,
    val elevationGainM: Int,
    val durationHours: Double,
    val score: Int,
    val condition: String, // CLEAR, MUDDY, SNOW
    val lat: Double,
    val lng: Double,
    val isDogFriendly: Boolean = false,
    val isChildFriendly: Boolean = false,
    var isSaved: Boolean = false,
    var userNotes: String = ""
)


