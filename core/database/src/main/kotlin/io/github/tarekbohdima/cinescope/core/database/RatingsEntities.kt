package io.github.tarekbohdima.cinescope.core.database

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

/**
 * One cached OMDb lookup per TMDb movie: when it was fetched, the IMDb id it used (so a refresh
 * skips the TMDb external-ids call) and the Rotten Tomatoes page. A row with no [RatingEntity]
 * children caches "OMDb has no ratings for this movie".
 */
@Entity(tableName = "ratings_lookup")
internal data class RatingsLookupEntity(
    @PrimaryKey @ColumnInfo(name = "tmdb_id") val tmdbId: Int,
    @ColumnInfo(name = "imdb_id") val imdbId: String?,
    @ColumnInfo(name = "rotten_tomatoes_url") val rottenTomatoesUrl: String?,
    @ColumnInfo(name = "fetched_at") val fetchedAtMillis: Long,
)

/** One cached rating; [source] is a `RatingSource` name. */
@Entity(tableName = "ratings", primaryKeys = ["tmdb_id", "source"])
internal data class RatingEntity(
    @ColumnInfo(name = "tmdb_id") val tmdbId: Int,
    @ColumnInfo(name = "source") val source: String,
    @ColumnInfo(name = "value") val value: String,
    @ColumnInfo(name = "score") val score: Int,
)
