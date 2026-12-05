package io.github.tarekbohdima.cinescope.core.network

import io.github.tarekbohdima.cinescope.core.network.model.ExternalIdsDto
import io.github.tarekbohdima.cinescope.core.network.model.GenresList
import io.github.tarekbohdima.cinescope.core.network.model.MoviesList
import io.github.tarekbohdima.cinescope.core.network.model.ReviewsList
import io.github.tarekbohdima.cinescope.core.network.model.TrailerList
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/** TMDb v3 endpoints. The API key is added by [ApiKeyInterceptor], not per call. */
internal interface MovieApi {
    /** A list such as `movie/popular` or `trending/movie/week` ([path] keeps its slashes). */
    @GET("{path}")
    suspend fun getMovies(
        @Path("path", encoded = true) path: String,
        @Query("page") page: Int,
    ): MoviesList

    @GET("search/movie")
    suspend fun searchMovies(
        @Query("query") query: String,
        @Query("page") page: Int,
        @Query("include_adult") includeAdult: Boolean,
    ): MoviesList

    @GET("discover/movie")
    suspend fun discoverMovies(
        @Query("with_genres") genreId: Int,
        @Query("page") page: Int,
        @Query("sort_by") sortBy: String,
        @Query("include_adult") includeAdult: Boolean,
    ): MoviesList

    @GET("genre/movie/list")
    suspend fun getGenres(): GenresList

    @GET("movie/{id}/reviews")
    suspend fun getReviews(@Path("id") movieId: Int): ReviewsList

    @GET("movie/{id}/videos")
    suspend fun getTrailers(@Path("id") movieId: Int): TrailerList

    @GET("movie/{id}/external_ids")
    suspend fun getExternalIds(@Path("id") movieId: Int): ExternalIdsDto
}
