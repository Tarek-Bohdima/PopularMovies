package io.github.tarekbohdima.cinescope.core.network

import io.github.tarekbohdima.cinescope.core.network.model.OmdbMovieDto
import retrofit2.http.GET
import retrofit2.http.Query

/** OMDb lookup by IMDb id. The API key is added by [ApiKeyInterceptor], not per call. */
internal interface OmdbApi {
    @GET("/")
    suspend fun movie(
        @Query("i") imdbId: String,
        @Query("tomatoes") tomatoes: Boolean,
    ): OmdbMovieDto
}
