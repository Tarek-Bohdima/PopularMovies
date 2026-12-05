package io.github.tarekbohdima.cinescope.core.network

import io.github.tarekbohdima.cinescope.core.model.Genre
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.MovieCategory
import io.github.tarekbohdima.cinescope.core.model.Review
import io.github.tarekbohdima.cinescope.core.model.Trailer

/**
 * Remote movie data, in domain types. With [MoviePage], the only public types of `:core:network`
 * besides the domain model: the Retrofit implementation, API and DTOs are internal.
 *
 * Pages count from 1, as TMDb's do.
 */
interface MovieNetworkDataSource {
    /** One page of [category], with no repeated ids within the page. */
    suspend fun moviePage(category: MovieCategory, page: Int): MoviePage

    /** One page of TMDb's title search for [query] (adult titles excluded). */
    suspend fun searchPage(query: String, page: Int): MoviePage

    /** One page of the movies in a genre, most popular first. */
    suspend fun genrePage(genreId: Int, page: Int): MoviePage

    suspend fun genres(): List<Genre>

    suspend fun reviews(movieId: Int): List<Review>

    suspend fun trailers(movieId: Int): List<Trailer>

    /** The movie's IMDb id (e.g. "tt1375666"), or null when TMDb doesn't have one. */
    suspend fun imdbId(movieId: Int): String?
}

/** One page of a TMDb list; [totalPages] is TMDb's count, before its 500-page cap. */
data class MoviePage(val movies: List<Movie>, val page: Int, val totalPages: Int)
