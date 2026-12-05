package io.github.tarekbohdima.cinescope.core.database

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

/**
 * A movie on the watchlist (#63): one row per TMDb movie, so a movie is either to watch or
 * watched. It keeps its own copy of the movie, so the list shows offline. [status] is a
 * `WatchStatus` name; [addedAtMillis] is when it got that status (newest first in the lists).
 */
@Entity(tableName = "watchlist", indices = [Index(value = ["status", "added_at"])])
internal data class WatchlistEntity(
    @PrimaryKey @ColumnInfo(name = "tmdb_id") val tmdbId: Int,
    @ColumnInfo(name = "status") val status: String,
    @ColumnInfo(name = "added_at") val addedAtMillis: Long,
    @ColumnInfo(name = "original_title") val originalTitle: String,
    @ColumnInfo(name = "poster_path") val posterPath: String,
    @ColumnInfo(name = "backdrop_path") val backdropPath: String,
    @ColumnInfo(name = "overview") val overview: String,
    @ColumnInfo(name = "vote_average") val voteAverage: Double,
    @ColumnInfo(name = "release_date") val releaseDate: String,
)
