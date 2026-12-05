package io.github.tarekbohdima.cinescope.core.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.tarekbohdima.cinescope.core.data.DefaultFavoritesRepository
import io.github.tarekbohdima.cinescope.core.data.DefaultMovieRepository
import io.github.tarekbohdima.cinescope.core.data.FavoritesRepository
import io.github.tarekbohdima.cinescope.core.data.MovieRepository
import javax.inject.Singleton

/** Binds each public repository interface to its internal implementation. */
@Module
@InstallIn(SingletonComponent::class)
internal interface DataModule {
    @Binds
    @Singleton
    fun bindMovieRepository(impl: DefaultMovieRepository): MovieRepository

    @Binds
    @Singleton
    fun bindFavoritesRepository(impl: DefaultFavoritesRepository): FavoritesRepository
}
