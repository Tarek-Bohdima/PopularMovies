package io.github.tarekbohdima.cinescope.core.database

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
internal interface WatchlistDao {
    @Query("SELECT * FROM watchlist WHERE status = :status ORDER BY added_at DESC")
    fun entries(status: String): Flow<List<WatchlistEntity>>

    @Query("SELECT status FROM watchlist WHERE tmdb_id = :tmdbId")
    fun status(tmdbId: Int): Flow<String?>

    /** Adds the movie, or moves it to the entry's status. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: WatchlistEntity)

    @Query("DELETE FROM watchlist WHERE tmdb_id = :tmdbId")
    suspend fun delete(tmdbId: Int)

    @Query("DELETE FROM watchlist WHERE status = :status")
    suspend fun deleteAll(status: String)
}
