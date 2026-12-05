package io.github.tarekbohdima.cinescope.core.data

import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.MovieRatings

/** A movie's ratings from every available source (IMDb, Metacritic, TMDb, …). */
interface RatingsRepository {
    /**
     * Ratings for [movie], in display order. Always includes TMDb's own score when the movie has
     * one; external scores come from a cache that's refreshed weekly. Never throws for a network
     * failure: it falls back to stale cached ratings, or to TMDb's score alone.
     *
     * [imdbId] supplies the IMDb id when the caller is fetching it anyway (from
     * [MovieRepository.details]), saving the request that looks it up. It is only called when the
     * cache must be refreshed and holds no id, so fresh cached ratings never wait for it; a null
     * answer falls back to the lookup.
     */
    suspend fun ratings(movie: Movie, imdbId: suspend () -> String? = { null }): MovieRatings

    /** Empties the ratings cache: each movie's external ratings are fetched again when shown. */
    suspend fun clearCache()
}
