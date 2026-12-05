package io.github.tarekbohdima.cinescope.core.database

import io.github.tarekbohdima.cinescope.core.model.MovieRatings

/**
 * Cached external ratings, keyed by TMDb movie id. The only public type of `:core:database` for
 * ratings: the entities, DAO and Room implementation are internal.
 */
interface RatingsLocalDataSource {
    /** What was cached for [movieId], or null if it was never fetched. */
    suspend fun cached(movieId: Int): CachedRatings?

    suspend fun save(movieId: Int, cached: CachedRatings)

    /** Forgets everything cached, so each movie's ratings are fetched again. */
    suspend fun clear()
}

/**
 * A cached OMDb result.
 *
 * @property imdbId the IMDb id used for the lookup; null when TMDb had none.
 */
data class CachedRatings(val imdbId: String?, val ratings: MovieRatings, val fetchedAtMillis: Long)
