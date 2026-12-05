package io.github.tarekbohdima.cinescope.core.database

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
internal interface MovieDao {
    /** Most recently added first (the generated key grows with each insert). */
    @Query("SELECT * FROM favorite_movies ORDER BY id DESC")
    fun getAllMovies(): Flow<List<MovieEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_movies WHERE tmdb_id = :tmdbId)")
    fun isFavorite(tmdbId: Int): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovie(movie: MovieEntity)

    @Query("DELETE FROM favorite_movies WHERE tmdb_id = :tmdbId")
    suspend fun deleteByTmdbId(tmdbId: Int)

    @Query("DELETE FROM favorite_movies")
    suspend fun deleteAllMovies()
}
