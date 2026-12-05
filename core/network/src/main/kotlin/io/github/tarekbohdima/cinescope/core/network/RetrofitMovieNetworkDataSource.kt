package io.github.tarekbohdima.cinescope.core.network

import io.github.tarekbohdima.cinescope.core.model.Genre
import io.github.tarekbohdima.cinescope.core.model.MovieCategory
import io.github.tarekbohdima.cinescope.core.model.Review
import io.github.tarekbohdima.cinescope.core.model.Trailer
import io.github.tarekbohdima.cinescope.core.network.model.toDomain
import javax.inject.Inject

/** [MovieNetworkDataSource] over Retrofit; maps DTOs to domain types at this edge. */
internal class RetrofitMovieNetworkDataSource @Inject constructor(private val api: MovieApi) :
    MovieNetworkDataSource {

    override suspend fun moviePage(category: MovieCategory, page: Int): MoviePage =
        api.getMovies(category.path, page).toDomain()

    override suspend fun searchPage(query: String, page: Int): MoviePage =
        api.searchMovies(query, page, includeAdult = false).toDomain()

    override suspend fun genrePage(genreId: Int, page: Int): MoviePage =
        api.discoverMovies(genreId, page, sortBy = BY_POPULARITY, includeAdult = false).toDomain()

    override suspend fun genres(): List<Genre> = api.getGenres().genres.map { it.toDomain() }

    override suspend fun reviews(movieId: Int): List<Review> =
        api.getReviews(movieId).results.map { it.toDomain() }

    override suspend fun trailers(movieId: Int): List<Trailer> =
        api.getTrailers(movieId).results.map { it.toDomain() }

    override suspend fun imdbId(movieId: Int): String? =
        api.getExternalIds(movieId).imdbId?.takeIf { it.isNotBlank() }

    private companion object {
        const val BY_POPULARITY = "popularity.desc"
    }
}

/** TMDb path for each list, relative to the `/3/` base URL. */
internal val MovieCategory.path: String
    get() = when (this) {
        MovieCategory.TRENDING -> "trending/movie/week"
        MovieCategory.NOW_PLAYING -> "movie/now_playing"
        MovieCategory.POPULAR -> "movie/popular"
        MovieCategory.TOP_RATED -> "movie/top_rated"
        MovieCategory.UPCOMING -> "movie/upcoming"
    }
