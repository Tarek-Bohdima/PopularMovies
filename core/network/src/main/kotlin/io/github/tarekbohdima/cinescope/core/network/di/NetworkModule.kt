package io.github.tarekbohdima.cinescope.core.network.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.tarekbohdima.cinescope.core.network.ApiKeyInterceptor
import io.github.tarekbohdima.cinescope.core.network.BuildConfig
import io.github.tarekbohdima.cinescope.core.network.MovieApi
import io.github.tarekbohdima.cinescope.core.network.MovieNetworkDataSource
import io.github.tarekbohdima.cinescope.core.network.OmdbApi
import io.github.tarekbohdima.cinescope.core.network.OmdbRatingsNetworkDataSource
import io.github.tarekbohdima.cinescope.core.network.RatingsNetworkDataSource
import io.github.tarekbohdima.cinescope.core.network.RetrofitMovieNetworkDataSource
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

@Module
@InstallIn(SingletonComponent::class)
internal interface NetworkModule {

    @Binds
    @Singleton
    fun bindMovieNetworkDataSource(impl: RetrofitMovieNetworkDataSource): MovieNetworkDataSource

    @Binds
    @Singleton
    fun bindRatingsNetworkDataSource(impl: OmdbRatingsNetworkDataSource): RatingsNetworkDataSource

    companion object {
        private const val TMDB_BASE_URL = "https://api.themoviedb.org/3/movie/"
        private const val TMDB_KEY_PARAMETER = "api_key"
        private const val OMDB_BASE_URL = "https://www.omdbapi.com/"
        private const val OMDB_KEY_PARAMETER = "apikey"
        private val JSON_MEDIA_TYPE = "application/json".toMediaType()

        @Provides
        @Singleton
        fun json(): Json = Json {
            ignoreUnknownKeys = true
            explicitNulls = false
        }

        /**
         * Each API's client is built inside its own provider and never provided on its own: it
         * carries that API's key, so sharing it (e.g. with an image loader or the other API)
         * would send the key to other hosts.
         */
        @Provides
        @Singleton
        fun movieApi(json: Json): MovieApi =
            retrofit(TMDB_BASE_URL, TMDB_KEY_PARAMETER, BuildConfig.TMDB_API_KEY, json)
                .create(MovieApi::class.java)

        @Provides
        @Singleton
        fun omdbApi(json: Json): OmdbApi =
            retrofit(OMDB_BASE_URL, OMDB_KEY_PARAMETER, BuildConfig.OMDB_API_KEY, json)
                .create(OmdbApi::class.java)

        private fun retrofit(baseUrl: String, keyParameter: String, apiKey: String, json: Json) =
            Retrofit.Builder()
                .client(
                    OkHttpClient.Builder()
                        .addInterceptor(ApiKeyInterceptor(keyParameter, apiKey))
                        .build(),
                )
                .baseUrl(baseUrl)
                .addConverterFactory(json.asConverterFactory(JSON_MEDIA_TYPE))
                .build()
    }
}
