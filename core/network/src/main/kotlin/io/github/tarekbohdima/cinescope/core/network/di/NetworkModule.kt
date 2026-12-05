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

    companion object {
        private const val BASE_URL = "https://api.themoviedb.org/3/movie/"
        private val JSON_MEDIA_TYPE = "application/json".toMediaType()

        @Provides
        @Singleton
        fun json(): Json = Json {
            ignoreUnknownKeys = true
            explicitNulls = false
        }

        /**
         * The TMDb client is built here and never provided on its own: it carries the API key, so
         * sharing it (e.g. with an image loader) would send the key to other hosts.
         */
        @Provides
        @Singleton
        fun movieApi(json: Json): MovieApi {
            val tmdbClient = OkHttpClient.Builder()
                .addInterceptor(ApiKeyInterceptor(BuildConfig.TMDB_API_KEY))
                .build()
            return Retrofit.Builder()
                .client(tmdbClient)
                .baseUrl(BASE_URL)
                .addConverterFactory(json.asConverterFactory(JSON_MEDIA_TYPE))
                .build()
                .create(MovieApi::class.java)
        }
    }
}
