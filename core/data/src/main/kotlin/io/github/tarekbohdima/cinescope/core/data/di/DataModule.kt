package io.github.tarekbohdima.cinescope.core.data.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.tarekbohdima.cinescope.core.data.DefaultFavoritesRepository
import io.github.tarekbohdima.cinescope.core.data.DefaultMovieRepository
import io.github.tarekbohdima.cinescope.core.data.DefaultRatingsRepository
import io.github.tarekbohdima.cinescope.core.data.DefaultUserPreferencesRepository
import io.github.tarekbohdima.cinescope.core.data.DefaultWatchlistRepository
import io.github.tarekbohdima.cinescope.core.data.FavoritesRepository
import io.github.tarekbohdima.cinescope.core.data.MovieRepository
import io.github.tarekbohdima.cinescope.core.data.PreferredWatchRegion
import io.github.tarekbohdima.cinescope.core.data.RatingsRepository
import io.github.tarekbohdima.cinescope.core.data.UserPreferencesRepository
import io.github.tarekbohdima.cinescope.core.data.WatchRegion
import io.github.tarekbohdima.cinescope.core.data.WatchlistRepository
import java.time.Clock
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

    @Binds
    @Singleton
    fun bindRatingsRepository(impl: DefaultRatingsRepository): RatingsRepository

    @Binds
    @Singleton
    fun bindWatchlistRepository(impl: DefaultWatchlistRepository): WatchlistRepository

    @Binds
    @Singleton
    fun bindUserPreferencesRepository(
        impl: DefaultUserPreferencesRepository,
    ): UserPreferencesRepository

    @Binds
    fun bindWatchRegion(impl: PreferredWatchRegion): WatchRegion

    companion object {
        /** Wall-clock time for cache expiry and watchlist dates; tests pass a fixed clock instead. */
        @Provides
        fun clock(): Clock = Clock.systemUTC()
    }
}
