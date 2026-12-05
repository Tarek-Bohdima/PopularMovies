package io.github.tarekbohdima.cinescope.core.data

import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.MovieRatings

/** A movie's ratings from every available source (IMDb, Metacritic, TMDb, …). */
interface RatingsRepository {
    /**
     * Ratings for [movie], in display order. Always includes TMDb's own score when the movie has
     * one; external scores come from a cache that's refreshed weekly. Never throws for a network
     * failure: it falls back to stale cached ratings, or to TMDb's score alone.
     */
    suspend fun ratings(movie: Movie): MovieRatings
}
