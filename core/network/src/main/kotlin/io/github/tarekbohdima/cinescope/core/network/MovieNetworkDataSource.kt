package io.github.tarekbohdima.cinescope.core.network

import io.github.tarekbohdima.cinescope.core.model.Genre
import io.github.tarekbohdima.cinescope.core.model.Movie
import io.github.tarekbohdima.cinescope.core.model.MovieCategory
import io.github.tarekbohdima.cinescope.core.model.MovieDetails

/**
 * Remote movie data, in domain types. With [MoviePage], the only public types of `:core:network`
 * besides the domain model: the Retrofit implementation, API and DTOs are internal.
 *
 * Pages count from 1, as TMDb's do.
 */
interface MovieNetworkDataSource {
    /** One page of [category], with no repeated ids within the page. */
    suspend fun moviePage(category: MovieCategory, page: Int): MoviePage

    /** One page of TMDb's title search for [query]; adult titles only when [includeAdult]. */
    suspend fun searchPage(query: String, page: Int, includeAdult: Boolean): MoviePage

    /**
     * One page of the movies in a genre, most popular first; adult titles only when
     * [includeAdult].
     */
    suspend fun genrePage(genreId: Int, page: Int, includeAdult: Boolean): MoviePage

    suspend fun genres(): List<Genre>

    /**
     * The movie's details, cast and crew, trailers, reviews, related movies and where to watch it
     * in [region] (an ISO 3166-1 code such as "US"), in one request.
     */
    suspend fun details(movieId: Int, region: String): MovieDetails

    /** The movie's IMDb id (e.g. "tt1375666"), or null when TMDb doesn't have one. */
    suspend fun imdbId(movieId: Int): String?
}

/** One page of a TMDb list; [totalPages] is TMDb's count, before its 500-page cap. */
data class MoviePage(val movies: List<Movie>, val page: Int, val totalPages: Int)
