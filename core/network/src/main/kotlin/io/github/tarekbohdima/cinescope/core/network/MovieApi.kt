package io.github.tarekbohdima.cinescope.core.network

import io.github.tarekbohdima.cinescope.core.network.model.ExternalIdsDto
import io.github.tarekbohdima.cinescope.core.network.model.GenresList
import io.github.tarekbohdima.cinescope.core.network.model.MovieDetailsDto
import io.github.tarekbohdima.cinescope.core.network.model.MoviesList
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

    /** Never adult titles: Play doesn't allow pornographic content in an app at any rating. */
    @GET("search/movie?include_adult=false")
    suspend fun searchMovies(@Query("query") query: String, @Query("page") page: Int): MoviesList

    /** Never adult titles, as [searchMovies]. */
    @GET("discover/movie?include_adult=false")
    suspend fun discoverMovies(
        @Query("with_genres") genreId: Int,
        @Query("page") page: Int,
        @Query("sort_by") sortBy: String,
    ): MoviesList

    @GET("genre/movie/list")
    suspend fun getGenres(): GenresList

    /** The movie with everything the detail screen shows, in one request. */
    @GET("movie/{id}")
    suspend fun getDetails(
        @Path("id") movieId: Int,
        @Query("append_to_response") append: String = DETAILS_APPENDS,
    ): MovieDetailsDto

    @GET("movie/{id}/external_ids")
    suspend fun getExternalIds(@Path("id") movieId: Int): ExternalIdsDto
}

/** The sub-requests folded into [MovieApi.getDetails]. */
internal const val DETAILS_APPENDS =
    "credits,videos,reviews,recommendations,similar,watch/providers"
