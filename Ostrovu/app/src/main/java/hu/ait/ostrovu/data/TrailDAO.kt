package hu.ait.ostrovu.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TrailDao {
    @Query("SELECT * FROM trails")
    fun getAllTrails(): Flow<List<Trail>>

    @Query("SELECT * FROM trails WHERE isSaved = 1")
    fun getSavedTrails(): Flow<List<Trail>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(trails: List<Trail>)

    @Update
    suspend fun updateTrail(trail: Trail)

    @Delete
    suspend fun deleteTrail(trail: Trail)

    @Query("DELETE FROM trails WHERE isSaved = 0")
    suspend fun deleteUnsavedTrails()

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfNew(trails: List<Trail>)
}
