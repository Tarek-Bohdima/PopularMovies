/*
 * Copyright (c) 2020. This project was submitted by Tarek Bohdima as part of the Android Developer Nanodegree At Udacity.
 * As part of Udacity Honor code, your submissions must be your own work, hence submitting this project as yours will cause you to break the Udacity Honor Code and the suspension of your account.
 * Me, the author of the project, allow you to check the code as a reference, but if you submit it, it's your own responsibility if you get expelled.
 */
package com.example.android.popularmovies2.core.network.di

import com.example.android.popularmovies2.core.network.ApiKeyInterceptor
import com.example.android.popularmovies2.core.network.BuildConfig
import com.example.android.popularmovies2.core.network.MovieApi
import com.example.android.popularmovies2.core.network.MovieNetworkDataSource
import com.example.android.popularmovies2.core.network.RetrofitMovieNetworkDataSource
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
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
